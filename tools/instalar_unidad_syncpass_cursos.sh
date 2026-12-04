#!/usr/bin/env bash
# Instala la unidad systemd `syncpass-api.service` en la EC2 para el backend
# `cursos-api` (el que corre en android/backend-cursos).
#
# Con esto el backend deja de depender de un `java -jar` manual: sobrevive a un
# reinicio de la instancia y la configuracion queda en un unico archivo
# (/etc/syncpass/syncpass.env, 600 root:root).
#
# Cierra el pendiente P-06 de docs/comun/PENDIENTES.md.
#
# Uso:
#   scp tools/instalar_unidad_syncpass_cursos.sh ec2-user@<IP>:/tmp/
#   ssh ec2-user@<IP> 'sudo bash /tmp/instalar_unidad_syncpass_cursos.sh'
#
# Variables de entorno del backend cursos-api (ver android/backend-cursos/.env.example):
#   DATABASE_URL, DATABASE_USER, DATABASE_PASSWORD,
#   AWS_REGION, AWS_COGNITO_USER_POOL_ID, AWS_COGNITO_CLIENT_ID, AWS_COGNITO_CLIENT_SECRET,
#   SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI,
#   CORS_ENABLED, CORS_ALLOWED_ORIGINS, SERVER_PORT, LOG_LEVEL
set -euo pipefail

UNIT="syncpass-api"
ENV_DIR="/etc/syncpass"
ENV_FILE="$ENV_DIR/syncpass.env"
RUN_USER="${RUN_USER:-ec2-user}"
JAR_DEFAULT="/home/ec2-user/cursos-0.0.1-SNAPSHOT.jar"

# Variables que se migran del proceso vivo al archivo de entorno.
KEEP_VARS='^(DATABASE_URL|DATABASE_USER|DATABASE_PASSWORD|AWS_REGION|AWS_ACCESS_KEY_ID|AWS_SECRET_ACCESS_KEY|AWS_COGNITO_USER_POOL_ID|AWS_COGNITO_CLIENT_ID|AWS_COGNITO_CLIENT_SECRET|SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI|SPRING_PROFILES_ACTIVE|CORS_ENABLED|CORS_ALLOWED_ORIGINS|CORS_ALLOWED_METHODS|CORS_ALLOWED_HEADERS|CORS_EXPOSED_HEADERS|CORS_ALLOW_CREDENTIALS|CORS_MAX_AGE|SERVER_PORT|LOG_LEVEL|NTFY_BASE_URL)='

log() { echo "== $*"; }

# --- 1) Detectar el jar que hoy corre -------------------------------------
# El proceso puede haberse arrancado con una ruta relativa ("java -jar
# cursos-0.1.jar"), asi que se resuelve contra su directorio de trabajo.
detect_jar() {
  local pid jar cwd
  pid="$(pgrep -f '[j]ava .*\.jar' | head -n1 || true)"
  if [[ -n "$pid" ]]; then
    jar="$(tr '\0' '\n' < "/proc/$pid/cmdline" | grep -E '\.jar$' | head -n1 || true)"
    cwd="$(readlink -f "/proc/$pid/cwd" 2>/dev/null || true)"
    if [[ -n "$jar" ]]; then
      [[ "$jar" == /* ]] || jar="${cwd:-/home/ec2-user}/$jar"
      if [[ -f "$jar" ]]; then
        echo "$jar"
        return 0
      fi
    fi
  fi
  [[ -f "$JAR_DEFAULT" ]] && echo "$JAR_DEFAULT"
}

JAR="$(detect_jar)"
if [[ -z "$JAR" ]]; then
  echo "ERROR: no se encontro el .jar. Indicalo manualmente:" >&2
  echo "  JAR=/ruta/al/jar sudo bash $0" >&2
  exit 1
fi
log "Jar detectado: $JAR"
WORK_DIR="$(dirname "$JAR")"

# --- 2) Migrar la configuracion viva al archivo de entorno ----------------
# El backend carga su configuracion con java-dotenv desde el archivo .env del
# directorio de trabajo, asi que las variables NO estan en /proc/<pid>/environ:
# se leen de ahi (y del entorno del proceso como respaldo).
CURRENT_PID="$(pgrep -f '[j]ava .*\.jar' | head -n1 || true)"
MIGRADO=/tmp/syncpass-env-migrado.txt
: > "$MIGRADO"
if [[ -f "$WORK_DIR/.env" ]]; then
  log "Leyendo la configuracion de $WORK_DIR/.env"
  while IFS= read -r linea; do
    [[ "$linea" == *=* ]] || continue
    [[ "$linea" == \#* ]] && continue
    clave="${linea%%=*}"
    valor="${linea#*=}"
    valor="${valor%\"}"; valor="${valor#\"}"
    printf '%s="%s"\n' "$clave" "${valor//\\/\\\\}" >> "$MIGRADO"
  done < "$WORK_DIR/.env"
fi
if [[ -n "$CURRENT_PID" ]]; then
  log "Completando con el entorno del proceso $CURRENT_PID"
  while IFS= read -r linea; do
    [[ "$linea" == *=* ]] || continue
    clave="${linea%%=*}"
    valor="${linea#*=}"
    grep -q "^$clave=" "$MIGRADO" && continue
    printf '%s="%s"\n' "$clave" "${valor//\\/\\\\}" >> "$MIGRADO"
  done < <(tr '\0' '\n' < "/proc/$CURRENT_PID/environ" | grep -E "$KEEP_VARS")
fi

install -d -m 700 -o root -g root "$ENV_DIR"
# Si el archivo no existe o quedo vacio (por ejemplo, una corrida anterior sin
# variables), se regenera con la configuracion actual; si ya tiene contenido se
# conserva y se respalda.
VACIO=0
[[ -f "$ENV_FILE" ]] || VACIO=1
if [[ -f "$ENV_FILE" ]] && grep -q '=' "$ENV_FILE"; then VACIO=0; fi
if [[ "$VACIO" = "1" ]]; then
  log "Creando $ENV_FILE con la configuracion actual"
  {
    echo "# Secretos del backend SyncPass (cursos-api). chmod 600, no versionar."
    cat "$MIGRADO"
  } > "$ENV_FILE"
else
  cp -a "$ENV_FILE" "$ENV_FILE.bak.$(date +%Y%m%d%H%M%S)"
  log "Copia de seguridad creada (el archivo ya tenia configuracion)"
fi
chown root:root "$ENV_FILE"
chmod 600 "$ENV_FILE"
rm -f "$MIGRADO"

# --- 3) Escribir la unidad ------------------------------------------------
cat > "/etc/systemd/system/$UNIT.service" <<EOF
[Unit]
Description=SyncPass API (Spring Boot cursos-api)
After=network-online.target
Wants=network-online.target

[Service]
Type=simple
User=$RUN_USER
WorkingDirectory=$WORK_DIR
EnvironmentFile=-$ENV_FILE
ExecStart=/usr/bin/java -Xms256m -Xmx768m -jar $JAR
SuccessExitStatus=143
Restart=always
RestartSec=5
KillSignal=SIGTERM
TimeoutStopSec=30
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
EOF
chmod 644 "/etc/systemd/system/$UNIT.service"

# --- 4) Activar -----------------------------------------------------------
log "Recargando systemd"
systemctl daemon-reload
systemctl enable "$UNIT" >/dev/null

# La unidad debe ser valida antes de detener el proceso que hoy responde.
if ! systemd-analyze verify "/etc/systemd/system/$UNIT.service" 2>&1 | grep -q "$UNIT.service has a bad unit file setting"; then
  log "Unidad valida"
else
  echo "ERROR: la unidad no es valida; no se detiene el proceso actual." >&2
  systemd-analyze verify "/etc/systemd/system/$UNIT.service" >&2 || true
  exit 1
fi

OLD_PID="$(pgrep -f '[j]ava .*\.jar' | head -n1 || true)"
if [[ -n "$OLD_PID" ]]; then
  log "Deteniendo el proceso manual (PID $OLD_PID)"
  kill "$OLD_PID" || true
  for _ in $(seq 1 15); do
    kill -0 "$OLD_PID" 2>/dev/null || break
    sleep 1
  done
  kill -9 "$OLD_PID" 2>/dev/null || true
fi

log "Arrancando $UNIT"
systemctl restart "$UNIT"
sleep 12
systemctl --no-pager --lines=15 status "$UNIT" || true

log "Health local"
PORT="$(grep -E '^SERVER_PORT=' "$ENV_FILE" | tail -n1 | cut -d= -f2- | tr -d '"' || true)"
PORT="${PORT:-8080}"
curl -sS -m 10 "http://localhost:$PORT/api/health" || echo "(revisa journalctl -u $UNIT)" || true
echo
echo "Unidad instalada. Comandos utiles:"
echo "  systemctl status $UNIT"
echo "  journalctl -u $UNIT -f"
echo "  sudo bash tools/rotar_password_db.sh   # rotar la contrasena de la BD"
