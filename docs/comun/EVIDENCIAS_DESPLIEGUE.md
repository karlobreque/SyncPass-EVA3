# Evidencias de despliegue: EC2, API Gateway y Supabase

> **Para qué sirve:** reunir la evidencia que exige la rúbrica para los ítems que
> no se pueden demostrar solo con el código: API Spring Boot en EC2, API Gateway
> y base Supabase conectada.
>
> **Regla:** guardar capturas y salidas sin contraseñas, claves, tokens,
> cadenas de conexión ni IDs de cuenta sin redactar.

## 1. Antes de empezar

| Recurso | Dónde se verifica | Evidencia mínima |
| --- | --- | --- |
| Instancia EC2 | Consola AWS → EC2 → Instances | Captura con ID, tipo, estado, IP pública y región. |
| Servicio Spring Boot | SSH a la instancia | `systemctl status` + `curl` local al health. |
| API Gateway | Consola AWS → API Gateway | Captura de la ruta y su Integration URI hacia EC2. |
| Supabase | Consola Supabase → Table Editor / SQL Editor | Captura de tablas y conteos. |
| Backend contra Supabase | Terminal local | Arranque con perfil `supabase` y consulta autenticada. |

Crear la carpeta de evidencias:

```bash
mkdir -p docs/comun/evidencias
```

## 2. Evidencia de EC2

### 2.1 Consola AWS

1. Entrar a **EC2 → Instances** en la región del backend (`us-east-1` por defecto).
2. Abrir la instancia que ejecuta SyncPass.
3. Capturar:
   - Instance ID.
   - Instance type.
   - State: `Running`.
   - Public IPv4 o DNS.
   - Security group.
   - Región.
4. Guardar como `docs/comun/evidencias/ec2-instancia.png`.

### 2.2 Verificar el servicio por SSH

```bash
ssh -i /ruta/a/tu-clave.pem ec2-user@<IP-PUBLICA>
# En Ubuntu suele ser: ubuntu@<IP-PUBLICA>

sudo systemctl status syncpass-api
curl -s http://localhost:8081/actuator/health
# Si el gateway apunta al puerto 8080:
curl -s http://localhost:8080/api/health
```

Si el servicio tiene otro nombre:

```bash
sudo systemctl list-units --type=service | grep -i syncpass
ps aux | grep '[j]ava'
```

Capturar `systemctl status` y la respuesta del health como
`docs/comun/evidencias/ec2-servicio.png`.

### 2.3 Confirmar que API Gateway apunta a esa EC2

En **API Gateway → APIs → tu API → Integrations** (o **Resources → método →
Integration Request**), la **Integration URI** debe apuntar a la EC2.

Evidencia del 2026-12-03 (`api-gateway-integraciones-ec2.png`): las
integraciones apuntan a `34.227.221.114:8080`, la misma IP pública de la
instancia `i-075e326db78dd0985`:

```text
34.227.221.114:8080
34.227.221.114:8080/api/{proxy}
34.227.221.114:8080/api/auth/{proxy}
34.227.221.114:8080/api/health
34.227.221.114:8080/api/usuarios
```

> **Nombre y puerto:** el jar desplegado se llama `cursos-0.1-SNAPSHOT.jar` y su
> health responde `cursos-api`. **`cursos-api` es el nombre histórico del
> backend que creamos**; en este repositorio se renombró a `syncpass-api`. El
> puerto desplegado es `8080` (el repo usa `8081` por defecto, pero se puede
> sobrescribir con `PORT=8080`). No es un error funcional: solo hay que
> documentar el nombre histórico y capturar el health.

### 2.4 Alternativa con AWS CLI

```bash
aws sts get-caller-identity

aws apigateway get-rest-apis --region us-east-1 \
  --query 'items[].{id:id,name:name}' --output table

aws apigateway get-resources \
  --rest-api-id <API_ID> --region us-east-1 \
  --query 'items[].{id:id,path:path}' --output table

aws ec2 describe-instances --region us-east-1 \
  --filters Name=instance-state-name,Values=running \
  --query 'Reservations[].Instances[].{Id:InstanceId,Type:InstanceType,IP:PublicIpAddress,Name:Tags[?Key==`Name`]|[0].Value}' \
  --output table
```

El script [`tools/evidencias_despliegue.sh`](../../tools/evidencias_despliegue.sh)
ejecuta estas consultas y guarda las salidas en `docs/comun/evidencias/`.

## 3. Evidencia de Supabase

### 3.1 Consola Supabase

1. Abrir el proyecto `clxhnjoxszyzdhcjhxru` en Supabase.
2. Ir a **Table Editor** y capturar todas las tablas con la columna
   `ROWS (ESTIMATED)`. Guardar como
   `docs/comun/evidencias/supabase-tablas.png`.
3. En **Database → Policies**, capturar el estado de RLS de todas las tablas.
   Guardar como `supabase-rls-1.png`, `supabase-rls-2.png` y
   `supabase-rls-3.png`.
4. Si RLS aparece como `DISABLED`, habilitarlo y crear políticas antes de
   cerrar la evidencia.

> **Estado 2026-12-03:** las 11 tablas existen con **0 filas** y RLS
> desactivado. Para cargar datos, ejecutar en el SQL Editor
> `db/migracion_eva3.sql` (base existente) o `db/supabase_schema.sql` (base
> nueva) y luego el contenido de `backend/src/main/resources/data.sql`. Después
> habilitar RLS y crear las políticas.

### 3.2 Verificar por SQL

Con `psql` instalado y la cadena de conexión del pooler (formato PostgreSQL,
no JDBC):

```bash
export SUPABASE_PSQL_URL='postgresql://postgres:<password>@<host>:5432/postgres?sslmode=require'
psql "$SUPABASE_PSQL_URL" -c "\dt public.*"

psql "$SUPABASE_PSQL_URL" -c "
select 'rol' tabla, count(*) from rol
union all select 'usuario', count(*) from usuario
union all select 'proyecto', count(*) from proyecto
union all select 'evento', count(*) from evento
union all select 'inscripcion', count(*) from inscripcion
union all select 'asistencia', count(*) from asistencia
union all select 'encuesta', count(*) from encuesta;"
```

Guardar la salida como `docs/comun/evidencias/supabase-conteos.txt`.

### 3.3 Verificar el backend contra Supabase

```bash
cd android/backend
export SPRING_PROFILES_ACTIVE=supabase
export SUPABASE_DB_URL='jdbc:postgresql://...'
export SUPABASE_DB_USER='postgres'
export SUPABASE_DB_PASSWORD='<password>'
./gradlew bootRun
```

En otra terminal, con un token Cognito válido:

```bash
curl -H "Authorization: Bearer <token>" \
  http://localhost:8081/api/supabase/eventos
```

Guardar la respuesta (sin el token) como
`docs/comun/evidencias/backend-supabase.json`.

## 4. Evidencia opcional: E2E y responsive

La rúbrica no exige E2E, pero suma para la defensa. Se puede hacer con Playwright:

```bash
cd web
npm install -D @playwright/test
npx playwright install chromium
```

Capturas por ancho:

```bash
npx playwright screenshot --viewport-size="320,800" http://localhost:5173 responsive-320.png
npx playwright screenshot --viewport-size="375,812" http://localhost:5173 responsive-375.png
npx playwright screenshot --viewport-size="768,1024" http://localhost:5173 responsive-768.png
npx playwright screenshot --viewport-size="1280,800" http://localhost:5173 responsive-1280.png
```

Guardar en `docs/comun/evidencias/` y comprobar que no haya scroll horizontal.

## 5. Dónde registrar el resultado

Agregar una tabla al final de `android/docs/ALCANCE.md` o crear
`docs/comun/EVIDENCIAS_DESPLIEGUE.md` con:

| Evidencia | Archivo | Fecha | Resultado |
| --- | --- | --- | --- |
| Instancia EC2 | `ec2-instancia.png` | AAAA-MM-DD | ✅ Running |
| Servicio Spring Boot | `ec2-servicio.png` | AAAA-MM-DD | ✅ health OK |
| Integración API Gateway | `api-gateway-integraciones-ec2.png` | 2026-12-03 | ✅ apunta a EC2 (`34.227.221.114:8080`) |
| Tablas Supabase | `supabase-tablas.png` | 2026-12-03 | 🟡 11 tablas, **0 filas** |
| RLS Supabase | `supabase-rls-1.png` … `-3.png` | 2026-12-03 | ❌ RLS desactivado |
| Backend + Supabase | `backend-supabase.json` | AAAA-MM-DD | ✅ consulta autenticada |
| Cobertura web | `cobertura-web.png` | 2026-12-03 | ✅ 93,9% sentencias · 96,05% líneas |
| Cobertura Android (histórico 1.10.x) | `cobertura-android.png` | 2026-12-03 | ✅ 82% instrucciones · 94,1% líneas |

Con eso se puede cambiar el estado de `ALCANCE.md` de
“Implementado / servicio por confirmar” a “Implementado y verificado”. Hoy la
instancia y el gateway están verificados; faltan el servicio/health y los
conteos de Supabase.

## 6. Checklist rápido

- [x] La instancia EC2 está `Running` y tiene IP/DNS. Evidencia: [`evidencias/ec2-instancia.png`](evidencias/ec2-instancia.png).
- [ ] El servicio Spring Boot responde en `8081` (o `8080`, según el gateway).
- [x] API Gateway tiene una ruta `/api/{proxy+}` hacia esa EC2. Evidencia: [`evidencias/api-gateway-integraciones-ec2.png`](evidencias/api-gateway-integraciones-ec2.png).
- [x] Sin token, el gateway responde `401`. Evidencia: [`evidencias/api-gateway-sin-token.txt`](evidencias/api-gateway-sin-token.txt).
- [ ] Supabase tiene las tablas y datos.
- [ ] RLS está activo en todas las tablas.
- [ ] El backend arranca con perfil `supabase` y consulta datos reales.
- [x] Android usa el mismo backend y cae a Room si la API no responde. Evidencia: [`evidencias/android-1.11.0/`](evidencias/android-1.11.0/).
- [x] Las capturas no exponen secretos.

## 7. Estado actual de las evidencias

| Evidencia | Estado | Archivo |
| --- | --- | --- |
| API Gateway protegido (`401` sin token) | ✅ Verificado 2026-12-03 | `api-gateway-sin-token.txt` |
| Instancia EC2 (`i-075e326db78dd0985`, `t3.micro`, `us-east-1c`) | ✅ Verificado 2026-12-03 | `ec2-instancia.png`, `ec2-listado.png` |
| Servicio Spring Boot en EC2 | 🟡 Proceso `cursos-0.1-SNAPSHOT.jar` (PID 2345) activo en `:8080`; falta captura del health | `ec2-systemstatus.png`, `ec2-proceso-java.png` |
| Rutas API Gateway con JWT Authorizer | ✅ Verificado 2026-12-03 | `api-gateway-rutas-jwt.png`, `api-gateway-autorizacion-proxy.png` |
| Integración API Gateway → EC2 | ✅ Verificado 2026-12-03; integraciones a `34.227.221.114:8080` | `api-gateway-integraciones-ec2.png` |
| Tablas Supabase | 🟡 Verificado 2026-12-03: 11 tablas, **0 filas**; faltan `proyecto_responsable` y `evento_responsable` | `supabase-tablas.png` |
| RLS Supabase | ❌ Desactivado en las 11 tablas (`RLS DISABLED`) | `supabase-rls-1.png`, `supabase-rls-2.png`, `supabase-rls-3.png` |
| Conteos de datos Supabase | ❌ Todas las tablas con `ROWS (ESTIMATED) = 0` | `supabase-tablas.png` |
| Cobertura web (Vitest + RTL) | ✅ Verificado 2026-12-03; 93,9% sentencias · 96,05% líneas | `cobertura-web.png` |
| Cobertura Android (JaCoCo, histórico 1.10.x) | ✅ Verificado 2026-12-03; 82% instrucciones · 94,1% líneas | `cobertura-android.png` |

> **Hallazgo 2026-12-03:** las integraciones de API Gateway apuntan a la IP
> pública correcta (`34.227.221.114`) en el puerto **8080**. El proceso
> desplegado es `java -jar cursos-0.1-SNAPSHOT.jar` (PID 2345), que es el
> **nombre histórico del backend que creamos**; en el repositorio se llama
> `syncpass-api` y su puerto por defecto es `8081`. El health `/api/health`
> responde `cursos-api` por ese nombre histórico: no es un error funcional.
> La evidencia de integración está en `api-gateway-integraciones-ec2.png`.
>
> **systemstatus.png:** `systemctl status` general (sin nombre de servicio):
> host `running` y 0 unidades fallidas.
>
> **ec2-proceso-java.png (2026-12-03):** `ps` y `ss` confirman el proceso
> `cursos-0.1-SNAPSHOT.jar` (PID 2345) escuchando en `*:8080`. No hay unidad
> systemd; se levanta manualmente. Para cerrar el ítem falta capturar
> `curl -s http://localhost:8080/api/health` y, opcionalmente, crear la unidad
> `syncpass-api.service` para tener `systemctl status`.
>
> La captura `ec2-instancia.png` conserva ID, tipo, estado, IP y DNS; el ARN con
> el ID de cuenta fue redactado.
>
> **Supabase (2026-12-03):** las 11 tablas existen pero **todas tienen 0 filas**
> y **RLS está desactivado** (`RLS DISABLED`). Además, el esquema desplegado no
> coincide con `db/supabase_schema.sql`: falta `proyecto_responsable` y
> `evento_responsable`, y sobran `usuarios` / `usuario_roles` de una versión
> anterior. Para cerrar los 3 puntos de la rúbrica hay que aplicar el esquema y
> el seed, cargar datos y habilitar RLS con políticas (o justificar el acceso
> por JDBC y crear las políticas si se usa PostgREST).

## 8. Evidencia Android 1.11.0 — backend compartido y fallback a Room

Carpeta: [`evidencias/android-1.11.0/`](evidencias/android-1.11.0/).

| Evidencia | Archivo | Fecha | Resultado |
| --- | --- | --- | --- |
| Login solo Cognito | `android-1.11.0/android-login.png` | 2026-12-04 | ✅ Sin accesos directos |
| Backend disponible | `android-1.11.0/android-online.png` | 2026-12-04 | ✅ Health 200 y sin aviso offline |
| API no alcanzable | `android-1.11.0/android-offline.png` | 2026-12-04 | ✅ Room + “Sin conexión · Room” |
| Logs HTTP online | `android-1.11.0/logs-online.txt` | 2026-12-04 | ✅ `/api/actuator/health` y `/api/supabase/...` 200 |
| Logs offline | `android-1.11.0/logs-offline.txt` | 2026-12-04 | ✅ health falla y la sesión sigue con Room |
| Health local | `android-1.11.0/backend-health.json` | 2026-12-04 | ✅ `UP` |
| Pruebas y cobertura | `android-1.11.0/resultados-pruebas.txt` | 2026-12-04 | ✅ 78 pruebas · 82,4% instrucciones · 94,0% líneas |
| Web → Android (proyectos/eventos) | `android-1.11.0/e2e-web-android.md` | 2026-12-04 | ✅ 2 proyectos y 3 eventos creados en web visibles en Android |

**Cómo se reprodujo:**

```bash
cd android
./gradlew :app:compileDebugKotlin :app:testDebugUnitTest :app:assembleDebug

# Online: backend local + health
curl -s http://localhost:8081/api/actuator/health

# Offline: detener el backend y volver a abrir la app
adb shell am force-stop cl.kcorp.syncpass
adb shell am start -n cl.kcorp.syncpass/.MainActivity
adb logcat -d | grep -E "actuator/health|/api/supabase/"
```

> **Entorno:** el emulador de pruebas no enrutó `10.0.2.2` desde la app, así que
> la verificación online usó `adb reverse tcp:8081 tcp:8081` y un build temporal
> con `API_BASE_URL=http://127.0.0.1:8081`. El APK final quedó con
> `http://10.0.2.2:8081`; para producción se usa HTTPS (EC2/API Gateway).

## 9. Rotar la contraseña de la base de datos (Supabase) en la EC2

### 9.1 Dónde vive la contraseña

El backend Spring Boot se conecta a Supabase por JDBC con el perfil `supabase`
(`application-supabase.yml`), que lee tres variables de entorno:

| Variable | Dónde se define |
| --- | --- |
| `SUPABASE_DB_URL` | Cadena JDBC del host directo o del pooler. |
| `SUPABASE_DB_USER` | `postgres` (o `postgres.<project-ref>` con el pooler). |
| `SUPABASE_DB_PASSWORD` | **Contraseña de la base de datos.** |

Mientras el proceso se levante a mano (`java -jar ...`), la contraseña solo
existe en el entorno de ese proceso: se lee en `/proc/<PID>/environ`. Por eso
**cambiarla en Supabase no basta**: el backend sigue usando la vieja hasta que
se reinicie con la variable nueva.

> La web y la app móvil no usan esta contraseña: la web habla con Supabase por
> REST con la clave anónima (`SUPABASE_ANON_KEY` / `SUPABASE_PUBLISHABLE_KEY`,
> protegida por RLS) y las dos apps pegan al backend por HTTP. Rotar la
> contraseña de la base **no** obliga a tocar Vercel ni el APK.

### 9.2 Orden correcto (Supabase primero, EC2 después)

1. **Cambiar la contraseña en Supabase.**
   - Consola: *Project Settings → Database → Database password → Reset*.
   - O por SQL en el SQL Editor: `ALTER ROLE postgres WITH PASSWORD '<nueva>';`
   - Si usas el pooler (Supavisor), la contraseña es la misma para la conexión
     directa y la enrutada por el pooler.
2. **Actualizar la EC2 y reiniciar el backend** (sección 9.3). Mientras no se
   reinicie, el backend falla con `password authentication failed for user
   "postgres"`.
3. **Verificar** (sección 9.4).

### 9.3 Actualizar la EC2

Hay dos caminos según el estado del despliegue.

**a) Con unidad systemd (recomendado, cierra P-06)**

Instala la unidad una vez; la contraseña queda en un único archivo
`/etc/syncpass/syncpass.env` (`600`, `root:root`), fuera del repositorio:

```bash
scp tools/instalar_unidad_syncpass.sh ec2-user@34.227.221.114:/tmp/
ssh ec2-user@34.227.221.114 'sudo bash /tmp/instalar_unidad_syncpass.sh'
```

Después, cada rotación es:

```bash
scp tools/rotar_password_db.sh ec2-user@34.227.221.114:/tmp/
ssh ec2-user@34.227.221.114 'sudo bash /tmp/rotar_password_db.sh'
```

El script pide la contraseña de forma oculta, hace copia de seguridad del
archivo de entorno, reinicia el servicio y verifica el health. No imprime el
secreto.

**b) Sin systemd (proceso manual, como está hoy)**

El mismo script detecta el proceso Java, lee su entorno, lo detiene y lo vuelve
a levantar con la contraseña nueva:

```bash
ssh ec2-user@34.227.221.114 'sudo bash /tmp/rotar_password_db.sh'
```

Si el script no puede relanzar el proceso, el equivalente manual es:

```bash
# 1. Ver dónde está la configuración actual
PID=$(pgrep -f '[j]ava .*\.jar' | head -n1)
tr '\0' '\n' < /proc/$PID/environ | grep -E '^(SUPABASE_DB_|SPRING_PROFILES_ACTIVE|PORT)='

# 2. Detener
kill $PID

# 3. Rearrancar con la contraseña nueva (mismo jar, mismo perfil)
cd /ruta/del/jar
export SPRING_PROFILES_ACTIVE=supabase
export SUPABASE_DB_URL='jdbc:postgresql://<host>:5432/postgres?sslmode=require&stringtype=unspecified'
export SUPABASE_DB_USER='postgres'
export SUPABASE_DB_PASSWORD='<nueva>'
setsid nohup java -jar cursos-0.1-SNAPSHOT.jar >> /var/log/syncpass-api.log 2>&1 < /dev/null &
```

### 9.4 Verificar

```bash
# Health del backend (puerto 8080 según la integración del gateway)
curl -s http://localhost:8080/api/health

# Que no queden fallos de autenticación
journalctl -u syncpass-api --since "-5 min" | grep -i "password authentication failed"
grep -i "password authentication failed" /var/log/syncpass-api.log

# Lectura real de datos con la contraseña nueva
PGPASSWORD='<nueva>' psql "postgresql://postgres@<host>:5432/postgres?sslmode=require" \
  -c "select count(*) from usuario;"
```

Health `UP` + cero `password authentication failed` + la consulta con la
contraseña nueva devolviendo filas = rotación completa.

Evidencia sugerida: `docs/comun/evidencias/ec2-rotacion-password.png`
(health) y `docs/comun/evidencias/supabase-conteos.txt` (conteos).

---

## 10. Nota (2026-12-04): cambio de instancia EC2

La instancia referenciada en las secciones anteriores (`34.227.221.114`,
verificada el 2026-12-03) fue reemplazada. La instancia vigente es:

| Dato | Valor |
| --- | --- |
| DNS público | `ec2-100-54-238-151.compute-1.amazonaws.com` |
| Usuario | `ec2-user` |
| Servicio | `syncpass-api.service` (`active`, `enabled`) |
| Jar | `/home/ec2-user/cursos-0.0.1-SNAPSHOT.jar` (`sha256 a0ab0d59…`) |
| Puerto local | `8080` |

En el primer intento de despliegue el jar subido era un build viejo (sin
`ResponsableController`) y había un `java -jar` manual ocupando el puerto 8080,
por lo que systemd fallaba con `Port 8080 was already in use` y seguía
respondiendo el código anterior. Se corrigió subiendo el jar correcto,
deteniendo el proceso manual y reiniciando el servicio.

Procedimiento recomendado en `tools/desplegar_backend.sh` (compara el hash,
hace backup, reinicia y espera `health`).

