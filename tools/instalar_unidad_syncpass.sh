#!/usr/bin/env bash
# Instala la unidad systemd `syncpass-api.service` en la EC2.
#
# Con esto el backend deja de depender de un `java -jar` manual: la contraseña
# queda en un único archivo (/etc/syncpass/syncpass.env, 600 root:root) y cada
# rotación posterior es un `systemctl restart`.
#
# Cierra el pendiente P-06 de docs/comun/PENDIENTES.md.
#
# Uso (desde el repo, ya conectado por SSH a la EC2):
#   scp tools/instalar_unidad_syncpass.sh ec2-user@<IP>:/tmp/
#   ssh ec2-user@<IP> 'sudo bash /tmp/instalar_unidad_syncpass.sh'
set -euo pipefail

UNIT="syncpass-api"
ENV_DIR="/etc/syncpass"
ENV_FILE="$ENV_DIR/syncpass.env"
RUN_USER="${RUN_USER:-ec2-user}"

# Variables que se migran del proceso actual al archivo de entorno.
KEEP_VARS='^(SUPABASE_DB_URL|SUPABASE_DB_USER|SPRING_PROFILES_ACTIVE|PORT|COGNITO_ENABLED|COGNITO_REGION|COGNITO_USER_POOL_ID|COGNITO_CLIENT_ID|SYNCPASS_CORS_ORIGINS|SYNCPASS_MAX_ACCIONES)='

log() { echo "== $*"; }

# --- 1. Detectar el jar que hoy corre -------------------------------------
detect_jar() {
  local pid jar
  pid="$(pgrep -f '[j]ava .*\.jar' | head -n1 || true)"
  if [[ -n "$pid" ]]; then
    jar="$(tr '\0' '\n' < "/proc/$pid/cmdline" | grep -E '\.jar$' | head -n1 || true)"
    if [[ -n "$jar" && -f "$jar" ]]; then
      echo "$jar"
      return 0
    fi
  fi
  ls -1 /home/*/curso-app/*.jar /home/*/*.jar /opt/*/*.jar /opt/*/*/*.jar 2>/dev/null | head -n1 || true
}

JAR="$(detect_jar)"
if [[ -z "$JAR" ]]; then
  echo "ERROR: no se encontro el .jar. Indicalo manualmente:" >&2
  echo "  JAR=/ruta/al/jar sudo bash $0" >&2
  exit 1
fi
log "Jar detectado: $JAR"

# --- 2. Migrar la configuracion actual al archivo de entorno --------------
# Se lee /proc/<pid>/environ del proceso vivo para no perder URL, usuario,
# Cognito ni puerto que ya funcionan.
CURRENT_PID="$(pgrep -f '[j]ava .*\.jar' | head -n1 || true)"
MIGRADO=/tmp/syncpass-env-migrado.txt
: > "$MIGRADO"
if [[ -n "$CURRENT_PID" ]]; then
  log "Migrando variables del proceso $CURRENT_PID"
  while IFS= read -r linea; do
    [[ "$linea" == *=* ]] || continue
    clave="${linea%%=*}"
    valor="${linea#*=}"
    # Valor con comillas/backslash: se citan como exige EnvironmentFile.
    printf '%s="%s"\n' "$clave" "${valor//\\/\\\\}" >> "$MIGRADO"
  done < <(tr '\0' '\n' < "/proc/$CURRENT_PID/environ" | grep -E "$KEEP_VARS")
fi

install -d -m 700 -o root -g root "$ENV_DIR"
if [[ -f "$ENV_FILE" ]]; then
  cp -a "$ENV_FILE" "$ENV_FILE.bak.$(date +%Y%m%d%H%M%S)"
  log "Copia de seguridad creada"
else
  log "Creando $ENV_FILE con la configuracion actual"
  {
    echo "# Secretos del backend SyncPass. chmod 600, no versionar."
    cat "$MIGRADO"
    echo "SUPABASE_DB_PASSWORD=\"\""
  } > "$ENV_FILE"
fi
chown root:root "$ENV_FILE"
chmod 600 "$ENV_FILE"
rm -f "$MIGRADO"

# --- 3. Escribir la unidad -------------------------------------------------
cat > "/etc/systemd/system/$UNIT.service" <<EOF
[Unit]
Description=SyncPass API (Spring Boot)
After=network-online.target
Wants=network-online.target

[Service]
Type=simple
User=$RUN_USER
WorkingDirectory=$(dirname "$JAR")
EnvironmentFile=$ENV_FILE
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

# --- 4. Activar ------------------------------------------------------------
log "Recargando systemd"
systemctl daemon-reload
systemctl enable "$UNIT" >/dev/null

# Si el proceso manual sigue en pie, se detiene para que el puerto quede libre.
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
sleep 8
systemctl --no-pager --lines=20 status "$UNIT" || true

log "Health local"
PORT="$(grep -E '^PORT=' "$ENV_FILE" | tail -n1 | cut -d= -f2- | tr -d '"' || true)"
PORT="${PORT:-8080}"
curl -sS -m 10 "http://localhost:$PORT/api/health" || echo "(revisa journalctl -u $UNIT)" || true
echo
echo "Unidad instalada. Comandos utiles:"
echo "  systemctl status $UNIT"
echo "  journalctl -u $UNIT -f"
echo "  sudo bash tools/rotar_password_db.sh   # rotar la contrasena de la BD"
