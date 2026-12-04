# Registro de sesión — 2026-12-04 (web ↔ Android, despliegue en Vercel y EC2)

> **Para qué sirve:** dejar constancia de todo lo que se revisó, corrigió y
> desplegó en la sesión, para poder auditarlo o revertirlo.
>
> **Regla:** sin tokens, contraseñas ni claves. Solo rutas y nombres de archivo.

---

## 1. Punto de partida

El reporte original era: **"si creo un evento en la web, en Android no se ve"**.

Al reproducirlo contra el despliegue real aparecieron **cinco causas** encadenadas:

| # | Causa | Dónde | Efecto |
| --- | --- | --- | --- |
| 1 | `SpringBackendDataSource.mapObjects` iteraba el `JsonArray` nuevo (vacío) y descartaba la respuesta del backend | `android/.../data/remote/SpringBackendDataSource.kt` | Android no mostraba ningún proyecto ni evento remoto |
| 2 | La app **nunca refrescaba**: `refreshEventos()` existía sin ninguna llamada | `android/.../ui/panels/*ViewModel.kt` | Un evento nuevo en la web solo aparecía al reiniciar la sesión |
| 3 | La web creaba proyecto y evento **sin responsables** | `web/src/components/organisms/DocentePanel.tsx` | El evento quedaba "sin responsables" y el **voluntario** nunca lo veía |
| 4 | El backend desplegado (`cursos-api` en la EC2) **no guardaba responsables** y su respuesta no incluía `docentes`/`voluntarios`/`responsables` | backend en la EC2 | Aunque se enviaran los ids, no se persistían |
| 5 | La app Android **no enviaba** los responsables al backend (solo los guardaba en Room) | `android/.../data/repository/DefaultSyncPassRepository.kt` | Los proyectos/eventos creados en el móvil perdían sus responsables al llegar al servidor |

Además, dos impedimentos de entorno:

- La **web en Vercel** estaba mal configurada (Root Directory `.`, framework
  "Other") → 404 en todas las rutas, porque en la raíz del monorepo no hay
  `package.json`.
- Sin **rewrite SPA**, `/dashboard` y las rutas por rol devolvían 404 al
  recargar.
- El dominio de Vercel no estaba registrado en Cognito → `redirect_mismatch`.

---

## 2. Correcciones aplicadas

### Android (`SyncPass-EVA3/android`)

| Cambio | Archivo |
| --- | --- |
| `refresh(session)` en los ViewModels de Docente, Voluntario y Beneficiario | `ui/panels/*ViewModel.kt` |
| Botón **"Actualizar"** y refresco al cambiar de pestaña y al volver a la app (`LifecycleResumeEffect`) | `ui/panels/*Panel.kt` |
| La sonda de disponibilidad ya no depende solo de `/actuator/health`: si el actuator no está expuesto (404/500) o exige token (401/403), sondea un endpoint de datos | `data/remote/RemoteAvailability.kt` |
| Envío de `docentes_ids` y `voluntarios_ids` al crear y editar proyecto/evento | `data/repository/DefaultSyncPassRepository.kt` |
| El aviso "Sesión iniciada" dura 6 s antes de continuar al panel | `ui/login/LoginScreen.kt`, `ui/login/LoginViewModel.kt` |
| Pruebas nuevas: `DocenteViewModelTest` (3 casos) | `app/src/test/.../ui/panels/` |

### Web (`SyncPass-EVA3/web`)

| Cambio | Archivo |
| --- | --- |
| La web asigna al creador como docente responsable y el evento hereda los voluntarios del proyecto | `src/components/organisms/DocentePanel.tsx` |
| Tipos con `docentes_ids`, `voluntarios_ids`, `docentes` y `voluntarios` | `src/lib/syncpassApi.ts` |
| `vercel.json`: preset Vite, `npm run build`, salida `dist` y **rewrite SPA** | `vercel.json` |
| `engines.node: ">=20.19"` (Vite 8) | `package.json` |
| `.env.example` con los datos del proyecto Supabase | `.env.example` |
| Guía de despliegue en Vercel | `docs/DESPLIEGUE-VERCEL.md` |

### Backend desplegado (`android/backend-cursos/`, antes fuera del repo)

| Cambio | Detalle |
| --- | --- |
| Tablas `proyecto_responsable` y `evento_responsable` | Las crea Hibernate (`ddl-auto: update`) en Supabase |
| `Proyecto.docentes` / `Proyecto.voluntarios`, `Evento.responsables` | Contrato `{id_usuario, nombre, correo, rol}` |
| `docentes_ids` / `voluntarios_ids` en alta y edición | Un evento sin ids hereda los de su proyecto; un proyecto sin ids deja al coordinador como docente |
| El backend entra al monorepo | Estaba fuera de control de versiones; `.gitignore` excluye `.env`, `*.pem` y secretos |

**Dos bugs que conviene no repetir:**

1. Los ids de entrada **no** pueden llevar `@JsonIgnore`: Jackson deja de
   deserializarlos y nunca llegan al setter.
2. Con `orphanRemoval = true` en la colección inversa, si la colección del
   padre no se sincroniza con las filas nuevas, Hibernate **las borra** al
   hacer flush.

---

## 3. Despliegues

| Componente | Dónde | Estado |
| --- | --- | --- |
| Web | `https://syncpasscl.vercel.app` (proyecto Vercel `syncpass_cl`) | ✅ 200 en `/` y en `/dashboard` |
| API Gateway | `https://qap5hv2lia.execute-api.us-east-1.amazonaws.com/api` | ✅ 401 sin token (esperado) y 200 con token |
| Backend | EC2 `ec2-100-56-227-171.compute-1.amazonaws.com`, `:8080` | ✅ `health` 200, jar `cursos-0.0.1-SNAPSHOT.jar` |
| Supabase | proyecto `syncpass4.0` (ref `clxhnjoxszyzdhcjhxru`) | ✅ tablas de responsables creadas, `GET /rest/v1/rol` 200 |

Variables de Vercel: `VITE_SUPABASE_URL` y `VITE_SUPABASE_ANON_KEY`
(production, preview y development).

---

## 4. Pruebas E2E contra el despliegue real

| Flujo | Resultado |
| --- | --- |
| **Web → Android (Docente)** | ✅ Proyecto y evento creados en la UI de Vercel, visibles en el emulador |
| **Android → Web (Docente)** | ✅ Proyecto creado en el emulador (`POST` 200), visible en la web de Vercel |
| **Web → Android (Voluntario)** | ✅ Evento creado en la web con `DOCENTE` + `VOLUNTARIO`, visible en el panel del voluntario |
| **Cadena completa** | ✅ Android crea el proyecto con el voluntario → la web lo ve → la web crea un evento que lo hereda → el voluntario lo ve |
| Botón "Actualizar" | ✅ Trae lo creado después sin cambiar de pestaña |
| Login en producción | ✅ Cognito en el alias de Vercel |

Pruebas automatizadas: Android **81/81** · Web **35/35** · `tsc --noEmit` sin errores.

Evidencia gráfica y de red: [`evidencias/vercel-web/`](evidencias/vercel-web/).

---

## 5. Configuración local del emulador

```properties
# android/local.properties (no versionado)
API_BASE_URL=http://<ip-ec2>:8080
```

> La base **no** lleva `/api`: las rutas de Retrofit ya lo incluyen
> (`api/supabase/...`). Con `/api` se pediría `api/api/...` y el backend
> responde 404.

Alternativa: el API Gateway (`https://qap5hv2lia.execute-api.us-east-1.amazonaws.com`),
que además exige el token de Cognito (la app lo envía).

---

## 6. Pendientes que quedan

| Pendiente | Dónde |
| --- | --- |
| El backend corre con `nohup`, sin unidad systemd → no vuelve solo tras un reinicio de la instancia | `android/backend-cursos/DESPLIEGUE_EC2.md` y `tools/instalar_unidad_syncpass.sh` |
| Conviene un único backend (hoy conviven `android/backend/` y `android/backend-cursos/`) | este repo |
| La app Android en modo local usa `10.0.2.2`, que en este emulador (API 37 + netsim) no enruta | `android/local.properties` |

---

## 7. Ronda 2: formulario equivalente y edición de responsables (misma fecha)

**Pedido:** que el formulario de eventos de la web pida lo mismo que el móvil y
que lo borrado desaparezca del móvil.

| Cambio | Dónde |
| --- | --- |
| Docentes y voluntarios a cargo, región, comuna, dirección y radio al crear **y al editar** | `web/src/components/organisms/DocentePanel.tsx`, `web/src/components/molecules/ResponsablesMultiSelect.tsx` |
| Catálogo cerrado de Chile copiado del móvil (16 regiones, 345 comunas, 0 diferencias) | `web/src/lib/ubicacionesChile.ts` |
| Respaldo para listar personas si el backend aún no expone `/docentes` y `/voluntarios` | `web/src/lib/syncpassApi.ts` |
| Purga de la caché de Android para que lo borrado desaparezca | `DefaultSyncPassRepository.kt`, `SyncPassDao.kt` |
| `GET /api/supabase/docentes` y `/voluntarios`; `region`/`comuna` en `Evento`; fix del 500 al editar responsables | `fs2-api-main` y `android/backend-cursos/` |
| Aviso en pantalla si crear o guardar falla | `web/src/components/organisms/DocentePanel.tsx` |

**Verificación:**

- Crear proyecto y evento desde la UI de Vercel con docente + voluntario:
  responsables persistidos (`docentes: [docente@duocuc.cl]`, `voluntarios: [voluntario@duocuc.cl]`).
- Editar responsables de un proyecto y región/comuna de un evento desde la UI:
  `PUT /api/supabase/proyectos/42 -> 200` y `PUT /api/supabase/eventos/39 -> 200`, con los cambios persistidos.
- Crear proyecto → aparece en Android → borrar → desaparece de Android.
- `tsc --noEmit` sin errores y **35/35** tests de la web.

Detalle en [`evidencias/vercel-web/formulario-y-edicion-2026-12-04.md`](evidencias/vercel-web/formulario-y-edicion-2026-12-04.md).

**PRs:** #28 y #30 → `develop`; #29 y #31 → `main`; #34 y #35 (radios GPS).

**Desplegado y verificado (2026-12-04):** backend nuevo en
`ec2-100-54-238-151.compute-1.amazonaws.com` (servicio `syncpass-api` activo y
habilitado, jar `sha256 a0ab0d59…`). Por el gateway: `/docentes` y `/voluntarios`
responden 200, editar responsables responde 200 y `region`/`comuna` se guardan.
Detalle del incidente del primer intento (jar viejo + proceso manual ocupando el
puerto 8080) en
[`evidencias/vercel-web/formulario-y-edicion-2026-12-04.md`](evidencias/vercel-web/formulario-y-edicion-2026-12-04.md#61-incidente-del-primer-despliegue-resuelto).


