# Registro de trabajo

> **Para qué sirve:** tener en un solo lugar qué se hizo, cuándo, en qué archivos y cómo se verificó. Se lee la sesión más reciente y no hace falta buscar en todo el proyecto.
> **Última actualización:** 2026-12-04 (Android `1.11.0`, backend compartido, fallback a Room y login solo Cognito).
> **Regla:** cada sesión agrega una entrada al inicio. No se reescribe el historial. El detalle normativo vive en `CAMBIOS.md`; las métricas completas viven en `AVANCES.md`.
>
> **Nota:** las cifras de sesiones anteriores (por ejemplo 82 pruebas o
> cobertura 82,6%) son históricas. El estado vigente es la sesión más reciente.

---

## Cómo usar este registro

1. Lee la sesión más reciente (la primera de abajo).
2. Revisa **Objetivo**, **Cambios** y **Archivos**.
3. Si necesitas el detalle completo, abre el documento enlazado.
4. Para continuar el trabajo, revisa **Pendientes**.
5. Antes de tocar un archivo, confirma en `MAP.md` si es de trabajo o si no debe modificarse.

---

## Sesión 2026-12-04 — Backend EC2 con responsables y E2E completo web ↔ Android

### Objetivo

Desplegar en la EC2 el backend real (proyecto `fs2-api`, `com.duoc.cursos`) con
la feature de responsables que faltaba, y cerrar la prueba E2E completa contra
el despliegue real (web en Vercel → API Gateway → EC2 → Supabase).

### Cambios

**Backend (`fs2-api`, desplegado en la EC2)**

| Cambio | Detalle |
| --- | --- |
| Tablas | `proyecto_responsable` y `evento_responsable` (las crea Hibernate con `ddl-auto: update`) |
| Contrato | `Proyecto.docentes` / `Proyecto.voluntarios` y `Evento.responsables` con `id_usuario`, `nombre`, `correo`, `rol` |
| Entrada | `docentes_ids` y `voluntarios_ids` al crear o actualizar |
| Herencia | Un evento sin responsables hereda los de su proyecto; un proyecto sin ids deja al coordinador como docente responsable |
| Control de versiones | El backend estaba fuera de Git: se inicializó el repo con `.gitignore` que excluye `.env`, `*.pem` y secretos |

**Android (`SyncPass-EVA3`)**

| Cambio | Detalle |
| --- | --- |
| `DefaultSyncPassRepository` | El alta y la edición de proyectos y eventos ahora envían `docentes_ids` y `voluntarios_ids`. Antes solo se guardaban en Room y el backend nunca recibía los responsables |

### Verificación (contra el despliegue real)

| Flujo | Resultado |
| --- | --- |
| Android crea proyecto con voluntario | ✅ `POST /api/supabase/proyectos` 200; el backend guarda `docentes` y `voluntarios` |
| El proyecto se ve en la web de Vercel | ✅ |
| La web crea un evento en ese proyecto | ✅ hereda el voluntario (`resp=[docente(DOCENTE), voluntario(VOLUNTARIO)]`) |
| El voluntario lo ve en Android | ✅ panel Voluntario con el evento |
| Pruebas | ✅ Android 81/81 · Web 35/35 |

Dos detalles que conviene no repetir: los ids de entrada no pueden llevar
`@JsonIgnore` (Jackson deja de deserializarlos) y con `orphanRemoval` la
colección del padre debe sincronizarse con las filas nuevas o Hibernate las
borra al hacer flush.

Detalle y capturas: `docs/comun/evidencias/vercel-web/e2e-web-android-completo.md`.

---

## Sesión 2026-12-04 — E2E web (Vercel) ↔ Android con docente y voluntario

### Objetivo

Comprobar de punta a punta que un proyecto o evento creado en **cualquiera de
los dos lados** aparece en el otro, con los roles Docente y Voluntario, contra
el despliegue real (web en Vercel → API Gateway → backend en EC2).

### Cambios

- `data/remote/RemoteAvailability.kt`: la comprobación de disponibilidad ya no
  depende solo de `/actuator/health`. En el despliegue con Cognito y API
  Gateway ese endpoint no está expuesto (500 "No static resource") o exige token
  (401/403), por lo que la app declaraba el backend caído y se quedaba en
  Room. Ahora, si el health no sirve como señal, sondea un endpoint de datos
  que existe en todos los entornos y acepta 401/403 como "el backend responde".

### Verificación

| Flujo | Resultado |
| --- | --- |
| Web (Vercel) → Android (Docente) | ✅ Proyecto y evento creados en la UI de Vercel visibles en el emulador |
| Android → Web (Docente) | ✅ Proyecto creado en el emulador (`POST` 200) visible en la web de Vercel |
| Web → Android (Voluntario) | ✅ Evento creado en la web con `DOCENTE` + `VOLUNTARIO`, visible en el panel del voluntario |
| Botón "Actualizar" | ✅ Trae lo creado después sin cambiar de pestaña |
| Pruebas | ✅ Android 81/81 · Web 35/35 |

Detalle y capturas: `docs/comun/evidencias/vercel-web/e2e-web-android-completo.md`.

### Pendiente (despliegue)

El backend que corre en la EC2 es un jar histórico **sin la feature de
responsables**: no persiste `proyecto_responsable`/`evento_responsable` y sus
respuestas no incluyen `docentes`/`voluntarios`/`responsables` (aunque la web
sí envía `docentes_ids` y `voluntarios_ids`, verificado en el request real).
Mientras no se redespliegue `android/backend` con el perfil `supabase`, el
flujo del voluntario no puede completarse contra ese entorno. Los pasos están
en la evidencia citada.

---

## Sesión 2026-12-04 — Evento creado en la web visible en Android (refresco y responsables)

### Objetivo

Diagnosticar por qué un evento creado en la web no se veía en Android,
reprocirlo de punta a punta (web → backend → Android) y corregirlo.

### Diagnóstico

Eran tres causas encadenadas:

1. `SpringBackendDataSource.mapObjects` descartaba la respuesta del backend
   (corregido upstream en `d36b9a9`, bajado con `git pull`).
2. La app **nunca refrescaba**: `DocenteViewModel.refreshEventos()` existía
   desde antes pero **no tenía ninguna llamada**, así que un evento nuevo en la
   web solo aparecía al reiniciar la app.
3. La web creaba proyecto/evento **sin responsables**: el backend no generaba
   filas en `proyecto_responsable`/`evento_responsable`, por lo que el
   voluntario nunca veía el evento y Android mostraba "Sin responsables
   asignados".

### Cambios

- `DocenteViewModel`, `VoluntarioViewModel`, `BeneficiarioViewModel`: nuevo
  `refresh(session)` que vuelve a leer los datos del backend.
- `DocentePanel`, `VoluntarioPanel`, `BeneficiarioPanel`: botón "Actualizar",
  refresco al entrar a la pestaña de datos y al volver a la app
  (`LifecycleResumeEffect`).
- `web/src/lib/syncpassApi.ts`: los tipos admiten `docentes_ids`,
  `voluntarios_ids`, `docentes` y `voluntarios`.
- `web/src/components/organisms/DocentePanel.tsx`: el proyecto nuevo asigna al
  creador como docente responsable y el evento hereda los voluntarios del
  proyecto.
- `ui/login/LoginScreen.kt` + `ui/login/LoginViewModel.kt`: el aviso "Sesión
  iniciada" se mantiene 6 s (`LoginViewModel.AVISO_SESION_MS`) antes de
  continuar al panel; antes se borraba en el mismo fotograma y no se alcanzaba
  a leer.

### Archivos

- `android/app/src/main/java/cl/kcorp/syncpass/ui/panels/DocentePanel.kt`
- `android/app/src/main/java/cl/kcorp/syncpass/ui/panels/DocenteViewModel.kt`
- `android/app/src/main/java/cl/kcorp/syncpass/ui/panels/VoluntarioPanel.kt`
- `android/app/src/main/java/cl/kcorp/syncpass/ui/panels/VoluntarioViewModel.kt`
- `android/app/src/main/java/cl/kcorp/syncpass/ui/panels/BeneficiarioPanel.kt`
- `android/app/src/main/java/cl/kcorp/syncpass/ui/panels/BeneficiarioViewModel.kt`
- `android/app/src/test/java/cl/kcorp/syncpass/ui/panels/DocenteViewModelTest.kt` (nuevo)
- `android/app/src/test/java/cl/kcorp/syncpass/FakeSyncPassRepository.kt`
- `android/app/src/main/java/cl/kcorp/syncpass/ui/login/LoginScreen.kt`
- `android/app/src/main/java/cl/kcorp/syncpass/ui/login/LoginViewModel.kt`
- `web/src/lib/syncpassApi.ts`
- `web/src/components/organisms/DocentePanel.tsx`
- `docs/comun/evidencias/android-1.11.0/e2e-web-android-refresh.md` (nuevo)

### Verificación

- E2E real con la UI de la web (login Cognito + formulario de evento): el
  evento creado aparece en Android (docente) y en Android (voluntario).
- Botón "Actualizar": trae el evento creado después sin cambiar de pestaña.
- Android `testDebugUnitTest`: 81/81. Web `npm test`: 35/35.

### Nota del entorno

En este equipo el emulador (API 37 + `netsim`) no enruta `10.0.2.2` desde la
app (el socket queda en `SYN-SENT`); la prueba online se hizo con la IP del
host en la red local (`API_BASE_URL` en `local.properties`, no versionado).

---

## Sesión 2026-12-04 — Android `1.11.0`: backend compartido y fallback a Room

### Objetivo

Alinear Android con el backend Spring Boot que consume la web y garantizar que,
si la API no responde, la app siga operando con Room/SQLite. Además, dejar el
login móvil solo con Cognito y retirar los accesos directos a perfiles.

### Cambios

- `SpringBackendDataSource` consume `/api/supabase/...` con el mismo contrato
  que la web; `RemoteAvailability` comprueba `/api/actuator/health` (timeout
  5 s, caché 10 s).
- El repositorio cae a Room cuando el backend no responde y cachea los
  responsables que vienen del remoto.
- Las escrituras de usuarios/proyectos/eventos se guardan en Room si falla la
  API; asistencias y encuestas siguen usando `pending_action`.
- Corregido `SpringBackendDataSource.mapObjects`: iteraba el `JsonArray` nuevo
  (vacío) y descartaba proyectos/eventos/usuarios del backend. Ahora las
  respuestas remotas se cachean y se muestran en Android.
- Dashboard muestra el aviso “Sin conexión · Room” (`remoteStatus`).
- Login solo Cognito: se elimina `DemoAuth`, `DemoAuthTest` y la tarjeta
  “Acceso rápido de demostración”. Los perfiles `@syncpass.cl` quedan como
  respaldo local automático.
- Build debug permite HTTP para `10.0.2.2`/`localhost`; release queda HTTPS.
- Versión Android `1.11.0` (`versionCode 9`).

### Archivos principales

`DefaultSyncPassRepository.kt`, `SpringBackendDataSource.kt`,
`RemoteAvailability.kt`, `SyncPassBackendApi.kt`, `RemoteStatus.kt`,
`LoginScreen.kt`, `MainActivity.kt`, `DashboardScreen.kt`,
`DashboardViewModel.kt`, `app/src/debug/AndroidManifest.xml` y documentación.

### Verificación

| Comando / evidencia | Resultado |
| --- | --- |
| `./gradlew :app:compileDebugKotlin` | ✅ |
| `./gradlew :app:testDebugUnitTest` | ✅ 78 pruebas, 0 fallos |
| `./gradlew :app:jacocoDebugUnitTestReport` | ✅ 82,4% instrucciones · 94,0% líneas |
| Backend arriba | ✅ health 200 y lecturas `/api/supabase/...` 200 |
| Backend detenido | ✅ Room + “Sin conexión · Room” |
| Login móvil | ✅ solo Cognito, sin accesos directos |
| Web → Android | ✅ `ProjectBeta1` y `eventobeta1` creados en web visibles en Android |

Evidencia: `docs/comun/evidencias/android-1.11.0/`.

### Pendientes

- [ ] Cola de sincronización para CRUD hechos offline (P-16).
- [ ] Regenerar el AAB firmado de `1.11.0` (P-17).

---

## Sesión 2026-12-03 — Release `v1.10.4`

### Objetivo

Publicar en `main` la web `1.10.0`, las evidencias de despliegue y el registro
central de pendientes, para que los dos colaboradores puedan bajar la última
versión desde el remoto.

### Cambios

- `main` y `develop` actualizados a `v1.10.4`; tag anotado `v1.10.4`.
- `docs/comun/PENDIENTES.md` con bloqueantes, evidencia, pruebas, defensa y
  release.
- `README.md`, `CAMBIOS.md`, `GITFLOW.md` y `ESTADO_ACTIVIDADES.md`
  sincronizados con la versión y el tag.

### Verificación

| Comando / evidencia | Resultado |
| --- | --- |
| `npm test` (web) | ✅ 35/35 |
| `./gradlew :app:testDebugUnitTest` | ✅ 82 pruebas |
| Push a `origin` | ✅ `main`, `develop` y tags |

---

## Sesión 2026-12-03 — Web 1.10.0 y evidencias de despliegue

### Objetivo

Cerrar la web con ruteo protegido, Atomic Design y pruebas, y reunir las
evidencias de EC2, API Gateway y Supabase para la rúbrica.

### Cambios

- Web `1.10.0`: Wouter, guardas `RequireAuth`/`RequireRole`, capa Atomic Design
  (`ui`, `atoms`, `molecules`, `organisms`, `templates`) y 35 pruebas Vitest.
- Evidencias en `docs/comun/evidencias/`: instancia EC2, rutas/JWT de API
  Gateway, integraciones hacia `34.227.221.114:8080`, tablas y RLS de Supabase.
- `tools/evidencias_despliegue.sh` para recolectar salidas sin exponer secretos.
- Repositorio/documentación pasa a `1.10.4`; la app Android sigue en `1.10.2`.

### Verificación

| Comando | Resultado |
| --- | --- |
| `npm test` (web) | ✅ 35/35 |
| `npm run test:coverage` | ✅ 93,9% sentencias · 96,05% líneas |
| `npm run build` | ✅ 82 módulos |
| `npm run lint` | ✅ 0 errores, 3 advertencias |
| API Gateway sin token | ✅ `401` |
| Integraciones API Gateway → EC2 | ✅ `34.227.221.114:8080` |

### Pendientes

> Registro central: [`../../docs/comun/PENDIENTES.md`](../../docs/comun/PENDIENTES.md).

- Captura de `systemctl status` + health del servicio en EC2.
- Supabase: 11 tablas con 0 filas y RLS desactivado; aplicar esquema/seed,
  alinear `proyecto_responsable`/`evento_responsable` y crear políticas.
- Capturar el health del servicio en EC2: el proceso es
  `cursos-0.1-SNAPSHOT.jar` (PID 2345, puerto `8080`), nombre histórico del
  backend; el repo lo llama `syncpass-api`.

---

## Sesión 2026-12-03 — Revisión documental

### Objetivo

Alinear la documentación con el estado real del repositorio después de las
entregas `1.10.2` y `1.10.3`, sin tocar código de la app.

### Cambios

- Versiones separadas: app Android `1.10.2` (`versionCode 8`) y
  repositorio/documentación `1.10.3`.
- `CAMBIOS.md` incorpora las entradas `1.10.1`, `1.10.2` y `1.10.3`, y los tags
  nuevos en los hitos del repositorio.
- Las sesiones `1.10.2` y `1.10.3` se movieron al inicio de este registro, como
  exige la regla de lectura.
- `ESTADO_ACTIVIDADES.md` actualiza la fecha, la versión y la verificación del
  backend y del flujo E2E.
- `docs/GITFLOW.md` refleja `main` en `v1.10.3` y `develop` al día.
- `ALCANCE.md`, `REQUISITOS.md`, `METODOLOGIA.md` y `ARQUITECTURA.md` dejan de
  decir que el backend no existe o que está pendiente: el backend está en
  `android/backend/` y el API Gateway desplegado responde `401` sin token. Solo
  queda confirmar la instancia EC2 definitiva.
- Mockups actualizados a Android `1.10.2`; enlace roto de `AVANCES.md` corregido.
- Web `1.10.0`: ruteo protegido con Wouter, estructura Atomic Design,
  primitivas UI con Radix/CVA y 35 pruebas Vitest con cobertura V8.

### Verificación

| Comprobación | Resultado |
| --- | --- |
| Enlaces Markdown locales | ✅ 0 rotos |
| Versiones en README, CAMBIOS y REGISTRO | ✅ Coherentes |
| Orden de sesiones del registro | ✅ Más reciente primero |

---

## Sesión 2026-12-02 — Dataset y flujo completo (`1.10.3`)

### Objetivo

Agregar proyectos/eventos suficientes y validar un flujo completo por rol.

### Dataset local

- 9 usuarios, 3 proyectos docentes, 5 eventos.
- Inscripción, asistencia validada y encuesta para el beneficiario.
- Responsables docentes/voluntarios por proyecto y evento.

### Flujo ejecutado

| Rol | Acciones verificadas |
| --- | --- |
| Admin | Listar roles/usuarios, crear, editar y eliminar usuario. |
| Docente | Crear proyecto, crear/editar evento y verificar persistencia. |
| Docente2 | Ver su proyecto y crear un evento. |
| Voluntario | Ver eventos asignados, registrar asistencia e idempotencia. |
| Beneficiario | Inscribirse, responder encuesta y verificar persistencia. |

Resultado: **21/21 PASS**. En esta entrega también se corrigió CORS
(`/api/**` → `/**`) y se sembraron las cuentas Cognito reales en H2.

---

## Sesión 2026-12-02 — Fix de datos locales (`1.10.2`)

### Problema

El login con Cognito funcionaba, pero los paneles no mostraban datos.

### Causa y corrección

- CORS del backend estaba configurado como `/api/**`; con el context-path `/api`
  no cubría `/supabase/**`. Se cambió a `/**`.
- Las cuentas Cognito reales no existían en el seed H2. Se agregaron usuarios,
  proyecto, evento e inscripción para `docente@duocuc.cl` y `je.aquino@duocuc.cl`.
- En Android local, las cuentas Cognito se mapean a los perfiles demo de Room
  (`docente@duocuc.cl` → `andres.morales@syncpass.cl`, etc.) para que muestren
  proyectos/inscripciones.

### Verificación

- Web local: 9 usuarios, 1 proyecto docente, 1 inscripción de beneficiario.
- Android: login `docente@duocuc.cl` muestra 2 proyectos y 3 eventos.
- `POST_NOTIFICATIONS`, WorkManager y canal de sync siguen activos.

---

## Sesión 2026-12-02 — Notificaciones y background (`1.10.0`)

### Objetivo

Completar las notificaciones locales y asegurar que la cola se sincronice en
segundo plano también cuando solo está configurada la API Spring Boot.

### Cambios

- `SyncNotifications`: canal `syncpass_sync` y avisos de pendiente/éxito/error.
- `POST_NOTIFICATIONS` en manifest y solicitud en Android 13+.
- `SyncPassApplication` crea el canal y agenda WorkManager al arrancar.
- `SyncWorker` usa `BackendConfig || SupabaseConfig` para reintentar y notifica el resultado.
- `SyncPolicy` + 4 pruebas unitarias del reintento.
- `DashboardViewModel` distingue API/Supabase de modo local.
- Versión `1.10.0` (`versionCode 7`); AAB firmado regenerado.

### Verificación

| Prueba | Resultado |
| --- | --- |
| `:app:compileDebugKotlin` | ✅ |
| `:app:testDebugUnitTest` | ✅ 82 pruebas |
| `:app:bundleRelease` | ✅ AAB firmado |
| `jarsigner -verify` | ✅ `jar verified` |

---

## Sesión 2026-12-02 — Fix de render Mermaid (`1.9.4`)

### Problema

GitHub mostraba “Unable to render rich display” en `ARQUITECTURA.md` C4.

### Causa y corrección

- Mermaid interpretaba `{` de `/api/{proxy+}` como inicio de rombo en una etiqueta de flecha.
- También fallaba `PostgREST (respaldo)` por los paréntesis sin comillas.
- Se reemplazó por `/api/*` y `"PostgREST (respaldo)"`.
- Se validaron los **11 bloques Mermaid** de Android y Web contra un renderizador real: **11/11 OK**.

---

## Sesión 2026-12-02 — Auditoría documental y mockups (`1.9.2`)

### Objetivo

Reducir el exceso de documentos Android, archivar los históricos y dejar los
wireframes de `mockups/MOCKUPS.md` alineados en cualquier visor.

### Cambios realizados

- Documentos activos: **10** (índice, arquitectura, alcance, requisitos,
  tecnologías, metodología, registro, cambios, mapa y usuarios).
- Archivados en `docs/archivo/`: `AVANCES.md`, `DEMO_AUTOMATICA.md` y
  `GITFLOW.md`. `PROBLEMATICA.md` se movió a `docs/comun/` por ser compartido.
- `docs/README.md` ahora separa entrega, material compartido y archivo histórico.
- `mockups/MOCKUPS.md`: wireframes de una sola columna, sin cajas anidadas y con
  ancho normalizado; se conserva todo el texto y las acciones.
- Mockups ampliados a **22 pantallas Android + 11 Web**, con un panel por perfil.
- Corregido el contraste oscuro de QR y sincronización.

### Verificación

| Prueba | Resultado |
| --- | --- |
| Enlaces Markdown activos | ✅ 0 rotos |
| `npm run build` (web) | ✅ |
| Sintaxis JS de mockups | ✅ |
| Conteo de documentos Android | ✅ 10 activos + 5 de archivo |

### Versión

Tag de documentación/mockups: **`v1.9.2`**. Android permanece en `1.9.0` y la web
en `1.9.1`; no cambiaron los binarios.

---

## Sesión 2026-12-02 — Login MVVM y firma AAB (`1.9.0`)

### Objetivo

Cerrar los dos huecos de mayor prioridad detectados al revisar las guías:
login con MVVM real (`LoginUiState` + `LoginViewModel` + `AuthRepository`) y
generación de un AAB firmado.

### Respaldo y Gitflow

| Elemento | Valor |
| --- | --- |
| Base estable | `main` en `2ffaf91` |
| Integración | `develop` |
| Rama de trabajo | `feature/login-mvvm-aab` |
| Rama de respaldo | `respaldo/pre-login-mvvm` |
| Tag de respaldo | `v1.9.0-pre-login` |
| Flujo documentado | [`docs/GITFLOW.md`](../../docs/GITFLOW.md) |

### Cambios realizados

- `data/auth/AuthRepository.kt`: contrato de autenticación + implementación que
  envuelve `CognitoAuthManager` con Hilt.
- `ui/login/LoginUiState.kt`: estado inmutable de la pantalla.
- `ui/login/LoginViewModel.kt`: validación, carga, desafío de contraseña y
  tokens; la UI ya no llama a Cognito directamente.
- `ui/login/LoginScreen.kt`: eliminó el estado local y ahora observa `uiState`
  con `collectAsStateWithLifecycle` y envía eventos al ViewModel.
- `MainActivity.kt`: `AuthRepository` inyectado para restaurar sesión y cerrar
  sesión.
- `di/RepositoryModule.kt`: binding Hilt de `AuthRepository`.
- `ui/login/LoginViewModelTest.kt`: pruebas de credenciales vacías, login
  exitoso, desafío de contraseña y reset.
- `app/build.gradle.kts`: versión `1.9.0` (`versionCode 6`) y `signingConfigs`
  condicional.
- `keystore.properties.example`: plantilla de firma; el keystore real queda
  fuera de Git.
- AAB firmado generado en `app/build/outputs/bundle/release/app-release.aab`.

### Verificación ejecutada

| Comando / prueba | Resultado |
| --- | --- |
| `./gradlew :app:compileDebugKotlin --offline` | ✅ |
| `./gradlew :app:testDebugUnitTest --offline` | ✅ |
| `./gradlew :app:bundleRelease` | ✅ |
| `jarsigner -verify app-release.aab` | ✅ `jar verified` |
| `keytool -printcert -jarfile app-release.aab` | ✅ `CN=SyncPass EVA3` |

### Pendientes

- [ ] Reemplazar el keystore de demostración por la clave real de entrega.
- [ ] Añadir `NavHost` y DataStore si se quiere alinear al detalle las guías.
- [ ] Validar el backend desplegado con `RolesFilter` (seguridad por rol).

---

## Sesión 2026-12-02 — EVA3: backend compartido y mockups en la raíz

### Objetivo

Cerrar la brecha técnica de la Prueba 3 (API Spring Boot + Supabase + web/móvil
con el mismo contrato) y separar el material visual de los dos proyectos.

### Cambios realizados

- `backend/`: API Spring Boot con el contrato `/api/supabase/...`, seguridad
  Cognito (`CognitoAuthFilter`) y autorización por rol (`RolesFilter`).
- Esquema Supabase canónico y migración aditiva en
  `backend/src/main/resources/db/`.
- Android: `BackendSyncDataSource`, `SyncPassBackendApi`, `BackendConfig` y
  `SessionTokenStore`; la cola offline envía asistencias y encuestas por Retrofit.
- Web: `web/docs/INTEGRACION_BACKEND.md` documenta el backend único y el cambio
  de `VITE_API_URL`; no se duplican tablas ni clientes.
- Mockups movidos de `android/docs/` a `mockups/` en la raíz del monorepositorio.
- `ARQUITECTURA.md`, `ALCANCE.md`, `README.md` y referencias de `web/`
  actualizados al estado real.

### Verificación ejecutada

| Comando / prueba | Resultado |
| --- | --- |
| `./gradlew :app:compileDebugKotlin --offline` | ✅ |
| `./gradlew :app:testDebugUnitTest --offline` | ✅ |
| `backend/./gradlew test` | ✅ integración + permisos |
| Flujo API local (web↔móvil) | ✅ 17/17 |
| Cognito real (admin, docente, docente2, voluntario, beneficiario) | ✅ login y grupos |
| Enlaces Markdown del monorepositorio | ✅ 0 rotos |

### Pendientes

- Confirmar la instancia EC2 definitiva y desplegar el backend con `RolesFilter`.
- Validar la migración contra la Supabase real con credenciales.
- El backend desplegado actualmente permite a roles no administradores listar
  usuarios; hay que alinear ese control de acceso antes de la defensa.
- Preparar la defensa individual (MVVM, offline-first, GPS, Cognito, C4).

---

## Sesión 2026-11-30 — versión `v3.1` (`1.8.1`): Flow, Retrofit y tests de ViewModel

### Objetivo

Aplicar sobre una rama nueva (`v3.1`) los puntos que faltaban del proyecto de referencia: consultas `Flow`, capa remota separada, Retrofit tipado y pruebas de ViewModel con repositorio falso. `v3`, `v2.0` y `master` no se tocan.

### Cambios realizados

#### 1. Room con `Flow`

- `SyncPassDao` agrega consultas `Flow` para proyectos, responsables, eventos, inscripciones e inscritos.
- `SyncPassRepository` expone `observarProyectos`, `observarEventos`, `observarEventosByProyecto`, `observarInscripciones` y `observarInscritosByEvento`.
- Docente, Beneficiario y Voluntario observan los flujos y cancelan la colección anterior al cambiar de proyecto/evento.

#### 2. Retrofit y capa remota

- `SupabaseApi` declara las operaciones PostgREST con Retrofit y `@Url`.
- `SupabaseClient` usa `SupabaseApi` y centraliza el manejo de errores.
- `SupabaseDataSource` + `DefaultSupabaseDataSource` separan la red del repositorio.
- `NetworkModule` agrega el interceptor de `apikey`/`Authorization` y construye Retrofit.
- `RepositoryModule` vincula la capa remota.

#### 3. Pruebas de ViewModel

- `FakeSyncPassRepository` implementa el contrato con datos vacíos configurables.
- `AdminViewModelTest` verifica la carga de usuarios y roles con `Dispatchers.Main` de prueba.
- Se agrega `kotlinx-coroutines-test` 1.10.2.

#### 4. Versión

- `versionName = "1.8.1"` y `versionCode = 5`.
- Rama `v3.1` separada de `v3`.

### Verificación

| Prueba | Resultado |
| --- | --- |
| `./gradlew :app:compileDebugKotlin --offline` | ✅ Sin errores |
| `./gradlew :app:testDebugUnitTest --offline` | ✅ 73 pruebas, 0 fallos |
| `./gradlew :app:jacocoDebugUnitTestReport --offline` | ✅ 82,6% instrucciones · 78,6% ramas · 94,1% líneas |
| `./gradlew :app:assembleDebug --offline` | ✅ APK `1.8.1` |

### Pendientes

- [ ] Verificar en emulador los flujos de Docente, Beneficiario y Voluntario.
- [ ] Probar Retrofit contra Supabase cuando haya credenciales.
- [ ] Ampliar las pruebas de ViewModel a los otros paneles.
- [ ] Mergear `v3.1` a `v3` solo después de la validación.

---

## Sesión 2026-11-30 — versión `v3` (`1.8.0`): Hilt y repositorio inyectable

### Objetivo

Crear una versión 3 en la rama `v3` aplicando inyección de dependencias (Hilt), repositorio como interfaz e implementación inyectable, y configuración de red centralizada, sin modificar `master` ni el tag `v2.0`.

### Cambios realizados

#### 1. Hilt

- `SyncPassApplication` con `@HiltAndroidApp` y seed inicial de Room.
- `DatabaseModule` provee `SyncPassDatabase` y `SyncPassDao`.
- `NetworkModule` provee un `OkHttpClient` con timeouts y logging HTTP solo en `debug`.
- `RepositoryModule` vincula `SyncPassRepository` con `DefaultSyncPassRepository`.
- `MainActivity` usa `@AndroidEntryPoint`; los paneles usan `hiltViewModel()`.

#### 2. Repositorio inyectable

- `SyncPassRepository` deja de ser un `object` global y pasa a ser una **interfaz** en `domain/repository`.
- `DefaultSyncPassRepository` es `@Singleton` y recibe `Context`, `SyncPassDatabase` y `SupabaseClient`.
- Se elimina `SyncPassRepository.init(context)` y el singleton `SyncPassDatabase.get(context)`.
- Los cinco ViewModels usan `@HiltViewModel` + `@Inject constructor`.

#### 3. Red

- `SupabaseClient` deja de ser `object` y recibe el `OkHttpClient` inyectado.
- El logging HTTP usa `Level.BASIC` solo en debug para no exponer tokens.
- Se agregan Hilt 2.60.1, Hilt Navigation Compose 1.2.0, Navigation Compose 2.8.5 y OkHttp Logging Interceptor 4.12.0.

#### 4. Sincronización en segundo plano

- `SyncWorker` obtiene el repositorio con `EntryPointAccessors`, sin duplicar la base ni el grafo de Hilt.

#### 5. Versión

- `versionName = "1.8.0"` y `versionCode = 4`.
- La rama `v3` se mantiene separada de `master`; `v2.0` no se toca.

### Archivos creados

| Archivo | Para qué |
| --- | --- |
| `SyncPassApplication.kt` | `@HiltAndroidApp` y seed inicial. |
| `domain/repository/SyncPassRepository.kt` | Contrato de datos. |
| `di/DatabaseModule.kt` | Room y DAO. |
| `di/NetworkModule.kt` | OkHttp con logging debug. |
| `di/RepositoryModule.kt` | Binding interfaz → implementación. |

### Archivos modificados

| Archivo | Cambio |
| --- | --- |
| `data/repository/DefaultSyncPassRepository.kt` | Clase `@Singleton` con dependencias inyectadas. |
| `data/remote/SupabaseClient.kt` | Clase con `OkHttpClient` inyectado. |
| `data/local/SyncPassDatabase.kt` | Se retira el singleton manual. |
| `data/sync/SyncWorker.kt` | Entry point de Hilt. |
| `MainActivity.kt` | `@AndroidEntryPoint` y sin `init` global. |
| `ui/panels/*ViewModel.kt` | `@HiltViewModel` + repositorio inyectado. |
| `ui/panels/*Panel.kt`, `DashboardScreen.kt` | `hiltViewModel()`. |
| `app/build.gradle.kts`, `build.gradle.kts`, `libs.versions.toml` | Plugin y dependencias de Hilt. |
| `AndroidManifest.xml` | Registro de `SyncPassApplication`. |

### Verificación

| Prueba | Resultado |
| --- | --- |
| `./gradlew :app:compileDebugKotlin --offline` | ✅ Sin errores |
| `./gradlew :app:testDebugUnitTest --offline` | ✅ 72 pruebas, 0 fallos |
| `./gradlew :app:jacocoDebugUnitTestReport --offline` | ✅ 82,4% instrucciones · 78,6% ramas · 93,7% líneas |
| `./gradlew :app:assembleDebug --offline` | ✅ APK `1.8.0` |
| Arranque con Hilt en emulador | ✅ `SyncPassApplication`, grafo y seed |
| Paneles Admin/Docente/Beneficiario en emulador | ✅ ViewModels Hilt y datos cargados |
| `git status` en `master` | ✅ Sin cambios |

### Pendientes

- [ ] Probar los cuatro paneles y el escáner en emulador/dispositivo.
- [ ] Agregar pruebas de ViewModel con un `SyncPassRepository` falso.
- [ ] Evaluar `Flow` en DAO y Navigation Compose en una próxima versión.
- [ ] Mergear `v3` a `master` solo después de la validación manual.

---

## Sesión 2026-11-30 — orden documental y alineación con SyncPass Web

### Objetivo

Dejar la documentación del móvil alineada con el estado real del código y con la versión web local (`web/` `0.3.0`), corregir métricas y versiones desactualizadas, y sacar del repositorio el video demo, que era una prueba de grabación ya entregada.

### Cambios realizados

#### 1. Proyecto hermano web

- Se documentó la versión web local **Django 5.2 + Tailwind** en `../../web`.
- `ALCANCE.md`, `MAP.md` y `README.md` distinguen el prototipo HTML estático de la aplicación Django funcional.
- La web usa el mismo dataset ficticio del móvil y mantiene su propia documentación (`README.md`, `docs/ARQUITECTURA_WEB.md`, `docs/REGISTRO.md`).

#### 2. Métricas reales del código

- 46 archivos Kotlin principales y 12.071 líneas (antes se indicaban 43 / 11.121).
- 9 archivos de prueba y 858 líneas; 72 pruebas unitarias.
- 14 documentos Markdown en `docs/` (antes se contaban 12).
- APK debug de ~37 MB.

#### 3. Versiones y dataset corregidos

- Room queda en **versión 10** (antes se indicaba 8 en `REGISTRO.md`/`MAP.md` y 9 en `CAMBIOS.md`).
- Seed final: 22 usuarios, 4 proyectos (uno compartido por dos docentes), 12 eventos (7 pasados y 5 futuros) y 105 inscripciones.
- `CAMBIOS.md` alinea la sección `1.7.0` con el seed definitivo y renumera sus subsecciones.

#### 4. Video demo

- `syncpass_demo.mp4` se eliminó del repositorio: era una prueba de grabación ya entregada y no debe versionarse.
- `DEMO_AUTOMATICA.md` sigue siendo la guía para regenerarlo con `tools/demo_80s.py` cuando se necesite.

### Archivos actualizados

| Archivo | Cambio |
| --- | --- |
| `docs/ALCANCE.md` | Web local fuera del APK y entregable complementario. |
| `docs/MAP.md` | Web Django, Room 10 y fecha de actualización. |
| `docs/README.md` | Proyecto hermano web y enlace a su arquitectura. |
| `docs/AVANCES.md` | Métricas, documentos y estado de la web. |
| `docs/CAMBIOS.md` | Dataset, versión de Room y numeración de secciones. |
| `docs/ARQUITECTURA.md` | Versión vigente de Room. |
| `docs/users.md` | Fecha de actualización del dataset. |
| `README.md` | Referencia al proyecto hermano y al script de la demo. |

### Verificación

| Prueba | Resultado |
| --- | --- |
| Conteo de archivos y líneas Kotlin | ✅ 46 principales · 12.071 líneas · 9 de prueba · 858 líneas |
| Conteo de pruebas | ✅ 72 casos en 9 archivos |
| Dataset del seed | ✅ 22 usuarios · 4 proyectos · 12 eventos · 105 inscripciones |
| Versión de Room | ✅ `version = 10` |
| Video demo | ✅ MP4 eliminado del repositorio y cubierto por `.gitignore` |
| `git status` | ✅ Solo cambios documentales pendientes de commit |

### Pendientes

- [ ] Decidir el backend definitivo (Spring Boot/EC2, Supabase/PostgREST o Django).
- [ ] Ejecutar la verificación manual completa en dispositivo.
- [ ] Preparar la defensa individual.
- [ ] Mantener sincronizada la documentación de la web con `SyncPass-Web/docs`.

---

## Sesión 2026-11-21 — versión `1.7.0`

### Objetivo

Alinear la demo con la separación de actividades por docente, ampliar los datos ficticios, dar una imagen corporativa a los perfiles y agregar modo oscuro con preferencia persistente.

### Cambios realizados

#### 1. Visibilidad por rol

- Cada docente ve solo los proyectos donde es coordinador o responsable docente.
- Cada voluntario ve solo los eventos donde está asignado.
- El administrador (super usuario) sigue viendo todos los proyectos, eventos y usuarios.
- Se eliminó el fallback que mostraba todo el catálogo local cuando un docente no tenía proyectos.

#### 2. Dataset demo ampliado

- 3 docentes, 4 proyectos (uno compartido por dos docentes), 12 eventos y 3 voluntarios.
- 14 beneficiarios y 105 inscripciones con asistencias y encuestas para los informes.
- Room sube a la versión `10`; al ser una demo se regenera el seed.

#### 3. Perfiles y credenciales corporativas

- Los perfiles se muestran como **Rol - Nombre Apellido** en el acceso rápido.
- Todos los correos usan el dominio `@syncpass.cl` (`nombre.apellido@syncpass.cl`).
- Los nombres de usuario también se alinearon con el correo.

#### 4. Saludos personalizados

- “Hola, Nombre” en los paneles de Administrador, Docente, Voluntario y Beneficiario.
- Se usa el primer nombre del perfil autenticado.

#### 5. Modo oscuro

- Selector **Automático / Claro / Oscuro** en el login y en la barra superior.
- La preferencia se guarda en `SharedPreferences` y sobrevive al cierre de la app.
- Las barras de estado y navegación se ajustan al tema activo.
- `InfoBanner`, `StatusChip` y la confirmación de login se adaptaron al modo oscuro.

#### 6. Flujo QR del beneficiario

- El pase QR se habilita al inscribirse (RF-10 / CU-03).
- El voluntario lo escanea en terreno para acreditar la asistencia (RF-11 / CU-04).
- La tarjeta muestra el estado **Asistió** y un aviso para presentar el pase al voluntario.

#### 7. Desglose por evento en el resumen del docente

- El resumen muestra el **proyecto actual** con sus fechas y estado.
- Nueva tarjeta **Eventos del proyecto** con todos los eventos (no solo 4).
- Cada evento muestra nombre, fecha, recinto, estado, **inscritos**, **asistencias** y **encuestas**.
- El próximo evento ahora indica cuántos inscritos tiene sobre el total de cupos.
- Si el docente tiene varios proyectos, aparecen botones para cambiar de proyecto sin salir del resumen.

#### 8. Bloques visualmente distintos en el resumen docente

- **Próximo evento:** acento rojo/coral.
- **Proyectos activos:** acento azul.
- **Eventos del proyecto:** acento verde.
- Cada bloque usa `AccentCard`: franja superior, borde y fondo levemente teñido, además de un punto y título del mismo color.
- Se mantiene la legibilidad en modo claro y oscuro.

#### 9. Sincronización compacta

- Se eliminó la fila permanente “SINCRONIZACIÓN / Sin registros pendientes / Sincronizar ahora”.
- En su lugar hay un icono **⟳** junto a la fecha, con contador de pendientes.
- Al presionarlo se abre un menú con el mensaje de estado y la acción **Sincronizar ahora**.
- El mensaje de modo local sigue disponible dentro del menú.

#### 10. Limpieza de avisos de modo local

- Se quitaron los banners persistentes “Modo local/demo activo” del dashboard y de los paneles.
- El detalle del modo local se mantiene únicamente dentro del menú del icono de sincronización.
- Con esto la pantalla prioriza el saludo, el proyecto, las métricas y los eventos.

#### 11. Métricas contrastantes y coherencia temporal

- Se amplió el seed a 9 eventos (6 pasados y 3 futuros); con el proyecto compartido del punto 12 el total final queda en 12 eventos (7 pasados y 5 futuros).
- Los eventos pasados quedan `FINALIZADO` con asistencias, encuestas y comentarios; los futuros quedan `PROGRAMADO` sin registros.
- Se agregaron ejemplos de métricas muy buenas y muy malas para analizar decisiones:

| Evento | Inscritos | Asistencias | Encuestas | Satisfacción |
| --- | ---: | ---: | ---: | ---: |
| 201 — Smartphone Básico | 12 | 11 (92%) | 10 | 3.70 |
| 202 — Trámites Digitales | 10 | 2 (20%) | 2 | 1.50 |
| 203 — Huerto Primera Jornada | 10 | 2 (20%) | 2 | 1.50 |
| 204 — Correo y Trámites | 10 | 8 (80%) | 6 | 3.17 |
| 205 — Seguridad Digital | 9 | 3 (33%) | 2 | 1.50 |
| 206 — Huerto Segunda Jornada | 12 | 11 (92%) | 9 | 3.89 |
| 207, 208 y 209 | 7, 8 y 9 | 0 | 0 | — |

- El bloque **Próximo evento** ahora toma el siguiente evento futuro, no el primero pasado.
- El beneficiario no puede inscribirse a eventos pasados; los pasados ya no muestran un pase QR vigente.
- El resumen del docente sigue mostrando todos los eventos, con el detalle de cada uno para comparar.

#### 12. Proyecto compartido por dos docentes

- Se agregó el proyecto `104` **“Ciudadanía Digital para Adultos Mayores”**.
- Andrés Morales es el coordinador y **Paula Herrera también queda como docente responsable** del mismo proyecto.
- Ambos ven el proyecto en su panel y la tarjeta muestra **“Docentes a cargo: Andrés Morales, Paula Herrera”**.
- Los eventos `210`, `211` y `212` también tienen a ambos docentes como responsables, además del voluntario Matías Contreras.
- El evento pasado `210` tiene 8 inscritos, 6 asistencias, 4 encuestas y satisfacción 3.25/4; los futuros `211` y `212` quedan solo programados.
- Esto permite probar la asignación múltiple de docentes y la interacción de la API/repositorio con varios responsables.

#### 13. Grabación automática de la demo

- Se agregó `tools/demo_80s.py`, que automatiza el flujo completo por roles.
- Graba en dos segmentos verticales (720×1280, MP4/H.264) y los une con `ffmpeg`.
- La grabación empieza después del login, así que **el acceso rápido demo no aparece**.
- El segmento docente muestra resumen, creación de proyecto con dos docentes, creación de evento y recorrido por pestañas.
- El segmento beneficiario muestra perfil, eventos, inscripción al evento nuevo y pase QR.
- Duración final: ~90 s (54 s docente + 36 s beneficiario).
- Documentación: `docs/DEMO_AUTOMATICA.md`.

#### 14. Acceso rápido vuelve a Administrador

- Al cerrar sesión, el bloque **Acceso rápido de demostración** ahora queda seleccionado en **Administrador**.
- Antes podía quedar en el último rol usado o en Voluntario por defecto.
- Archivo: `ui/login/LoginScreen.kt`.
- Verificación: login → entrar como Administrador → Salir → la fila de roles queda en Administrador.

### Archivos principales

| Archivo | Cambio |
| --- | --- |
| `data/auth/DemoAuth.kt` | Nombres, correos y etiqueta `Rol - Nombre Apellido`. |
| `data/local/LocalSeed.kt` | Seed de 3 docentes, 4 proyectos, 12 eventos y 105 inscripciones. |
| `data/local/SyncPassDao.kt` | Consultas de proyectos por docente y eventos por voluntario. |
| `data/local/SyncPassDatabase.kt` | Versión de Room 10. |
| `data/repository/SyncPassRepository.kt` | Reglas de visibilidad por rol. |
| `ui/panels/*` | Saludos por perfil, filtros, estado QR y desglose por evento del docente. |
| `ui/components/Common.kt` | `AccentCard` y `SectionTitle` con acento de color. |
| `ui/components/SyncStatusButton.kt` | Icono de sincronización con contador y menú de estado. |
| `ui/dashboard/DashboardScreen.kt` | Integración del icono de sincronización en la fila de fecha. |
| `ui/panels/AdminPanel.kt`, `DocentePanel.kt`, `VoluntarioPanel.kt`, `BeneficiarioPanel.kt` | Retiro de banners de modo local. |
| `data/local/LocalSeed.kt` | 12 eventos, proyecto compartido por dos docentes y métricas contrastantes. |
| `tools/demo_80s.py` | Automatización de la demo y grabación por segmentos. |
| `ui/login/LoginScreen.kt` | Rol inicial del acceso rápido: Administrador. |
| `ui/panels/BeneficiarioViewModel.kt` | Bloqueo de inscripción a eventos pasados. |
| `ui/theme/ThemeMode.kt` | Enum de tema y persistencia. |
| `ui/components/ThemeModeSelector.kt` | Selector compacto y menú de tema. |
| `ui/theme/Theme.kt` | `LocalDarkTheme` y proveedor del tema. |
| `MainActivity.kt` | Estado del tema, persistencia y barras del sistema. |

### Verificación ejecutada

| Prueba | Resultado |
| --- | --- |
| `./gradlew :app:assembleDebug` | ✅ Compila |
| Emulador Pixel 4 / Android 17 | ✅ Modo oscuro, persistencia y barras del sistema |
| Login Docente / Voluntario / Beneficiario / Administrador | ✅ Saludo con el nombre del perfil |
| Aislamiento de proyectos | ✅ Cada docente ve su proyecto; el admin ve los 3 |
| QR del beneficiario | ✅ Disponible al inscribirse y escaneable por el voluntario |
| Desglose por evento | ✅ Proyecto, inscritos, asistencias y encuestas visibles por evento |
| Bloques distinguibles | ✅ Rojo, azul y verde en modo claro y oscuro |
| Sincronización compacta | ✅ Icono ⟳, contador de pendientes y mensaje al presionar |
| Pantalla limpia | ✅ Sin avisos persistentes de modo local |
| Métricas de decisión | ✅ Contraste 92%/3.7 vs. 20%/1.5 |
| Fechas coherentes | ✅ Futuros programados sin registros; pasados finalizados con todo |
| Proyecto con dos docentes | ✅ Visible para Andrés y Paula; muestra ambos responsables |
| Video demo | ✅ MP4 vertical 720×1280, ~90 s, sin acceso demo |
| Rol inicial | ✅ Tras logout, acceso rápido en Administrador |

### Documentación actualizada

- `docs/CAMBIOS.md`: versión `1.7.0`.
- `docs/users.md`: perfiles, correos y dataset.
- `docs/README.md`: funcionalidades y credenciales.
- `docs/AVANCES.md`: dataset ampliado.
- `../../mockups/MOCKUPS.md` y `../../mockups/index.html`: nombres/correos de ejemplo.
- `docs/MAP.md`: archivos nuevos y versión de Room.

### Pendientes

- [ ] Revisar el resto de los mockups ASCII si se quiere actualizar cada nombre de ejemplo.
- [ ] Probar el modo oscuro en un dispositivo físico.
- [ ] Separar formalmente el rol “Administrador de la Aplicación” del resto de administradores, si la rúbrica lo exige.

---

## Sesión 2026-11-17 — versión `1.6.0`

### Objetivo

Permitir que un evento creado sin coordenadas pueda georreferenciarse después, desde su propia tarjeta, sin volver obligatorio el GPS en el formulario de alta. El docente puede leer la ubicación actual si está en el recinto o pegar un enlace de Google Maps / un par de coordenadas. Si no configura nada, el evento sigue funcionando y las asistencias quedan como `SIN_VALIDACION`.

### Cambios realizados

#### 1. Estado GPS visible en la tarjeta del evento

- La tarjeta muestra **“GPS: ‑33.51130, ‑70.75800 · radio 100 m”** cuando el evento ya tiene punto de referencia.
- Si no lo tiene, muestra **“GPS: sin coordenadas · las asistencias quedan SIN VALIDACIÓN”**.
- Nuevo botón **“Configurar ubicación GPS”** / **“Cambiar ubicación GPS”** en cada evento.

#### 2. Diálogo “Ubicación GPS del evento”

- Recuerda que configurar el GPS **no es obligatorio** para guardar el evento.
- **“Usar mi ubicación actual”**: solicita permiso de ubicación si hace falta y muestra el punto y la precisión informada por el GPS.
- Campo para **pegar un enlace de Google Maps** o un par `latitud, longitud`; el botón “Leer coordenadas” lo interpreta.
- Permite **cambiar el radio** (20/40/60/80/100 m) en el mismo diálogo.
- **“Quitar ubicación GPS”** vuelve a dejar el evento sin validación.
- El botón de guardar se etiqueta **“Guardar ubicación”** o **“Guardar sin GPS”** según el caso.

#### 3. Lectura de enlaces y coordenadas

- `CoordenadasParser` reconoce:
  - par simple `-33.51130, -70.75800` (coma o punto y coma);
  - enlaces con `@lat,lng`;
  - parámetros `?q=`, `?ll=`, `?center=`, `?destination=`, `?sll=`, `?daddr=`;
  - formato interno `!3d…!4d…` de Google Maps;
  - esquema `geo:lat,lng`.
- Acepta el signo menos unicode (`−`) y espacios no separables.
- Rechaza latitudes fuera de [-90, 90], longitudes fuera de [-180, 180] y textos sin coordenadas.
- Detecta enlaces cortos (`maps.app.goo.gl`) y explica que requieren abrirlos en el navegador para copiar la URL completa.

#### 4. Calidad y seguridad de la referencia

- `UbicacionEventoValidator` advierte cuando la precisión de la captura supera la mitad del radio elegido y sugiere un radio mayor (máximo 100 m).
- Una lectura con precisión mayor a 250 m **no se acepta como referencia**: se debe reintentar o usar un enlace. Guardar sin GPS sigue permitido.

#### 5. Persistencia y estado

- `SyncPassRepository.updateEventoUbicacion(...)` guarda solo `latitud`, `longitud` y `radioValidacionMetros`, sin revalidar fechas, cupos ni responsables.
- Exige que latitud y longitud vengan ambos o ninguno.
- Actualiza Room primero y hace *best-effort* contra Supabase cuando está disponible; sin red, el cambio queda local.
- `DocenteViewModel.configurarUbicacion(...)` refleja el cambio en el estado sin recargar toda la lista.
- La versión de la app sube a `1.6.0` (`versionCode 2`).

### Archivos creados

| Archivo | Para qué |
| --- | --- |
| `data/model/UbicacionEvento.kt` | `CoordenadasEvento`, `CoordenadasParser` y `UbicacionEventoValidator`. **Código puro.** |
| `ui/components/UbicacionEventoDialog.kt` | Diálogo de configuración GPS con permiso, lectura actual y pegado de enlaces. |
| `app/src/test/.../UbicacionEventoTest.kt` | 22 casos de parseo, validación y precisión. |
| `app/src/test/.../UbicacionesChileTest.kt` | 4 casos del catálogo territorial (cobertura del seed de regiones). |

### Archivos modificados

| Archivo | Cambio |
| --- | --- |
| `ui/panels/DocentePanel.kt` | Estado GPS en la tarjeta, botón y apertura del diálogo. |
| `ui/panels/DocenteViewModel.kt` | `configurarUbicacion(...)`. |
| `data/repository/SyncPassRepository.kt` | `updateEventoUbicacion(...)` con validación y persistencia local/remota. |
| `app/build.gradle.kts` | `versionName = "1.6.0"`, `versionCode = 2`. |
| `docs/*` | Registro, cambios, avances, requisitos, alcance, mapa, mockups y README. |

### Decisiones y supuestos

| Decisión | Motivo |
| --- | --- |
| El alta no pide coordenadas y el guardado no las exige. | El docente puede crear el evento desde otro lugar; el GPS se coordina después. |
| Configurar el GPS desde la tarjeta y no desde el formulario. | Separa “crear la actividad” de “georreferenciar el recinto” y evita revalidar todo el evento. |
| No mostrar latitud/longitud como campos manuales. | Un usuario no conoce coordenadas; se leen del dispositivo o se interpretan desde un enlace. |
| Aceptar enlaces de Google Maps. | Es la forma natural en que un docente comparte la ubicación por mensajería. |
| Advertir por precisión y bloquear lecturas > 250 m. | Evita fijar un punto tan impreciso que rechace asistencias reales. |
| Sugerir radio ≥ 2 × precisión. | La tolerancia del validador cubre el error del escaneo, no el error del punto de referencia. |
| Guardar sin GPS sigue siendo válido. | No rompe la demo ni los eventos ya creados; la asistencia queda `SIN_VALIDACION`. |

### Verificación ejecutada

| Comando | Resultado |
| --- | --- |
| `./gradlew :app:testDebugUnitTest --offline` | ✅ 72 pruebas, 0 fallos |
| `./gradlew :app:jacocoDebugUnitTestReport --offline` | ✅ 82,7% instrucciones · 79,3% ramas · 94,1% líneas |
| `./gradlew :app:assembleDebug --offline` | ✅ APK generado (~37 MB) |
| `UbicacionEventoTest` | ✅ 22 casos |
| `UbicacionesChileTest` | ✅ 4 casos |

### Pendientes

- [ ] Verificar manualmente en dispositivo: permiso de ubicación, lectura GPS, enlace de Google Maps y guardado sin GPS.
- [ ] Sincronizar `latitud`, `longitud` y `radio_validacion_metros` con el esquema remoto cuando Supabase esté disponible (hoy es *best-effort*).
- [ ] Agregar la pantalla del diálogo a `../../mockups/index.html` si se regenera la presentación.
- [ ] Evaluar un selector en mapa como alternativa al enlace (requiere API key de Google Maps u OSM).

### Dónde mirar si hay que cambiar algo

| Tema | Archivo principal | Qué tocar |
| --- | --- | --- |
| Lectura de enlaces/coordenadas | `data/model/UbicacionEvento.kt` | `CoordenadasParser`. |
| Regla de precisión y radio | `data/model/UbicacionEvento.kt` | `UbicacionEventoValidator`. |
| Diálogo y permisos | `ui/components/UbicacionEventoDialog.kt` | Textos, flujo de captura o pegado. |
| Tarjeta y botón | `ui/panels/DocentePanel.kt` | Estado GPS y apertura del diálogo. |
| Persistencia | `SyncPassRepository.kt` | `updateEventoUbicacion`. |
| Estado de la UI | `DocenteViewModel.kt` | `configurarUbicacion`. |
| Pruebas | `UbicacionEventoTest.kt`, `UbicacionesChileTest.kt` | Casos nuevos de parseo y precisión. |

---

## Sesión 2026-11-16 — versión `1.5.0`

### Objetivo

Permitir elegir un perfil demo por rol y asignar varios responsables (docentes y voluntarios) a proyectos y eventos, dejando un historial de altas y bajas para saber quién estuvo a cargo y cuándo cambió.

### Cambios realizados

#### 1. Acceso demo con selector de rol y perfil

- El acceso rápido ahora muestra una fila de roles: **Administrador, Docente, Voluntario y Beneficiario**.
- Al elegir un rol se listan sus perfiles ficticios con nombre, correo y descripción.
- Por defecto queda seleccionado **Voluntario** para facilitar la prueba de acreditación.
- `DemoAuth` contiene al menos dos perfiles por rol y `accountsFor(role)` devuelve la lista.
- `session(account)` genera la sesión del perfil elegido; `session(role)` se mantiene para compatibilidad.

#### 2. Responsables múltiples

- Proyectos: docentes **y voluntarios** a cargo.
- Eventos: docentes **y voluntarios** responsables.
- Se pueden agregar y quitar personas en cualquier edición.
- Un evento puede tener un equipo distinto al de su proyecto.
- En creación de evento se preseleccionan los docentes del proyecto.

#### 3. Historial de responsables

- Nueva tabla local `responsable_historial`.
- Registra `AGREGADO` o `ELIMINADO`, persona, rol, fecha y quién hizo el cambio.
- Un cambio de rol se registra como baja + alta.
- El botón **“Historial de responsables”** abre un diálogo en las tarjetas de proyecto y evento.
- El cálculo de cambios vive en `Responsables.kt` y tiene pruebas propias.

#### 4. Perfiles y administración

- La gestión de usuarios/roles sigue en **Administrador → Usuarios**: allí se agregan, editan y eliminan docentes, voluntarios y beneficiarios.
- Al eliminar un usuario se limpian sus asignaciones actuales para no dejar responsables huérfanos.
- El historial conserva el nombre registrado en el momento del cambio.

#### 5. Base de datos y seed

- `proyecto_docente` se reemplaza por la tabla genérica `responsable_cache`.
- Room sube a **versión 5** con migración destructiva.
- El seed asigna docentes y voluntarios al proyecto `101`, al evento `201`, al `203` y docentes al evento `202`.

### Archivos creados

| Archivo | Para qué |
| --- | --- |
| `data/model/Responsables.kt` | Constantes de rol/tipo/acción y cálculo de altas/bajas. |
| `data/local/Entities.kt` (`ResponsableEntity`) | Responsables actuales de proyectos y eventos. |
| `data/local/Entities.kt` (`ResponsableHistorialEntity`) | Historial de cambios. |
| `app/src/test/.../ResponsablesTest.kt` | 3 pruebas de altas, bajas y cambio de rol. |

### Archivos modificados

| Archivo | Cambio |
| --- | --- |
| `data/auth/DemoAuth.kt` | Catálogo de 12 perfiles y selección por cuenta. |
| `ui/login/LoginScreen.kt` | Selector de rol y lista de perfiles demo. |
| `MainActivity.kt` | Inicia sesión con el perfil demo elegido. |
| `data/model/Models.kt` | Voluntarios en proyecto, responsables en evento, ids en `EventoInput`. |
| `data/local/SyncPassDao.kt` | Consultas de responsables, historial y limpieza por usuario/proyecto. |
| `data/local/SyncPassDatabase.kt` | Versión 5 y nuevas entidades. |
| `data/local/LocalSeed.kt` | Responsables demo. |
| `data/repository/SyncPassRepository.kt` | Guardado, lectura e historial de responsables; limpieza al eliminar. |
| `ui/panels/DocenteViewModel.kt` | Voluntarios, historial y nuevas firmas de alta/edición. |
| `ui/panels/DocentePanel.kt` | Selectores de docentes/voluntarios, historial en tarjetas y diálogo. |
| `app/src/test/.../DemoAuthTest.kt` | Validación de varios perfiles por rol. |

### Decisiones y supuestos

| Decisión | Motivo |
| --- | --- |
| Usar una tabla genérica de responsables | Unifica docentes y voluntarios para proyectos y eventos. |
| Registrar solo altas/bajas efectivas | Evita historial lleno de cambios sin efecto. |
| Guardar nombre del responsable en el historial | El historial sigue siendo legible aunque el usuario se elimine. |
| Responsables e historial local-first | El esquema remoto todavía no tiene estas tablas; se documenta como deuda. |
| Etapa actual: pruebas locales | Primero se aseguran validaciones y CRUD en Room. Supabase está offline y se integrará después con su modelo definitivo. |
| Preseleccionar docentes del proyecto en el evento | Reduce pasos y asegura un responsable inicial. |

### Verificación ejecutada

| Comando | Resultado |
| --- | --- |
| `./gradlew :app:compileDebugKotlin` | ✅ Sin errores |
| `./gradlew :app:testDebugUnitTest` | ✅ 46 pruebas, 0 fallos |
| `ResponsablesTest` | ✅ 3 casos |
| `DemoAuthTest` | ✅ 4 casos |

### Pendientes

- [ ] Llevar `responsable_cache` y `responsable_historial` al esquema de Supabase.
- [ ] Refrescar la lista de voluntarios al volver de Administrador después de crear uno.
- [ ] Verificar manualmente el historial con varias altas y bajas en proyecto y evento.
- [ ] Definir si se requiere un “responsable principal” además de la lista.

### Dónde mirar si hay que cambiar algo

| Tema | Archivo principal | Qué tocar |
| --- | --- | --- |
| Perfiles demo | `data/auth/DemoAuth.kt` | Agregar/quitar cuentas y roles. |
| Selector de perfiles | `ui/login/LoginScreen.kt` | `DemoAccessCard`. |
| Responsables actuales | `ResponsableEntity` + `SyncPassRepository.kt` | Guardado y lectura. |
| Historial | `ResponsableHistorialEntity` + `guardarResponsables` | Acciones y fechas. |
| UI de asignación | `ui/panels/DocentePanel.kt` | Formularios de proyecto/evento. |
| Regla de cambios | `data/model/Responsables.kt` | Cálculo de agregados/eliminados. |
| Pruebas | `ResponsablesTest.kt`, `DemoAuthTest.kt` | Casos nuevos. |

---

## Sesión 2026-11-16 — versión `1.4.0`

### Objetivo

Desde la pestaña **Proyectos**, el botón **“Ver eventos”** debe abrir directamente la pestaña **Eventos** con ese proyecto seleccionado. Si el proyecto no tiene eventos, la app debe indicarlo claramente.

### Cambios realizados

#### 1. Navegación de Proyectos a Eventos

- `ProyectosTab` recibe `onOpenEventos`.
- Al presionar **“Ver eventos”**, el panel llama a `selectProyecto(id)` y cambia a la pestaña `Eventos` (`tab = 2`).
- Ya no es necesario seleccionar el proyecto y luego cambiar de pestaña manualmente.

#### 2. Conteo de eventos por proyecto

- `DocenteUiState` incorpora `eventosPorProyecto`.
- Al cargar el panel Docente se cuentan los eventos de los proyectos del docente.
- El conteo se actualiza al crear o eliminar eventos y al recargar el proyecto seleccionado.

#### 3. Aviso de proyecto sin eventos

- Cada tarjeta de proyecto muestra:
  - **“N eventos creados.”** si tiene actividades.
  - **“Aún no tiene eventos creados.”** si está vacío.
- Mientras se cargan los eventos se muestra “Cargando eventos del proyecto…” para no confundirlo con un proyecto vacío.
- Si se entra a Eventos sin actividades, el estado vacío indica el nombre del proyecto:
  **“El proyecto «…» aún no tiene eventos creados.”**

### Archivos modificados

| Archivo | Cambio |
| --- | --- |
| `ui/panels/DocentePanel.kt` | Botón “Ver eventos” cambia de pestaña; conteo y aviso en la tarjeta; estado vacío con nombre del proyecto. |
| `ui/panels/DocenteViewModel.kt` | `eventosPorProyecto` y actualización al cargar/crear/eliminar. |

### Decisiones y supuestos

| Decisión | Motivo |
| --- | --- |
| Cambiar de pestaña incluso si el proyecto no tiene eventos. | El estado vacío explica la situación y deja al docente en el lugar correcto para crear el primero. |
| Calcular el conteo en memoria desde los eventos cargados. | Evita un cambio de esquema o un endpoint nuevo. |
| Mantener el filtro por proyecto existente. | No duplica lógica de selección. |

### Verificación ejecutada

| Comando | Resultado |
| --- | --- |
| `./gradlew :app:compileDebugKotlin` | ✅ Sin errores |
| `./gradlew :app:testDebugUnitTest` | ✅ 42 pruebas, 0 fallos |

### Pendientes

- [ ] Verificar manualmente con un proyecto sin eventos y con un proyecto con varios eventos.
- [ ] Revisar si el conteo debe provenir de una consulta agregada en modo remoto con muchos datos.

### Dónde mirar si hay que cambiar algo

| Tema | Archivo principal | Qué tocar |
| --- | --- | --- |
| Cambio de pestaña desde Proyectos | `ui/panels/DocentePanel.kt` | `ProyectosTab` y `onOpenEventos`. |
| Conteo por proyecto | `ui/panels/DocenteViewModel.kt` | `eventosPorProyecto` y `loadEventosInternal`. |
| Mensaje sin eventos | `ui/panels/DocentePanel.kt` | Tarjeta de proyecto y estado vacío de `EventosTab`. |

---

## Sesión 2026-11-16 — versión `1.3.0`

### Objetivo

Impedir que un evento se programe fuera del período de vigencia del proyecto. El evento debe comenzar en la fecha de inicio del proyecto o después, y terminar en la fecha de término o antes.

### Cambios realizados

#### 1. Validación de período

- `FechaValidator.rangoDentroDePeriodo(...)` compara el rango del evento con el del proyecto.
- `FechaValidator.mensajeErrorPeriodo(...)` entrega un mensaje claro con la fecha límite.
- Como el proyecto guarda solo fecha, su **último día completo** es válido: un evento puede terminar a las 20:00 del último día.

#### 2. Formulario de alta y edición

- El formulario muestra **“Período del proyecto: …”** bajo las fechas del evento.
- Si el evento se sale del rango, aparece el mensaje y el botón de guardar queda deshabilitado.
- El diálogo de edición ahora recibe el proyecto completo para conocer sus fechas.

#### 3. Validación en el repositorio

- `createEvento` y `updateEvento` rechazan la operación si el evento queda fuera del período.
- La comprobación usa el proyecto cacheado en Room, por lo que protege también llamadas internas.

### Archivos modificados

| Archivo | Cambio |
| --- | --- |
| `data/model/FechaValidator.kt` | Validación y mensaje de período del proyecto. |
| `data/repository/SyncPassRepository.kt` | Rechazo de eventos fuera de rango. |
| `ui/panels/DocentePanel.kt` | Período visible, error y bloqueo del guardado en alta/edición. |
| `app/src/test/.../FechaValidatorTest.kt` | 5 casos nuevos de período de proyecto. |

### Decisiones y supuestos

| Decisión | Motivo |
| --- | --- |
| El término del proyecto cubre hasta el final del día. | El proyecto usa `yyyy-MM-dd`, sin hora. |
| Validar en UI y repositorio. | La UI evita el error y el repositorio protege llamadas internas. |
| No migrar datos existentes. | La regla se aplica al crear o editar; no es necesario cambiar el esquema. |

### Verificación ejecutada

| Comando | Resultado |
| --- | --- |
| `./gradlew :app:compileDebugKotlin` | ✅ Sin errores |
| `./gradlew :app:testDebugUnitTest` | ✅ 42 pruebas, 0 fallos |
| `FechaValidatorTest` | ✅ 12 casos, 0 fallos |

### Pendientes

- [ ] Verificar manualmente el mensaje al intentar guardar un evento antes o después del proyecto.
- [ ] Definir si un proyecto con fechas modificadas debe revalidar sus eventos existentes.

### Dónde mirar si hay que cambiar algo

| Tema | Archivo principal | Qué tocar |
| --- | --- | --- |
| Regla de período | `data/model/FechaValidator.kt` | `rangoDentroDePeriodo` y `mensajeErrorPeriodo`. |
| Validación de respaldo | `data/repository/SyncPassRepository.kt` | `createEvento` y `updateEvento`. |
| Formulario y mensajes | `ui/panels/DocentePanel.kt` | `EventoForm` y `EventoEditDialog`. |
| Pruebas | `FechaValidatorTest.kt` | Casos antes/después/primer día/último día. |

---

## Sesión 2026-11-16 — versión `1.2.0`

### Objetivo

Evitar errores al configurar la ubicación de un evento: usar un radio cerrado de 20/40/60/80/100 m, agregar región y comuna, y quitar latitud/longitud y la captura GPS del formulario, porque el docente puede crear el evento desde otro lugar. Las coordenadas quedan opcionales para configurarlas más adelante.

### Cambios realizados

#### 1. Radio de validación cerrado

- El campo de texto libre se reemplazó por `RadioValidacionDropdown`.
- Solo se puede elegir **20, 40, 60, 80 o 100 m**.
- `LocationValidator.RADIOS_VALIDOS` y `normalizarRadio(...)` centralizan la regla.
- El repositorio normaliza el radio antes de guardar, incluso si llega un valor antiguo.

#### 2. Región y comuna

- `UbicacionesChile` contiene las 16 regiones y sus comunas.
- `RegionComunaFields` muestra dos listas dependientes: al cambiar la región se recargan las comunas.
- Al cambiar de región, una comuna que no pertenece a la nueva región se limpia.
- Región y comuna se guardan en el modelo, Room y payload remoto.
- Las tarjetas de evento del docente y del voluntario muestran “Ubicación: comuna, región”.

#### 3. Sin latitud/longitud ni GPS en el formulario

- Se eliminaron los campos manuales **Latitud** y **Longitud** del alta y de la edición.
- Se eliminó el botón **“Usar mi ubicación actual”** y el composable `LocationCaptureButton`.
- Al crear un evento queda sin coordenadas y la asistencia se registra como `SIN_VALIDACION`.
- Al editar un evento existente se conservan sus coordenadas originales.

#### 4. Base de datos y seed

- Room sube a **versión 4** con `fallbackToDestructiveMigration`.
- El seed de los tres eventos ahora incluye **Metropolitana de Santiago / Maipú**.
- El evento `202` pasó de radio 120 m a **100 m**.

### Archivos creados

| Archivo | Para qué |
| --- | --- |
| `data/model/UbicacionesChile.kt` | Catálogo de regiones y comunas de Chile. |
| `app/src/test/...` (casos nuevos) | Pruebas de normalización de radio dentro de `LocationValidatorTest`. |

### Archivos modificados

| Archivo | Cambio |
| --- | --- |
| `data/model/Models.kt` | `region` y `comuna` en `Evento` y `EventoInput`. |
| `data/local/Entities.kt` | `region` y `comuna` en `EventoEntity`. |
| `data/local/Mappers.kt` | Mapeo de los campos nuevos. |
| `data/local/SyncPassDatabase.kt` | Versión 4. |
| `data/local/LocalSeed.kt` | Región/comuna demo y radio 100 m. |
| `data/location/LocationValidator.kt` | Catálogo de radios y `normalizarRadio`. |
| `data/repository/SyncPassRepository.kt` | `region`/`comuna` en alta y edición; radio normalizado. |
| `ui/components/Selectors.kt` | `OpcionDropdown`, `RegionComunaFields`, `RadioValidacionDropdown`. |
| `ui/panels/DocentePanel.kt` | Formulario sin GPS, con región/comuna y radio cerrado. |
| `ui/panels/DocenteViewModel.kt` | Envía región/comuna al repositorio. |
| `ui/panels/VoluntarioPanel.kt` | Muestra región/comuna en la tarjeta del evento. |
| `app/src/test/.../LocationValidatorTest.kt` | 2 casos nuevos de radio. |

### Decisiones y supuestos

| Decisión | Motivo |
| --- | --- |
| Quitar GPS del alta y de la edición por ahora. | El docente puede crear el evento desde otro lugar; las coordenadas se configurarán en un flujo posterior. |
| Conservar coordenadas al editar. | Evita que un evento ya georreferenciado pierda la validación GPS. |
| Listas cerradas para región y comuna. | Evita errores de escritura y comunas inexistentes. |
| Normalizar el radio en el dominio y en el repositorio. | Protege datos antiguos aunque la UI ya no permita escribirlos. |
| Enviar `region`/`comuna` *best-effort* a Supabase. | El esquema remoto puede no tenerlas todavía. |

### Verificación ejecutada

| Comando | Resultado |
| --- | --- |
| `./gradlew :app:compileDebugKotlin` | ✅ Sin errores |
| `./gradlew :app:testDebugUnitTest` | ✅ 37 pruebas, 0 fallos |
| `LocationValidatorTest` | ✅ 12 casos, 0 fallos |

### Pendientes

- [ ] Configurar coordenadas GPS desde un flujo separado (por ejemplo, acción “Configurar ubicación GPS” en la tarjeta del evento).
- [ ] Llevar `region` y `comuna` al esquema remoto de Supabase.
- [ ] Verificar manualmente en dispositivo/emulador los selectores de región/comuna y el radio cerrado.
- [ ] Actualizar capturas o presentación visual si se regeneran los mockups.

### Dónde mirar si hay que cambiar algo

| Tema | Archivo principal | Qué tocar |
| --- | --- | --- |
| Regiones y comunas | `data/model/UbicacionesChile.kt` | Catálogo y agrupación por región. |
| Selectores de región/comuna/radio | `ui/components/Selectors.kt` | `RegionComunaFields`, `RadioValidacionDropdown`. |
| Radio permitido | `data/location/LocationValidator.kt` | `RADIOS_VALIDOS` y `normalizarRadio`. |
| Formulario de evento | `ui/panels/DocentePanel.kt` | Alta y edición del evento. |
| Persistencia | `Models.kt`, `Entities.kt`, `Mappers.kt` | Campos `region` y `comuna`. |
| Datos demo | `data/local/LocalSeed.kt` | Región/comuna y radio de ejemplo. |

---

## Sesión 2026-11-16 — versión `1.1.0`

### Objetivo

Mejorar la captura de fechas y horas, hacer explícita la relación proyecto–evento, asignar docentes a cargo, validar los rangos de fechas y registrar quién creó/certificó cada dato. Además, mostrar la hora actual en la app.

### Cambios realizados

#### 1. Fecha y hora dinámicas

- Se agregaron `DateField` y `DateTimeField` con calendario y reloj de Material 3.
- Los formularios de proyecto y evento ya no aceptan fechas escritas a mano.
- Si el rango es inválido, se muestra el mensaje y se deshabilita el botón de guardar.
- `LiveClock` muestra fecha larga y hora actualizada cada segundo en la cabecera del dashboard.

#### 2. Relación proyecto–evento

- La pestaña **Eventos** tiene un selector de proyecto.
- El formulario de evento también permite elegir el proyecto (`Evento para: …`).
- Cada tarjeta de evento muestra el proyecto al que pertenece.
- Se eliminó la dependencia de “primero selecciona un proyecto en otra pestaña”.

#### 3. Docentes a cargo

- Se agregó la tabla puente `proyecto_docente` (N:M).
- `DocentesMultiSelect` permite marcar uno o varios docentes al crear/editar un proyecto.
- El docente creador queda preseleccionado.
- Las actividades muestran los docentes heredados del proyecto.

#### 4. Validación de fechas

- `FechaValidator` aplica la regla **término ≥ inicio** para proyectos (`yyyy-MM-dd`) y eventos (`yyyy-MM-ddTHH:mm`).
- El mismo día/hora es válido; un término anterior se bloquea con mensaje.
- La validación también se aplica en el repositorio, no solo en la UI.

#### 5. Auditoría

- Proyectos y eventos guardan `creadoPor` y `creadoEn`.
- La asistencia guarda `registradoPor` y `asistenciaFecha`.
- Se muestra en tarjetas, diálogo de edición y lista de inscritos del voluntario.

#### 6. Base de datos y semilla

- Room sube a **versión 3** con `fallbackToDestructiveMigration`.
- El seed incluye docentes, relaciones `proyecto_docente` y datos de auditoría.
- Al instalar sobre una versión anterior se reconstruye la caché local y se reejecuta el seed.

### Archivos creados

| Archivo | Para qué |
| --- | --- |
| `data/model/FechaValidator.kt` | Regla término ≥ inicio y mensajes de error. |
| `ui/components/DateTimeUtils.kt` | Conversión ISO ↔ millis, formatos de fecha/hora y reloj. |
| `ui/components/DateTimeFields.kt` | `DateField`, `DateTimeField`, `LiveClock`. |
| `ui/components/Selectors.kt` | `ProyectoDropdown`, `DocentesMultiSelect`. |
| `app/src/test/.../FechaValidatorTest.kt` | 7 casos de rangos de fecha/hora. |
| `app/src/test/.../DateTimeUtilsTest.kt` | 7 casos de formatos y reloj. |
| `docs/REGISTRO.md` | Este registro de trabajo. |

### Archivos modificados

| Archivo | Cambio |
| --- | --- |
| `data/model/Models.kt` | `DocenteRef`, docentes en `Proyecto`, auditoría en `Proyecto`/`Evento`/`AsistenciaRef`/`Inscrito`. |
| `data/local/Entities.kt` | `ProyectoDocenteEntity`, `creadoPor`/`creadoEn`, auditoría de asistencia. |
| `data/local/Mappers.kt` | Mapeo de los campos nuevos. |
| `data/local/SyncPassDao.kt` | Consultas de docentes, `markAsistencia` con auditoría. |
| `data/local/SyncPassDatabase.kt` | Versión 3 y nueva entidad. |
| `data/local/LocalSeed.kt` | Docentes, auditoría y relaciones demo. |
| `data/repository/SyncPassRepository.kt` | Docentes por proyecto, validación de fechas, auditoría y `registradoPor`. |
| `ui/panels/DocentePanel.kt` | Pickers, selector de proyecto, multi-select de docentes y textos de auditoría. |
| `ui/panels/DocenteViewModel.kt` | Lista de docentes, creador y nuevas firmas. |
| `ui/panels/VoluntarioPanel.kt` | Envía el nombre del voluntario y muestra quién registró la asistencia. |
| `ui/panels/VoluntarioViewModel.kt` | `registradoPor` en el registro de asistencia. |
| `ui/panels/BeneficiarioPanel.kt` | Muestra el creador del evento. |
| `ui/dashboard/DashboardScreen.kt` | Reloj en la cabecera. |
| `app/build.gradle.kts` | Perímetro JaCoCo para `DateTimeUtils`. |
| `app/src/test/.../MappersTest.kt` | Casos con auditoría. |
| `docs/CAMBIOS.md` | Versión `1.1.0`. |
| `docs/AVANCES.md` | Iteración 7 y métricas. |
| `docs/MAP.md` | Archivos nuevos y Room v3. |
| `docs/ARQUITECTURA.md` | Modelo de datos y auditoría. |
| `docs/REQUISITOS.md` | RF-31 a RF-36, RN-11 a RN-15 y trazabilidad. |
| `../../mockups/MOCKUPS.md` | Wireframes con pickers y selectores. |
| `docs/ALCANCE.md` | Indicadores de pruebas y cobertura. |
| `docs/METODOLOGIA.md` | Cobertura actual. |
| `docs/README.md` | Enlace a este registro. |

### Decisiones y supuestos

| Decisión | Motivo |
| --- | --- |
| Formatos guardados sin cambios (`yyyy-MM-dd` y `yyyy-MM-ddTHH:mm`). | No romper la API remota ni los datos existentes. |
| Relación N:M local en `proyecto_docente`. | Room no tiene N:M nativo; la tabla puente es la forma correcta. |
| El creador se preselecciona como docente. | Garantiza al menos un responsable y reduce clics. |
| Columnas nuevas remotas se envían *best-effort*. | El esquema de Supabase puede no tenerlas todavía. |
| Migración destructiva de Room. | Es una demo; se prioriza simplicidad y reseed automático. |

### Verificación ejecutada

| Comando | Resultado |
| --- | --- |
| `./gradlew :app:compileDebugKotlin --offline` | ✅ Sin errores |
| `./gradlew :app:testDebugUnitTest --offline` | ✅ 35 pruebas, 0 fallos |
| `./gradlew :app:jacocoDebugUnitTestReport --offline` | ✅ 71,9% instrucciones · 82,5% ramas · 90,3% líneas |
| `./gradlew :app:assembleDebug --offline` | ✅ APK ~37 MB |

### Pendientes

- [ ] Verificación manual en dispositivo/emulador: pickers, docentes, auditoría y reloj.
- [ ] Llevar `proyecto_docente` y las columnas de auditoría al esquema remoto de Supabase.
- [ ] Definir si un evento puede cambiar de proyecto al editarlo (hoy el proyecto se muestra fijo).
- [ ] Exportación de informes PDF/CSV y notificaciones (backlog previo).

### Dónde mirar si hay que cambiar algo

| Tema | Archivo principal | Qué tocar |
| --- | --- | --- |
| Selectores de fecha/hora | `ui/components/DateTimeFields.kt` | Calendario, reloj o formato de visualización. |
| Conversión y formatos | `ui/components/DateTimeUtils.kt` | ISO ↔ millis, fecha larga, hora. |
| Regla término ≥ inicio | `data/model/FechaValidator.kt` | Validación y mensajes. |
| Relación proyecto–evento | `ui/components/Selectors.kt` + `DocentePanel.kt` | Selector de proyecto. |
| Docentes a cargo | `proyecto_docente` + `DocentesMultiSelect` | Alta/edición y consulta. |
| Auditoría | `Models.kt`, `Entities.kt`, `Mappers.kt`, repositorio | Campos y persistencia. |
| Reloj del dashboard | `DashboardScreen.kt` + `LiveClock` | Ubicación o formato. |
| Pruebas | `FechaValidatorTest`, `DateTimeUtilsTest`, `MappersTest` | Casos nuevos. |

---

## Sesión 2026-11-15 — versión `1.0.0-demo` (referencia)

- Modo local/demo con seed ficticio.
- Validación GPS con radio y tolerancia.
- Sincronización manual y automática.
- Login demo por rol.
- Pruebas unitarias y documentación inicial.

Detalle completo en `CAMBIOS.md`, sección `9. 1.0.0-demo`.
