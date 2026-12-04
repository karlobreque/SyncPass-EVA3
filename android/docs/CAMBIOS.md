# Registro de cambios

> **Formato:** basado en *Keep a Changelog* y versionado semántico adaptado a un entregable académico.
> **Versión actual del MVP:** `1.11.0` — 2026-12-04.
> **Versión del repositorio/documentación:** `1.10.4` — 2026-12-03.
> **Última revisión documental:** 2026-12-04 (Android `1.11.0` con fallback a Room).
> **Registro rápido de sesiones:** [`REGISTRO.md`](REGISTRO.md).
> **Objetivo del registro:** explicar qué cambió, por qué, qué archivos se vieron afectados y cómo impacta la compatibilidad.
>
> **Nota de lectura:** las secciones `1.10.x` y anteriores son históricas y
> conservan las cifras/versiones de su fecha. El estado vigente es la sección
> `1.11.0` y `../README.md`.

---

## 1. Resumen de versiones

| Versión | Fecha | Tipo | Resumen |
| --- | --- | --- | --- |
| `1.11.0` | 2026-12-04 | Menor | Android consume el backend de la web y cae a Room/SQLite si la API no responde. |
| `1.10.4` | 2026-12-03 | Parche | Web `1.10.0` (ruteo, Atomic Design, pruebas) y evidencias EC2/API Gateway/Supabase. |
| `1.10.3` | 2026-12-02 | Parche | Dataset demo ampliado y flujo completo por rol (21/21). |
| `1.10.2` | 2026-12-02 | Parche | CORS del backend, seed de cuentas Cognito y alias local en Android. |
| `1.10.1` | 2026-12-02 | Seguridad | Credenciales y cuentas demo fuera de Git; documentación saneada. |
| `1.10.0` | 2026-12-02 | Menor | Notificaciones locales de sincronización y reintento de WorkManager con API. |
| `1.9.0` | 2026-12-02 | Menor | Login MVVM (`AuthRepository`, `UiState`, `ViewModel`), pruebas y AAB firmado. |
| `1.8.1` | 2026-11-30 | Menor | Flow en DAO/ViewModels, Retrofit tipado, capa remota separada y primeros tests de ViewModel. |
| `1.8.0` | 2026-11-30 | Menor | Hilt, repositorio como interfaz, red inyectable y logging HTTP solo en debug. |
| `1.7.0` | 2026-11-21 | Menor | Modo oscuro persistente, saludos por perfil, aislamiento de proyectos/eventos por rol y seed ampliado con correos corporativos. |
| `1.6.0` | 2026-11-17 | Menor | Configuración del GPS del evento desde su tarjeta: ubicación actual o enlace, sin exigirlo en el alta. |
| `1.5.0` | 2026-11-16 | Menor | Perfiles demo por rol, responsables múltiples con voluntarios e historial de asignaciones. |
| `1.4.0` | 2026-11-16 | Menor | “Ver eventos” abre la pestaña Eventos del proyecto y avisa si aún no tiene eventos. |
| `1.3.0` | 2026-11-16 | Menor | Los eventos deben quedar dentro del período de fechas del proyecto. |
| `1.2.0` | 2026-11-16 | Menor | Radio cerrado 20/40/60/80/100 m, región y comuna, formulario de evento sin latitud/longitud ni GPS. |
| `1.1.0` | 2026-11-16 | Menor | Selectores de fecha/hora, relación proyecto-evento explícita, docentes a cargo, auditoría y reloj en vivo. |
| `1.0.0-demo` | 2026-11-15 | Mayor | Modo local completo, validación GPS, sincronización explícita, login demo, pruebas y documentación. |
| `0.9.0` | 2026-11-14 | Base | Estado auditado: cliente Android con Supabase/Cognito, sin GPS, sin tests ni docs. |

### 1.1 Hitos de versiones del repositorio

| Tag | Rama | App | Contenido |
| --- | --- | --- | --- |
| `v1.0` | `master` | `1.6.0` | Estado inicial etiquetado del cliente Android. |
| `v2.0` | `master` | `1.7.0` | MVP demo, roles, modo oscuro, documentación y web hermano. |
| `v3.0` | `v3` | `1.8.0` | Hilt, repositorio como interfaz y red inyectable. |
| `v3.1` | `v3.1` | `1.8.1` | Flow en Room, Retrofit, capa remota separada y tests de ViewModel. |
| `v1.9.0` | `main` | `1.9.0` | Login MVVM, pruebas y AAB firmado. |
| `v1.10.0` | `main` | `1.10.0` | Notificaciones locales y reintento de WorkManager. |
| `v1.10.1` | `main` | `1.10.0` | Credenciales y cuentas demo solo en local. |
| `v1.10.2` | `main` | `1.10.2` | Datos locales con cuentas Cognito y CORS del backend. |
| `v1.10.3` | `main` | `1.10.2` | Dataset demo ampliado y flujo E2E por rol. |
| `v1.10.4` | `main` | `1.10.2` | Web `1.10.0` (ruteo, Atomic Design, pruebas) y evidencias de despliegue. |

> `master` se mantiene en `v2.0`; las versiones 3.x viven en ramas separadas para no alterar la entrega anterior.

---

## 1.11.0 — 2026-12-04 (backend compartido y fallback a Room)

### Agregado

| Cambio | Archivos | Motivo |
| --- | --- | --- |
| Adaptador de la API Spring Boot | `data/remote/SpringBackendDataSource.kt`, `data/remote/SyncPassBackendApi.kt` | Android y web consumen los mismos endpoints `/api/supabase/...`. |
| HTTP local solo en debug | `app/src/debug/AndroidManifest.xml` | Probar `http://10.0.2.2:8081` sin relajar la seguridad del release. |
| Comprobación real del backend | `data/remote/RemoteAvailability.kt` | Detectar API caída aunque haya wifi/5G y evitar timeouts repetidos. |
| Estado remoto observable | `domain/repository/RemoteStatus.kt`, `domain/repository/SyncPassRepository.kt` | Room pasa a ser la fuente cuando `OFFLINE`. |
| Aviso en el dashboard | `ui/dashboard/DashboardScreen.kt`, `DashboardViewModel.kt` | Mostrar “Sin conexión · Room” durante el modo local. |
| Fallback de escrituras | `data/repository/DefaultSyncPassRepository.kt` | Altas, ediciones y bajas se guardan en Room si la API no responde. |
| Responsables remotos en Room | `DefaultSyncPassRepository.kt` | Cachear `docentes`/`voluntarios`/`responsables` que devuelve el backend. |
| Login sin acceso rápido | `ui/login/LoginScreen.kt`, `MainActivity.kt` | Dejar solo el flujo Cognito; se elimina `DemoAuth` y su test. |
| Corregido: respuestas remotas vacías | `data/remote/SpringBackendDataSource.kt` | `mapObjects` iteraba el `JsonArray` nuevo (vacío) y descartaba proyectos/eventos/usuarios remotos. |

### Corregido

| Problema | Causa | Corrección |
| --- | --- | --- |
| Un evento creado en la web no aparecía en Android. | La app solo leía el backend al abrir el panel: `refreshEventos()` existía pero no tenía ninguna llamada, así que Room nunca recibía los datos remotos. | `refresh(session)` en los ViewModels de Docente, Voluntario y Beneficiario, botón “Actualizar” y refresco al cambiar de pestaña o al volver a la app. |
| El evento creado en la web quedaba “Sin responsables asignados” y el voluntario no lo veía. | La web enviaba `docentes_ids`/`voluntarios_ids` vacíos, así que el backend no generaba filas en `evento_responsable`. | La web asigna al creador como docente responsable y el evento hereda los voluntarios del proyecto. |

### Verificación

| Comando / evidencia | Resultado |
| --- | --- |
| `./gradlew :app:compileDebugKotlin` | ✅ Build correcto. |
| `./gradlew :app:testDebugUnitTest` | ✅ 81 pruebas, 0 fallos (78 previas + 3 de `DocenteViewModelTest`). |
| `./gradlew :app:jacocoDebugUnitTestReport` | ✅ 82,4% instrucciones · 94,0% líneas. |
| Smoke test en emulador (API arriba) | ✅ `health` 200 y lecturas de usuarios, proyectos y eventos por HTTP. |
| Backend detenido en emulador | ✅ Aviso “Sin conexión · Room” y datos del seed local visibles. |
| Login móvil | ✅ Solo Cognito; sin bloque de acceso rápido. |
| Proyecto creado desde la web | ✅ Visible en Android (`ProjectBeta1` + `eventobeta1`). |
| Evento creado desde la web (UI real) | ✅ Visible en Android (Docente) y en Android (Voluntario), también tras pulsar "Actualizar" sin reiniciar la sesión. |
| Proyecto creado en Android | ✅ Visible en la web de Vercel. |
| Perfiles demo `@syncpass.cl` | ✅ Se mantienen en Room y no se mezclan con usuarios del backend. |

### Corregido (disponibilidad del backend)

| Problema | Causa | Corrección |
| --- | --- | --- |
| En el despliegue real la app declaraba el backend caído y se quedaba en Room | La sonda solo miraba `/actuator/health`, que con Cognito + API Gateway no está expuesto (500) o exige token (401/403) | `RemoteAvailability` cae a un endpoint de datos cuando el health no sirve como señal y acepta 401/403 como "responde" |

### Nota

- La cola remota de sincronización sigue cubriendo asistencias y encuestas; los
  CRUD de proyectos, eventos y usuarios quedan persistidos en Room mientras no
  haya backend.
- En este entorno de pruebas el emulador no enrutó `10.0.2.2` desde la app; la
  verificación online se hizo con `adb reverse tcp:8081` y
  `API_BASE_URL=http://127.0.0.1:8081`. El APK final quedó compilado con
  `http://10.0.2.2:8081`.
- En la segunda vuelta de pruebas (API 37 + `netsim`) `adb reverse` tampoco
  respondía y el socket de la app quedaba en `SYN-SENT`; se verificó con la IP
  del host en la red local (`API_BASE_URL` en `local.properties`, sin versionar).
  El valor por defecto versionado sigue siendo `http://10.0.2.2:8081`.

## 1.10.4 — 2026-12-03 (web 1.10.0 y evidencias de despliegue)

### Agregado

| Cambio | Archivos | Motivo |
| --- | --- | --- |
| Ruteo protegido de la web | `web/src/App.tsx`, `web/src/routing/*` | URLs profundas y redirección por sesión/rol. |
| Atomic Design | `web/src/components/{ui,atoms,molecules,organisms,templates}` | Separar primitivas, composiciones, paneles y layouts. |
| Pruebas de la web | `web/src/**/*.test.tsx`, `web/src/test/*` | 35 pruebas con Vitest + Testing Library. |
| Evidencias de despliegue | `docs/comun/EVIDENCIAS_DESPLIEGUE.md`, `docs/comun/evidencias/*` | Capturas de EC2, API Gateway, RLS y tablas Supabase. |
| Script de evidencias | `tools/evidencias_despliegue.sh` | Recolectar salidas de AWS/Supabase sin exponer secretos. |

### Verificación

| Comando / evidencia | Resultado |
| --- | --- |
| `npm test` (web) | ✅ 35/35 pruebas, 10 archivos. |
| `npm run test:coverage` (web) | ✅ 93,9% sentencias · 96,05% líneas. |
| `npm run build` (web) | ✅ 82 módulos. |
| `npm run lint` (web) | ✅ 0 errores; 3 advertencias preexistentes. |
| API Gateway sin token | ✅ `401 Unauthorized`. |
| Integraciones API Gateway → EC2 | ✅ `34.227.221.114:8080` (instancia `i-075e326db78dd0985`). |

### Pendiente

- Captura de `systemctl status` + health del servicio en EC2.
- Supabase: aplicar esquema/seed (11 tablas con 0 filas), alinear
  `proyecto_responsable`/`evento_responsable` y habilitar RLS con políticas.
- Capturar el health del servicio en EC2. El jar desplegado es
  `cursos-0.1-SNAPSHOT.jar` (PID 2345, puerto `8080`), nombre histórico del
  backend; el repo lo llama `syncpass-api` y usa `8081` por defecto.

> La app Android permanece en `1.10.2` (`versionCode 8`); la web pasa a
> `1.10.0` y `1.10.4` es la versión del repositorio/documentación.

---

## 1.10.3 — 2026-12-02 (dataset y flujo completo)

### Agregado

| Cambio | Archivos | Motivo |
| --- | --- | --- |
| Dataset demo ampliado | `backend/src/main/resources/data.sql` | 3 proyectos, 5 eventos, responsables, inscripciones, asistencia y encuesta para probar todos los roles. |
| Documentación del dataset | `backend/README.md` | Explicar qué ve cada cuenta Cognito en el perfil `local`. |

### Cambiado

| Cambio | Antes | Ahora | Impacto |
| --- | --- | --- | --- |
| Prueba de integración | Esperaba un orden fijo de eventos. | Tolera el nuevo orden del dataset. | La suite del backend sigue siendo estable al ampliar datos. |
| Flujo E2E por rol | Cobertura parcial. | 21/21 comprobaciones PASS (admin, docente, docente2, voluntario y beneficiario). | Evidencia de funcionamiento de extremo a extremo. |

### Nota de versión

La app Android permanece en `1.10.2` (`versionCode 8`); `1.10.3` es la versión
del repositorio y de la documentación que acompaña el dataset demo.

---

## 1.10.2 — 2026-12-02 (datos locales con cuentas Cognito)

### Corregido

| Problema | Causa | Corrección |
| --- | --- | --- |
| Los paneles no mostraban datos tras el login Cognito. | Las cuentas reales no existían en el seed H2. | Se agregaron usuarios, proyecto, evento e inscripción en `data.sql`. |
| El backend no aceptaba las llamadas desde la web con `context-path /api`. | CORS cubría `/api/**` y no `/supabase/**`. | Se amplió a `/**`. |
| Android no relacionaba la cuenta Cognito con los perfiles demo de Room. | Los correos no coincidían. | Alias local: `docente@duocuc.cl` → `andres.morales@syncpass.cl`, etc. |

### Verificación

- Web local: 9 usuarios, 1 proyecto docente y 1 inscripción de beneficiario.
- Android: login `docente@duocuc.cl` muestra 2 proyectos y 3 eventos.
- Notificaciones, WorkManager y canal de sincronización siguen activos.

---

## 1.10.1 — 2026-12-02 (credenciales solo en local)

### Cambiado

| Cambio | Antes | Ahora | Impacto |
| --- | --- | --- | --- |
| Credenciales de demostración | Aparecían en documentos versionados. | Solo en `docs/comun/CREDENCIALES.md` local, incluido en `.gitignore`. | El repositorio no expone contraseñas. |
| Cuentas compartidas | `docs/comun/CUENTAS_DEMO.md` versionado. | Eliminado; se enlaza a la sección local de credenciales. | Menor superficie de exposición. |
| Prueba de Login | Usaba una contraseña real en el código. | Usa un valor ficticio de prueba. | La suite no depende de secretos. |

---

## 1.10.0 — 2026-12-02 (notificaciones y background)

### Agregado

| Cambio | Archivos | Motivo |
| --- | --- | --- |
| Canal y notificaciones de sincronización | `data/sync/SyncNotifications.kt` | Avisar pendiente, éxito o error sin abrir la app. |
| Permiso Android 13+ | `AndroidManifest.xml`, `MainActivity.kt` | Publicar notificaciones en versiones nuevas. |
| Reglas puras de reintento | `SyncPolicy`, `SyncPolicyTest` | Probar el reintento sin Android. |

### Cambiado

| Cambio | Antes | Ahora | Impacto |
| --- | --- | --- | --- |
| Reintento WorkManager | Solo si Supabase estaba configurado. | Si hay API Spring Boot **o** Supabase. | La cola reintenta con el backend propio. |
| Programación | Se agendaba al abrir `MainActivity`. | Se agenda en `SyncPassApplication`. | Sincronización desde el arranque de la app. |
| Mensaje del Dashboard | “Configura Supabase”. | “Configura la API o Supabase”. | Coherente con el backend compartido. |

---

## 1.9.0 — 2026-12-02 (EVA3)

### Agregado

| Cambio | Archivos | Motivo |
| --- | --- | --- |
| Contrato de autenticación | `data/auth/AuthRepository.kt` | Aislar la UI/ViewModel de Cognito. |
| Estado de Login | `ui/login/LoginUiState.kt` | Estado inmutable y único de la pantalla. |
| ViewModel de Login | `ui/login/LoginViewModel.kt` | Validación, carga y desafío de contraseña sin lógica en el Composable. |
| Pruebas de Login | `ui/login/LoginViewModelTest.kt` | Cubrir credenciales vacías, éxito, desafío y reset. |
| Plantilla de firma | `keystore.properties.example` | Documentar la configuración sin versionar secretos. |
| Configuración condicional de firma | `app/build.gradle.kts` | Generar AAB cuando exista keystore; no romper el build si falta. |

### Cambiado

| Cambio | Antes | Ahora | Impacto |
| --- | --- | --- | --- |
| Login | Estado en `remember` dentro de `LoginScreen`. | `LoginViewModel` + `LoginUiState` observados por la pantalla. | MVVM estricto y pruebas unitarias. |
| Sesión | `MainActivity` creaba `CognitoAuthManager`. | `AuthRepository` inyectado por Hilt. | Menor acoplamiento y restauración/cierre centralizados. |
| Versión | `1.8.1` (`versionCode 5`). | `1.9.0` (`versionCode 6`). | Se alinea con esta entrega. |

### Compatibilidad

- El login sigue usando AWS Cognito; no cambia el contrato ni las cuentas.
- No se agregan permisos ni dependencias de runtime.
- El keystore y `keystore.properties` quedan fuera de Git.
- El AAB de demostración es local; para Play se debe usar la clave definitiva.

---

## 2. `1.8.1` — 2026-11-30

### 2.1 Agregado

| Cambio | Archivos | Motivo |
| --- | --- | --- |
| Consultas `Flow` en Room | `data/local/SyncPassDao.kt` | Observar proyectos, eventos, inscripciones e inscritos sin recargar manualmente. |
| Flujos en el repositorio | `domain/repository/SyncPassRepository.kt`, `data/repository/DefaultSyncPassRepository.kt` | Exponer `observarProyectos`, `observarEventos`, `observarInscripciones` y `observarInscritosByEvento`. |
| ViewModels reactivos | `DocenteViewModel.kt`, `BeneficiarioViewModel.kt`, `VoluntarioViewModel.kt` | Cancelar y reiniciar colecciones al cambiar de contexto. |
| API Retrofit de PostgREST | `data/remote/SupabaseApi.kt` | Tipar las operaciones HTTP con `@Url` para consultas dinámicas. |
| Capa remota separada | `data/remote/SupabaseDataSource.kt` | El repositorio depende de una interfaz remota, no de un cliente concreto. |
| Interceptor de autenticación | `di/NetworkModule.kt` | Centralizar `apikey`/`Authorization` y construir Retrofit. |
| Repositorio falso y test de ViewModel | `FakeSyncPassRepository.kt`, `AdminViewModelTest.kt` | Probar estados sin Room ni Supabase. |

### 2.2 Cambiado

| Cambio | Antes | Ahora | Impacto |
| --- | --- | --- | --- |
| Red | `SupabaseClient` con OkHttp manual. | `SupabaseClient` sobre `SupabaseApi` (Retrofit). | Llamadas tipadas y errores PostgREST centralizados. |
| Repositorio | Dependía de `SupabaseClient`. | Depende de `SupabaseDataSource`. | Menor acoplamiento y posibilidad de doble de prueba. |
| Listas de la UI | Recarga manual después de cada acción. | Flujos de Room que emiten automáticamente. | Menos código de refresco y estado más consistente. |
| Pruebas | 72 casos de dominio. | 73 casos, incluido un ViewModel. | Primera cobertura de presentación. |
| Versión | `1.8.0` (`versionCode 4`). | `1.8.1` (`versionCode 5`). | Se alinea con este registro. |

### 2.3 Compatibilidad

- Room sigue en **versión 10**; solo se agregan consultas `Flow`, sin cambios de esquema.
- El contrato de Supabase/PostgREST no cambia.
- El modo local sigue siendo el camino principal; Retrofit solo se usa cuando hay credenciales.
- Se agrega `kotlinx-coroutines-test` 1.10.2 como dependencia de pruebas.

### 2.4 Archivos afectados

```text
app/src/main/java/cl/kcorp/syncpass/data/local/SyncPassDao.kt
app/src/main/java/cl/kcorp/syncpass/data/remote/SupabaseApi.kt              (nuevo)
app/src/main/java/cl/kcorp/syncpass/data/remote/SupabaseClient.kt
app/src/main/java/cl/kcorp/syncpass/data/remote/SupabaseDataSource.kt       (nuevo)
app/src/main/java/cl/kcorp/syncpass/data/repository/DefaultSyncPassRepository.kt
app/src/main/java/cl/kcorp/syncpass/di/NetworkModule.kt
app/src/main/java/cl/kcorp/syncpass/di/RepositoryModule.kt
app/src/main/java/cl/kcorp/syncpass/domain/repository/SyncPassRepository.kt
app/src/main/java/cl/kcorp/syncpass/ui/panels/DocenteViewModel.kt
app/src/main/java/cl/kcorp/syncpass/ui/panels/BeneficiarioViewModel.kt
app/src/main/java/cl/kcorp/syncpass/ui/panels/VoluntarioViewModel.kt
app/src/test/java/cl/kcorp/syncpass/FakeSyncPassRepository.kt               (nuevo)
app/src/test/java/cl/kcorp/syncpass/ui/panels/AdminViewModelTest.kt         (nuevo)
app/build.gradle.kts
gradle/libs.versions.toml
```

### 2.5 Verificación

- `./gradlew :app:compileDebugKotlin --offline` ✅
- `./gradlew :app:testDebugUnitTest --offline` ✅ 73 pruebas, 0 fallos
- `./gradlew :app:jacocoDebugUnitTestReport --offline` ✅ 82,6% instrucciones · 78,6% ramas · 94,1% líneas
- `./gradlew :app:assembleDebug --offline` ✅ APK `1.8.1`

---

## 3. `1.8.0` — 2026-11-30

### 3.1 Agregado

| Cambio | Archivos | Motivo |
| --- | --- | --- |
| Inyección de dependencias con Hilt | `SyncPassApplication.kt`, `di/DatabaseModule.kt`, `di/NetworkModule.kt`, `di/RepositoryModule.kt`, `build.gradle.kts`, `libs.versions.toml` | Eliminar el estado global y centralizar la construcción de Room, red y repositorio. |
| Repositorio como interfaz | `domain/repository/SyncPassRepository.kt` | Permitir dobles de prueba y desacoplar los ViewModels de la implementación. |
| Implementación inyectable | `data/repository/DefaultSyncPassRepository.kt` | Recibir `Context`, `SyncPassDatabase` y `SupabaseClient` por constructor. |
| Cliente Supabase inyectable | `data/remote/SupabaseClient.kt` | Recibir `OkHttpClient` desde `NetworkModule`. |
| Logging HTTP en debug | `di/NetworkModule.kt` | Ver peticiones sin exponer tokens en release. |
| Entry point para WorkManager | `data/sync/SyncWorker.kt` | Obtener el repositorio fuera del grafo de Compose. |

### 3.2 Cambiado

| Cambio | Antes | Ahora | Impacto |
| --- | --- | --- | --- |
| Repositorio | `object SyncPassRepository` con `init(context)`. | Interfaz + `DefaultSyncPassRepository` `@Singleton` inyectado. | Sin estado global; más fácil de testear. |
| Base Room | Singleton en `SyncPassDatabase.get(context)`. | Provista por `DatabaseModule`. | Una sola instancia administrada por Hilt. |
| ViewModels | `viewModel()` y llamadas estáticas al repositorio. | `@HiltViewModel` + `hiltViewModel()` + repositorio inyectado. | Dependencias explícitas. |
| Seed inicial | `MainActivity.onCreate` vía `SyncPassRepository.init`. | `SyncPassApplication.onCreate`. | El dataset existe antes de abrir el primer panel. |
| `SupabaseClient` | `object` con `OkHttpClient` interno. | Clase `@Singleton` con cliente inyectado. | Configuración de red centralizada. |
| Versión | `1.7.0` (`versionCode 3`). | `1.8.0` (`versionCode 4`). | Se alinea con este registro. |

### 3.3 Compatibilidad

- Room sigue en **versión 10**; no hay cambios de esquema.
- El contrato de Supabase/PostgREST no cambia.
- El comportamiento funcional y el dataset demo se mantienen.
- Se agregan Hilt 2.60.1, Hilt Navigation Compose 1.2.0, Navigation Compose 2.8.5 y OkHttp Logging Interceptor 4.12.0.
- `SyncWorker` sigue funcionando mediante un `@EntryPoint`.

### 3.4 Archivos afectados

```text
app/src/main/java/cl/kcorp/syncpass/SyncPassApplication.kt              (nuevo)
app/src/main/java/cl/kcorp/syncpass/domain/repository/SyncPassRepository.kt (nuevo)
app/src/main/java/cl/kcorp/syncpass/di/DatabaseModule.kt                (nuevo)
app/src/main/java/cl/kcorp/syncpass/di/NetworkModule.kt                 (nuevo)
app/src/main/java/cl/kcorp/syncpass/di/RepositoryModule.kt              (nuevo)
app/src/main/java/cl/kcorp/syncpass/data/repository/DefaultSyncPassRepository.kt
app/src/main/java/cl/kcorp/syncpass/data/remote/SupabaseClient.kt
app/src/main/java/cl/kcorp/syncpass/data/local/SyncPassDatabase.kt
app/src/main/java/cl/kcorp/syncpass/data/sync/SyncWorker.kt
app/src/main/java/cl/kcorp/syncpass/MainActivity.kt
app/src/main/java/cl/kcorp/syncpass/ui/dashboard/*.kt
app/src/main/java/cl/kcorp/syncpass/ui/panels/*.kt
app/src/main/AndroidManifest.xml
app/build.gradle.kts
build.gradle.kts
gradle/libs.versions.toml
```

### 3.5 Verificación

- `./gradlew :app:compileDebugKotlin --offline` ✅
- `./gradlew :app:testDebugUnitTest --offline` ✅ 72 pruebas, 0 fallos
- `./gradlew :app:jacocoDebugUnitTestReport --offline` ✅ 82,4% instrucciones · 78,6% ramas · 93,7% líneas
- `./gradlew :app:assembleDebug --offline` ✅ APK `1.8.0`
- Arranque en emulador con Hilt ✅

---

## 4. `1.7.0` — 2026-11-21

### 4.1 Agregado

| Cambio | Archivos | Motivo |
| --- | --- | --- |
| Modo oscuro con selector Automático/Claro/Oscuro | `ThemeMode.kt`, `ThemeModeSelector.kt`, `MainActivity.kt`, `Theme.kt` | Permitir que el usuario cambie la apariencia y respetar el tema del sistema. |
| Persistencia de la preferencia de tema | `ThemeMode.kt` (`ThemePreferences`) | Mantener la elección al cerrar y abrir la app. |
| Saludo personalizado en los cuatro paneles | `AdminPanel.kt`, `DocentePanel.kt`, `VoluntarioPanel.kt`, `BeneficiarioPanel.kt` | Mostrar “Hola, Nombre” según el perfil autenticado. |
| Aislamiento de proyectos por docente | `SyncPassDao.kt`, `SyncPassRepository.kt`, `DocenteViewModel.kt` | Cada docente ve solo sus proyectos y eventos; el administrador ve todo. |
| Filtro de eventos por voluntario | `SyncPassDao.kt`, `SyncPassRepository.kt`, `VoluntarioViewModel.kt` | Cada voluntario ve solo los eventos donde está asignado. |
| Dataset demo ampliado | `LocalSeed.kt` | 3 docentes, 4 proyectos (uno compartido por dos docentes), 12 eventos (7 pasados y 5 futuros), 14 beneficiarios y 105 inscripciones. |
| Perfiles “Rol - Nombre Apellido” y correos `@syncpass.cl` | `DemoAuth.kt`, `LocalSeed.kt`, `LoginScreen.kt` | Imagen corporativa y credenciales demo consistentes. |
| Estado “Asistió” y aviso del pase QR | `BeneficiarioPanel.kt` | Clarificar que el QR se obtiene al inscribirse y el voluntario lo escanea al acreditar. |
| Desglose por evento en el resumen del docente | `DocentePanel.kt` | Ver inscritos, asistencias y encuestas de cada evento, no solo el total del proyecto. |
| Métricas contrastantes por evento | `LocalSeed.kt` | 6 eventos pasados con asistencias/encuestas muy buenas y muy malas, y 3 futuros solo programados. |
| Proyecto compartido por dos docentes | `LocalSeed.kt` | Proyecto `104` con Andrés Morales y Paula Herrera como docentes responsables, para probar asignación múltiple y visibilidad compartida. |
| Herramienta de grabación automática | `tools/demo_80s.py`, `docs/DEMO_AUTOMATICA.md` | Graba dos segmentos verticales, crea proyecto/evento, inscribe al beneficiario y une el MP4 sin mostrar el login ni el acceso demo. |
| Bloques diferenciados en el resumen docente | `Common.kt`, `DocentePanel.kt` | Distinguir “Próximo evento”, “Proyectos activos” y “Eventos del proyecto” con color, borde y fondo tenue. |
| Sincronización compacta | `SyncStatusButton.kt`, `DashboardScreen.kt` | Reemplazar la fila de texto por un icono con contador de pendientes y mensaje al presionar. |
| Barras del sistema acordes al tema | `MainActivity.kt` | Evitar barras claras en modo oscuro. |

### 4.2 Cambiado

| Cambio | Antes | Ahora | Impacto |
| --- | --- | --- | --- |
| Visibilidad de proyectos | Si un docente no tenía proyectos, veía todo el catálogo local. | Ve solo los proyectos donde es coordinador o responsable docente. | Se separan las actividades por docente. |
| Visibilidad de eventos de voluntarios | Todos los voluntarios veían todos los eventos. | Solo los eventos donde están asignados. | Coincide con la asignación mostrada al docente. |
| Seed local | 1 docente, 2 proyectos y 3 eventos. | 3 docentes, 4 proyectos, 12 eventos y 105 inscripciones. | Más datos para informes y demostraciones. |
| Nombres demo | “Docente Demo”, “Voluntario Demo”, etc. | “Andrés Morales”, “Matías Contreras”, etc. | Perfiles realistas y ordenados. |
| Correos demo | `@demo.cl`, `@duocuc.cl`, Gmail. | `nombre.apellido@syncpass.cl` en todos los perfiles. | Credenciales uniformes y corporativas. |
| Tema de la app | Solo seguía el tema del sistema. | Automático, Claro u Oscuro, persistido. | El usuario controla la apariencia. |
| Resumen del docente | Totales agregados y “Actividad reciente” limitada a 4 eventos. | Proyecto actual + tarjeta **Eventos del proyecto** con todos los eventos y su detalle. | Se entiende cuántos inscritos tiene cada evento aunque haya 3, 4 o más. |
| Estado de sincronización | Fila permanente “SINCRONIZACIÓN / Sin registros pendientes / Sincronizar ahora”. | Icono **⟳** con contador de pendientes; el mensaje y la acción aparecen en un menú. | Se libera espacio vertical sin perder información. |
| Avisos de modo local | Banner persistente “Modo local/demo activo” en dashboard y paneles. | Se eliminaron; el estado local solo se explica dentro del menú de sincronización. | Pantalla más limpia y enfocada en el contenido. |
| Coherencia temporal | No había distinción entre eventos pasados y futuros. | Los pasados quedan `FINALIZADO` con asistencias/encuestas; los futuros, `PROGRAMADO` sin registros. No se permite inscribirse a eventos pasados y el pase QR solo muestra eventos próximos. | Los datos sirven para tomar decisiones y las fechas cuadran con los registros. |
| Acceso rápido al cerrar sesión | Quedaba seleccionado el último rol usado; por defecto, Voluntario. | Siempre inicia en **Administrador**. | Evita confusiones al volver al login y deja el perfil principal a la vista. |
| Versión | `1.6.0` (`versionCode 2`). | `1.7.0` (`versionCode 3`). | Se alinea con este registro. |

### 4.3 Corregido

- El panel del docente mostraba proyectos de otros docentes cuando no tenía asignaciones.
- Los voluntarios veían eventos de otros voluntarios.
- La preferencia de tema se perdía al reiniciar la app.
- La barra de navegación del sistema quedaba clara en modo oscuro.
- El botón de QR del beneficiario no explicaba cuándo debía mostrarse.

### 4.4 Compatibilidad

- Room sube a la versión `10`; al ser una demo se aplica migración destructiva y el seed se regenera.
- Las credenciales demo cambian; si había una sesión demo guardada, hay que volver a entrar con el nuevo correo.
- El contrato remoto de Supabase no cambia: el filtrado por responsable se resuelve en la capa local.
- El modo oscuro no agrega dependencias: usa `SharedPreferences`.

### 4.5 Verificación

| Comando / prueba | Resultado |
| --- | --- |
| `./gradlew :app:assembleDebug` | ✅ Compila |
| Emulador Pixel 4 / Android 17 | ✅ Modo oscuro, selector y persistencia |
| Login demo por rol | ✅ Docente, voluntario, beneficiario y administrador con saludo propio |
| Aislamiento de datos | ✅ Cada docente ve su proyecto; el administrador ve los 3 |
| QR del beneficiario | ✅ Se habilita al inscribirse; el voluntario lo escanea para acreditar |
| Desglose por evento | ✅ El resumen muestra proyecto actual, inscritos/asistencias/encuestas por evento |
| Métricas contrastantes | ✅ Eventos con 92% y 3.7/4 vs. 20% y 1.5/4 |
| Coherencia de fechas | ✅ Futuros sin asistencias; pasados con registros completos |
| Proyecto con dos docentes | ✅ Visible para ambos; la tarjeta muestra “Docentes a cargo: Andrés Morales, Paula Herrera” |
| Video demo | ✅ MP4 720×1280 H.264, ~90 s, sin acceso demo |
| Acceso rápido tras logout | ✅ La fila de roles vuelve a Administrador |
| Bloques distinguibles | ✅ Próximo evento (rojo), proyectos activos (azul) y eventos (verde), en claro y oscuro |
| Icono de sincronización | ✅ Muestra pendientes y el mensaje al presionar |
| Avisos locales retirados | ✅ Sin banner persistente en dashboard ni paneles |

### 4.6 Archivos afectados

`AdminPanel.kt`, `BeneficiarioPanel.kt`, `BeneficiarioViewModel.kt`, `Common.kt`, `DashboardScreen.kt`, `DemoAuth.kt`, `DocentePanel.kt`, `DocenteViewModel.kt`, `LocalSeed.kt`, `LoginScreen.kt`, `MainActivity.kt`, `SyncPassDao.kt`, `SyncPassDatabase.kt`, `SyncPassRepository.kt`, `SyncStatusButton.kt`, `Theme.kt`, `ThemeMode.kt`, `ThemeModeSelector.kt`, `VoluntarioPanel.kt`, `VoluntarioViewModel.kt` y documentación.

### 4.7 Actualización documental — 2026-11-30

| Cambio | Detalle |
| --- | --- |
| Proyecto hermano web | Se documenta la app local Django 5.2 + Tailwind (`SyncPass-Web` `0.3.0`) separada del prototipo HTML estático. |
| Métricas | 46 archivos Kotlin principales, 12.071 líneas y 14 documentos en `docs/`. |
| Dataset | 22 usuarios, 4 proyectos, 12 eventos y 105 inscripciones. |
| Room | Versión vigente `10`, alineada con `SyncPassDatabase.kt`. |
| Video demo | El MP4 no se versiona; se regenera con `tools/demo_80s.py` cuando se necesite. |

---

## 5. `1.6.0` — 2026-11-17

### 5.1 Agregado

| Cambio | Archivos | Motivo |
| --- | --- | --- |
| Configuración GPS posterior al alta | `DocentePanel.kt`, `UbicacionEventoDialog.kt` | Georreferenciar un evento sin pedir coordenadas al crearlo. |
| Lectura de la ubicación actual como punto del evento | `UbicacionEventoDialog.kt`, `LocationProvider` | Obtener las coordenadas sin que el docente las conozca ni las escriba. |
| Pegado de enlaces de Google Maps o pares `lat, lng` | `UbicacionEvento.kt` (`CoordenadasParser`) | Alternativa cuando no se está en el recinto. |
| Aviso de precisión y radio recomendado | `UbicacionEvento.kt` (`UbicacionEventoValidator`) | Evitar puntos de referencia imprecisos que rechacen asistencias reales. |
| Estado GPS visible en la tarjeta del evento | `DocentePanel.kt` | Saber de un vistazo si el evento valida presencia. |
| Botón “Quitar ubicación GPS” | `UbicacionEventoDialog.kt` | Volver a `SIN_VALIDACION` sin borrar el evento. |
| 25 pruebas nuevas | `UbicacionEventoTest.kt`, `UbicacionesChileTest.kt` | Cubrir parseo, validación y catálogo territorial. |

### 5.2 Cambiado

| Cambio | Antes | Ahora | Impacto |
| --- | --- | --- | --- |
| Coordenadas del evento | Solo las traía el seed o se perdían al crear. | Se configuran o quitan desde la tarjeta del evento. | Los eventos creados pueden pasar a validación GPS real. |
| Alta de evento | No pedía coordenadas (desde `1.2.0`). | **Sigue sin pedirlas**; el guardado tampoco las exige. | No se agrega fricción ni obligación de estar en el recinto. |
| Radio de validación | Se elegía solo en el formulario de alta/edición. | También se puede ajustar al configurar el GPS. | Se puede corregir el radio según la precisión de la captura. |
| Persistencia de coordenadas | `updateEvento` reescribía todo el evento. | `updateEventoUbicacion` cambia solo latitud, longitud y radio. | No revalida fechas, cupos ni responsables. |
| Versión de la app | `1.0` (`versionCode 1`). | `1.6.0` (`versionCode 2`). | Se alinea con la numeración documentada. |
| Pruebas unitarias | 46. | 72. | Se agregan 22 de GPS y 4 del catálogo de regiones. |

### 5.3 Flujo de configuración GPS

1. El docente abre **Eventos** y presiona **“Configurar ubicación GPS”** en la tarjeta.
2. Elige uno de los caminos:
   - **“Usar mi ubicación actual”**: la app pide permiso si hace falta y muestra latitud, longitud y precisión.
   - **Pegar enlace o coordenadas**: interpreta enlaces de Google Maps y pares `latitud, longitud`.
3. Revisa el aviso de precisión; puede subir el radio a 20/40/60/80/100 m.
4. Guarda con **“Guardar ubicación”** o deja el evento sin GPS con **“Guardar sin GPS”**.
5. La tarjeta muestra el punto y el radio; el voluntario ya puede validar presencia al escanear.

> El alta del evento no cambia: se sigue creando sin coordenadas y las asistencias quedan `SIN_VALIDACION` hasta que se configure el punto.

### 5.4 Compatibilidad

| Aspecto | Estado |
| --- | --- |
| Base Room | **Versión 5, sin cambios.** `latitud`, `longitud` y `radioValidacionMetros` ya existían. |
| Contrato remoto | **Sin cambios de esquema.** Se actualizan `latitud`, `longitud` y `radio_validacion_metros` con *best-effort*. |
| Eventos existentes | Conservan sus coordenadas actuales; el seed mantiene el evento `202` georreferenciado. |
| QR y validación GPS | **Sin cambios** en la regla de distancia; el punto de referencia ahora es configurable. |
| Offline-first | **Reforzado.** La configuración se guarda primero en Room; si Supabase falla, no se pierde. |
| Login, roles y responsables | **Sin cambios.** |
| minSdk / targetSdk | 24 / 37, sin cambios. |

### 5.5 Archivos afectados

```text
app/src/main/java/cl/kcorp/syncpass/data/model/UbicacionEvento.kt              (nuevo)
app/src/main/java/cl/kcorp/syncpass/ui/components/UbicacionEventoDialog.kt      (nuevo)
app/src/main/java/cl/kcorp/syncpass/data/repository/SyncPassRepository.kt
app/src/main/java/cl/kcorp/syncpass/ui/panels/DocentePanel.kt
app/src/main/java/cl/kcorp/syncpass/ui/panels/DocenteViewModel.kt
app/src/test/java/cl/kcorp/syncpass/data/model/UbicacionEventoTest.kt          (nuevo)
app/src/test/java/cl/kcorp/syncpass/data/model/UbicacionesChileTest.kt         (nuevo)
app/build.gradle.kts
```

### 5.6 Verificación

- `./gradlew :app:testDebugUnitTest --offline` ✅ 72 pruebas, 0 fallos
- `./gradlew :app:jacocoDebugUnitTestReport --offline` ✅ 82,7% instrucciones · 79,3% ramas · 94,1% líneas
- `./gradlew :app:assembleDebug --offline` ✅ APK ~37 MB

---

## 6. `1.5.0` — 2026-11-16

### 6.1 Agregado

| Cambio | Archivos | Motivo |
| --- | --- | --- |
| Selector de rol y perfil en el acceso demo | `DemoAuth.kt`, `LoginScreen.kt`, `MainActivity.kt` | Entrar con distintos docentes, voluntarios o beneficiarios sin depender de Cognito. |
| Catálogo ampliado de perfiles demo | `DemoAuth.kt`, `DemoAuthTest.kt` | Al menos dos perfiles por rol, incluidos varios voluntarios. |
| Responsables múltiples para proyectos y eventos | `Models.kt`, `Entities.kt`, `SyncPassRepository.kt` | Asignar docentes y voluntarios, agregando o quitando personas con el tiempo. |
| Tabla genérica `responsable_cache` | `Entities.kt`, `SyncPassDao.kt` | Reemplaza la relación solo-docentes por responsables con rol. |
| Historial de responsables | `ResponsableHistorialEntity`, `SyncPassDao.kt`, `SyncPassRepository.kt` | Registrar altas y bajas de responsables con fecha y actor. |
| Selectores de voluntarios en proyectos y eventos | `DocentePanel.kt` | Asignar voluntarios a proyectos y actividades. |
| Diálogo “Historial de responsables” | `DocentePanel.kt` | Consultar los cambios de cada proyecto o evento. |
| Pruebas de cambios de responsables | `ResponsablesTest.kt` | Verificar altas, bajas y cambios de rol. |

### 6.2 Cambiado

| Cambio | Antes | Ahora | Impacto |
| --- | --- | --- | --- |
| Acceso demo | Un botón fijo por rol. | Se elige un rol y luego un perfil ficticio. | Permite probar varios docentes/voluntarios/beneficiarios. |
| Proyecto | Solo docentes a cargo. | Docentes **y** voluntarios a cargo. | Se pueden agregar o quitar responsables. |
| Evento | Sin responsables asignados. | Lista de docentes y voluntarios responsables. | Cada evento puede tener un equipo distinto. |
| Persistencia de responsables | Tabla `proyecto_docente`. | Tabla `responsable_cache` para proyectos y eventos. | Unifica docentes y voluntarios. |
| Tarjetas de proyecto/evento | Mostraban solo docentes del proyecto. | Muestran responsables actuales y acceso al historial. | Trazabilidad visible. |
| Eliminación de usuario | Solo borraba al usuario. | También retira sus asignaciones actuales. | Evita responsables huérfanos. |
| Base Room | Versión 4. | Versión 5 con migración destructiva. | Nuevas tablas de responsables e historial. |
| Pruebas unitarias | 42. | 46. | Nuevas pruebas de perfiles demo y cambios de responsables. |

### 6.3 Historial y responsables

- Cada proyecto y evento guarda una lista de responsables con su rol (`DOCENTE` o `VOLUNTARIO`).
- El historial registra `AGREGADO` y `ELIMINADO` con nombre, rol, fecha y quién realizó el cambio.
- Un cambio de rol se registra como una baja y un alta.
- La verificación se hace contra las tablas locales `responsable_cache` y `responsable_historial`.
- La gestión de perfiles de usuario sigue en **Administrador → Usuarios**; desde ahí se agregan, editan o eliminan docentes, voluntarios y beneficiarios.

### 6.4 Compatibilidad

| Aspecto | Estado |
| --- | --- |
| Base Room | **Versión 5.** Migración destructiva: se reconstruye la caché y se reejecuta el seed. |
| Datos remotos | **Modo de pruebas local.** Supabase está offline por ahora. El CRUD, las validaciones, los responsables y el historial se prueban en Room; la sincronización con el modelo de Supabase se hará en una fase posterior. |
| Proyectos y eventos existentes | Se recrean desde el seed o se cargan del backend; la asignación local se reconstruye desde el historial local. |
| QR y validación GPS | **Sin cambios.** |
| Login Cognito | **Sin cambios.** El acceso demo solo aparece sin Supabase configurado. |
| minSdk / targetSdk | 24 / 37, sin cambios. |

### 6.5 Archivos afectados

```text
app/src/main/java/cl/kcorp/syncpass/MainActivity.kt
app/src/main/java/cl/kcorp/syncpass/data/auth/DemoAuth.kt
app/src/main/java/cl/kcorp/syncpass/data/local/Entities.kt
app/src/main/java/cl/kcorp/syncpass/data/local/SyncPassDao.kt
app/src/main/java/cl/kcorp/syncpass/data/local/SyncPassDatabase.kt
app/src/main/java/cl/kcorp/syncpass/data/local/LocalSeed.kt
app/src/main/java/cl/kcorp/syncpass/data/model/Models.kt
app/src/main/java/cl/kcorp/syncpass/data/model/Responsables.kt                 (nuevo)
app/src/main/java/cl/kcorp/syncpass/data/repository/SyncPassRepository.kt
app/src/main/java/cl/kcorp/syncpass/ui/login/LoginScreen.kt
app/src/main/java/cl/kcorp/syncpass/ui/panels/DocentePanel.kt
app/src/main/java/cl/kcorp/syncpass/ui/panels/DocenteViewModel.kt
app/src/test/java/cl/kcorp/syncpass/data/auth/DemoAuthTest.kt
app/src/test/java/cl/kcorp/syncpass/data/model/ResponsablesTest.kt             (nuevo)
```

### 6.6 Verificación

- `./gradlew :app:compileDebugKotlin` ✅
- `./gradlew :app:testDebugUnitTest` ✅ 46 pruebas, 0 fallos

---

## 7. `1.4.0` — 2026-11-16

### 7.1 Agregado

| Cambio | Archivos | Motivo |
| --- | --- | --- |
| Navegación directa desde “Ver eventos” a la pestaña Eventos | `ui/panels/DocentePanel.kt` | Evitar que el docente tenga que cambiar de pestaña manualmente. |
| Conteo de eventos por proyecto | `ui/panels/DocenteViewModel.kt` | Saber si un proyecto tiene actividades antes de abrirlo. |
| Aviso de proyecto sin eventos | `DocentePanel.kt` | Indicar “Aún no tiene eventos creados.” en la tarjeta del proyecto. |

### 7.2 Cambiado

| Cambio | Antes | Ahora | Impacto |
| --- | --- | --- | --- |
| Botón “Ver eventos” | Solo seleccionaba el proyecto. | Selecciona el proyecto y cambia a la pestaña **Eventos**. | Un toque lleva a los eventos correctos. |
| Tarjeta de proyecto | No mostraba si tenía actividades. | Muestra “N eventos creados” o “Aún no tiene eventos creados.”. | El docente sabe qué esperar antes de entrar. |
| Estado vacío de Eventos | “Este proyecto aún no tiene eventos.” | Incluye el nombre del proyecto seleccionado. | Mensaje más claro. |
| Estado del ViewModel | No tenía conteo por proyecto. | `eventosPorProyecto` se carga al iniciar y se actualiza al crear/eliminar eventos; `eventosLoading` evita mostrar “sin eventos” mientras carga. | La tarjeta y la pestaña quedan sincronizadas con los cambios. |

### 7.3 Compatibilidad

| Aspecto | Estado |
| --- | --- |
| Base Room | **Versión 4, sin cambios.** |
| Contrato remoto | **Sin cambios.** |
| Datos existentes | **Sin migración.** El conteo se calcula en memoria. |
| Pestañas y filtros | **Conservados.** El filtro por proyecto sigue siendo el mismo. |

### 7.4 Archivos afectados

```text
app/src/main/java/cl/kcorp/syncpass/ui/panels/DocentePanel.kt
app/src/main/java/cl/kcorp/syncpass/ui/panels/DocenteViewModel.kt
```

### 7.5 Verificación

- `./gradlew :app:compileDebugKotlin` ✅
- `./gradlew :app:testDebugUnitTest` ✅ 42 pruebas, 0 fallos

---

## 8. `1.3.0` — 2026-11-16

### 8.1 Agregado

| Cambio | Archivos | Motivo |
| --- | --- | --- |
| Validación del evento dentro del período del proyecto | `data/model/FechaValidator.kt` | Evitar programar actividades antes del inicio o después del término del proyecto. |
| Mensaje con el período permitido en el formulario | `ui/panels/DocentePanel.kt` | Mostrar al docente el rango válido antes de guardar. |
| Bloqueo del guardado fuera de rango en alta y edición | `DocentePanel.kt` | Impedir el error desde la interfaz. |
| Validación de respaldo en el repositorio | `SyncPassRepository.kt` | Proteger también las llamadas que no pasan por la UI. |
| Pruebas de período | `FechaValidatorTest.kt` | Cubrir antes, después, primer día y último día. |

### 8.2 Cambiado

| Cambio | Antes | Ahora | Impacto |
| --- | --- | --- | --- |
| Validación de fechas de evento | Solo se exigía término ≥ inicio. | Además, el evento debe quedar dentro del período del proyecto. | No se pueden programar eventos fuera del proyecto. |
| Diálogo de edición de evento | Recibía solo el nombre del proyecto. | Recibe el proyecto completo para conocer sus fechas. | Misma validación al editar. |
| Formulario de evento | No mostraba el período del proyecto. | Muestra “Período del proyecto: …” y el error si el evento se sale. | El usuario entiende por qué no puede guardar. |

### 8.3 Regla aplicada

- El evento debe comenzar en la fecha de inicio del proyecto o después.
- El evento debe terminar en la fecha de término del proyecto o antes.
- Como el proyecto usa solo fecha, el **último día completo** es válido (se admite cualquier hora de ese día).
- La validación se aplica en la UI (botón deshabilitado + mensaje) y en el repositorio (rechazo de la operación).

### 8.4 Compatibilidad

| Aspecto | Estado |
| --- | --- |
| Eventos existentes | **Sin migración de datos.** Se mantienen; la regla se aplica al crear o editar. |
| Base Room | **Versión 4, sin cambios.** |
| Contrato remoto | **Sin cambios.** |
| Formato de fechas | **Sin cambios:** proyecto `yyyy-MM-dd`, evento `yyyy-MM-ddTHH:mm`. |
| QR y validación GPS | **Sin cambios.** |
| minSdk / targetSdk | 24 / 37, sin cambios. |

### 8.5 Archivos afectados

```text
app/src/main/java/cl/kcorp/syncpass/data/model/FechaValidator.kt
app/src/main/java/cl/kcorp/syncpass/data/repository/SyncPassRepository.kt
app/src/main/java/cl/kcorp/syncpass/ui/panels/DocentePanel.kt
app/src/test/java/cl/kcorp/syncpass/data/model/FechaValidatorTest.kt
```

### 8.6 Verificación

- `./gradlew :app:compileDebugKotlin` ✅
- `./gradlew :app:testDebugUnitTest` ✅ 42 pruebas, 0 fallos
- `FechaValidatorTest` ✅ 12 casos (5 nuevos de período de proyecto)

---

## 9. `1.2.0` — 2026-11-16

### 9.1 Agregado

| Cambio | Archivos | Motivo |
| --- | --- | --- |
| Región y comuna del evento | `data/model/UbicacionesChile.kt` (nuevo), `Models.kt`, `Entities.kt`, `Mappers.kt` | Ubicar el recinto con listas cerradas y evitar errores de escritura. |
| Selector dependiente región → comuna | `ui/components/Selectors.kt`, `DocentePanel.kt` | Al elegir región se cargan solo sus comunas. |
| Selector cerrado de radio de validación | `ui/components/Selectors.kt`, `LocationValidator.kt` | Restringir el radio a 20, 40, 60, 80 o 100 m. |
| Normalización del radio | `LocationValidator.kt`, `SyncPassRepository.kt` | Ajustar valores antiguos o inválidos al valor permitido más cercano. |
| Pruebas de radio | `LocationValidatorTest.kt` | Verificar la normalización y la validación con radio ajustado. |
| Región/comuna en tarjetas de evento | `DocentePanel.kt`, `VoluntarioPanel.kt` | Mostrar la ubicación legible del recinto. |

### 9.2 Cambiado

| Cambio | Antes | Ahora | Impacto |
| --- | --- | --- | --- |
| Formulario de evento | Latitud, longitud y botón “Usar mi ubicación actual”. | Región, comuna y radio cerrado; sin campos GPS. | Crear un evento no exige estar físicamente en el recinto. |
| Radio de validación | Texto libre con cualquier número entero. | Solo `20`, `40`, `60`, `80` o `100` m. | No se pueden ingresar valores fuera del catálogo. |
| Evento con GPS del seed | Radio 120 m. | Radio 100 m. | Coincide con el catálogo permitido. |
| Base Room | Versión 3. | Versión 4 con migración destructiva. | La caché se reconstruye y el seed se reejecuta. |
| Tarjetas de evento | Mostraban solo recinto y dirección. | Además muestran comuna y región cuando existen. | Ubicación más clara para docente y voluntario. |
| Edición de evento | Permitía cambiar coordenadas y usar GPS. | Conserva las coordenadas existentes y solo permite cambiar región/comuna/radio. | No se pierden eventos ya georreferenciados. |

### 9.3 Retirado

- Campos **Latitud** y **Longitud** del formulario de creación y del diálogo de edición.
- Botón **“Usar mi ubicación actual”** y el composable `LocationCaptureButton`.
- Conversión manual de coordenadas (`toCoordinate`) y sus imports asociados.

### 9.4 Compatibilidad

| Aspecto | Estado |
| --- | --- |
| Eventos existentes con coordenadas | **Conservadas.** Al editar se mantienen latitud/longitud y la validación GPS sigue activa. |
| Eventos nuevos | **Sin coordenadas.** La asistencia se registra como `SIN_VALIDACION` hasta configurar GPS más adelante. |
| Contrato remoto | **Conservado.** `region` y `comuna` se envían *best-effort*; si el esquema no las tiene, se reintenta sin ellas. |
| Radio remoto/local | **Normalizado** antes de guardar. |
| Base Room | **Versión 4.** Migración destructiva: se pierde la caché local y se reejecuta el seed. |
| QR y validación GPS | **Sin cambios** en el escáner del voluntario. |
| minSdk / targetSdk | 24 / 37, sin cambios. |

### 9.5 Archivos afectados

```text
app/src/main/java/cl/kcorp/syncpass/data/model/Models.kt
app/src/main/java/cl/kcorp/syncpass/data/model/UbicacionesChile.kt            (nuevo)
app/src/main/java/cl/kcorp/syncpass/data/local/Entities.kt
app/src/main/java/cl/kcorp/syncpass/data/local/Mappers.kt
app/src/main/java/cl/kcorp/syncpass/data/local/LocalSeed.kt
app/src/main/java/cl/kcorp/syncpass/data/local/SyncPassDatabase.kt
app/src/main/java/cl/kcorp/syncpass/data/location/LocationValidator.kt
app/src/main/java/cl/kcorp/syncpass/data/repository/SyncPassRepository.kt
app/src/main/java/cl/kcorp/syncpass/ui/components/Selectors.kt
app/src/main/java/cl/kcorp/syncpass/ui/panels/DocentePanel.kt
app/src/main/java/cl/kcorp/syncpass/ui/panels/DocenteViewModel.kt
app/src/main/java/cl/kcorp/syncpass/ui/panels/VoluntarioPanel.kt
app/src/test/java/cl/kcorp/syncpass/data/location/LocationValidatorTest.kt
```

### 9.6 Verificación

- `./gradlew :app:compileDebugKotlin` ✅
- `./gradlew :app:testDebugUnitTest` ✅ 37 pruebas, 0 fallos
- `LocationValidatorTest` ✅ 12 casos (incluye 2 nuevos de normalización de radio)

---

## 10. `1.1.0` — 2026-11-16

### 10.1 Agregado

| Cambio | Archivos | Motivo |
| --- | --- | --- |
| Selectores de fecha y hora con Material 3 | `ui/components/DateTimeFields.kt` | Evitar fechas mal escritas y formatos inconsistentes. |
| Selector de proyecto en el formulario de eventos | `ui/components/Selectors.kt`, `ui/panels/DocentePanel.kt` | Hacer explícita la relación proyecto-evento sin salir de la pestaña. |
| Asignación de uno o varios docentes por proyecto | `proyecto_docente` (Room), `DocentesMultiSelect` | Cumplir la responsabilidad docente sobre proyectos y actividades. |
| Reloj en vivo en el dashboard | `ui/components/DateTimeFields.kt`, `ui/dashboard/DashboardScreen.kt` | Mostrar la fecha y hora actuales de la app. |
| Auditoría de creación y asistencia | `Models.kt`, `Entities.kt`, `Mappers.kt`, repositorio | Saber quién creó cada proyecto/evento y quién acreditó cada asistencia, con fecha y hora. |
| Validación de rango de fechas | `data/model/FechaValidator.kt` | Impedir que el término quede antes del inicio. |
| Pruebas de fechas y formatos | `FechaValidatorTest`, `DateTimeUtilsTest` | Evidencia de la nueva lógica pura. |

### 10.2 Cambiado

| Cambio | Antes | Ahora | Impacto |
| --- | --- | --- | --- |
| Formularios de proyecto | Fechas en texto `AAAA-MM-DD`. | Selector de calendario y validación de rango. | No se puede escribir una fecha inválida. |
| Formularios de evento | Fechas y horas en texto `AAAA-MM-DDTHH:mm`. | Calendario + reloj, con validación de rango. | Menos errores de digitación. |
| Creación de eventos | Requería seleccionar el proyecto en otra pestaña. | Selector de proyecto dentro de la pestaña y del formulario. | Flujo más simple y comprensible. |
| Proyecto | Un `idCoordinador`. | `idCoordinador` + docentes N:M en `proyecto_docente`. | Se puede asignar uno o varios docentes. |
| Asistencia | Solo `estadoValidacion`. | Además `registradoPor` y `fechaMarcacion`. | Trazabilidad de la acreditación. |
| Base Room | Versión 2. | Versión 3 con migración destructiva. | La caché se reconstruye y el seed se reejecuta. |

### 10.3 Corregido

- **Fechas de término anteriores al inicio:** ahora se bloquea el guardado con un mensaje claro.
- **Eventos sin proyecto explícito:** el formulario siempre muestra y permite elegir el proyecto.
- **Proyectos sin docente a cargo:** el alta exige al menos un docente (el creador se preselecciona).
- **Asistencias sin responsable:** se guarda quién las registró y cuándo.
- **Reloj ausente:** el dashboard muestra fecha y hora actualizadas cada segundo.

### 10.4 Compatibilidad

| Aspecto | Estado |
| --- | --- |
| Modo remoto con Supabase | **Conservado.** Las columnas nuevas se envían best-effort; si no existen, se reintenta sin ellas. |
| Login Cognito y acceso demo | **Conservado.** |
| Eventos sin coordenadas | **Conservado.** Se registran como `SIN_VALIDACION`. |
| Base Room | **Versión 3.** Migración destructiva: se pierde la caché local y se reejecuta el seed. |
| Formato de fechas | **Sin cambios en el contrato:** `yyyy-MM-dd` y `yyyy-MM-ddTHH:mm`. |
| minSdk / targetSdk | 24 / 37, sin cambios. |

### 10.5 Archivos afectados

```text
app/src/main/java/cl/kcorp/syncpass/data/model/Models.kt
app/src/main/java/cl/kcorp/syncpass/data/model/FechaValidator.kt              (nuevo)
app/src/main/java/cl/kcorp/syncpass/data/local/Entities.kt
app/src/main/java/cl/kcorp/syncpass/data/local/Mappers.kt
app/src/main/java/cl/kcorp/syncpass/data/local/SyncPassDao.kt
app/src/main/java/cl/kcorp/syncpass/data/local/SyncPassDatabase.kt
app/src/main/java/cl/kcorp/syncpass/data/local/LocalSeed.kt
app/src/main/java/cl/kcorp/syncpass/data/repository/SyncPassRepository.kt
app/src/main/java/cl/kcorp/syncpass/ui/components/DateTimeUtils.kt           (nuevo)
app/src/main/java/cl/kcorp/syncpass/ui/components/DateTimeFields.kt          (nuevo)
app/src/main/java/cl/kcorp/syncpass/ui/components/Selectors.kt               (nuevo)
app/src/main/java/cl/kcorp/syncpass/ui/dashboard/DashboardScreen.kt
app/src/main/java/cl/kcorp/syncpass/ui/panels/DocentePanel.kt
app/src/main/java/cl/kcorp/syncpass/ui/panels/DocenteViewModel.kt
app/src/main/java/cl/kcorp/syncpass/ui/panels/VoluntarioPanel.kt
app/src/main/java/cl/kcorp/syncpass/ui/panels/VoluntarioViewModel.kt
app/src/main/java/cl/kcorp/syncpass/ui/panels/BeneficiarioPanel.kt
app/build.gradle.kts
app/src/test/java/cl/kcorp/syncpass/data/model/FechaValidatorTest.kt         (nuevo)
app/src/test/java/cl/kcorp/syncpass/ui/components/DateTimeUtilsTest.kt       (nuevo)
app/src/test/java/cl/kcorp/syncpass/data/local/MappersTest.kt
```

### 10.6 Verificación

- `./gradlew :app:compileDebugKotlin --offline` ✅
- `./gradlew :app:testDebugUnitTest --offline` ✅ 35 pruebas
- `./gradlew :app:jacocoDebugUnitTestReport --offline` ✅ 71,9% instrucciones
- `./gradlew :app:assembleDebug --offline` ✅

---

## 11. `1.0.0-demo` — 2026-11-15

### 11.1 Agregado

| Cambio | Archivos | Motivo |
| --- | --- | --- |
| Dataset ficticio de demostración | `data/local/LocalSeed.kt` | Permitir la demo sin Supabase/EC2. |
| Consultas locales de usuarios, roles, proyectos, eventos, inscripciones y métricas | `data/local/SyncPassDao.kt` | Soportar todos los paneles en modo local. |
| Fallbacks locales en el repositorio | `data/repository/SyncPassRepository.kt` | Evitar pantallas vacías cuando el backend no responde. |
| Métricas locales desde Room | `data/repository/SyncPassRepository.kt` | Informes operativos sin backend. |
| Snapshot de ubicación independiente de Android | `data/location/LocationValidator.kt` | Testear GPS en JVM. |
| Validador Haversine con radio, tolerancia y estados | `data/location/LocationValidator.kt` | Verificar presencia física real. |
| Proveedor GPS con precisión y antigüedad | `data/location/LocationProvider.kt` | Decidir con datos confiables. |
| Tarjeta de estado GPS en el escáner | `ui/panels/VoluntarioPanel.kt` | Mostrar distancia, precisión y motivo del bloqueo. |
| Captura de coordenadas del evento | `ui/panels/DocentePanel.kt` | Evitar ingreso manual de latitud/longitud. |
| Sincronización manual con contador y mensaje | `ui/dashboard/DashboardViewModel.kt`, `DashboardScreen.kt` | Cumplir el requisito de sincronización explícita. |
| Acceso demo por rol | `data/auth/DemoAuth.kt`, `ui/login/LoginScreen.kt`, `MainActivity.kt` | Entrar a cada panel sin Cognito. |
| Payload de asistencia con `estado_validacion` | `data/repository/SyncPassRepository.kt` | Persistir si hubo validación GPS. |
| Pruebas de dominio | `app/src/test/**` | Evidencia de calidad. |
| JaCoCo y tarea de reporte | `app/build.gradle.kts` | Medir cobertura ≥ 30%. |
| Documentación completa | `docs/**` | C4, alcance, requisitos, mockups y bitácora. |

### 11.2 Cambiado

| Cambio | Antes | Ahora | Impacto |
| --- | --- | --- | --- |
| Firma de `registrarAsistencia` | `(id, lat?, lng?)` | `(id, lat?, lng?, estadoValidacion)` | Interno; los llamadores se actualizaron. |
| `LocationProvider.currentLocation` | `Location?` | `LocationSnapshot?` | Interno; desacopla Android del dominio. |
| Flujo del voluntario | Escaneaba y registraba directo. | Valida GPS y bloquea si corresponde. | Cambio funcional visible. |
| Formularios de evento | Latitud/longitud solo manuales. | Botón “Usar mi ubicación actual”. | Mejora de usabilidad. |
| Métricas remotas | Solo `VALIDADA`. | `VALIDADA` + `SIN_VALIDACION`. | Refleja también eventos sin coordenadas. |
| Banners sin Supabase | Error rojo. | Banner informativo de modo local. | La demo ya no parece fallida. |
| Login | Solo Cognito. | Cognito + acceso demo. | Demo sin nube. |
| Dashboard | Sync automática silenciosa. | Botón manual + estado + mensaje. | Requisito de rúbrica. |
| Seed | No existía. | Se ejecuta solo si Room está vacía. | Primer arranque con datos. |

### 11.3 Corregido

- **Falsos negativos por precisión GPS:** se agrega tolerancia acotada en lugar de comparar solo `distancia ≤ radio`.
- **Asistencias de eventos sin coordenadas:** antes quedaban fuera de las métricas; ahora se cuentan como `SIN_VALIDACION`.
- **Informes vacíos en modo local:** ahora se calculan desde Room.
- **Mensajes de error engañosos:** Admin y Beneficiario muestran banner informativo, no error.
- **Pérdida de operaciones sin red:** la asistencia se encola con su estado de validación.
- **Reutilización de GPS:** se evita pedir una lectura nueva si la última tiene menos de 90 s.

### 11.4 Seguridad

- No se incorporaron tokens ni credenciales reales al código.
- La configuración remota se inyecta por `local.properties` o variables de entorno.
- Los datos sembrados son ficticios.
- Se documentó la necesidad de rotar cualquier credencial expuesta.
- El QR se valida por formato y pertenencia al evento seleccionado.

### 11.5 Compatibilidad

| Aspecto | Estado |
| --- | --- |
| Modo remoto con Supabase configurado | **Conservado.** El flujo remoto se intenta primero; el local es fallback. |
| Login Cognito | **Conservado.** El acceso demo solo aparece si Supabase no está configurado. |
| Eventos sin coordenadas | **Conservado.** Se registran como `SIN_VALIDACION`. |
| Base Room | **Versión 2 sin cambios de esquema.** Solo se agregaron consultas y un parámetro a `markAsistencia`. |
| IDs locales | **Negativos**, para no colisionar con IDs remotos positivos. |
| API pública de la app | Sin cambios externos; los cambios de firma son internos. |
| minSdk / targetSdk | 24 / 37, sin cambios. |

> **Nota sobre el seed:** si el dispositivo ya tiene una base Room con proyectos o usuarios, el seed **no** se ejecuta. Para forzar el dataset demo hay que borrar los datos de la app o desinstalarla.

### 11.6 Archivos afectados

**Código principal**

```text
app/src/main/java/cl/kcorp/syncpass/MainActivity.kt
app/src/main/java/cl/kcorp/syncpass/data/auth/DemoAuth.kt              (nuevo)
app/src/main/java/cl/kcorp/syncpass/data/local/LocalSeed.kt            (nuevo)
app/src/main/java/cl/kcorp/syncpass/data/local/SyncPassDao.kt
app/src/main/java/cl/kcorp/syncpass/data/location/LocationProvider.kt  (reescrito)
app/src/main/java/cl/kcorp/syncpass/data/location/LocationValidator.kt (nuevo)
app/src/main/java/cl/kcorp/syncpass/data/repository/SyncPassRepository.kt
app/src/main/java/cl/kcorp/syncpass/ui/dashboard/DashboardScreen.kt
app/src/main/java/cl/kcorp/syncpass/ui/dashboard/DashboardViewModel.kt
app/src/main/java/cl/kcorp/syncpass/ui/login/LoginScreen.kt
app/src/main/java/cl/kcorp/syncpass/ui/panels/AdminPanel.kt
app/src/main/java/cl/kcorp/syncpass/ui/panels/BeneficiarioPanel.kt
app/src/main/java/cl/kcorp/syncpass/ui/panels/DocentePanel.kt
app/src/main/java/cl/kcorp/syncpass/ui/panels/VoluntarioPanel.kt
app/src/main/java/cl/kcorp/syncpass/ui/panels/VoluntarioViewModel.kt
```

**Pruebas y build**

```text
app/build.gradle.kts
app/src/test/java/cl/kcorp/syncpass/data/auth/DemoAuthTest.kt          (nuevo)
app/src/test/java/cl/kcorp/syncpass/data/local/MappersTest.kt          (nuevo)
app/src/test/java/cl/kcorp/syncpass/data/location/LocationValidatorTest.kt (nuevo)
```

**Documentación**

```text
docs/README.md
docs/comun/PROBLEMATICA.md
docs/REQUISITOS.md
docs/ALCANCE.md
docs/TECNOLOGIAS.md
docs/ARQUITECTURA.md
docs/METODOLOGIA.md
docs/AVANCES.md
docs/CAMBIOS.md
../../mockups/MOCKUPS.md
docs/MAP.md
../../mockups/index.html
docs/users.md
```

### 11.7 Migración y reversión

**Migración**

1. No se requiere migración de esquema Room.
2. Si se actualiza una instalación existente sin datos demo, desinstalar o limpiar datos para que el seed se ejecute.
3. Si se configuran credenciales de Supabase, la app vuelve al flujo remoto sin cambios de código.

**Reversión**

- Revertir los archivos de la sección 7.6 al estado `0.9.0`.
- Retirar el plugin/tarea JaCoCo de `app/build.gradle.kts`.
- Retirar `DemoAuth` y el parámetro `estadoValidacion` si se vuelve al contrato anterior.
- La base Room puede quedar con datos demo; limpiar datos de la app.

---

## 12. Cambios significativos del MVP

Esta tabla resume los cambios que un evaluador debería notar respecto de la versión anterior.

| # | Cambio significativo | Por qué importa | Dónde verlo |
| --- | --- | --- | --- |
| 1 | La app funciona sin Supabase/EC2. | Permite la demo en el entorno actual. | Banner de modo local + seed. |
| 2 | Cualquier rol entra con un toque. | Elimina la dependencia de Cognito para evaluar. | Login → “Acceso rápido de demostración”. |
| 3 | La asistencia se valida por GPS. | Cumple el requisito de presencia física. | Escáner del voluntario. |
| 4 | El bloqueo por distancia es explícito. | Evita acreditaciones desde fuera del evento. | `GpsStatusCard` + mensaje. |
| 5 | Los eventos sin coordenadas siguen funcionando. | No rompe el QR existente. | Evento “Taller de Smartphone Básico”. |
| 6 | El formulario de evento usa listas cerradas para región, comuna y radio. | Reduce errores de configuración y no exige GPS al crear. | Crear/editar evento. |
| 7 | La sincronización es visible y manual. | Requisito explícito de la rúbrica. | Dashboard → “Sincronizar ahora”. |
| 8 | Los informes funcionan en local. | La demo no queda con métricas vacías. | Panel Docente → Informes. |
| 9 | Hay pruebas y cobertura medible. | Evidencia objetiva de calidad. | `testDebugUnitTest`, JaCoCo. |
| 10 | La documentación cubre C4, alcance y mockups. | Facilita la defensa individual. | `/docs`. |
| 11 | Los eventos deben quedar dentro del período del proyecto. | Evita programar actividades fuera del plazo del proyecto. | Crear/editar evento. |
| 12 | El acceso demo permite elegir rol y perfil. | Se pueden probar varios docentes/voluntarios sin crear cuentas. | Login → Acceso rápido. |
| 13 | Proyectos y eventos tienen responsables con historial. | Trazabilidad de quién estuvo a cargo y cuándo cambió. | Tarjetas → Historial de responsables. |

---

## 13. Deuda técnica y cambios pendientes

| Prioridad | Cambio pendiente | Impacto esperado |
| --- | --- | --- |
| Alta | API Spring Boot + despliegue EC2. | Cumplir el backend exigido por la rúbrica. |
| Alta | Configuración y validación de Supabase. | Verificar sync remota real. |
| Alta | Pruebas instrumentadas de GPS/cámara. | Cobertura de flujos nativos. |
| Media | Exportación PDF/CSV. | Entregables de informe. |
| Media | Notificaciones. | Recordatorios de eventos. |
| Media | Sincronizar las coordenadas GPS configuradas con el esquema remoto. | Validación de presencia consistente entre dispositivos. |
| Media | Llevar responsables e historial al esquema de Supabase. | Sincronizar equipos entre dispositivos. |
| Media | Refrescar perfiles al volver desde Administrador. | Ver de inmediato docentes/voluntarios nuevos. |
| Baja | Mapas para seleccionar recinto. | Configuración más simple. |

---

## 14. Control de cambios

Todo cambio futuro debe:

1. Registrarse en este documento con versión, fecha y tipo.
2. Indicar archivos afectados y motivo.
3. Actualizar los requisitos y el alcance si corresponde.
4. Añadir o ajustar pruebas.
5. Verificar compilación, tests y cobertura antes de cerrar el cambio.
6. Señalar si afecta compatibilidad offline, modelo de datos o contrato remoto.

### Plantilla

```markdown
## [versión] — AAAA-MM-DD

### Agregado
- ...

### Cambiado
- ...

### Corregido
- ...

### Compatibilidad
- ...

### Archivos afectados
- ...

### Verificación
- [ ] Compila
- [ ] Tests
- [ ] Cobertura
- [ ] Documentación actualizada
```
