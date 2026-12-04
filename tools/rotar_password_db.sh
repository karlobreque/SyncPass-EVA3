#!/usr/bin/env bash
# Rota la contrasena de la base de datos (Supabase) que usa el backend en EC2.
#
# IMPORTANTE: este script NO cambia la contrasena en Supabase. Ese paso se hace
# en la consola (Project Settings -> Database -> Database password) o con SQL:
#   ALTER ROLE postgres WITH PASSWORD '<nueva>';
#
# Este script actualiza el secreto en la EC2 y reinicia el backend para que las
# conexiones nuevas usen la contrasena nueva.
#
# Uso (desde el repo, ya conectado por SSH a la EC2):
#   scp tools/rotar_password_db.sh ec2-user@<IP>:/tmp/
#   ssh ec2-user@<IP> 'sudo bash /tmp/rotar_password_db.sh'
#   # o pasando el valor por entrada estandar (evita el historial del shell):
#   ssh ec2-user@<IP> 'sudo -E bash /tmp/rotar_password_db.sh' < /tmp/nueva.txt
set -euo pipefail

UNIT="syncpass-api"
ENV_FILE="/etc/syncpass/syncpass.env"
LOG_FILE="/var/log/syncpass-api.log"

log() { echo "== $*"; }

# --- 1. Leer la nueva contrasena (oculta) ----------------------------------
NEW_PASSWORD="${NUEVA_PASSWORD:-}"
if [[ -z "$NEW_PASSWORD" ]]; then
  read -r -s -p "Nueva contrasena de la BD: " NEW_PASSWORD; echo
  read -r -s -p "Repite la contrasena:       " CONFIRM; echo
  if [[ "$NEW_PASSWORD" != "$CONFIRM" ]]; then
    echo "ERROR: las contrasenas no coinciden." >&2
    exit 1
  fi
fi
if [[ -z "$NEW_PASSWORD" ]]; then
  echo "ERROR: contrasena vacia." >&2
  exit 1
fi

# --- 2. Localizar la fuente de la configuracion ----------------------------
SERVICE_MODE=0
if systemctl list-unit-files "$UNIT.service" >/dev/null 2>&1 \
   && systemctl is-enabled "$UNIT.service" >/dev/null 2>&1; then
  SERVICE_MODE=1
  ENV_FILE="$(systemctl show "$UNIT" -p EnvironmentFiles --value 2>/dev/null \
    | tr ',' '\n' | grep -v '^$' | awk '{print $1}' | head -n1)"
  ENV_FILE="${ENV_FILE:-/etc/syncpass/syncpass.env}"
  log "Modo: unidad systemd ($UNIT), secretos en $ENV_FILE"
else
  log "Modo: proceso manual (sin unidad systemd)"
fi

# --- 3. Copia de seguridad y actualizacion del secreto ----------------------
if [[ "$SERVICE_MODE" -eq 1 && -f "$ENV_FILE" ]]; then
  cp -a "$ENV_FILE" "$ENV_FILE.bak.$(date +%Y%m%d%H%M%S)"
  chmod 600 "$ENV_FILE"
  # Via ENVIRON para que awk no interprete los escapes del valor.
  export SYNCPASS_NEW_PASSWORD="$NEW_PASSWORD"
  awk '
    /^SUPABASE_DB_PASSWORD=/ {
      value = ENVIRON["SYNCPASS_NEW_PASSWORD"]
      gsub(/\\/, "\\\\", value)
      gsub(/"/, "\\\"", value)
      print "SUPABASE_DB_PASSWORD=\"" value "\""
      done = 1
      next
    }
    { print }
    END { if (!done) {
      value = ENVIRON["SYNCPASS_NEW_PASSWORD"]
      gsub(/\\/, "\\\\", value)
      gsub(/"/, "\\\"", value)
      print "SUPABASE_DB_PASSWORD=\"" value "\""
    } }
  ' "$ENV_FILE" > "$ENV_FILE.tmp"
  mv "$ENV_FILE.tmp" "$ENV_FILE"
  chmod 600 "$ENV_FILE"
  unset SYNCPASS_NEW_PASSWORD
  log "Secreto actualizado en $ENV_FILE (respaldo: $(ls -1t "$ENV_FILE".bak.* | head -n1))"
fi

# --- 4. Reiniciar el backend ------------------------------------------------
if [[ "$SERVICE_MODE" -eq 1 ]]; then
  log "Reiniciando $UNIT"
  systemctl restart "$UNIT"
  sleep 8
  if systemctl is-active "$UNIT" >/dev/null; then
    log "Servicio activo"
  else
    echo "ERROR: el servicio no quedo activo." >&2
    journalctl -u "$UNIT" --no-pager -n 30
    exit 1
  fi
else
  PID="$(pgrep -f '[j]ava .*\.jar' | head -n1 || true)"
  if [[ -z "$PID" ]]; then
    echo "ERROR: no hay proceso java activo. Arrancalo manualmente con las variables nuevas." >&2
    exit 1
  fi
  JAR="$(tr '\0' '\n' < "/proc/$PID/cmdline" | grep -E '\.jar$' | head -n1 || true)"
  log "Proceso actual PID $PID${JAR:+ ($JAR)}; variables heredadas:"
  tr '\0' '\n' < "/proc/$PID/environ" \
    | grep -E '^(SUPABASE_DB_URL|SUPABASE_DB_USER|SPRING_PROFILES_ACTIVE|PORT|COGNITO_[A-Z_]+|SYNCPASS_[A-Z_]+)=' \
    | sed 's/^/  /' || true

  # Se heredan todas las variables del proceso actual menos la contrasena.
  mapfile -t OLD_ENV < <(tr '\0' '\n' < "/proc/$PID/environ" | grep -v '^SUPABASE_DB_PASSWORD=')

  log "Deteniendo el proceso"
  kill "$PID" || true
  for _ in $(seq 1 15); do
    kill -0 "$PID" 2>/dev/null || break
    sleep 1
  done
  kill -9 "$PID" 2>/dev/null || true

  if [[ -z "$JAR" ]]; then
    echo "ERROR: no se pudo determinar el jar a relanzar." >&2
    exit 1
  fi

  log "Arrancando de nuevo con la contrasena nueva (log: $LOG_FILE)"
  touch "$LOG_FILE"
  chmod 640 "$LOG_FILE"
  ( cd "$(dirname "$JAR")" && \
    env ${OLD_ENV[@]+"${OLD_ENV[@]}"} SUPABASE_DB_PASSWORD="$NEW_PASSWORD" \
      setsid nohup java -jar "$JAR" >> "$LOG_FILE" 2>&1 < /dev/null & )
  sleep 12
  NEW_PID="$(pgrep -f '[j]ava .*\.jar' | head -n1 || true)"
  if [[ -z "$NEW_PID" ]]; then
    echo "ERROR: el backend no arranco. Revisa $LOG_FILE" >&2
    tail -n 30 "$LOG_FILE" || true
    exit 1
  fi
  log "Backend arriba (PID $NEW_PID)"
  echo
  echo "AVISO: sin unidad systemd la contrasena solo vive en el proceso."
  echo "       Instala la unidad para no repetir esto en cada reinicio:"
  echo "       sudo bash tools/instalar_unidad_syncpass.sh"
fi

# --- 5. Verificar ----------------------------------------------------------
PORT="8080"
if [[ "$SERVICE_MODE" -eq 1 && -f "$ENV_FILE" ]]; then
  PORT="$(grep -E '^PORT=' "$ENV_FILE" | tail -n1 | cut -d= -f2- | tr -d '"' || true)"
fi
PORT="${PORT:-8080}"

log "Health en :$PORT"
HEALTH="$(curl -sS -m 10 "http://localhost:$PORT/api/health" || true)"
echo "  ${HEALTH:-sin respuesta}"

# Prueba directa a la base con la contrasena nueva (si hay psql instalado).
if command -v psql >/dev/null 2>&1; then
  DB_URL="$(grep -E '^SUPABASE_DB_URL=' "$ENV_FILE" 2>/dev/null | tail -n1 | cut -d= -f2- | tr -d '"' || true)"
  DB_USER="$(grep -E '^SUPABASE_DB_USER=' "$ENV_FILE" 2>/dev/null | tail -n1 | cut -d= -f2- | tr -d '"' || true)"
  if [[ -n "$DB_URL" ]]; then
    # jdbc:postgresql://host:puerto/db?... -> postgresql://user@host:puerto/db?sslmode=require
    PSQL_URL="$(printf '%s' "$DB_URL" | sed -e 's|^jdbc:postgresql://||' -e 's|[?&].*$||')"
    PSQL_URL="postgresql://${DB_USER:-postgres}@${PSQL_URL}?sslmode=require"
    log "Conexion directa a la BD con la contrasena nueva"
    if PGPASSWORD="$NEW_PASSWORD" psql "$PSQL_URL" -c "select 1 as ok;" 2>&1 | sed 's/^/  /'; then
      :
    else
      echo "  (si falla, la BD puede seguir con la contrasena anterior:"
      echo "   cambiala en Supabase y repite el script)"
    fi
  fi
fi

log "Fallos de autenticacion en el log (deben ser 0)"
if [[ "$SERVICE_MODE" -eq 1 ]]; then
  journalctl -u "$UNIT" --no-pager --since "-5 min" 2>/dev/null \
    | grep -ci "password authentication failed" | sed 's/^/  /' || true
else
  grep -ci "password authentication failed" "$LOG_FILE" 2>/dev/null | sed 's/^/  /' || true
fi

echo
echo "Listo. La contrasena nueva ya esta en la EC2 (no se imprime en pantalla)."
