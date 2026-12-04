#!/usr/bin/env python3
"""Script de arranque para la API Cursos (Spring Boot + Gradle).

Uso:
    python run.py                 # inicia la API con Gradle bootRun
    python run.py --port 8081     # inicia en otro puerto
    python run.py --jar           # compila el JAR y lo ejecuta
    python run.py build           # solo compila
    python run.py test            # solo ejecuta los tests
    python run.py clean           # limpia build/

Requisitos: JDK 21 y el wrapper de Gradle incluido en el repo.
"""

from __future__ import annotations

import argparse
import os
import re
import shlex
import shutil
import socket
import subprocess
import sys
import threading
import time
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parent
IS_WINDOWS = os.name == "nt"
GRADLEW = ROOT / ("gradlew.bat" if IS_WINDOWS else "gradlew")
REQUIRED_JAVA = 21
DEFAULT_PORT = 8080


# --------------------------------------------------------------------------- #
# Utilidades
# --------------------------------------------------------------------------- #
def log(message: str) -> None:
    print(message, flush=True)


def fail(message: str, code: int = 1) -> int:
    log(f"[ERROR] {message}")
    return code


def load_env_file(path: Path) -> dict[str, str]:
    """Lee un .env sencillo (KEY=VALUE, comentarios con #)."""
    values: dict[str, str] = {}
    if not path.is_file():
        return values

    for raw_line in path.read_text(encoding="utf-8", errors="replace").splitlines():
        line = raw_line.strip()
        if not line or line.startswith("#"):
            continue
        if line.startswith("export "):
            line = line[len("export ") :].strip()
        if "=" not in line:
            continue
        key, value = line.split("=", 1)
        value = value.strip()
        if len(value) >= 2 and value[0] == value[-1] and value[0] in "\"'":
            value = value[1:-1]
        values[key.strip()] = value
    return values


def java_major_version(java_home: Path) -> int | None:
    """Devuelve la version mayor del JDK (21, 26...) o None si no es valido."""
    java = java_home / "bin" / ("java.exe" if IS_WINDOWS else "java")
    if not java.is_file():
        return None
    try:
        result = subprocess.run(
            [str(java), "-version"],
            capture_output=True,
            text=True,
            timeout=20,
        )
    except (OSError, subprocess.SubprocessError):
        return None

    output = f"{result.stderr}\n{result.stdout}"
    match = re.search(r'version "(\d+)(?:\.(\d+))?', output)
    if not match:
        return None
    major = int(match.group(1))
    # Formato antiguo: 1.8.0 -> 8
    if major == 1 and match.group(2):
        major = int(match.group(2))
    return major


def candidate_java_homes() -> list[Path]:
    """Rutas tipicas donde puede estar instalado un JDK en cada SO."""
    candidates: list[Path] = []

    for var in ("JAVA_HOME", "JDK21_HOME", "JAVA21_HOME"):
        value = os.environ.get(var)
        if value:
            candidates.append(Path(value))

    if IS_WINDOWS:
        roots = [
            Path(r"C:\Program Files\Java"),
            Path(r"C:\Program Files\Eclipse Adoptium"),
            Path(r"C:\Program Files\Microsoft"),
            Path(r"C:\Program Files\Amazon Corretto"),
            Path(r"C:\Program Files\Zulu"),
            Path(r"C:\Program Files\BellSoft"),
            Path(r"C:\Program Files (x86)\Java"),
        ]
        patterns = ("jdk-21*", "jdk21*", "jdk-*21*", "*jdk*21*")
    else:
        roots = [
            Path("/usr/lib/jvm"),
            Path("/Library/Java/JavaVirtualMachines"),
            Path.home() / ".sdkman" / "candidates" / "java",
        ]
        patterns = ("*21*", "jdk-21*")

    for root in roots:
        if not root.is_dir():
            continue
        for pattern in patterns:
            try:
                candidates.extend(sorted(root.glob(pattern), reverse=True))
            except OSError:
                continue

    # Fallback: el java del PATH
    java_on_path = shutil.which("java")
    if java_on_path:
        resolved = Path(java_on_path).resolve()
        # .../bin/java -> JAVA_HOME
        candidates.append(resolved.parent.parent)

    # Quitar duplicados conservando el orden
    unique: list[Path] = []
    seen: set[str] = set()
    for path in candidates:
        key = str(path).lower()
        if key not in seen:
            seen.add(key)
            unique.append(path)
    return unique


def find_java_home() -> tuple[Path | None, int | None]:
    """Busca un JDK 21; si no existe, devuelve el primer JDK valido encontrado."""
    fallback: tuple[Path, int] | None = None

    for home in candidate_java_homes():
        version = java_major_version(home)
        if version is None:
            continue
        if version == REQUIRED_JAVA:
            return home, version
        if fallback is None:
            fallback = (home, version)

    if fallback:
        return fallback
    return None, None


def env_with_java(java_home: Path) -> dict[str, str]:
    env = os.environ.copy()
    env["JAVA_HOME"] = str(java_home)
    java_bin = str(java_home / "bin")
    env["PATH"] = java_bin + os.pathsep + env.get("PATH", "")
    return env


def port_is_free(port: int) -> bool:
    """Intenta enlazar el puerto para saber si esta libre."""
    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as sock:
        sock.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
        try:
            sock.bind(("127.0.0.1", port))
            return True
        except OSError:
            return False


def health_watcher(port: int, timeout: int = 180) -> None:
    """Espera a que /api/health responda y avisa por consola."""
    url = f"http://localhost:{port}/api/health"
    deadline = time.time() + timeout
    while time.time() < deadline:
        try:
            with urllib.request.urlopen(url, timeout=2) as response:
                if response.status < 500:
                    log(f"\n[OK] API disponible en http://localhost:{port}/api/health")
                    return
        except Exception:
            pass
        time.sleep(2)


# --------------------------------------------------------------------------- #
# Comandos
# --------------------------------------------------------------------------- #
def gradle_command(args: list[str]) -> list[str]:
    if not GRADLEW.is_file():
        raise FileNotFoundError(f"No se encontro el wrapper de Gradle: {GRADLEW}")
    if IS_WINDOWS:
        return [str(GRADLEW), *args]
    return [str(GRADLEW), *args]


def run_gradle(args: list[str], env: dict[str, str]) -> int:
    log(f"[INFO] Ejecutando: gradlew {' '.join(args)}")
    try:
        result = subprocess.run(gradle_command(args), cwd=ROOT, env=env)
        return result.returncode
    except KeyboardInterrupt:
        log("\n[INFO] Cancelado por el usuario.")
        return 130
    except OSError as exc:
        return fail(f"No se pudo ejecutar Gradle: {exc}")


def spring_extra_args(raw: str | None) -> list[str]:
    if not raw:
        return []
    try:
        return shlex.split(raw, posix=not IS_WINDOWS)
    except ValueError as exc:
        raise ValueError(f"Argumentos de Spring invalidos: {exc}") from exc


def boot_jar(env: dict[str, str], java_home: Path, port: int, extra: list[str]) -> int:
    jars = [
        jar
        for jar in (ROOT / "build" / "libs").glob("*.jar")
        if not jar.name.endswith("-plain.jar")
    ]
    if not jars:
        return fail("No hay JAR compilado. Ejecuta: python run.py --jar (sin --no-build)")

    jar = max(jars, key=lambda p: p.stat().st_mtime)
    java = java_home / "bin" / ("java.exe" if IS_WINDOWS else "java")
    command = [str(java), "-jar", str(jar), f"--server.port={port}", *extra]

    log(f"[INFO] Iniciando JAR: {jar.name} (puerto {port})")
    try:
        return subprocess.run(command, cwd=ROOT, env=env).returncode
    except KeyboardInterrupt:
        log("\n[INFO] API detenida.")
        return 130
    except OSError as exc:
        return fail(f"No se pudo ejecutar el JAR: {exc}")


def start(args: argparse.Namespace, env_file: dict[str, str]) -> int:
    java_home, version = find_java_home()
    if not java_home or not version:
        return fail(
            "No se encontro ningun JDK instalado. Instala JDK 21 y define JAVA_HOME.\n"
            "        Windows: winget install EclipseAdoptium.Temurin.21.JDK"
        )
    if version != REQUIRED_JAVA:
        log(
            f"[WARN] Se esperaba JDK {REQUIRED_JAVA} y se encontro JDK {version} "
            f"({java_home}).\n"
            f"       El build declara toolchain {REQUIRED_JAVA}; si Gradle falla, "
            f"instala JDK {REQUIRED_JAVA}."
        )

    if not (ROOT / ".env").is_file():
        log("[WARN] No existe .env en la raiz del proyecto.")
        log("       Copia .env.example a .env y ajusta DATABASE_URL, credenciales, etc.")
        log("       Windows: copy .env.example .env")

    port = args.port or int(env_file.get("SERVER_PORT") or DEFAULT_PORT)

    if not port_is_free(port):
        return fail(
            f"El puerto {port} ya esta en uso. Deten el proceso que lo ocupa "
            f"o usa otro puerto: python run.py --port {port + 1}"
        )

    env = env_with_java(java_home)
    env["SERVER_PORT"] = str(port)
    try:
        extra = spring_extra_args(args.spring_args)
    except ValueError as exc:
        return fail(str(exc))

    log("=" * 62)
    log(" API Cursos - Spring Boot")
    log(f" Proyecto : {ROOT}")
    log(f" JDK      : {version} ({java_home})")
    log(f" Perfil   : {env_file.get('SPRING_PROFILES_ACTIVE', 'default')}")
    log(f" Puerto   : {port}")
    log("=" * 62)

    if not args.no_health_check:
        threading.Thread(target=health_watcher, args=(port,), daemon=True).start()

    if args.jar:
        if not args.no_build:
            code = run_gradle(["bootJar"], env)
            if code != 0:
                return code
        return boot_jar(env, java_home, port, extra)

    return run_gradle(["bootRun", "--console=plain", f"--args=--server.port={port} {' '.join(extra)}".strip()], env)


# --------------------------------------------------------------------------- #
# CLI
# --------------------------------------------------------------------------- #
def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(
        description="Inicia y gestiona la API Cursos (Spring Boot).",
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog=(
            "Ejemplos:\n"
            "  python run.py\n"
            "  python run.py --port 8081\n"
            "  python run.py --jar\n"
            "  python run.py --jar --no-build\n"
            "  python run.py build\n"
            "  python run.py test\n"
        ),
    )
    parser.add_argument(
        "comando",
        nargs="?",
        default="start",
        choices=("start", "build", "test", "clean"),
        help="start (por defecto), build, test o clean",
    )
    parser.add_argument("--port", type=int, help="puerto HTTP (por defecto SERVER_PORT o 8080)")
    parser.add_argument(
        "--jar",
        action="store_true",
        help="compila el JAR y lo ejecuta en lugar de usar bootRun",
    )
    parser.add_argument(
        "--no-build",
        action="store_true",
        help="con --jar, no recompila y usa el JAR existente",
    )
    parser.add_argument(
        "--no-health-check",
        action="store_true",
        help="no esperar a que /api/health responda",
    )
    parser.add_argument(
        "--spring-args",
        metavar="ARGS",
        help='argumentos extra para Spring, ej: "--spring.profiles.active=test"',
    )
    return parser


def main() -> int:
    try:
        sys.stdout.reconfigure(encoding="utf-8", errors="replace")
        sys.stderr.reconfigure(encoding="utf-8", errors="replace")
    except AttributeError:
        pass

    args = build_parser().parse_args()
    env_file = load_env_file(ROOT / ".env")

    if args.comando == "start":
        return start(args, env_file)

    java_home, version = find_java_home()
    if not java_home or not version:
        return fail("No se encontro ningun JDK. Define JAVA_HOME o instala JDK 21.")
    env = env_with_java(java_home)

    gradle_args = {
        "build": ["build"],
        "test": ["test"],
        "clean": ["clean"],
    }[args.comando]
    return run_gradle(gradle_args, env)


if __name__ == "__main__":
    sys.exit(main())
