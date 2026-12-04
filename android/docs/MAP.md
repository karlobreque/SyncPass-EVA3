# Mapa del proyecto Android (SyncPass-EVA3)

> **Objetivo:** saber qué contiene cada archivo y si hay que modificarlo, sin releer todo el proyecto.
> **Uso:** busca el archivo o la responsabilidad en las tablas y ve directo a la sección indicada.
> **Última actualización:** 2026-11-30.

---

## 1. Leyenda

| Marca | Significado |
| --- | --- |
| 🟢 **SÍ** | Es un archivo de trabajo habitual. Modificar cuando cambie la funcionalidad asociada. |
| 🟡 **SOLO SI APLICA** | Modificar únicamente si cambia ese aspecto concreto (configuración, esquema, tema, docs). |
| 🔴 **NO** | No modificar. Es generado, es secreto, es legado sin uso o solo presentación. |

---

## 2. Archivos Android que SÍ se tocan

### 2.1 Núcleo y datos

| Archivo | Contenido | Marca | Cuándo modificarlo |
| --- | --- | --- | --- |
| `MainActivity.kt` | Decide login vs. dashboard, restaura sesión, conecta Cognito y aplica el tema claro/oscuro persistido. Usa `@AndroidEntryPoint`. | 🟢 | Cambios de navegación, sesión, arranque o tema. |
| `SyncPassApplication.kt` | `@HiltAndroidApp`; crea el contenedor de dependencias y siembra Room si está vacía. | 🟡 | Cambios en el arranque o el seed inicial. |
| `data/auth/CognitoAuthManager.kt` | Login, logout y restauración con AWS Cognito. | 🟢 | Flujos de autenticación real. |
| `data/auth/AuthRepository.kt` | Contrato de autenticación + implementación que envuelve Cognito. | 🟢 | Cambiar de proveedor de identidad. |
| `data/auth/JwtUtils.kt` | Decodifica el JWT, define `Role` y `UserSession`. | 🟡 | Si cambian los grupos de Cognito o los roles. |
| `data/remote/RemoteAvailability.kt` | Health del backend, estado `ONLINE/OFFLINE/LOCAL_ONLY` y enfriamiento de 10 s. | 🟢 | Cambios en la detección de conectividad o en la URL del health. |
| `data/remote/SpringBackendDataSource.kt` | Adaptador del contrato `/api/supabase/...` compartido con la web. | 🟢 | Cambios en endpoints o mapeos del backend. |
| `data/model/Models.kt` | Modelos de dominio: `Usuario`, `DocenteRef`, `Proyecto`, `Evento`, `Inscripcion`, `Inscrito`, métricas. | 🟢 | Si cambian campos o reglas de negocio. |
| `data/model/UbicacionesChile.kt` | Catálogo de 16 regiones y sus comunas para el formulario de evento. **Código puro.** | 🟡 | Si cambia el catálogo territorial o los nombres. |
| `data/model/Responsables.kt` | Tipos, roles, acciones y cálculo de altas/bajas de responsables. **Código puro.** | 🟢 | Cambios en la regla de responsables. Tiene tests. |
| `data/model/FechaValidator.kt` | Validación pura de fechas: término ≥ inicio, formatos ISO y eventos dentro del período del proyecto. **Código puro.** | 🟢 | Cambios en las reglas de fechas. Tiene tests. |
| `data/model/UbicacionEvento.kt` | Parseo de coordenadas/enlaces de Google Maps y reglas de precisión/radio del punto GPS. **Código puro.** | 🟢 | Cambios en el flujo de ubicación del evento. Tiene tests. |
| `data/local/Entities.kt` | Entidades Room: `proyecto_cache`, `responsable_cache`, `responsable_historial`, `evento_cache`, `inscripcion_cache`, `inscrito_cache`, `usuario_cache`, `pending_action`. | 🟡 | Si cambia el modelo de datos. **Implica bump de versión de BD.** |
| `data/local/SyncPassDatabase.kt` | Base Room versión 10, `fallbackToDestructiveMigration`. | 🟡 | Solo cambios de esquema o versión. |
| `data/local/SyncPassDao.kt` | Consultas Room: CRUD, métricas, pendientes, `markAsistencia`, proyectos por docente, eventos por voluntario y versiones `Flow` para observación reactiva. | 🟢 | Nuevas consultas locales, filtros o flujos. |
| `data/local/LocalSeed.kt` | Dataset ficticio ampliado: 22 usuarios, 4 proyectos (uno compartido por dos docentes), 12 eventos (7 pasados y 5 futuros), 105 inscripciones y correos `@syncpass.cl`. | 🟢 | Cambiar datos de la demo. |
| `data/local/Mappers.kt` | Conversión modelo ↔ entidad. | 🟢 | Si cambian modelos o entidades. |
| `data/location/LocationValidator.kt` | Haversine, radio, precisión y estados de validación. **Código puro.** | 🟢 | Cambios en la regla GPS. Tiene tests. |
| `data/location/LocationProvider.kt` | Lectura GPS con `LocationManager`, precisión y antigüedad. | 🟢 | Ajustes de lectura de ubicación. |
| `data/remote/SupabaseConfig.kt` | Lee `SUPABASE_URL` y `SUPABASE_ANON_KEY` del `BuildConfig`. | 🟡 | Si cambian las claves de configuración. |
| `data/remote/SupabaseApi.kt` | Interfaz Retrofit para PostgREST con `@Url`, `@Body` y `Prefer`. | 🟢 | Endpoints, verbos HTTP o encabezados. |
| `data/remote/SupabaseClient.kt` | Cliente PostgREST sobre `SupabaseApi`; centraliza errores `SupabaseException`. | 🟢 | Manejo de errores, payloads o consultas. |
| `data/remote/SupabaseDataSource.kt` | Interfaz remota + implementación inyectable que usa `SupabaseClient`. | 🟢 | Cambiar la implementación de red o agregar operaciones remotas. |
| `domain/repository/SyncPassRepository.kt` | **Contrato de datos** que consumen los ViewModels, incluidos los métodos `observar...`. | 🟢 | Nuevos métodos o cambios de firma. |
| `data/repository/DefaultSyncPassRepository.kt` | **Única fuente de verdad.** Implementación `@Singleton` con Room, capa remota y flujos inyectados: remoto con fallback local, métricas, asistencia, encuestas y sync. | 🟢 | Casi cualquier cambio de flujo de datos. |
| `di/DatabaseModule.kt` | Provee `SyncPassDatabase` y `SyncPassDao`. | 🟡 | Cambios de base de datos o versión. |
| `di/NetworkModule.kt` | Provee `OkHttpClient` con timeouts y logging solo en debug. | 🟡 | Cambios de timeouts, interceptores o logging. |
| `di/RepositoryModule.kt` | Vincula `SyncPassRepository` con `DefaultSyncPassRepository`. | 🟡 | Cambios de implementación del repositorio. |
| `data/sync/SyncScheduler.kt` | Programación de WorkManager. | 🟡 | Cambios en la sincronización en segundo plano. |
| `data/sync/SyncWorker.kt` | Worker que drena la cola `pending_action`; obtiene el repositorio con un `@EntryPoint` de Hilt y notifica el resultado. | 🟡 | Reintentos, errores de sync. |
| `data/sync/SyncNotifications.kt` | Canal y notificaciones locales de sincronización. | 🟢 | Cambiar textos, canal o permiso. |
| `data/sync/SyncPolicy.kt` (en `SyncWorker.kt`) | Regla pura de reintento. | 🟢 | Cambiar máximo de intentos o condición. |
| `app/src/test/.../SyncPolicyTest.kt` | Pruebas de la regla de reintento. | 🟢 | Cambios en `SyncPolicy`. |
| `data/api/AuthInterceptor.kt` | Interceptor OkHttp para adjuntar el token de Cognito. | 🔴 | **Sin uso actual.** Candidato a eliminar cuando se defina la API Spring Boot/EC2. |

### 2.2 UI y presentación Android

| Archivo | Contenido | Marca | Cuándo modificarlo |
| --- | --- | --- | --- |
| `ui/components/Common.kt` | Componentes compartidos: `PanelHeader`, `MetricBox`, `InfoBanner`, `ErrorBanner`, `StatusChip`, `SectionTitle` con acento y `AccentCard`; adaptados al modo oscuro. | 🟢 | Cambios visuales transversales. |
| `ui/components/DateTimeUtils.kt` | Utilidades puras de fecha/hora: formato ISO, reloj, fecha larga. | 🟢 | Cambios de formato o reloj. Tiene tests. |
| `ui/components/DateTimeFields.kt` | `DateField`, `DateTimeField` (calendario/reloj Material 3) y `LiveClock`. | 🟢 | Cambios en la captura de fechas o el reloj. |
| `ui/components/UbicacionEventoDialog.kt` | Diálogo para fijar el GPS del evento: ubicación actual, enlace/coordenadas, radio y quitar. | 🟢 | Cambios en la configuración GPS posterior al alta. |
| `ui/components/Selectors.kt` | `ProyectoDropdown`, `DocentesMultiSelect`, `RegionComunaFields` y `RadioValidacionDropdown`. | 🟢 | Cambios en selectores de proyecto, docentes, región/comuna o radio. |
| `ui/components/QrCode.kt` | Generación de QR con ZXing. | 🟡 | Cambiar contenido o tamaño del QR. |
| `ui/components/ThemeModeSelector.kt` | Selector compacto Automático/Claro/Oscuro con menú desplegable. | 🟢 | Cambios en el control de tema. |
| `ui/components/SyncStatusButton.kt` | Icono de sincronización con contador de pendientes y menú de estado/acción. | 🟢 | Cambios en el acceso a la sincronización. |
| `ui/dashboard/DashboardScreen.kt` | Contenedor por rol, icono de sincronización, aviso “Sin conexión · Room” y selector de tema. | 🟢 | Cambios en el shell, tema, sync manual o indicador offline. |
| `ui/dashboard/DashboardViewModel.kt` | Estado de sincronización (`pendingSync`, `syncing`, `syncMessage`) y `remoteStatus`. | 🟢 | Cambios en sync, contador o estado remoto. |
| `ui/login/LoginScreen.kt` | Login solo con Cognito y selector de tema; sin accesos directos. | 🟢 | Cambios en autenticación o tema. |
| `ui/login/LoginUiState.kt` | Estado inmutable de la pantalla de login. | 🟢 | Nuevos campos o estados visuales. |
| `ui/login/LoginViewModel.kt` | Validación, carga, error, desafío de contraseña y tokens. | 🟢 | Reglas de login. |
| `ui/login/LoginViewModelTest.kt` | Pruebas del ViewModel con repositorio falso. | 🟢 | Cambios en el flujo de login. |
| `ui/panels/AdminPanel.kt` | Panel admin: usuarios, roles, pestañas embebidas de otros roles y saludo “Hola, Nombre”. | 🟢 | CRUD de usuarios o encabezado. |
| `ui/panels/AdminViewModel.kt` | Lógica del panel admin. | 🟢 | CRUD de usuarios/roles. |
| `ui/panels/DocentePanel.kt` | Proyectos, eventos, responsables docentes/voluntarios, historial, formulario con región/comuna y radio, informes, configuración GPS del evento, saludo “Hola, Nombre” y bloques con acento (próximo evento, proyectos, detalle por evento). | 🟢 | Cambios en pantallas docentes, formulario de evento o ubicación GPS. |
| `ui/panels/DocenteViewModel.kt` | Proyectos y eventos observados con `Flow`, responsables, historial, conteo por proyecto, ubicación GPS, métricas e informes. | 🟢 | Cambios en flujos docentes o visibilidad. |
| `ui/panels/VoluntarioPanel.kt` | Lista de eventos asignados, inscritos, escáner QR, `GpsStatusCard` y saludo “Hola, Nombre”. | 🟢 | Cambios en acreditación o GPS UI. |
| `ui/panels/VoluntarioViewModel.kt` | Validación GPS, escaneo, registro de asistencia, eventos e inscritos observados con `Flow`. | 🟢 | Cambios en el flujo de asistencia o visibilidad. |
| `ui/panels/BeneficiarioPanel.kt` | Información, eventos, pase QR, encuesta, estado “Asistió” y saludo “Hola, Nombre”. | 🟢 | Cambios en inscripción, QR o encuesta. |
| `ui/panels/BeneficiarioViewModel.kt` | Inscripción, cancelación, encuesta, QR, eventos e inscripciones observados con `Flow`. | 🟢 | Cambios en flujos del beneficiario. |
| `ui/scanner/QrScannerScreen.kt` | Cámara con CameraX y ML Kit. | 🟢 | Cambios en el escáner. |
| `ui/theme/Color.kt` | Paleta institucional. | 🟡 | Cambios de marca. |
| `ui/theme/Theme.kt` | Tema Material 3 claro/oscuro y `LocalDarkTheme`. | 🟡 | Cambios de tema. |
| `ui/theme/ThemeMode.kt` | Enum de tema y persistencia con `SharedPreferences`. | 🟡 | Cambios en las opciones o el almacenamiento del tema. |
| `ui/theme/Type.kt` | Tipografías. | 🟡 | Cambios tipográficos. |

---

## 3. Configuración y build

| Archivo | Contenido | Marca | Cuándo modificarlo |
| --- | --- | --- | --- |
| `app/build.gradle.kts` | Dependencias, `BuildConfig`, JaCoCo, tarea de reporte y firma AAB condicional. | 🟡 | Agregar dependencias, tareas, coverage o firma. |
| `keystore.properties.example` | Plantilla de credenciales de firma (el archivo real no se versiona). | 🟡 | Cambiar el esquema de firma. |
| `gradle/libs.versions.toml` | Versiones y aliases de dependencias. | 🟡 | Subir versiones. |
| `build.gradle.kts` | Plugins raíz. | 🟡 | Cambios de plugin a nivel proyecto. |
| `settings.gradle.kts` | Repositorios e inclusión de módulos. | 🔴 | **No agregar `../web` aquí.** La web React es otro proyecto del monorepositorio. |
| `gradle.properties` | JVM args y configuration cache. | 🔴 | Solo si hay problema de build. |
| `app/src/main/AndroidManifest.xml` | Permisos (internet, cámara, GPS), `MainActivity`. | 🟡 | Nuevos permisos o activities. |
| `app/src/main/res/**` | Strings, íconos, XML de backup. | 🟡 | Cambios de recursos. |
| `local.properties` | Rutas del SDK y credenciales de Supabase. | 🔴 | **Secreto. No versionar ni compartir.** |
| `tools/demo_80s.py` | Automatización de la demo por roles y grabación de video vertical por segmentos. | 🟢 | Cambios en el guion o la grabación. |

---

## 4. Pruebas

| Archivo | Contenido | Marca | Cuándo modificarlo |
| --- | --- | --- | --- |
| `app/src/test/.../LocationValidatorTest.kt` | 12 casos del validador GPS, incluida la normalización del radio. | 🟢 | Si cambia la regla de distancia, precisión o catálogo de radios. |
| `app/src/test/.../FechaValidatorTest.kt` | 12 casos de rangos de fecha/hora y período de proyecto. | 🟢 | Si cambia la regla término ≥ inicio o el rango del proyecto. |
| `app/src/test/.../DateTimeUtilsTest.kt` | 7 casos de formatos y reloj. | 🟢 | Si cambia el formato de fecha/hora. |
| `app/src/test/.../ResponsablesTest.kt` | 3 casos de altas, bajas y cambio de rol. | 🟢 | Si cambia el cálculo de responsables. |
| `app/src/test/.../MappersTest.kt` | 7 casos de mapeo Room ↔ modelo (incluye auditoría). | 🟢 | Si cambian modelos/entidades. |
| `app/src/test/.../UbicacionEventoTest.kt` | 22 casos de parseo de enlaces/coordenadas y reglas de precisión. | 🟢 | Si cambia `UbicacionEvento.kt`. |
| `app/src/test/.../UbicacionesChileTest.kt` | 4 casos del catálogo de regiones y comunas. | 🟢 | Si cambia `UbicacionesChile.kt`. |
| `app/src/test/.../ExampleUnitTest.kt` | Prueba de sanidad. | 🔴 | No aporta; se puede eliminar. |
| `app/src/test/.../FakeSyncPassRepository.kt` | Doble de prueba del repositorio. | 🟢 | Nuevos métodos del contrato o datos de prueba. |
| `app/src/test/.../AdminViewModelTest.kt` | Prueba de `AdminViewModel` con repositorio falso. | 🟢 | Cambios en la carga de usuarios/roles del panel admin. |

Comandos:

```bash
./gradlew :app:testDebugUnitTest --offline
./gradlew :app:jacocoDebugUnitTestReport --offline
./gradlew :app:assembleDebug --offline
```

---

## 5. Documentación

| Documento | Contenido | Marca | Cuándo modificarlo |
| --- | --- | --- | --- |
| `docs/README.md` | Índice, inicio rápido, demo y estado. | 🟢 | Cada entrega o cambio de alcance. |
| `docs/REGISTRO.md` | **Registro de trabajo por sesión:** objetivo, cambios, archivos y verificación. | 🟢 | **Siempre al cerrar una sesión.** |
| `docs/MAP.md` | Este mapa. | 🟢 | Si se agrega/elimina un archivo relevante. |
| `../../docs/comun/PROBLEMATICA.md` | Contexto y problema compartido. | 🟡 | Si cambia el caso o los requisitos de fondo. |
| `docs/REQUISITOS.md` | RF, RNF, reglas y casos de uso. | 🟢 | Cada cambio funcional. |
| `docs/ALCANCE.md` | MVP, fuera de alcance, rúbrica, roadmap. | 🟢 | Cambios de alcance o estado de la rúbrica. |
| `docs/TECNOLOGIAS.md` | Stack y versiones. | 🟡 | Subir versiones o cambiar stack. |
| `docs/ARQUITECTURA.md` | C4, modelo de datos, GPS, sync. | 🟢 | Cambios de arquitectura o esquema. |
| `docs/METODOLOGIA.md` | Iteraciones, DoD, pruebas, uso de IA. | 🟡 | Cambios de método. |
| `docs/archivo/AVANCES.md` | Bitácora y métricas. | 🟢 | **Siempre al cerrar un avance.** |
| `docs/CAMBIOS.md` | Changelog y compatibilidad. | 🟢 | **Siempre que se modifique comportamiento.** |
| `../../mockups/MOCKUPS.md` | Wireframes en texto y trazabilidad. | 🟡 | Si cambian las vistas. |
| `docs/archivo/DEMO_AUTOMATICA.md` | Guion y comandos para regenerar el video demo. | 🟡 | Si cambia la grabación o el flujo automatizado. |
| `docs/users.md` | Cuentas demo y avisos de seguridad. | 🟡 | Si cambian cuentas o credenciales. |
| `../../mockups/index.html` | **Presentación visual interactiva** (22 Android + 11 Web). | 🟡 | Si cambian las pantallas o la propuesta web. |

---

## 6. Mapa de navegación entre pantallas

| Pantalla | Composable | ViewModel | Acciones principales |
| --- | --- | --- | --- |
| Login | `ui/login/LoginScreen.kt` | `MainActivity` | Cognito (sin accesos directos). |
| Shell por rol | `ui/dashboard/DashboardScreen.kt` | `DashboardViewModel` | Sync manual, banner local, logout. |
| Admin usuarios | `ui/panels/AdminPanel.kt` | `AdminViewModel` | CRUD usuarios/roles. |
| Docente resumen | `ui/panels/DocentePanel.kt` → `ResumenTab` | `DocenteViewModel` | Métricas, próximo evento. |
| Docente proyectos | `DocentePanel.kt` → `ProyectosTab` | `DocenteViewModel` | CRUD proyectos, docentes a cargo y “Ver eventos” con cambio de pestaña. |
| Docente eventos | `DocentePanel.kt` → `EventosTab` | `DocenteViewModel` | CRUD eventos, selector de proyecto, región/comuna, radio, QR y configuración GPS. |
| Docente informes | `DocentePanel.kt` → `InformesTab` | `DocenteViewModel` | Métricas, comentarios, informe. |
| Voluntario eventos | `ui/panels/VoluntarioPanel.kt` | `VoluntarioViewModel` | Lista y métricas. |
| Voluntario inscritos | `VoluntarioPanel.kt` | `VoluntarioViewModel` | Lista de inscritos. |
| Escáner QR | `ui/scanner/QrScannerScreen.kt` + `VoluntarioPanel.kt` | `VoluntarioViewModel` | QR + GPS + asistencia. |
| Beneficiario | `ui/panels/BeneficiarioPanel.kt` | `BeneficiarioViewModel` | Inscripción, QR, encuesta. |

Flujo de datos:

```text
Compose → ViewModel → SyncPassRepository ─┬→ RemoteAvailability (health)
                                          ├→ Room (local, Flow)
                                          ├→ SpringBackendDataSource → SyncPassBackendApi
                                          └→ SupabaseDataSource (respaldo)
                                               ↓
                                     StateFlow / Flow → Compose
```

---

## 7. Regla de actualización al modificar

| Si cambias… | Toca también… |
| --- | --- |
| Modelos o entidades | `Mappers.kt`, `SyncPassDao.kt`, tests de mappers. |
| Esquema Room | `SyncPassDatabase.kt` (subir `version`), `ARQUITECTURA.md`. |
| Regla GPS o radio permitido | `LocationValidator.kt`, `LocationValidatorTest.kt`, `ARQUITECTURA.md`. |
| Evento dentro del período del proyecto | `FechaValidator.kt`, `FechaValidatorTest.kt`, `DefaultSyncPassRepository.kt`, `REQUISITOS.md`. |
| Responsables e historial | `Responsables.kt`, `ResponsableEntity`, `ResponsableHistorialEntity`, `DefaultSyncPassRepository.kt`, `DocentePanel.kt`. |
| Configuración GPS del evento | `UbicacionEvento.kt`, `UbicacionEventoDialog.kt`, `DefaultSyncPassRepository.kt`, `DocentePanel.kt`, `UbicacionEventoTest.kt`, `REQUISITOS.md`. |
| Perfiles demo/respaldo local | `LocalSeed.kt`, `DefaultSyncPassRepository.kt`, `users.md`. |
| Regiones o comunas | `UbicacionesChile.kt`, `RegionComunaFields`, `../../mockups/MOCKUPS.md`. |
| Flujo de datos | `DefaultSyncPassRepository.kt`, tests, `archivo/AVANCES.md`, `CAMBIOS.md`. |
| Pantalla | Su `ViewModel` y `Panel`; si cambia la vista, `../../mockups/MOCKUPS.md` y `../../mockups/index.html`. |
| Datos demo | `LocalSeed.kt`, `docs/users.md`, `archivo/AVANCES.md`. |
| Cierre de sesión | `docs/REGISTRO.md` (entrada nueva), `archivo/AVANCES.md`, `CAMBIOS.md`. |
| Versión dependencia | `libs.versions.toml`, `TECNOLOGIAS.md`. |
| Configuración Supabase/Cognito | `local.properties` (secreto), `SupabaseConfig.kt`, `TECNOLOGIAS.md`. |

**Antes de cerrar cualquier cambio:** compilar, correr tests y actualizar `REGISTRO.md`, `archivo/AVANCES.md` y `CAMBIOS.md`.

---

## 8. Archivos y carpetas que NO se tocan

| Ruta | Motivo |
| --- | --- |
| `app/build/` | Salida generada. |
| `build/` | Salida generada. |
| `.gradle/` | Caché de Gradle. |
| `local.properties` | Contiene credenciales; no versionar. |
| `gradle/wrapper/**` | Wrapper estándar. |
| `data/api/AuthInterceptor.kt` | Sin uso actual; legado. |
| `../../mockups/index.html` | Solo presentación; no es código de la app. |
| `app/src/main/res/drawable*/mipmap*` | Recursos generados/íconos; salvo cambio de marca. |

---

## 9. Web y mockups del monorepositorio

La web y los mockups viven fuera del proyecto Android, pero dentro del mismo
monorepositorio:

```text
SyncPass-EVA3/
├── android/          ← app Android y backend Spring Boot
├── web/              ← React + TypeScript + Vite (Cognito + API REST)
└── mockups/          ← presentación visual y trazabilidad compartidas
```

Reglas:

1. **No** crear `web/` ni `mockups/` dentro de `android/`.
2. **No** agregarlos en `settings.gradle.kts`.
3. La web consume la misma API Spring Boot (`backend/`) y la misma base Supabase.
4. La web tiene su documentación en `../../web/README.md` y
   `../../web/docs/INTEGRACION_BACKEND.md`.
5. Los mockups se abren con `../../mockups/index.html`; la trazabilidad está en
   `../../mockups/MOCKUPS.md`.
6. La sección **Web** de los mockups es una propuesta visual; los paneles reales
   están en `../../web/src/components/organisms/`.

---

## 10. Referencias externas

| Recurso | Ubicación | Uso |
| --- | --- | --- |
| Rúbrica | `../../docs/comun/RUBRICA_EVA3.md` | Criterios de evaluación. |
| Caso | `../SyncPass/Caso/caso.md` | Problema y requisitos de fondo. |
| Ejemplo de mockups | `~/Downloads/ej-mockup/index.html` | Referencia visual. |
| APK | `app/build/outputs/apk/debug/app-debug.apk` | Entregable demo. |
| Reporte JaCoCo | `app/build/reports/jacoco/jacocoDebugUnitTestReport/html/index.html` | Cobertura. |
