# Conversación: arranque del proyecto y diagnóstico JWT en EC2

- **Fecha:** 2026-10-29 / 2026-10-30
- **Proyecto:** `fs2-api-main` (Spring Boot 4.1.1, Java 21, Gradle 9.8.2)
- **Instancia:** EC2 `44.220.158.39:8080`
- **Archivo creado:** `run.py`

---

## Resumen ejecutivo

1. Se revisó cómo arrancar la API y se creó `run.py`, un script Python que:
   - detecta JDK 21 automáticamente,
   - carga/valida `.env`,
   - comprueba el puerto,
   - inicia con `gradlew bootRun` o con el JAR,
   - avisa cuando `/api/health` responde.

2. El problema reportado era que `request.http` funcionaba en local pero no contra la instancia EC2. Al enviar `Authorization: Bearer ...` la instancia devolvía error 500; sin ese header, `/api/health` respondía 200.

3. **Causa raíz:** la instancia EC2 no podía conectarse por HTTPS al endpoint de Cognito:

   ```
   Connect timed out
   GET https://cognito-idp.us-east-1.amazonaws.com/us-east-1_lLYEkDgbK/.well-known/openid-configuration
   ```

   Como `/api/health` es `permitAll`, sin header no se valida el token y responde 200. Con header, Spring intenta validar el JWT, descarga el OpenID configuration/JWKS de Cognito y, al fallar la conexión, lanza `JwtDecoderInitializationException` (500).

4. No era el token, ni el issuer, ni el `.env`: el `iss` del token coincidía con `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI`. El token era válido a la hora del error (expiraba a las `2026-10-30 01:21:55 UTC` y el error fue a las `01:17:13Z`).

5. Se diagnosticó conectividad: DNS resolvía bien, IPv6 no disponible (normal), IPv4 a Cognito en 443 daba timeout. Se sospechó del Security Group de salida / NACL de la subred.

6. Finalmente, desde la instancia:

   ```bash
   curl -4 -sS -o /dev/null -w '%{http_code}\n' \
     https://cognito-idp.us-east-1.amazonaws.com/us-east-1_lLYEkDgbK/.well-known/openid-configuration
   ```

   devolvió **200**, confirmando que la salida a 443 ya funcionaba.

7. Quedó pendiente reiniciar correctamente la app (el bloque anterior falló por comentarios con paréntesis en bash) y probar con un token nuevo. El fallo del decoder queda cacheado en el proceso, por lo que hay que reiniciar.

---

## 1. Arranque del proyecto

### Comando manual

```bash
# Windows
set JAVA_HOME=C:\Program Files\Java\jdk-21.0.10
gradlew.bat bootRun
```

### `run.py`

Uso:

```bash
python run.py                 # inicia la API (Gradle bootRun)
python run.py --port 8081     # otro puerto
python run.py --jar           # compila el JAR y lo ejecuta
python run.py --jar --no-build
python run.py build           # solo compila
python run.py test            # ejecuta tests
python run.py clean           # limpia build/
```

Qué hace:

- Detecta automáticamente un JDK 21 (`JAVA_HOME`, instalaciones típicas de Windows/Linux/macOS) y lo usa para Gradle.
- Verifica que exista `.env`; si falta, avisa cómo crearlo desde `.env.example`.
- Lee `SERVER_PORT` del `.env` o usa `--port`.
- Comprueba si el puerto está ocupado antes de arrancar.
- Espera y avisa cuando `GET /api/health` responde.
- Usa `gradlew.bat` en Windows y `./gradlew` en Linux/macOS.
- Solo requiere Python 3 y librerías estándar.

Verificación realizada en local:

```
API Cursos - Spring Boot
 JDK      : 21 (C:\Program Files\Java\jdk-21.0.10)
 Perfil   : dev
 Puerto   : 8080
[OK] API disponible en http://localhost:8080/api/health
```

Con `bootRun` arrancó en ~8 s y con `--jar` en ~12 s. La conexión a Supabase y la carga del `.env` funcionaron.

---

## 2. Diagnóstico de `request.http`

### Contenido relevante

`request.http` tenía dos peticiones: una contra la EC2 y otra contra localhost:

```bash
curl --location 'http://44.220.158.39:8080/api/health' \
  --header 'Authorization: Bearer <TOKEN_JWT>' \
  --header 'Cookie: JSESSIONID=17377D479CF2F7F5ED03CA75EB15043A'

curl --location 'http://localhost:8080/api/health' \
  --header 'Authorization: Bearer <TOKEN_JWT>' \
  --header 'Cookie: JSESSIONID=17377D479CF2F7F5ED03CA75EB15043A'
```

> El token original está en `request.http`. En este documento se reemplazó por `<TOKEN_JWT>` para no duplicar credenciales.

Datos del token:

- `iss`: `https://cognito-idp.us-east-1.amazonaws.com/us-east-1_lLYEkDgbK`
- `client_id`: `5hd36m6qsssbl237dmalv18pv1`
- `exp`: `1793323315` → `2026-10-30 01:21:55 UTC`
- `cognito:groups`: `["Administrador"]`

Observaciones:

- El `iss` coincide con el `.env` local.
- El `Cookie: JSESSIONID` no aporta nada y puede eliminarse.
- En ese momento el token era válido; el error ocurrió dentro de su vigencia.

---

## 3. Error observado en la EC2

```
2026-10-30T01:17:13.225Z ERROR 5546 --- [cursos] [nio-8080-exec-2]
o.a.c.c.C.[.[.[/].[dispatcherServlet] : Servlet.service() for servlet
[dispatcherServlet] in context with path [] threw exception

org.springframework.security.oauth2.jwt.JwtDecoderInitializationException:
Failed to lazily resolve the supplied JwtDecoder instance
    at org.springframework.security.oauth2.jwt.SupplierJwtDecoder.wrapException(SupplierJwtDecoder.java:53)
    ...
Caused by: java.lang.IllegalArgumentException: Unable to resolve the Configuration
with the provided Issuer of "https://cognito-idp.us-east-1.amazonaws.com/us-east-1_lLYEkDgbK"
    ...
Caused by: org.springframework.web.client.ResourceAccessException:
I/O error on GET request for
"https://cognito-idp.us-east-1.amazonaws.com/us-east-1_lLYEkDgbK/.well-known/openid-configuration":
Connect timed out
    ...
Caused by: java.net.SocketTimeoutException: Connect timed out
```

### Explicación

1. `/api/health` es `permitAll`.
2. Sin `Authorization`, no hay validación JWT → 200.
3. Con `Authorization`, `BearerTokenAuthenticationFilter` intenta autenticar **antes** de evaluar la autorización.
4. Spring usa `issuer-uri` y resuelve el OpenID configuration/JWKS de forma lazy en el primer request autenticado.
5. La EC2 no pudo conectarse a `cognito-idp.us-east-1.amazonaws.com:443` → timeout.
6. La excepción no es un `AuthenticationException`, así que se propaga como **500**, no como 401.

---

## 4. Comandos de diagnóstico ejecutados en la EC2

```bash
echo "===== DNS ====="
getent ahostsv4 cognito-idp.us-east-1.amazonaws.com
getent ahostsv6 cognito-idp.us-east-1.amazonaws.com

echo "===== Cognito por IPv4 ====="
curl -4 -sS -o /dev/null \
  -w 'metadata HTTP=%{http_code} ip=%{remote_ip} t=%{time_total}\n' \
  --connect-timeout 10 --max-time 20 \
  https://cognito-idp.us-east-1.amazonaws.com/us-east-1_lLYEkDgbK/.well-known/openid-configuration

curl -4 -sS -o /dev/null \
  -w 'jwks     HTTP=%{http_code} ip=%{remote_ip} t=%{time_total}\n' \
  --connect-timeout 10 --max-time 20 \
  https://cognito-idp.us-east-1.amazonaws.com/us-east-1_lLYEkDgbK/.well-known/jwks.json

echo "===== Cognito por IPv6 ====="
curl -6 -sS -o /dev/null \
  -w 'HTTP=%{http_code} t=%{time_total}\n' \
  --connect-timeout 10 --max-time 20 \
  https://cognito-idp.us-east-1.amazonaws.com/us-east-1_lLYEkDgbK/.well-known/openid-configuration || true
```

Resultado:

```
54.83.66.70     STREAM cognito-idp.us-east-1.amazonaws.com
44.218.161.16   STREAM
98.88.202.77    STREAM
184.194.8.18    STREAM
100.51.156.98   STREAM
44.199.82.58    STREAM
2600:1f18:257:8000:aa68:a800:c66f:7e9c STREAM cognito-idp.us-east-1.amazonaws.com
... (más IPv6)

===== Cognito por IPv4 =====
curl: (28) Connection timed out after 10002 milliseconds
metadata HTTP=000 ip= t=10.002409

curl: (28) Connection timed out after 10002 milliseconds
jwks     HTTP=000 ip= t=10.002780

===== Cognito por IPv6 =====
curl: (7) Failed to connect to cognito-idp.us-east-1.amazonaws.com:443
after 1 ms: Could not connect to server
HTTP=000 t=0.001355
```

Interpretación:

- DNS correcto (IPv4 e IPv6).
- IPv6 sin ruta (normal en la VPC, no era la causa).
- IPv4 al puerto 443 con timeout.
- La app sí conectaba a Supabase por 5432, así que la ruta a Internet existía; el bloqueo era específico del 443.

---

## 5. Revisión de infraestructura

Comandos propuestos para AWS CLI (no disponibles en la máquina local en ese momento):

```bash
REGION=us-east-1
IP=44.220.158.39

read ID SUBNET <<< $(aws ec2 describe-instances --region $REGION \
  --filters "Name=ip-address,Values=$IP" \
  --query 'Reservations[0].Instances[0].[InstanceId,SubnetId]' --output text)

SGS=$(aws ec2 describe-instances --region $REGION --instance-ids $ID \
  --query 'Reservations[0].Instances[0].SecurityGroups[*].GroupId' --output text)

echo "ID=$ID SUBNET=$SUBNET SG=$SGS"

aws ec2 describe-security-groups --region $REGION --group-ids $SGS \
  --query 'SecurityGroups[].IpPermissionsEgress' --output json

aws ec2 describe-route-tables --region $REGION \
  --filters Name=association.subnet-id,Values=$SUBNET \
  --query 'RouteTables[].Routes' --output json

aws ec2 describe-network-acls --region $REGION \
  --filters Name=association.subnet-id,Values=$SUBNET \
  --query 'NetworkAcls[].Entries' --output json
```

Puntos a revisar:

| Hallazgo | Corrección |
|---|---|
| Egress del SG sin regla 443 | Agregar salida TCP 443 a `0.0.0.0/0` |
| Egress solo permite 5432/8080 | Agregar 443 |
| NACL sin salida 443 o sin retorno `1024-65535` | Agregar reglas |
| Sin ruta `0.0.0.0/0` a IGW/NAT | Corregir route table |
| `iptables`/`nft` bloqueando | Eliminar regla |
| `HTTPS_PROXY` presente y sin configurar en Java | Configurar proxy en el arranque |

Regla de salida 443 (ejemplo):

```bash
aws ec2 authorize-security-group-egress --region us-east-1 --group-id sg-XXXX \
  --ip-permissions IpProtocol=tcp,FromPort=443,ToPort=443,IpRanges='[{CidrIp=0.0.0.0/0}]'
```

---

## 6. Estado final y pasos pendientes

La prueba desde la instancia ya devolvió **200**:

```bash
curl -4 -sS -o /dev/null -w '%{http_code}\n' \
  https://cognito-idp.us-east-1.amazonaws.com/us-east-1_lLYEkDgbK/.well-known/openid-configuration
# 200
```

Pero el bloque de reinicio falló por pegar comentarios con paréntesis en bash:

```
-bash: syntax error near unexpected token `('
```

y la prueba con la IP pública desde dentro de la instancia falló:

```
curl: (7) Failed to connect to 44.220.158.39:8080 after 0 ms
```

Desde la instancia hay que usar `localhost` (la IP pública puede no funcionar por hairpin NAT).

### Verificar si la app quedó corriendo

```bash
ps -ef | grep '[c]ursos-0.0.1-SNAPSHOT'
ss -tlnp | grep 8080
tail -40 /home/ec2-user/app.log
```

### Reiniciar limpio (sin comentarios en el bloque)

```bash
sudo pkill -f 'cursos-0.0.1-SNAPSHOT.jar'
sleep 2
cd /home/ec2-user
nohup java -Dserver.port=8080 -Dspring.socket.reuseAddress=true -jar cursos-0.0.1-SNAPSHOT.jar > app.log 2>&1 < /dev/null &
sleep 15
tail -20 app.log
curl -s -o /dev/null -w '%{http_code}\n' http://localhost:8080/api/health
```

### Probar con token nuevo

El token de `request.http` ya expiró. Obtener uno nuevo:

```bash
curl -s -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"TU_EMAIL","password":"TU_PASSWORD"}'
```

O automático:

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"TU_EMAIL","password":"TU_PASSWORD"}' \
  | python3 -c "import sys,json; print(json.load(sys.stdin)['data']['accessToken'])")

curl -i http://localhost:8080/api/health -H "Authorization: Bearer $TOKEN"
```

Desde el PC:

```bash
curl -i http://44.220.158.39:8080/api/health \
  -H "Authorization: Bearer TU_TOKEN_NUEVO"
```

---

## 7. Mejoras opcionales de robustez

- Configurar `jwk-set-uri` directo (`.../.well-known/jwks.json`) en lugar de depender del discovery OIDC, eliminando una llamada de red.
- Devolver **401** en vez de **500** cuando el decoder no puede inicializarse.
- Inicializar el decoder al arrancar para que el deploy falle rápido y claro si no hay conectividad, en vez de romper en el primer request autenticado.
- Usar una Elastic IP o DNS estable para la EC2 (la IP pública es efímera).
- Revisar la deuda técnica pendiente en `docs/TROUBLESHOOTING.md`.

---

## Anexo: cronología de la conversación

### Usuario

> revisa como iniciar mi proyecto, crea un script python para iniciarlo

### Asistente

Se exploró el proyecto: Spring Boot 4.1.1, Gradle 9.8.2, Java 21, `.env` con Supabase/Cognito, `application.yml`, documentación de despliegue. Se detectó que el `java` del PATH era 26 pero había un JDK 21 en `C:\Program Files\Java\jdk-21.0.10`.

Se verificó el arranque real con `gradlew bootRun` y con el JAR. Se creó `run.py` y se probaron ambos modos:

```
API Cursos - Spring Boot
 JDK      : 21 (C:\Program Files\Java\jdk-21.0.10)
 Perfil   : dev
 Puerto   : 8080
[OK] API disponible en http://localhost:8080/api/health
```

También se validó la detección de puerto ocupado:

```
[ERROR] El puerto 8080 ya esta en uso. Deten el proceso que lo ocupa
o usa otro puerto: python run.py --port 8081
```

### Usuario

> revisa request.http, resulta que localmente si me deja llegar pero a la instancia no deja da problemas
>
> [curl a `http://localhost:8080/api/health` con `Authorization: Bearer ...` y `Cookie: JSESSIONID=...`]
>
> pero si no envio el Authorization si me deja pasar

### Asistente

Se leyó `request.http` (dos curl: EC2 `44.220.158.39:8080` y localhost, ambos con el mismo JWT). Se revisaron `SecurityConfig`, `CognitoConfig`, `application.yml`, `.env`, `deploy_ec2.sh`, `deploy_ec2.ps1` y `DESPLIEGUE_EC2.md`.

Se explicó que `/api/health` es público, pero al enviar `Authorization` Spring intenta validar el JWT antes de autorizar, y que una configuración de `issuer-uri` obliga a descargar el OpenID configuration/JWKS de Cognito. Se pidieron comandos de diagnóstico para la instancia.

### Usuario

> el error: [stack trace completo de `JwtDecoderInitializationException` con `Connect timed out` al `.well-known/openid-configuration`]

### Asistente

Se confirmó la causa: la EC2 no podía salir a `cognito-idp.us-east-1.amazonaws.com:443`. Se descartaron token expirado, issuer incorrecto y `.env` desactualizado. Se entregaron comandos para:

- revisar `.env`, proceso y `app.log`;
- probar DNS IPv4/IPv6;
- probar `curl` a metadata y JWKS;
- probar TCP 443 y otros destinos;
- revisar rutas, proxy, `iptables`/`nft`;
- revisar Security Group, NACL y route table con AWS CLI.

### Usuario

> [salida parcial: DNS resuelve IPv4/IPv6; `curl -4` a Cognito da timeout; `curl -6` falla al instante; la salida termina en `===== TCP directo a 443 =====`]

### Asistente

Se concluyó que DNS e IPv4 estaban bien, IPv6 no disponible, y que el puerto 443 estaba bloqueado. Se pidió terminar el diagnóstico con tests rápidos y revisar el Security Group de salida / NACL. Se indicó que Supabase (5432) funcionaba, por lo que la ruta a Internet existía.

### Usuario

> [repite la salida parcial y aclara que `===== TCP directo a 443 =====` es lo que mostró la consola EC2]

### Asistente

Se intentó revisar la infraestructura con AWS CLI desde el PC, pero `aws` no estaba instalado/disponible. Se entregaron comandos para consola AWS y AWS CLI, la regla de salida 443 de ejemplo y el reinicio de la app.

### Usuario

> [pega las instrucciones ejecutadas en la EC2; el curl a Cognito devuelve `200`; el bloque de reinicio falla con `syntax error near unexpected token '('`; el curl a la IP pública falla con `Failed to connect ... after 0 ms`]

### Asistente

Se confirmó que el 443 ya funciona (`200`). Se explicó que el fallo fue por pegar comentarios con paréntesis y por probar la IP pública desde dentro de la instancia. Se entregaron los pasos limpios para verificar el proceso, reiniciar, obtener un token nuevo y probar localmente y desde el PC.

### Usuario

> me puedes guardar toda la conversacionb completa para despues abrirla en mi pc

### Asistente

Se creó este documento en `docs/CONVERSACION_DIAGNOSTICO_JWT_EC2.md`.
