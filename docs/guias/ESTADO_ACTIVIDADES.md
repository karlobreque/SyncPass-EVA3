# Estado de las actividades de las guías

> **Leyenda:** ✅ Hecho · 🟡 Adaptado/Parcial · ❌ Pendiente · ⚪ No aplica
>
> Fecha de revisión: 2026-12-04. Evidencia: código del monorepositorio
> `SyncPass-EVA3`, no solo la documentación.
>
> **Actualización 2026-12-04:** app Android `1.11.0` (`versionCode 9`), web
> `1.10.0` y repositorio/documentación `1.10.4`. Android consume el backend
> compartido con la web (`SpringBackendDataSource`), comprueba el health y cae a
> Room/SQLite si la API no responde. El login quedó solo con Cognito (se retiró
> el acceso rápido) y la suite bajó a 78 pruebas al eliminar `DemoAuthTest`.
> La base de login MVVM + AAB firmado sigue vigente (tag `v1.9.0`).

## 1. Guía 00a — Documentación del proyecto

| Actividad de la guía | Estado | Equivalente en el proyecto |
| --- | --- | --- |
| `README.md` con presentación y stack | ✅ | `../../android/README.md` y `../../README.md` |
| `01_SCOPE_AND_REQUIREMENTS.md` | 🟡 | `../../android/docs/ALCANCE.md` + `REQUISITOS.md` |
| `02_BUSINESS_RULES.md` | 🟡 | Reglas RN en `REQUISITOS.md` + validadores (`FechaValidator`, `UbicacionEvento`) |
| `03_USE_CASES_AND_FLOWS.md` | 🟡 | Casos y flujos en `REQUISITOS.md`, `ALCANCE.md` y `ARQUITECTURA.md` |
| `ARCHITECTURE.md` (C4) | ✅ | `../../android/docs/ARQUITECTURA.md` (C1, C2, C3) |
| `DATA_FLOW.md` (offline-first) | ✅ | `ARQUITECTURA.md` + `DefaultSyncPassRepository` + `SyncWorker` |
| `DATABASE.md` (Room) | ✅ | `ARQUITECTURA.md` + `data/local/Entities.kt` |
| `API_ENDPOINTS.md` | ✅ | `../../android/backend/README.md` + `SyncPassBackendApi`/`SpringBackendDataSource` |
| `DESIGN_SYSTEM.md` | 🟡 | `../../mockups/MOCKUPS.md` + `ui/components/Common.kt` |

**Brecha:** los nombres no son idénticos a los de la guía; el contenido sí está
cubierto. Si la evaluación exige los nombres exactos, se pueden crear alias que
enlacen a los documentos actuales.

---

## 2. Guía 01 — Login

| Actividad | Estado | Evidencia / observación |
| --- | --- | --- |
| Formulario Compose + Material 3 | ✅ | `ui/login/LoginScreen.kt` |
| Validación de email/contraseña | ✅ | Validaciones en `LoginViewModel.kt` |
| Estado de carga, error y ver contraseña | ✅ | `isLoading`, `errorMessage`, `passwordVisible` |
| Variables de entorno / sin credenciales en duro | 🟡 | `app/build.gradle.kts` lee `local.properties` y `../web/.env`; no hay plugin `.env` |
| DTO + `AuthApiService` con Retrofit | ❌ | Se reemplazó por AWS Cognito SDK (`CognitoAuthManager`) |
| `AuthRepository` de dominio | ✅ | `data/auth/AuthRepository.kt` + `DefaultAuthRepository` con Hilt |
| `LoginUiState` + `LoginViewModel` | ✅ | `ui/login/LoginUiState.kt` y `LoginViewModel.kt`; `LoginScreen` solo observa estado |
| Persistencia de sesión | 🟡 | La sesión la persiste el SDK de Cognito; no se usa DataStore |
| Login institucional real | ✅ | Probado con Cognito: admin, docente, docente2, voluntario y beneficiario. Sin accesos directos en la UI. |

**Adaptación:** la guía usa un endpoint REST `/api/auth/login`; el proyecto usa
AWS Cognito (requisito de la rúbrica). La frontera `AuthRepository` permite
cambiar de proveedor sin tocar la UI.

---

## 3. Guía 02 — Home con JWT

| Actividad | Estado | Evidencia / observación |
| --- | --- | --- |
| Decodificar el JWT sin librería extra | ✅ | `data/auth/JwtUtils.kt` (Base64 + JSONObject) |
| Leer usuario, correo y roles | ✅ | `JwtUtils.session`, `role`, `email`, `name` |
| Pasar el token de Login a Home | ✅ | `MainActivity` guarda `UserSession` y `SessionTokenStore` |
| `HomeViewModel` + `HomeUiState` | 🟡 | Equivale a `DashboardViewModel`; no usa ADT/sealed state |
| Home por rol | ✅ | `DashboardScreen` elige panel de Admin/Docente/Voluntario/Beneficiario |
| Reutilizar componentes visuales | ✅ | `ui/components/Common.kt`, `MetricCard`, `StatusChip` |
| Navegación con `NavHost` | ❌ | `MainActivity` usa renderizado condicional |
| Cerrar sesión | ✅ | Botón “Salir” + `authManager.signOut()` |

---

## 4. Guía 03 — Android Kotlin y Room

| Actividad | Estado | Evidencia / observación |
| --- | --- | --- |
| Plugin KSP | ✅ | `app/build.gradle.kts` |
| Dependencias Room runtime/ktx/compiler | ✅ | Room 2.8.5 |
| `@Entity` | ✅ | `data/local/Entities.kt` (proyectos, eventos, inscripciones, usuarios, cola) |
| `@Dao` | ✅ | `data/local/SyncPassDao.kt` |
| `@Database` | ✅ | `data/local/SyncPassDatabase.kt`, versión 10 |
| Repository + ViewModel + Flow | ✅ | `DefaultSyncPassRepository`, ViewModels con `StateFlow` |
| Room como fuente local/offline-first | ✅ | Caché + `pending_action` + `SyncWorker` + `RemoteAvailability`/fallback |
| Ejemplo TodoList | ⚪ | Se implementó el dominio real de SyncPass, más completo |

**Brecha menor:** no hay pruebas instrumentadas de Room; las pruebas actuales son
JVM (mappers, reglas y un ViewModel con repositorio falso).

---

## 5. Guía 04 — AAB firmado

| Actividad | Estado | Evidencia / observación |
| --- | --- | --- |
| Crear keystore de subida | ✅ | `app/keystore/upload-keystore.jks` (local, ignorado por Git) |
| `keystore.properties` fuera de Git | ✅ | `keystore.properties` local + `keystore.properties.example` versionado |
| `signingConfigs` en `app/build.gradle.kts` | ✅ | Configuración condicional: si no hay keystore, el build no se rompe |
| Generar `bundleRelease` | ✅ | `app/build/outputs/bundle/release/app-release.aab` (~17 MB) |
| Verificar firma con `jarsigner`/`keytool` | ✅ | `jar verified`; certificado `CN=SyncPass EVA3` |
| Subir a Google Play | ❌ | Fuera del alcance inmediato |

**Nota:** el keystore generado es de **demostración** y no se commitea. Para una
publicación real hay que reemplazarlo por la clave de subida definitiva.

```bash
# Repetir la firma
cd android
./gradlew :app:bundleRelease
jarsigner -verify app/build/outputs/bundle/release/app-release.aab
```

---

## 6. Guía 00b — Propuesta de arquitectura AI-ready

| Actividad | Estado | Evidencia / observación |
| --- | --- | --- |
| MVVM + Hilt | ✅ | ViewModels con `@HiltViewModel`, módulos Hilt |
| Módulos `:app`, `:core`, `:features` | ❌ | Proyecto single-module `:app` |
| Una feature = una carpeta con capas | 🟡 | Paquetes por capa global (`data`, `ui`) |
| ADTs/sealed UI state | ❌ | UiState con data classes y banderas |
| `AGENTS.md` | ❌ | No existe |
| `docs/adr/` | ❌ | No existe |
| Plantillas por rol / prompt pattern | ❌ | No existen |

Es una **propuesta de mejora**, no un requisito de la rúbrica. Aplicarla completa
implicaría una refactorización grande; lo más rentable es adoptar ADTs en Login y
Dashboard y documentar 2–3 ADR.

---

## 7. Guía 00c — Tech stack y login genérico del PDF

| Actividad | Estado | Observación |
| --- | --- | --- |
| Kotlin + Compose + Material 3 | ✅ | Usado en toda la app |
| Hilt | ✅ | `di/` + `@HiltViewModel` |
| Retrofit + OkHttp + Gson | ✅ | Retrofit 2.9, Gson, logging solo en debug |
| Kotlin Serialization | ⚪ | Se usa Gson |
| Login `POST /api/auth/login` | ⚪ | Se usa Cognito; el endpoint genérico no aplica |
| Multi-módulo del PDF | ❌ | Single-module |

---

## 8. Prioridades sugeridas

| Prioridad | Tarea | Impacto |
| --- | --- | --- |
| Alta | Reemplazar el keystore demo por la clave real de entrega | Publicación en Play |
| Media | Añadir `NavHost` para Login/Home | Alinea la guía 02 y mejora navegación |
| Media | DataStore para sesión/tema | Elimina estado en memoria y `SharedPreferences` |
| Media | ADTs en los UiState principales | Menos estados imposibles |
| Baja | Multi-módulo `core/features` | Refactor grande, poca ganancia inmediata |
| Baja | `AGENTS.md` + ADR | Mejora el trabajo con IA y la defensa |

## 9. Verificación de esta iteración (2026-12-04)

| Comando / evidencia | Resultado |
| --- | --- |
| `./gradlew :app:compileDebugKotlin` | ✅ |
| `./gradlew :app:testDebugUnitTest` | ✅ 78 pruebas |
| `./gradlew :app:jacocoDebugUnitTestReport` | ✅ 82,4% instrucciones · 94,0% líneas |
| Backend arriba + health | ✅ 200 y lecturas de usuarios/proyectos/eventos |
| Backend detenido | ✅ Room + aviso “Sin conexión · Room” |
| Web → Android | ✅ 2 proyectos y 3 eventos creados en web visibles en Android |
| `./gradlew :app:bundleRelease` | ✅ AAB firmado (1.10.2; pendiente regenerar para 1.11.0) |
| `jarsigner -verify app-release.aab` | ✅ `jar verified` |
| `keytool -printcert -jarfile app-release.aab` | ✅ `CN=SyncPass EVA3` |
| Backend `./gradlew test` + flujo por rol | ✅ 21/21 comprobaciones |
| Web `npm test` | ✅ 35/35 pruebas en 10 archivos |
| Web `npm run test:coverage` | ✅ 93,9% sentencias · 96,05% líneas |
| Web `npm run build` / `npm run lint` | ✅ 82 módulos · 0 errores (3 advertencias) |
| API Gateway sin token | ✅ `401 Unauthorized` |
| Integraciones API Gateway → EC2 | ✅ `34.227.221.114:8080` |
| Supabase (tablas/RLS) | ❌ 11 tablas con 0 filas; RLS desactivado |
| Servicio en EC2 | 🟡 proceso activo (`cursos-0.1-SNAPSHOT.jar`, `:8080`); falta captura del health |
| Gitflow | `main`/`develop` con Android `1.11.0`; último tag `v1.10.4`; web `1.10.0`; repo/docs `1.10.4` |

> Para la defensa: poder explicar **por qué** se usó Cognito en vez de un
> `/api/auth/login` propio, y **cómo** funciona la sincronización offline, vale
> más que aplicar toda la propuesta de arquitectura.
>
> **Pendientes centralizados:** ver
> [`../../docs/comun/PENDIENTES.md`](../../docs/comun/PENDIENTES.md).
