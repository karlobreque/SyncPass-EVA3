#!/usr/bin/env python3
"""
Demo automática de SyncPass + grabación vertical MP4 (~80-90 s).

Qué hace:
1. Inicia sesión como Docente (fuera de cámara).
2. Graba el segmento del docente: resumen, creación de proyecto y evento.
3. Inicia sesión como Beneficiario (fuera de cámara).
4. Graba el segmento del beneficiario: inscripción y pase QR.
5. Une ambos segmentos en un solo MP4 vertical.

El login y el bloque "Acceso rápido de demostración" no se graban, así el
video queda limpio. No se modifica la app.

Uso normal:
    python3 tools/demo_80s.py

Prueba sin grabar:
    python3 tools/demo_80s.py --no-record

Opciones útiles:
    --reset                 Borra los datos de la app antes de empezar (seed limpio).
    --segment-a 55          Duración máxima del segmento docente.
    --segment-b 30          Duración máxima del segmento beneficiario.
    --output syncpass_demo.mp4
"""

from __future__ import annotations

import argparse
import os
import re
import shutil
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

PACKAGE = "cl.kcorp.syncpass"
DEFAULT_ADB = os.path.expanduser("~/Android/Sdk/platform-tools/adb")
DEVICE_SEGMENT_A = "/sdcard/syncpass_segmento_a.mp4"
DEVICE_SEGMENT_B = "/sdcard/syncpass_segmento_b.mp4"


class DemoRunner:
    def __init__(
        self,
        adb: str,
        serial: str | None,
        record: bool,
        reset: bool,
        segment_a: int,
        segment_b: int,
        output: str,
        start_delay: int,
    ) -> None:
        self.adb = adb
        self.serial = serial
        self.record = record
        self.reset = reset
        self.segment_a = segment_a
        self.segment_b = segment_b
        self.output = output
        self.start_delay = start_delay
        self.width = 1080
        self.height = 2280
        self.stamp = time.strftime("%H%M")
        self.project_title = f"Proyecto Demo {self.stamp}"
        self.event_title = f"Evento Demo {self.stamp}"

    # ------------------------------------------------------------------
    # ADB / UIAutomator
    # ------------------------------------------------------------------

    def adb_cmd(self, *args: str, timeout: int = 40) -> subprocess.CompletedProcess:
        command = [self.adb]
        if self.serial:
            command += ["-s", self.serial]
        command += list(args)
        return subprocess.run(command, capture_output=True, text=True, timeout=timeout)

    def shell(self, *args: str, timeout: int = 40) -> subprocess.CompletedProcess:
        return self.adb_cmd("shell", *args, timeout=timeout)

    def prepare_screen(self) -> None:
        size = self.shell("wm", "size").stdout
        match = re.search(r"(\d+)x(\d+)", size)
        if match:
            self.width, self.height = int(match.group(1)), int(match.group(2))

    def tap(self, x: int, y: int, wait: float = 0.5) -> None:
        self.shell("input", "tap", str(x), str(y))
        time.sleep(wait)

    def swipe(self, x1: int, y1: int, x2: int, y2: int, duration: int = 400) -> None:
        self.shell("input", "swipe", str(x1), str(y1), str(x2), str(y2), str(duration))

    def text_input(self, value: str) -> None:
        self.shell("input", "text", value.replace(" ", "%s"))
        time.sleep(0.3)
        # ESC cierra el teclado sin salir del formulario.
        self.shell("input", "keyevent", "111")
        time.sleep(0.4)

    def read_screen(self) -> ET.Element | None:
        for _ in range(3):
            self.shell("uiautomator", "dump", "/sdcard/demo_ui.xml")
            xml = self.shell("cat", "/sdcard/demo_ui.xml")
            if xml.returncode == 0 and xml.stdout.strip():
                try:
                    return ET.fromstring(xml.stdout)
                except ET.ParseError:
                    pass
            time.sleep(0.2)
        return None

    def nodes_with_text(self, text: str) -> list[tuple[int, int, int]]:
        root = self.read_screen()
        if root is None:
            return []
        points: list[tuple[int, int, int]] = []
        for node in root.iter("node"):
            if (node.get("text") or "") != text:
                continue
            values = list(map(int, re.findall(r"\d+", node.get("bounds") or "")))
            if len(values) == 4:
                x1, y1, x2, y2 = values
                points.append(((x1 + x2) // 2, (y1 + y2) // 2, y1))
        return points

    def find_text(self, text: str, choose_top: bool = True) -> tuple[int, int] | None:
        points = self.nodes_with_text(text)
        if not points:
            return None
        chosen = min(points, key=lambda point: point[2]) if choose_top else points[0]
        return chosen[0], chosen[1]

    def tap_text(self, text: str, wait: float = 1.0, choose_top: bool = True) -> bool:
        point = self.find_text(text, choose_top=choose_top)
        if point is None:
            return False
        self.tap(point[0], point[1], wait=wait)
        return True

    def first_edit_text(self) -> tuple[int, int] | None:
        root = self.read_screen()
        if root is None:
            return None
        for node in root.iter("node"):
            if "EditText" not in (node.get("class") or ""):
                continue
            values = list(map(int, re.findall(r"\d+", node.get("bounds") or "")))
            if len(values) == 4:
                x1, y1, x2, y2 = values
                return (x1 + x2) // 2, (y1 + y2) // 2
        return None

    def tap_text_contains(self, text: str, wait: float = 1.0) -> bool:
        root = self.read_screen()
        if root is None:
            return False
        for node in root.iter("node"):
            if text in (node.get("text") or ""):
                values = list(map(int, re.findall(r"\d+", node.get("bounds") or "")))
                if len(values) == 4:
                    x1, y1, x2, y2 = values
                    self.tap((x1 + x2) // 2, (y1 + y2) // 2, wait=wait)
                    return True
        return False

    def wait_for_text(self, text: str, timeout: float = 8.0) -> bool:
        deadline = time.monotonic() + timeout
        while time.monotonic() < deadline:
            if self.find_text(text) is not None:
                return True
            time.sleep(0.5)
        return False

    # ------------------------------------------------------------------
    # Login (fuera de grabación)
    # ------------------------------------------------------------------

    def role_row(self) -> tuple[int, int, int, int] | None:
        root = self.read_screen()
        if root is None:
            return None
        for node in root.iter("node"):
            if node.get("scrollable") != "true":
                continue
            values = list(map(int, re.findall(r"\d+", node.get("bounds") or "")))
            if len(values) == 4:
                x1, y1, x2, y2 = values
                if 0 < y2 - y1 < 250:
                    return x1, y1, x2, y2
        return None

    def ensure_role_tab(self, role: str) -> bool:
        if self.find_text(role) is not None:
            return True
        for direction in ("right", "left", "right", "left"):
            row = self.role_row()
            if row is None:
                return False
            x1, y1, x2, y2 = row
            y = (y1 + y2) // 2
            if direction == "right":
                self.swipe(x1 + 20, y, x2 - 20, y, 400)
            else:
                self.swipe(x2 - 20, y, x1 + 20, y, 400)
            time.sleep(0.8)
            if self.find_text(role) is not None:
                return True
        return False

    def scroll_login_to_profile(self, profile: str) -> bool:
        if self.find_text(profile) is not None:
            return True
        for _ in range(4):
            self.swipe(
                self.width // 2,
                int(self.height * 0.85),
                self.width // 2,
                int(self.height * 0.52),
                500,
            )
            time.sleep(0.8)
            if self.find_text(profile) is not None:
                return True
        return False

    def logout(self) -> None:
        if self.find_text("Salir") is not None:
            self.tap_text("Salir", wait=3.0)

    def login(self, role: str, profile: str) -> bool:
        self.logout()
        if not self.ensure_role_tab(role):
            print(f"  ! No encontré la pestaña de rol: {role}")
            return False
        self.tap_text(role, wait=1.5)
        if not self.scroll_login_to_profile(profile):
            print(f"  ! No encontré el perfil: {profile}")
            return False
        self.tap_text(profile, wait=6.0)
        return self.wait_for_text("Salir", timeout=6)

    def set_dark_theme(self) -> None:
        """Intenta dejar el tema oscuro desde el login. No se graba."""
        if self.find_text("Oscuro") is not None:
            return
        for icon in ("◐", "☀", "☾"):
            if self.tap_text(icon, wait=1.0):
                if self.tap_text_contains("Oscuro", wait=1.0):
                    return
                self.shell("input", "keyevent", "111")
                return

    # ------------------------------------------------------------------
    # Acciones de la demo
    # ------------------------------------------------------------------

    def launch_app(self) -> None:
        self.shell("am", "force-stop", PACKAGE)
        self.shell(
            "monkey",
            "-p",
            PACKAGE,
            "-c",
            "android.intent.category.LAUNCHER",
            "1",
        )
        time.sleep(5)

    def scroll_to_top(self) -> None:
        for _ in range(2):
            self.swipe(
                self.width // 2,
                int(self.height * 0.45),
                self.width // 2,
                int(self.height * 0.85),
                450,
            )
            time.sleep(0.5)

    def tap_when_visible(self, text: str, extra_swipes: int = 2) -> bool:
        for _ in range(extra_swipes + 1):
            point = self.find_text(text)
            if point is not None and 100 < point[1] < self.height - 220:
                self.tap(point[0], point[1], wait=1.5)
                return True
            self.swipe(
                self.width // 2,
                int(self.height * 0.78),
                self.width // 2,
                int(self.height * 0.45),
                450,
            )
            time.sleep(0.5)
        return False

    def scroll_and_tap(self, text: str, max_swipes: int = 5) -> bool:
        for _ in range(max_swipes + 1):
            point = self.find_text(text)
            # Solo tocar si el centro está claramente dentro de la pantalla.
            if point is not None and 100 < point[1] < self.height - 220:
                self.tap(point[0], point[1], wait=1.5)
                return True
            self.swipe(
                self.width // 2,
                int(self.height * 0.78),
                self.width // 2,
                int(self.height * 0.45),
                450,
            )
            time.sleep(0.6)
        return False

    def create_project(self) -> bool:
        print(f"  Creando proyecto: {self.project_title}")
        self.scroll_to_top()
        self.tap(337, 446, wait=1.2)   # pestaña Proyectos
        self.tap(912, 758, wait=1.2)   # + Crear

        self.tap(540, 1047, wait=0.4)  # Título
        self.text_input(self.project_title)

        self.tap(540, 1828, wait=0.8)  # Docentes a cargo
        self.tap(309, 1543, wait=0.6)  # Paula Herrera
        self.shell("input", "keyevent", "111")
        time.sleep(0.8)

        self.swipe(540, 1900, 540, 1200, 450)
        time.sleep(0.5)
        if not self.tap_when_visible("Crear proyecto", extra_swipes=2):
            print("  ! No se pudo guardar el proyecto")
            return False
        time.sleep(1.5)
        if self.find_text("Nuevo proyecto") is not None:
            print("  ! El formulario de proyecto sigue abierto")
            return False
        return True

    def create_event(self) -> bool:
        print(f"  Creando evento: {self.event_title}")
        self.tap(575, 446, wait=1.2)   # pestaña Eventos
        self.tap(912, 968, wait=1.2)   # + Crear

        self.tap(540, 1411, wait=0.4)  # Nombre del evento
        self.text_input(self.event_title)

        for _ in range(3):
            self.swipe(540, 1900, 540, 1000, 450)
            time.sleep(0.4)
        if not self.tap_when_visible("Crear evento", extra_swipes=2):
            print("  ! No se pudo guardar el evento")
            return False
        time.sleep(1.5)
        if self.find_text("Datos del evento") is not None:
            print("  ! El formulario de evento sigue abierto")
            return False
        if not self.wait_for_text(self.event_title, timeout=6):
            print("  ! El evento no aparece en la lista")
            return False
        return True

    def enroll_beneficiary(self) -> bool:
        self.tap(437, 446, wait=1.0)   # pestaña Eventos del beneficiario
        time.sleep(0.5)
        for _ in range(10):
            root = self.read_screen()
            if root is None:
                break
            title_points = []
            button_points = []
            for node in root.iter("node"):
                text = node.get("text") or ""
                values = list(map(int, re.findall(r"\d+", node.get("bounds") or "")))
                if len(values) != 4:
                    continue
                x1, y1, x2, y2 = values
                point = ((x1 + x2) // 2, (y1 + y2) // 2, y1)
                if text == self.event_title:
                    title_points.append(point)
                elif text == "Inscribirme":
                    button_points.append(point)
            if title_points:
                title_y = min(title_points, key=lambda point: point[2])[2]
                below = [point for point in button_points if point[2] > title_y]
                if below:
                    button = min(below, key=lambda point: point[2])
                    self.tap(button[0], button[1], wait=5.0)
                    return True
            self.swipe(540, 1800, 540, 1150, 450)
            time.sleep(0.6)
        return False

    # ------------------------------------------------------------------
    # Grabación
    # ------------------------------------------------------------------

    def start_recording(self, device_path: str, seconds: int) -> subprocess.Popen | None:
        if not self.record:
            return None
        self.shell("rm", "-f", device_path)
        process = subprocess.Popen(
            [
                self.adb,
                *(["-s", self.serial] if self.serial else []),
                "shell",
                "screenrecord",
                "--size",
                "720x1280",
                "--bit-rate",
                "8M",
                "--time-limit",
                str(seconds),
                device_path,
            ],
            stdout=subprocess.DEVNULL,
            stderr=subprocess.DEVNULL,
        )
        time.sleep(1.2)
        return process

    def finish_recording(
        self,
        process: subprocess.Popen | None,
        device_path: str,
        local_path: str,
        seconds: int,
    ) -> bool:
        if not self.record or process is None:
            return False
        try:
            process.wait(timeout=seconds + 12)
        except subprocess.TimeoutExpired:
            process.terminate()
        time.sleep(1)
        self.adb_cmd("pull", device_path, local_path)
        return os.path.exists(local_path) and os.path.getsize(local_path) > 0

    def concat_segments(self, first: str, second: str, output: str) -> bool:
        if not (os.path.exists(first) and os.path.exists(second)):
            return False
        list_file = os.path.join(os.path.dirname(os.path.abspath(output)) or ".", "concat_demo.txt")
        with open(list_file, "w", encoding="utf-8") as file:
            file.write(f"file '{os.path.abspath(first)}'\n")
            file.write(f"file '{os.path.abspath(second)}'\n")
        command = [
            "ffmpeg",
            "-y",
            "-f",
            "concat",
            "-safe",
            "0",
            "-i",
            list_file,
            "-c",
            "copy",
            "-movflags",
            "+faststart",
            output,
        ]
        result = subprocess.run(command, capture_output=True, text=True)
        if result.returncode != 0:
            # Si el copy falla por framerate variable, se recodifica.
            command = [
                "ffmpeg",
                "-y",
                "-f",
                "concat",
                "-safe",
                "0",
                "-i",
                list_file,
                "-c:v",
                "libx264",
                "-pix_fmt",
                "yuv420p",
                "-movflags",
                "+faststart",
                output,
            ]
            result = subprocess.run(command, capture_output=True, text=True)
        return result.returncode == 0 and os.path.exists(output)

    # ------------------------------------------------------------------
    # Guion
    # ------------------------------------------------------------------

    def run(self) -> None:
        started = time.monotonic()
        self.prepare_screen()

        if self.reset:
            print("Reiniciando datos de la app...")
            self.shell("pm", "clear", PACKAGE)
            time.sleep(2)

        print("Prepárate. La grabación comienza en segundos...")
        time.sleep(self.start_delay)

        print("[Preparación] Iniciando sesión como Docente")
        self.launch_app()
        self.set_dark_theme()
        if not self.login("Docente", "Docente - Andrés Morales"):
            print("No se pudo iniciar sesión como docente.")
            return

        # Precalentado fuera de cámara: asegura seed, pestañas y botones listos.
        self.wait_for_text("Hola,", timeout=12)
        self.tap(337, 446, wait=1.5)
        self.wait_for_text("+ Crear", timeout=5)
        self.tap(153, 446, wait=1.5)
        self.wait_for_text("Hola,", timeout=5)

        print("[Segmento A] Docente: resumen, proyecto y evento")
        segment_a_started = time.monotonic()
        rec_a = self.start_recording(DEVICE_SEGMENT_A, self.segment_a)
        time.sleep(3)
        self.create_project()
        time.sleep(2)
        self.create_event()
        time.sleep(2)
        # Recorrido breve para que el video no quede estático.
        self.tap(337, 446, wait=1.2)   # Proyectos
        time.sleep(1.0)
        self.tap(153, 446, wait=1.2)   # Resumen
        time.sleep(1.0)
        self.tap(575, 446, wait=1.2)   # Eventos
        time.sleep(1.0)
        interaction_a = time.monotonic() - segment_a_started
        print(f"  Interacción docente: {interaction_a:.1f} s")
        ok_a = self.finish_recording(rec_a, DEVICE_SEGMENT_A, "segmento_a.mp4", self.segment_a)
        if self.record and not ok_a:
            print("No se pudo obtener el segmento A.")

        print("[Preparación] Iniciando sesión como Beneficiario")
        if not self.login("Beneficiario", "Beneficiario - Jorge Aquino"):
            print("No se pudo iniciar sesión como beneficiario.")
            return

        print("[Segmento B] Beneficiario: inscripción y pase QR")
        segment_b_started = time.monotonic()
        rec_b = self.start_recording(DEVICE_SEGMENT_B, self.segment_b)
        time.sleep(2)
        if not self.enroll_beneficiary():
            print("No se pudo inscribir al beneficiario.")
        time.sleep(3)                   # pase QR
        self.tap(437, 446, wait=1.5)    # Eventos: estado Inscrito
        time.sleep(1.5)
        self.tap(652, 446, wait=1.5)    # Mi pase QR
        time.sleep(1.5)
        interaction_b = time.monotonic() - segment_b_started
        print(f"  Interacción beneficiario: {interaction_b:.1f} s")
        ok_b = self.finish_recording(rec_b, DEVICE_SEGMENT_B, "segmento_b.mp4", self.segment_b)
        if self.record and not ok_b:
            print("No se pudo obtener el segmento B.")

        if self.record and ok_a and ok_b:
            print("Uniendo segmentos...")
            if self.concat_segments("segmento_a.mp4", "segmento_b.mp4", self.output):
                print(f"Video listo: {os.path.abspath(self.output)}")
            else:
                print("No se pudo unir el video. Segmentos disponibles: segmento_a.mp4, segmento_b.mp4")
        elif not self.record:
            print("Prueba sin grabación terminada.")

        elapsed = time.monotonic() - started
        print(f"Tiempo total del proceso: {elapsed:.1f} s")
        print(f"Video esperado: {self.segment_a + self.segment_b} s")


def main() -> int:
    parser = argparse.ArgumentParser(description="Graba la demo de SyncPass por segmentos")
    parser.add_argument(
        "--adb",
        default=os.environ.get("ADB", DEFAULT_ADB),
        help="Ruta al ejecutable adb",
    )
    parser.add_argument("--serial", default=None, help="Serial del emulador/dispositivo")
    parser.add_argument("--no-record", action="store_true", help="No grabar, solo probar el flujo")
    parser.add_argument("--reset", action="store_true", help="Borrar los datos de la app antes de empezar")
    parser.add_argument("--segment-a", type=int, default=54, help="Duración del segmento docente")
    parser.add_argument("--segment-b", type=int, default=36, help="Duración del segmento beneficiario")
    parser.add_argument("--output", default="syncpass_demo.mp4", help="Archivo MP4 final")
    parser.add_argument("--start-delay", type=int, default=3, help="Segundos antes de iniciar")
    args = parser.parse_args()

    if not os.path.exists(args.adb):
        print(f"No se encontró adb en: {args.adb}")
        return 1
    if not shutil.which("ffmpeg"):
        print("ffmpeg no está instalado; no se podrán unir los segmentos.")
        return 1

    runner = DemoRunner(
        adb=args.adb,
        serial=args.serial,
        record=not args.no_record,
        reset=args.reset,
        segment_a=args.segment_a,
        segment_b=args.segment_b,
        output=args.output,
        start_delay=args.start_delay,
    )
    runner.run()
    return 0


if __name__ == "__main__":
    sys.exit(main())
