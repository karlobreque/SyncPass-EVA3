#!/usr/bin/env bash
# Despliega un jar nuevo del backend en la EC2 (unidad systemd syncpass-api).
#
# Se ejecuta EN la instancia, después de subir el jar como
# ~/cursos-0.0.1-SNAPSHOT.jar.new (ver tools/desplegar_backend.ps1 para Windows).
#
# Uso:
#   bash tools/desplegar_backend.sh
#   bash tools/desplegar_backend.sh ~/otro.jar
#
# Qué hace:
#   1) muestra el sha256 del jar nuevo (para compararlo con el compilado),
#   2) hace backup del jar anterior,
#   3) hace el swap y reinicia syncpass-api,
#   4) espera /api/health 200 y muestra el estado del servicio.
#
# Nota: si hay un `java -jar` manual ocupando el puerto 8080, systemd falla con
# "Port 8080 was already in use". Este script lo detecta y avisa.
set -euo pipefail

JAR="${JAR:-/home/ec2-user/cursos-0.0.1-SNAPSHOT.jar}"
NUEVO="${1:-$JAR.new}"
STAMP="$(date +%Y%m%d-%H%M%S)"

if [[ ! -f "$NUEVO" ]]; then
  echo "ERROR: no existe el jar nuevo: $NUEVO" >&2
  echo "       subelo primero como $JAR.new" >&2
  exit 1
fi

echo "== 1) jar nuevo =="
ls -l "$NUEVO"
sha256sum "$NUEVO" | cut -d' ' -f1 | sed 's/^/sha256: /'

echo "== 2) proceso que ocupa 8080 =="
if command -v ss >/dev/null 2>&1; then
  sudo ss -ltnp 'sport = :8080' || true
fi
if pgrep -f '[j]ava -jar' >/dev/null 2>&1 && ! systemctl is-active --quiet syncpass-api; then
  echo "AVISO: hay un java -jar manual. Detenlo antes de continuar:" >&2
  pgrep -af '[j]ava -jar' >&2 || true
fi

echo "== 3) backup =="
if [[ -f "$JAR" ]]; then
  cp "$JAR" "$JAR.bak-$STAMP"
  echo "backup: $JAR.bak-$STAMP"
fi

echo "== 4) swap =="
mv "$NUEVO" "$JAR"
chmod 644 "$JAR"

echo "== 5) reiniciar la unidad =="
sudo systemctl restart syncpass-api

echo "== 6) esperar health =="
CODE=000
for i in $(seq 1 40); do
  sleep 3
  CODE="$(curl -s -o /tmp/health.json -w '%{http_code}' http://localhost:8080/api/health || echo 000)"
  if [[ "$CODE" == "200" ]]; then
    echo "health: 200"
    cat /tmp/health.json; echo
    break
  fi
  echo "esperando... ($i) code=$CODE"
done

echo "== 7) estado =="
systemctl is-active syncpass-api
systemctl is-enabled syncpass-api
pgrep -af '[j]ava .*\.jar' || true

if [[ "$CODE" != "200" ]]; then
  echo "ERROR: el health no respondio 200. Revisa:" >&2
  echo "  sudo journalctl -u syncpass-api -n 60 --no-pager" >&2
  exit 1
fi
