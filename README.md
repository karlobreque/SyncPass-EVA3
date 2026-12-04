# SyncPass EVA3 — Android + Web

Monorepositorio de trabajo para la Prueba 3. Reúne las dos aplicaciones que
comparten el mismo backend y la misma base Supabase.

> **Versiones:** Android `1.11.0` (backend compartido + fallback a Room) ·
> Web `1.10.0` · repositorio/documentación `1.10.4`.

```text
SyncPass-EVA3/
├── android/   # App Android nativa (Kotlin + Compose + MVVM + Room)
│   ├── backend/        # API REST Spring Boot (contrato /api/supabase/...)
│   └── backend-cursos/ # API Spring Boot que corre en la EC2 (JPA + Cognito)
├── web/       # Frontend React + TypeScript + Vite (Cognito + API REST)
├── docs/
│   ├── comun/ # Problemática, rúbrica, credenciales (no versionadas) y evidencias
│   └── guias/ # Transcripciones de las guías Android/Kotlin y estado de actividades
├── mockups/   # Mockups y trazabilidad visual compartidos (Android + Web)
└── tools/     # Scripts de apoyo (recolección de evidencias de despliegue)
```

> Este repositorio es una copia de trabajo independiente. Los repositorios
> originales (`SyncPass-Movil` y `syncpassweb4.0`) conservan su historial y no
> se modifican desde aquí.

## 1. Qué contiene cada parte

| Carpeta | Contenido | Documentación |
| --- | --- | --- |
| `android/` | App Kotlin, Room, Retrofit, Hilt, GPS y cámara. | `android/README.md`, `android/docs/` |
| `android/backend/` | API Spring Boot, seguridad Cognito y esquema Supabase. | `android/backend/README.md` |
| `android/backend-cursos/` | **El backend que está desplegado en la EC2** (JPA + Cognito + ntfy), con la feature de responsables. | `android/backend-cursos/README.md` |
| `web/` | Paneles por rol, login Cognito, tema claro/oscuro y consumo de la API. | `web/README.md`, `web/docs/README.md` |
| `mockups/` | Presentación visual interactiva y trazabilidad de vistas Android/Web. | `mockups/README.md`, `mockups/MOCKUPS.md` |
| `docs/comun/` | Problemática, rúbrica EVA3 y acceso a credenciales (no versionadas). | `docs/comun/README.md` |
| `docs/guias/` | Transcripciones del PDF/capturas de las guías y estado de actividades. | `docs/guias/README.md`, `docs/guias/ESTADO_ACTIVIDADES.md` |

> **Dos backends, un mismo contrato:** `android/backend/` y
> `android/backend-cursos/` implementan la misma API `/api/supabase/...`, por eso
> la web y la app Android funcionan con cualquiera de los dos. El que está
> desplegado en la EC2 es `backend-cursos`.

> **Pendientes del proyecto:** el registro priorizado está en
> [`docs/comun/PENDIENTES.md`](docs/comun/PENDIENTES.md).

## 2. Ejecutar la API

```bash
cd android/backend
./gradlew bootRun
```

- Local: `http://localhost:8081/api` con H2 y datos ficticios.
- Supabase: aplicar `android/backend/src/main/resources/db/migracion_eva3.sql`
  y configurar `SUPABASE_DB_URL`, `SUPABASE_DB_USER` y `SUPABASE_DB_PASSWORD`.
- Cognito: `COGNITO_ENABLED=true`, `COGNITO_REGION`,
  `COGNITO_USER_POOL_ID` y `COGNITO_CLIENT_ID`.

## 3. Ejecutar la web

```bash
cd web
npm ci
npm run dev
npm run build
npm test
npm run test:coverage
```

Para usar la API Spring Boot:

```bash
VITE_API_URL=http://localhost:8081/api
```

## 4. Ejecutar/compilar Android

Configurar `android/local.properties`:

```properties
sdk.dir=/ruta/a/Android/Sdk
API_BASE_URL=http://10.0.2.2:8081
```

Luego:

```bash
cd android
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest          # 78 pruebas
./gradlew :app:jacocoDebugUnitTestReport  # 82,4% instrucciones / 94,0% líneas
./gradlew :app:bundleRelease              # AAB firmado si existe keystore.properties
```

## 5. Diseño y modo oscuro

- **Android:** selector Automático/Claro/Oscuro persistente, paleta Material 3
  (`BrandPrimary`, `BgLight`, `SurfaceLight`).
- **Web:** mismo tema coral/fondo claro, toggle Claro/Oscuro persistente y
  componentes equivalentes (`.btn-primary`, `.app-card`, `.pill-tabs`).
- **Mockups:** toggle ☾/☀ con la paleta `DarkColorScheme` de Android.
- **Responsive:** la web se adapta a móvil, tablet y escritorio; los mockups
  tienen reglas para 900/640 px.

Detalle del tema web: `web/docs/DISENO.md`.

## 6. Mockups

Están fuera de `android/` y `web/`, en la carpeta compartida `mockups/`:

- [Presentación interactiva](mockups/index.html) con toggle Android/Web.
- [Trazabilidad visual](mockups/MOCKUPS.md): vistas implementadas y pendientes.
- [Guía de la carpeta](mockups/README.md).

## 7. Flujo Git de este repositorio

- `main`: versión estable del monorepositorio.
- `feature/*`: trabajo por tema (Android, web o backend).
- `release/*`: estabilización antes de etiquetar.
- Tags: hitos entregables (`eva3-inicial`, `v1.9.0-pre-login`, `v1.9.0`, `v1.9.1`, `v1.10.2`, `v1.10.3`, `v1.10.4`).

El detalle del flujo del monorepositorio está en `docs/GITFLOW.md`; el de la app
en `android/docs/GITFLOW.md`.

## 8. Credenciales

No se versionan `local.properties`, `.env`, claves de Supabase, contraseñas de
Cognito ni archivos de firma. Usa los `.env.example` y `local.properties` de
cada proyecto.

## 9. Origen

- Android: `https://github.com/karlobreque/SyncPass-Movil`
- Web: `https://github.com/DevJefri/syncpassweb4.0`
