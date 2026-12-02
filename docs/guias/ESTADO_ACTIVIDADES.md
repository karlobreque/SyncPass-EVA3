# Estado de las actividades de las guías

> **Leyenda:** ✅ Hecho · 🟡 Adaptado/Parcial · ❌ Pendiente · ⚪ No aplica
>
> Fecha de revisión: 2026-12-02. Evidencia: código del monorepositorio
> `SyncPass-EVA3`, no solo la documentación.
>
> **Actualización en curso:** rama `feature/login-mvvm-aab` con respaldo en
> `respaldo/pre-login-mvvm` y tag `v1.9.0-pre-login`. Se están implementando
> Login MVVM y firma AAB; al terminar se actualizan los estados de las guías 01
> y 04.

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
| `API_ENDPOINTS.md` | ✅ | `../../android/backend/README.md` + `SupabaseApi`/`SyncPassBackendApi` |
| `DESIGN_SYSTEM.md` | 🟡 | `../../mockups/MOCKUPS.md` + `ui/components/Common.kt` |

**Brecha:** los nombres no son idénticos a los de la guía; el contenido sí está
cubierto. Si la evaluación exige los nombres exactos, se pueden crear alias que
enlacen a los documentos actuales.

---

## 2. Guía 01 — Login

| Actividad | Estado | Evidencia / observación |
| --- | --- | --- |
| Formulario Compose + Material 3 | ✅ | `ui/login/LoginScreen.kt` |
| Validación de email/contraseña | ✅ | Validaciones en `LoginScreen.kt` |
| Estado de carga, error y ver contraseña | ✅ | `isLoading`, `errorMessage`, `passwordVisible` |
| Variables de entorno / sin credenciales en duro | 🟡 | `app/build.gradle.kts` lee `local.properties` y `../web/.env`; no hay plugin `.env` |
| DTO + `AuthApiService` con Retrofit | ❌ | Se reemplazó por AWS Cognito SDK (`CognitoAuthManager`) |
| `AuthRepository` de dominio | ❌ | La autenticación va directo del Composable al manager |
| `LoginUiState` + `LoginViewModel` | ❌ | El estado vive en `remember` dentro de `LoginScreen` |
| Persistencia de sesión | 🟡 | La sesión la persiste el SDK de Cognito; no se usa DataStore |
| Login institucional real | ✅ | Probado con Cognito: admin, docente, docente2, voluntario y beneficiario |

**Brecha principal:** para cumplir MVVM estricto, extraer `LoginViewModel`,
`LoginUiState` y un `AuthRepository` que envuelva `CognitoAuthManager`.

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
| Room como fuente local/offline-first | ✅ | Caché + `pending_action` + `SyncWorker` |
| Ejemplo TodoList | ⚪ | Se implementó el dominio real de SyncPass, más completo |

**Brecha menor:** no hay pruebas instrumentadas de Room; las pruebas actuales son
JVM (mappers, reglas y un ViewModel con repositorio falso).

---

## 5. Guía 04 — AAB firmado

| Actividad | Estado | Evidencia / observación |
| --- | --- | --- |
| Crear keystore de subida | ❌ | No hay `.jks` ni carpeta `keystore/` |
| `keystore.properties` fuera de Git | ❌ | No existe |
| `signingConfigs` en `app/build.gradle.kts` | ❌ | Solo existe bloque `release` sin firma |
| Generar `bundleRelease` | ❌ | Solo se ha generado APK debug |
| Verificar firma con `jarsigner`/`keytool` | ❌ | Pendiente |
| Subir a Google Play | ❌ | Fuera del alcance inmediato |

**Qué falta para cerrar la guía:**

1. Generar el keystore (con datos reales del responsable).
2. Crear `keystore.properties` y añadirlo a `.gitignore`.
3. Configurar `signingConfigs` y `buildTypes.release`.
4. Ejecutar `./gradlew :app:bundleRelease`.
5. Verificar la huella del AAB contra el keystore.

No se generó el keystore porque requiere nombre, organización, contraseñas y
alias que debe definir el responsable de la entrega.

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
| Alta | Firmar AAB (guía 04) | Entregable de Play/entrega final |
| Alta | Extraer `LoginViewModel` + `LoginUiState` + `AuthRepository` | Cumple MVVM estricto en Login |
| Media | Añadir `NavHost` para Login/Home | Alinea la guía 02 y mejora navegación |
| Media | DataStore para sesión/tema | Elimina estado en memoria y `SharedPreferences` |
| Media | ADTs en los UiState principales | Menos estados imposibles |
| Baja | Multi-módulo `core/features` | Refactor grande, poca ganancia inmediata |
| Baja | `AGENTS.md` + ADR | Mejora el trabajo con IA y la defensa |

> Para la defensa: poder explicar **por qué** se usó Cognito en vez de un
> `/api/auth/login` propio, y **cómo** funciona la sincronización offline, vale
> más que aplicar toda la propuesta de arquitectura.
