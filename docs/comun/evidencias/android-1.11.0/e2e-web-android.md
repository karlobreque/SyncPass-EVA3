# Prueba E2E Web → Android (2026-12-04)

> **Objetivo:** crear proyectos y eventos desde la web y comprobar que Android
> los muestra usando el mismo backend.

## 1. Datos creados desde la web

Se inició sesión en la web con la cuenta Cognito del grupo `Docente` y se usó el
formulario **Panel Docente → Proyectos / Eventos**.

| Proyecto | ID | Eventos creados | IDs |
| --- | --- | --- | --- |
| `Proyecto Web E2E 0309` | 7 | `Evento Web E2E 0309-1`, `Evento Web E2E 0309-2` | 8, 9 |
| `Proyecto Web E2E 0309 B` | 8 | `Evento Web E2E 0309-B1` | 10 |

Después de la prueba el backend reportó:

```text
proyectos: 8
eventos:   10
```

## 2. Verificación en Android

La app se abrió con la misma cuenta `docente@duocuc.cl` y consultó:

```text
GET /api/actuator/health                 200
GET /api/supabase/proyectos/coordinador/6 200 (4312 bytes)
GET /api/supabase/eventos                200 (6189 bytes)
GET /api/supabase/eventos/proyecto/6     200
```

Resultado en la app:

- **Proyectos: 5** para el docente.
- `Proyecto Web E2E 0309` visible con **“2 eventos creados”**.
- `Proyecto Web E2E 0309 B` visible con su evento.
- Pestaña **Eventos** muestra `Evento Web E2E 0309-1` con fecha, sala, cupos y
  proyecto asociado.

## 3. Incidencia corregida

La primera prueba mostró 0 proyectos en Android porque
`SpringBackendDataSource.mapObjects` iteraba el `JsonArray` nuevo (vacío) y
descartaba las respuestas del backend. Se corrigió y se reconstruyó la app; esta
prueba E2E se ejecutó después del arreglo.

## 4. Evidencias

| Archivo | Contenido |
| --- | --- |
| `web-e2e.png` | Web con el proyecto/evento recién creado. |
| `android-online.png` | Android con 5 proyectos y los chips de los proyectos web. |
| `android-projects-web.png` | Lista Android con `Proyecto Web E2E 0309` (2 eventos). |
| `android-events-web.png` | Android con `Evento Web E2E 0309-1` y su detalle. |
| `cross-check-web-android.txt` | Proyectos del backend + logs de las consultas Android. |

## 5. Pruebas automatizadas

| Suite | Resultado |
| --- | --- |
| Android `testDebugUnitTest` | ✅ 78/78 |
| Web `npm test` | ✅ 35/35 |

> Los datos de esta prueba viven en H2 (memoria). Al reiniciar el backend se
> pierden; el código y las evidencias quedan versionados.
