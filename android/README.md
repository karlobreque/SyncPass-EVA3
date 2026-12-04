# SyncPass Móvil

Cliente Android en Kotlin + Jetpack Compose conectado a AWS Cognito (login), a la
API REST Spring Boot (`backend/`) y, opcionalmente, a Supabase (mismos datos que
la web `web/`).

> **Versión actual:** `1.11.0` · Backend compartido con la web, fallback
> automático a Room/SQLite cuando la API no responde, login MVVM, AAB firmado y
> notificaciones de sincronización. Los mockups están en `../mockups/`.

## Requisitos

- JDK 17 o superior (probado con JDK 27).
- Android SDK con `compileSdk 37` y una imagen de emulador instalada (API 37 o superior recomendada).
- KVM habilitado en Linux (`/dev/kvm`) para aceleración del emulador.

## Configuración de Supabase

La app necesita `SUPABASE_URL` y `SUPABASE_ANON_KEY`. Puedes definirlas de cualquiera de estas formas:

1. En `android/local.properties`:

```properties
SUPABASE_URL=https://tu-proyecto.supabase.co
SUPABASE_ANON_KEY=tu_anon_key
```

2. O en `../web/.env` / `../web/.env.local` (la app móvil lo lee automáticamente):

```properties
SUPABASE_URL=https://tu-proyecto.supabase.co
SUPABASE_ANON_KEY=tu_anon_key
```

Luego compila de nuevo (`Build > Rebuild Project` o `./gradlew assembleDebug`).
`local.properties` está incluido en `.gitignore`, así que las credenciales no se suben al repositorio.

## Modo offline

- La app consume la misma API Spring Boot que la web (`API_BASE_URL`).
- Antes de cada consulta se comprueba el `health` del backend (con caché de
  10 s y timeout de 3 s). Si la API no responde, Room/SQLite pasa a ser la
  fuente de datos aunque el dispositivo tenga wifi o 5G.
- Proyectos, eventos, inscripciones, inscritos y usuarios se leen desde Room
  cuando el backend está caído; las lecturas exitosas se cachean para la
  siguiente desconexión.
- Las altas, ediciones y bajas también se guardan en Room cuando no hay
  backend disponible.
- Las asistencias y encuestas registradas sin conexión quedan en una cola local.
- Al recuperar la conexión, el Dashboard intenta sincronizar automáticamente cada 30 segundos.
- WorkManager reintenta la cola en segundo plano cada 15 minutos y al encolar un registro nuevo.
- El Dashboard muestra cuántos registros quedan pendientes y un aviso
  “Sin conexión · Room” cuando se está usando la base local.

## Modo local y backend

- Room es la fuente local: reglas, CRUD, caché y cola `pending_action`.
- La API Spring Boot (`backend/`) recibe asistencias y encuestas; se configura con `API_BASE_URL`.
- El APK **debug** permite HTTP para el backend local (`10.0.2.2`, `localhost`).
  El build **release** debe apuntar a HTTPS (EC2/API Gateway).
- Supabase queda como persistencia remota del backend; si no hay credenciales, la app opera con datos ficticios locales.
- El Dashboard muestra el estado de sincronización y los pendientes.

## Proyecto hermano y demo

- `../web`: frontend **React + TypeScript + Vite** con login Cognito y los paneles por rol. Comparte la API Spring Boot (`backend/`) y la base Supabase con esta app.
- `../mockups`: presentación visual interactiva y trazabilidad de vistas Android/Web, fuera de los dos proyectos.
- El video demo no se versiona en el repositorio: se regenera con `python3 tools/demo_80s.py` cuando se necesite (~90 s, vertical, sin audio). Instrucciones en `docs/archivo/DEMO_AUTOMATICA.md`.

## Responsables de proyectos y eventos

- Cada proyecto y evento puede tener varios **docentes y voluntarios responsables**.
- Los responsables se agregan o quitan al editar; cada cambio queda en el **Historial de responsables** con fecha y actor.
- La gestión de perfiles de docentes y voluntarios se realiza en **Administrador → Usuarios**.
- El login ya **no muestra accesos directos**: solo se entra con una cuenta Cognito.
  Los perfiles `@syncpass.cl` quedan como respaldo local (`demoAlias`) cuando la
  API no responde y no se eligen desde la pantalla de login.

## Fechas de los eventos

- Cada evento debe quedar dentro del período del proyecto: no puede empezar antes de su fecha de inicio ni terminar después de su fecha de término.
- El último día del proyecto se admite completo, a cualquier hora.
- La validación se muestra en el formulario y también se aplica al guardar.

## Ubicación y radio de asistencia

- El evento se ubica con **región** y **comuna**, elegidas desde listas cerradas en el panel Docente.
- El **radio de validación** solo admite **20, 40, 60, 80 o 100 metros**.
- El formulario de evento **no pide latitud, longitud ni “Usar mi ubicación actual”**: crear un evento no exige estar en el recinto.
- Los eventos nuevos quedan sin coordenadas y registran la asistencia como `SIN_VALIDACION` hasta configurar GPS más adelante.
- Los eventos que ya tienen coordenadas conservan la validación GPS y el bloqueo fuera del radio.

## Arquitectura

- Los paneles usan ViewModels (`LoginViewModel`, `DocenteViewModel`, `VoluntarioViewModel`, `BeneficiarioViewModel`, `AdminViewModel`) y `StateFlow`.
- **Hilt** inyecta repositorios, Room y clientes HTTP; los ViewModels se obtienen con `hiltViewModel()`.
- `AuthRepository` envuelve AWS Cognito; `LoginScreen` solo observa `LoginUiState`.
- `SyncPassRepository` es una interfaz (`domain/repository`) con implementación en `data/repository`.
- La implementación centraliza la caché Room y la capa remota `SupabaseDataSource` (Retrofit).
- Room expone `Flow` para que proyectos, eventos, inscripciones e inscritos se actualicen sin recargar manualmente.
- `SyncWorker` + `SyncScheduler` se encargan de la sincronización en segundo plano.

## Perfiles

Después del login con Cognito, la app lee `cognito:groups` y muestra el panel correspondiente:

- **Administrador:** usuarios + acceso a las vistas Docente, Voluntario y Beneficiario.
- **Docente:** proyectos (crear/editar/eliminar), eventos (crear/editar/eliminar, QR y métricas) e informes.
- **Voluntario:** eventos, lista de inscritos y escáner QR de asistencia.
- **Beneficiario:** información personal, inscripción a eventos, pase QR y encuesta de satisfacción.

## Compilar, probar y firmar

```bash
./gradlew assembleDebug          # APK debug
./gradlew testDebugUnitTest      # 78 pruebas unitarias
./gradlew jacocoDebugUnitTestReport
./gradlew bundleRelease          # AAB firmado (requiere keystore.properties)
./gradlew installDebug           # instalar en el dispositivo/emulador
```

AAB: `app/build/outputs/bundle/release/app-release.aab`.
Verificar la firma con `jarsigner -verify` y `keytool -printcert -jarfile`.

```bash
~/Android/Sdk/platform-tools/adb shell am start -n cl.kcorp.syncpass/.MainActivity
```

## Solución de problemas del emulador

**El emulador aparece como `offline` en adb y Android Studio da error al lanzar MainActivity:**

Ocurre cuando el snapshot de arranque rápido (Quick Boot) se corrompe y el proceso
`qemu-system-x86_64` queda colgado (CPU alta, `sys.boot_completed` nunca llega a 1).

1. Verificar el estado: `~/Android/Sdk/platform-tools/adb devices` (si dice `offline`, es este problema).
2. Matar el proceso colgado: `pkill -f qemu-system-x86_64`.
3. Reiniciar con cold boot:
   ```bash
   ~/Android/Sdk/emulator/emulator -avd Pixel_4 -no-snapshot-load -no-boot-anim
   ```
4. Esperar a que arranque: `~/Android/Sdk/platform-tools/adb wait-for-device shell getprop sys.boot_completed` debe devolver `1`.

En Android Studio equivale a: Device Manager → menú del AVD → **Cold Boot Now**
(o **Wipe Data** si persiste). Para evitar que se repita, desactivar *Quick Boot*
en la configuración del AVD.

**El emulador Pixel 4 quedó funcionando con API 37.** El bucle inicial no era un
fallo general de la imagen: el AVD tenía estado mezclado (`target=android-33` en el
`.ini` y `android-37.0` en `config.ini`) y un snapshot de Quick Boot corrupto.
La configuración estable es:

- Imagen `system-images/android-37.0/default/x86_64`.
- `hw.gpu.mode=software` para evitar el crash de QEMU con la GPU AMD.
- `fastboot.forceColdBoot=yes` y `fastboot.forceFastBoot=no`.
- `hw.ramSize=3072` (el emulador asigna ~4 GB para API 37).
- Arranque limpio: `-wipe-data -no-snapshot`.

Verificado: arranca en ~25-30 s, `sys.boot_completed=1` y la app se instala y ejecuta.
Si se necesita una alternativa más liviana, la imagen API 33 también está instalada.
