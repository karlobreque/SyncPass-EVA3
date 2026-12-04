# Pendientes del proyecto SyncPass EVA3

> **Última actualización:** 2026-12-04.
> **Estado:** `main` y `develop` con Android `1.11.0` (backend compartido +
> fallback a Room); web `1.10.0` y repositorio/documentación `1.10.4`. Último
> tag: `v1.10.4`; el tag/AAB de `1.11.0` está pendiente (P-17).
> **Leyenda:** 🔴 bloqueante para la rúbrica · 🟡 importante · ⚪ opcional.
>
> Este es el registro central. El detalle de cada evidencia vive en
> [`EVIDENCIAS_DESPLIEGUE.md`](EVIDENCIAS_DESPLIEGUE.md) y el estado funcional
> en [`../../android/docs/ALCANCE.md`](../../android/docs/ALCANCE.md).

## 1. Bloqueantes de la rúbrica

| ID | Prioridad | Pendiente | Criterio de cierre | Evidencia esperada |
| --- | --- | --- | --- | --- |
| P-01 | 🔴 | Cargar datos en Supabase: aplicar `backend/src/main/resources/db/migracion_eva3.sql` (base existente) o `db/supabase_schema.sql` (base nueva) y ejecutar el seed `backend/src/main/resources/data.sql`. | Tablas con filas > 0 y datos visibles en la web/Android. | `supabase-tablas.png` actualizada + `supabase-conteos.txt` |
| P-02 | 🔴 | Aplicar en la instancia Supabase la migración que agrega `proyecto_responsable` y `evento_responsable`; decidir si se eliminan `usuarios` y `usuario_roles` legacy. El repo ya tiene el esquema canónico. | Esquema desplegado igual al de `db/supabase_schema.sql`. | Captura de tablas/columnas |
| P-03 | 🔴 | Habilitar RLS en las 11 tablas y crear políticas acordes a los roles; documentar si el acceso es por JDBC o por PostgREST. | `RLS ENABLED` + políticas visibles. | `supabase-rls-1/2/3.png` actualizadas |
| P-04 | 🔴 | Evidenciar la conexión backend ↔ Supabase: arrancar con `SPRING_PROFILES_ACTIVE=supabase` y consultar con token Cognito. | `GET /api/supabase/eventos` responde datos reales. | `backend-supabase.json` (sin token) |

## 2. Evidencia de despliegue

| ID | Prioridad | Pendiente | Criterio de cierre | Evidencia esperada |
| --- | --- | --- | --- | --- |
| P-05 | 🟡 | Capturar el health del servicio en EC2. El proceso ya está identificado: `cursos-0.1-SNAPSHOT.jar` (PID 2345, `:8080`). | `curl -s http://localhost:8080/api/health` responde `{"service":"cursos-api","status":"UP"}`. | `ec2-health.png` |
| P-06 | ⚪ | Crear la unidad `syncpass-api.service` para tener `systemctl status`. Se automatiza con `tools/instalar_unidad_syncpass.sh` (deja el secreto en `/etc/syncpass/syncpass.env`, 600). | `systemctl status syncpass-api` en `active (running)`. | `ec2-servicio.png` |
| P-07 | 🟡 | Actualizar las capturas de Supabase después de cargar datos y habilitar RLS. | Capturas coherentes con P-01…P-03. | `supabase-*.png` |
| P-08 | ⚪ | Verificar que la ruta `/api/health` del gateway siga respondiendo tras cualquier redeploy. | `GET /api/health` vía gateway responde `UP`. | `api-gateway-health.txt` |

> **Nota:** `cursos-api` es el nombre histórico del backend; en el repo se llama
> `syncpass-api`. El gateway ya apunta a `34.227.221.114:8080`, por lo que no
> hay que cambiar la integración.

## 3. Calidad, pruebas y documentación

| ID | Prioridad | Pendiente | Criterio de cierre | Evidencia esperada |
| --- | --- | --- | --- | --- |
| P-09 | 🟡 | Capturas responsive de la web en 320, 375, 768 y 1280 px. | Sin scroll horizontal y paneles legibles. | `responsive-*.png` |
| P-10 | ⚪ | E2E web con Playwright/Cypress (login → panel → acción). | Flujo automatizado en verde. | Reporte E2E |
| P-11 | ⚪ | Pruebas instrumentadas Compose para GPS/cámara/sincronización. | Suite instrumentada ejecutada. | Reporte |
| P-12 | 🟡 | Preparar el guion de defensa individual: MVVM, offline-first, GPS, Cognito y C4. | Guion escrito y ensayado. | `docs/defensa.md` |
| P-13 | ⚪ | Backlog funcional: exportación PDF/CSV, recordatorios push y panel de auditoría. | Priorizado para post-MVP. | — |
| P-16 | 🟡 | Cola de sincronización para CRUD hechos offline (proyectos, eventos y usuarios). Hoy se guardan en Room, pero solo asistencias y encuestas se reenvían. | Altas/ediciones offline aparecen en el backend al recuperar conexión. | Prueba offline → online + fila en `pending_action` |
| P-17 | 🟡 | Regenerar `app-release.aab` con la versión `1.11.0` y verificar firma. | AAB firmado de 1.11.0. | `jarsigner -verify` + `keytool -printcert` |

## 4. Release y repositorio

| ID | Prioridad | Pendiente | Criterio de cierre |
| --- | --- | --- | --- |
| P-14 | ⚪ | Mantener `main` y `develop` sincronizados después de cada release. | `git status` limpio y remoto al día. |
| P-15 | ⚪ | Crear el tag `v1.11.0` cuando se cierre P-17 (AAB firmado) y mantener `main`/`develop` sincronizados. | Tag `v1.11.0` publicado. |

## 5. Checklist de cierre

- [ ] Supabase con datos cargados (P-01).
- [ ] Esquema alineado con el repo (P-02).
- [ ] RLS habilitado con políticas (P-03).
- [ ] Backend conectado a Supabase con evidencia (P-04).
- [ ] Health del servicio EC2 capturado (P-05).
- [ ] Capturas de Supabase actualizadas (P-07).
- [ ] Responsive web capturado (P-09).
- [ ] Guion de defensa preparado (P-12).
- [ ] Cola de CRUD offline (P-16).
- [ ] AAB 1.11.0 regenerado (P-17).
- [x] `main`/`develop` en `v1.10.4` y tag publicado.

## 6. Ya cerrado

| Evidencia | Estado |
| --- | --- |
| Web `1.10.0`: Wouter, guardas, Atomic Design, 35 pruebas y cobertura 93,9% | ✅ |
| Android `1.11.0`: backend compartido, health check y fallback a Room | ✅ |
| Android: 78 pruebas y JaCoCo 82,4% instrucciones / 94,0% líneas | ✅ |
| Login móvil solo con Cognito; acceso rápido retirado | ✅ |
| Instancia EC2 `i-075e326db78dd0985` y proceso `cursos-0.1-SNAPSHOT.jar` en `:8080` | ✅ |
| API Gateway sin token responde `401` e integra a `34.227.221.114:8080` | ✅ |
| Documentación sincronizada a `1.10.4` y rutas de mockups corregidas | ✅ |
| Release `v1.10.4` en `main` y `develop`, con push a `origin` | ✅ |
| Registro central de pendientes y evidencias | ✅ |

## 7. Cómo mantener este registro

1. Al cerrar un pendiente, moverlo a la sección **Ya cerrado** con fecha y evidencia.
2. Si aparece un pendiente nuevo, agregarlo con un ID `P-xx` y su criterio de cierre.
3. No borrar el historial: los pendientes cerrados se conservan como referencia.
4. Antes de cada release, revisar el checklist de la sección 5.
