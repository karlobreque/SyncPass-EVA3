# SyncPass EVA3 — Android + Web

Monorepositorio de trabajo para la Prueba 3. Reúne las dos aplicaciones que
comparten el mismo backend y la misma base Supabase:

```text
SyncPass-EVA3/
├── android/   # App Android nativa (Kotlin + Compose + MVVM + Room)
│   └── backend/   # API REST Spring Boot (contrato /api/supabase/...)
├── web/       # Frontend React + TypeScript + Vite (Cognito + API REST)
├── docs/
│   └── guias/ # Transcripciones de las guías Android/Kotlin y estado de actividades
└── mockups/   # Mockups y trazabilidad visual compartidos (Android + Web)
```

> Este repositorio es una copia de trabajo independiente. Los repositorios
> originales (`SyncPass-Movil` y `syncpassweb4.0`) conservan su historial y no
> se modifican desde aquí.

## 1. Qué contiene cada parte

| Carpeta | Contenido | Documentación |
| --- | --- | --- |
| `android/` | App Kotlin, Room, Retrofit, Hilt, GPS y cámara. | `android/README.md`, `android/docs/` |
| `android/backend/` | API Spring Boot, seguridad Cognito y esquema Supabase. | `android/backend/README.md` |
| `web/` | Paneles por rol, login Cognito y consumo de la API. | `web/README.md`, `web/docs/INTEGRACION_BACKEND.md` |
| `mockups/` | Presentación visual interactiva y trazabilidad de vistas Android/Web. | `mockups/README.md`, `mockups/MOCKUPS.md` |
| `docs/guias/` | Transcripciones del PDF/capturas de las guías y estado de actividades. | `docs/guias/README.md`, `docs/guias/ESTADO_ACTIVIDADES.md` |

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
npm install
npm run dev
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
./gradlew :app:testDebugUnitTest
./gradlew :app:jacocoDebugUnitTestReport
```

## 5. Mockups

Están fuera de `android/` y `web/`, en la carpeta compartida `mockups/`:

- [Presentación interactiva](mockups/index.html) con toggle Android/Web.
- [Trazabilidad visual](mockups/MOCKUPS.md): vistas implementadas y pendientes.
- [Guía de la carpeta](mockups/README.md).

## 6. Flujo Git de este repositorio

- `main`: versión estable del monorepositorio.
- `feature/*`: trabajo por tema (Android, web o backend).
- `release/*`: estabilización antes de etiquetar.
- Tags: hitos entregables (`eva3-inicial`, `eva3-release`, etc.).

El detalle del flujo del monorepositorio está en `docs/GITFLOW.md`; el de la app
en `android/docs/GITFLOW.md`.

## 7. Credenciales

No se versionan `local.properties`, `.env`, claves de Supabase, contraseñas de
Cognito ni archivos de firma. Usa los `.env.example` y `local.properties` de
cada proyecto.

## 8. Origen

- Android: `https://github.com/karlobreque/SyncPass-Movil`
- Web: `https://github.com/DevJefri/syncpassweb4.0`
