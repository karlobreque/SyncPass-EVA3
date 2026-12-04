# Uso controlado de IA y auditoría documental

> **Objetivo:** dejar explícito cómo se usó la IA en el proyecto, qué se verificó
> contra el código real y cómo se evitan alucinaciones o contradicciones en
> `/docs`.
>
> **Fecha de auditoría:** 2026-12-04.

## 1. Alcance

La IA se usó como **asistente de apoyo**: redacción, revisión de consistencia,
borradores de diagramas Mermaid, propuestas de pruebas y búsqueda de brechas.
No reemplazó la validación técnica ni la ejecución real de la app.

**No se usó IA para:**

- inventar capturas, logs, respuestas de API o datos de usuarios;
- declarar pruebas que no se ejecutaron;
- publicar credenciales, tokens o datos personales;
- afirmar que Supabase/EC2 estaban verificados sin evidencia.

## 2. Controles aplicados

| Control | Cómo se aplica |
| --- | --- |
| Fuente de verdad | El código, `libs.versions.toml`, `package.json` y los reportes generados mandan sobre la prosa. |
| Compilación | Todo cambio de código pasa por `assembleDebug`/`compileDebugKotlin`. |
| Pruebas | Android `testDebugUnitTest` y Web `npm test`; las cifras salen de los XML/salidas reales. |
| Evidencia | Capturas, logs y JSON se guardan en `docs/comun/evidencias/`. |
| Histórico vs vigente | `archivo/AVANCES.md`, sesiones antiguas de `REGISTRO.md` y secciones `1.10.x` de `CAMBIOS.md` se leen como historia. |
| Datos | Solo datos ficticios; no se incorporan personas reales ni tokens. |
| Revisión humana | Alcance, prioridades y decisiones de arquitectura se validan antes de cerrar. |

## 3. Jerarquía para resolver dudas

1. Código actual y configuración (`build.gradle.kts`, `package.json`, `libs.versions.toml`).
2. Pruebas y reportes generados (`test-results`, JaCoCo, `npm test`, `npm run build`).
3. Documentación vigente (`README.md`, `CAMBIOS.md` sección actual, `PENDIENTES.md`).
4. Evidencias (`docs/comun/evidencias/`).
5. Documentos históricos (`archivo/`, sesiones antiguas).

Si hay contradicción, se corrige la documentación vigente y se deja constancia
en `REGISTRO.md`/`CAMBIOS.md`. No se reescribe el historial.

## 4. Auditoría 2026-12-04: hallazgos corregidos

| Hallazgo | Corrección |
| --- | --- |
| `android/docs/README.md` seguía en `1.10.2`/`versionCode 8`. | Actualizado a `1.11.0`/`9`, con tags pendientes (P-17). |
| `docs/GITFLOW.md` decía `main` en `v1.10.4` con app `1.10.2`. | Actualizado a Android `1.11.0` en `main`/`develop`, sin tag `v1.11.0` aún. |
| `docs/comun/PENDIENTES.md` mezclaba tag `v1.10.4` con app `1.11.0`. | Separado: app `1.11.0`; último tag `v1.10.4`; P-15/P-17 explican el pendiente. |
| C3 de Android mostraba `SpringBackendDataSource → RemoteAvailability`. | Corregido: ambos usan `SyncPassBackendApi`; `RemoteAvailability` hace el health. |
| C2 no mostraba el health ni separaba Spring de Supabase. | Corregido con `RemoteAvailability`, health y `supabaseRemote`. |
| `ALCANCE.md` duplicaba IDs RF con otro significado. | El anexo usa áreas sin IDs; los IDs canónicos están en `REQUISITOS.md`. |
| `METODOLOGIA.md` afirmaba que el directorio no era un repo Git y que el backend EC2 no tenía evidencia. | Corregido: monorepo con `main`/`develop`/`origin` y capturas EC2 en `evidencias/`; health pendiente (P-05). |
| `SpringBackendDataSource.mapObjects` descartaba proyectos/eventos/usuarios remotos. | Corregido en código y verificado con la prueba Web → Android. |

## 5. Evidencia de esta auditoría

- `docs/comun/evidencias/android-1.11.0/e2e-web-android.md`: 2 proyectos y 3
  eventos creados en la web y visibles en Android.
- `docs/comun/evidencias/android-1.11.0/logs-online.txt` y `logs-offline.txt`:
  health 200 y fallback a Room.
- `docs/comun/evidencias/android-1.11.0/resultados-pruebas.txt`: 78 pruebas y
  cobertura JaCoCo vigente.
- `docs/comun/EVIDENCIAS_DESPLIEGUE.md`: estado de EC2, API Gateway y Supabase.

## 6. Límites que se declaran explícitamente

- La cola offline cubre **asistencias y encuestas**; los CRUD offline quedan en
  Room y su sincronización remota es el pendiente **P-16**.
- El health del backend desplegado en EC2 sigue pendiente (**P-05**).
- Supabase desplegado aún requiere migración/seed/RLS (**P-01…P-04, P-07**).
- El AAB firmado de `1.11.0` y su tag están pendientes (**P-17**).
- Las cifras de documentos históricos no describen el estado actual.
