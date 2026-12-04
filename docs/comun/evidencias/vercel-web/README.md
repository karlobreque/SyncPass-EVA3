# Evidencia: web desplegada en Vercel (2026-12-04)

> **Objetivo:** dejar la web de SyncPass publicada en Vercel, con login de Cognito
> funcionando y consumiendo el backend real.
>
> **Regla:** las capturas y salidas no contienen tokens, contraseñas ni claves.

## 1. Publicación

| Dato | Valor |
| --- | --- |
| URL de producción | `https://syncpasscl.vercel.app` |
| Proyecto Vercel | `syncpass_cl` (cuenta `LITO`) |
| Directorio raíz | `web` |
| Framework / build / salida | Vite · `npm run build` · `dist` |
| Node.js | `22.x` (`engines.node: ">=20.19"` en `web/package.json`) |
| Configuración versionada | `web/vercel.json` (incluye el rewrite SPA) |

## 2. Conexión con Supabase

Proyecto `syncpass4.0` (ref `clxhnjoxszyzdhcjhxru`).

| Variable de Vercel | Valor | Entornos |
| --- | --- | --- |
| `VITE_SUPABASE_URL` | `https://clxhnjoxszyzdhcjhxru.supabase.co` | production, preview, development |
| `VITE_SUPABASE_ANON_KEY` | clave `publishable` del proyecto | production, preview, development |

Comprobación desde el navegador en la web desplegada:

```text
GET https://clxhnjoxszyzdhcjhxru.supabase.co/rest/v1/rol?select=*
-> 200  []
```

`[]` porque la tabla `rol` está vacía en ese proyecto (mismo estado que la
evidencia de despliegue: 11 tablas con 0 filas). La clave `publishable` es
pública por diseño; la protege RLS y el backend, que es quien escribe.

## 3. Login y datos

Prueba E2E sobre `https://syncpasscl.vercel.app` (Chrome headless, login real
en Cognito):

```text
-> /                      200
-> /dashboard             200   (rewrite SPA)
-> Cognito authorize      302 .../login?...      (alias registrado)
-> tras autenticar        https://syncpasscl.vercel.app/dashboard
-> Panel Docente          "Docente · Karl"
-> proyecto visible       "SummitAI Duoc UC"
```

Llamadas a la API desde el navegador (los `204` son los preflight CORS):

```text
200 /supabase/usuarios/correo/docente%40duocuc.cl
200 /supabase/proyectos/coordinador/7
200 /supabase/eventos/proyecto/2
200 /supabase/inscripciones/evento/19
200 /supabase/asistencias/evento/19
200 /supabase/encuestas/evento/19
```

## 4. Capturas

| Archivo | Qué demuestra |
| --- | --- |
| `vercel-panel-docente.png` | Web en producción con sesión iniciada y proyecto real del backend. |
| `android-evento-web.png` | Evento creado en la web, visible en el panel del docente de Android. |
| `android-voluntario-evento.png` | Evento con responsable voluntario, visible en el panel del voluntario. |

Documentos de la prueba:

| Archivo | Qué demuestra |
| --- | --- |
| `e2e-web-android-completo.md` | Flujo completo web ↔ Android con docente y voluntario. |
| `formulario-y-edicion-2026-12-04.md` | Formulario de eventos equivalente al móvil, edición de responsables/ubicación y fix del 500 del backend. |


## 5. Problemas encontrados y resueltos durante el despliegue

| Problema | Causa | Solución |
| --- | --- | --- |
| El sitio devolvía 404 en todas las rutas | Proyecto creado con **Root Directory `.`**, y en la raíz del monorepo no hay `package.json` | Root Directory `web` + `web/vercel.json` |
| `/dashboard` y las rutas por rol daban 404 al recargar | Faltaba el rewrite SPA | `web/vercel.json` con `rewrites` |
| Login con `redirect_mismatch` | Se había registrado en Cognito la URL con hash que imprime la CLI (cambia en cada despliegue) | Registrar el **alias** `https://syncpasscl.vercel.app/` en *Allowed callback URLs* y *Allowed sign-out URLs* |
| Los paneles mostraban "Failed to fetch" | El API Gateway respondía 503 **sin cabeceras CORS**, y el backend no era alcanzable en la IP nueva | Backend expuesto en su puerto y gateway apuntando a la dirección alcanzable |

## 6. Comandos de verificación

```bash
# web y rutas profundas
curl -s -o /dev/null -w "%{http_code}\n" https://syncpasscl.vercel.app/
curl -s -o /dev/null -w "%{http_code}\n" https://syncpasscl.vercel.app/dashboard

# API con token de Cognito (401 sin token es lo esperado en el gateway)
curl -s -o /dev/null -w "%{http_code}\n" \
  -H "Authorization: Bearer <access_token>" \
  https://qap5hv2lia.execute-api.us-east-1.amazonaws.com/api/supabase/roles

# Cognito: debe terminar en /login (si sale redirect_mismatch, falta registrarlo)
curl -s -o /dev/null -w "%{redirect_url}\n" \
  "https://us-east-1llyekdgbk.auth.us-east-1.amazoncognito.com/oauth2/authorize?client_id=5hd36m6qsssbl237dmalv18pv1&response_type=code&scope=openid+email+profile&redirect_uri=https%3A%2F%2Fsyncpasscl.vercel.app%2F&state=abc"
```
