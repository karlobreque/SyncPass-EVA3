#!/usr/bin/env bash
# Recolecta evidencia de despliegue sin imprimir secretos.
# Uso:
#   API_ID=abc123 ./tools/evidencias_despliegue.sh
#   SUPABASE_URL=https://xxx.supabase.co SUPABASE_ANON_KEY=... ./tools/evidencias_despliegue.sh
#   SUPABASE_PSQL_URL='postgresql://...' ./tools/evidencias_despliegue.sh
set -euo pipefail

API_URL="${API_URL:-https://qap5hv2lia.execute-api.us-east-1.amazonaws.com/api}"
REGION="${AWS_REGION:-us-east-1}"
OUT_DIR="${OUT_DIR:-docs/comun/evidencias}"

mkdir -p "$OUT_DIR"
echo "Guardando evidencias en: $OUT_DIR"

echo
echo "== API Gateway: respuesta sin token =="
curl -sS -m 20 -o /dev/null \
  -w "GET /supabase/roles -> HTTP %{http_code}\n" \
  "$API_URL/supabase/roles" | tee "$OUT_DIR/api-gateway-sin-token.txt"

if command -v aws >/dev/null 2>&1; then
  echo
  echo "== AWS: identidad, API Gateway y EC2 =="
  if aws sts get-caller-identity --output json > "$OUT_DIR/aws-identidad.json" 2> "$OUT_DIR/aws-error.txt"; then
    aws apigateway get-rest-apis --region "$REGION" --output json \
      > "$OUT_DIR/apigateway-apis.json"
    aws ec2 describe-instances --region "$REGION" \
      --filters Name=instance-state-name,Values=running \
      --query 'Reservations[].Instances[].{Id:InstanceId,Type:InstanceType,IP:PublicIpAddress,Name:Tags[?Key==`Name`]|[0].Value}' \
      --output table | tee "$OUT_DIR/ec2-instances.txt"

    if [[ -n "${API_ID:-}" ]]; then
      aws apigateway get-resources --rest-api-id "$API_ID" --region "$REGION" --output json \
        > "$OUT_DIR/apigateway-recursos.json"
      echo "Recursos del API $API_ID guardados. Revisa la Integration URI en la consola."
    else
      echo "API_ID no definido: revisa apigateway-apis.json y exporta API_ID para listar recursos."
    fi
  else
    echo "AWS CLI sin credenciales válidas. Revisa $OUT_DIR/aws-error.txt"
  fi
else
  echo
  echo "AWS CLI no instalada. Instálala o usa la consola de AWS (ver docs/comun/EVIDENCIAS_DESPLIEGUE.md)."
fi

if [[ -n "${SUPABASE_URL:-}" ]]; then
  echo
  echo "== Supabase REST =="
  if [[ -n "${SUPABASE_ANON_KEY:-}" ]]; then
    curl -sS -m 20 -o /dev/null \
      -H "apikey: $SUPABASE_ANON_KEY" \
      -H "Authorization: Bearer $SUPABASE_ANON_KEY" \
      -w "GET /rest/v1/ -> HTTP %{http_code}\n" \
      "$SUPABASE_URL/rest/v1/" | tee "$OUT_DIR/supabase-rest.txt"
  else
    curl -sS -m 20 -o /dev/null \
      -w "GET /rest/v1/ sin key -> HTTP %{http_code}\n" \
      "$SUPABASE_URL/rest/v1/" | tee "$OUT_DIR/supabase-rest.txt"
  fi
fi

if command -v psql >/dev/null 2>&1 && [[ -n "${SUPABASE_PSQL_URL:-}" ]]; then
  echo
  echo "== Supabase: tablas y conteos =="
  psql "$SUPABASE_PSQL_URL" -c "\dt public.*" | tee "$OUT_DIR/supabase-tablas.txt"
  psql "$SUPABASE_PSQL_URL" -c "
    select 'rol' tabla, count(*) from rol
    union all select 'usuario', count(*) from usuario
    union all select 'proyecto', count(*) from proyecto
    union all select 'evento', count(*) from evento
    union all select 'inscripcion', count(*) from inscripcion
    union all select 'asistencia', count(*) from asistencia
    union all select 'encuesta', count(*) from encuesta;" \
    | tee "$OUT_DIR/supabase-conteos.txt"
elif [[ -n "${SUPABASE_PSQL_URL:-}" ]]; then
  echo "psql no instalado; no se pudieron consultar las tablas de Supabase."
fi

echo
echo "Listo. Revisa $OUT_DIR y agrega las capturas de consola que falten."
