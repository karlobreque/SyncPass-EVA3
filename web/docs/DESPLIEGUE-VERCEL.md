# Despliegue de la web en Vercel

> **Objetivo:** dejar la web de SyncPass publicada y funcionando en Vercel,
> consumiendo la misma API que usa la app Android.
>
> **Estado verificado (2026-12-04):** publicada en
> `https://syncpasscl.vercel.app` con la configuración descrita abajo.

---

## 1. Requisitos previos

| Requisito | Detalle |
| --- | --- |
| Node.js | `20.19+` o `22.12+` (Vite 8). Está fijado en `web/package.json` con `"engines"`. |
| Cuenta Vercel | Plan gratuito sirve; el proyecto ya existe (`syncpass_cl`). |
| Backend arriba | La web es un cliente de la API: si el backend está caído, la web carga pero los paneles salen vacíos o con error. |
| Cognito | El dominio de Vercel debe estar registrado como callback en el User Pool. |

## 2. Configuración del proyecto en Vercel

Si el proyecto se crea desde la consola de Vercel (**Add New → Project**):

| Ajuste | Valor | Por qué |
| --- | --- | --- |
| **Root Directory** | `web` | La web vive en `web/`; en la raíz del monorepo no hay `package.json`. Si se deja en `.`, el build falla y el sitio responde 404. |
| **Framework Preset** | `Vite` | Detecta `vite.config.ts` y el build correcto. |
| **Build Command** | `npm run build` | Ejecuta `tsc -b && vite build`. |
| **Output Directory** | `dist` | Lo genera Vite. |
| **Install Command** | `npm install` | Usa `package-lock.json`. |
| **Node.js Version** | `22.x` (o `20.19+`) | Requisito de Vite 8. |

> Con `web/vercel.json` versionado, estos valores quedan fijados en el repo y
> la consola solo los muestra. El archivo además trae el **rewrite SPA** que
> hace que `/dashboard`, `/docente`, etc. no devuelvan 404 al recargar.

## 3. Variables de entorno

En **Project → Settings → Environment Variables** (o con `vercel env add`).
Se embeben en el bundle, así que **cambiarlas exige redesplegar**.

| Variable | Valor de producción | ¿Obligatoria? |
| --- | --- | --- |
| `VITE_API_URL` | `https://qap5hv2lia.execute-api.us-east-1.amazonaws.com/api` | Sí (tiene valor por defecto en el código) |
| `VITE_AWS_REGION` | `us-east-1` | No (valor por defecto) |
| `VITE_COGNITO_USER_POOL_ID` | `us-east-1_lLYEkDgbK` | No (valor por defecto) |
| `VITE_COGNITO_CLIENT_ID` | `5hd36m6qsssbl237dmalv18pv1` | No (valor por defecto) |
| `VITE_COGNITO_DOMAIN` | `https://us-east-1llyekdgbk.auth.us-east-1.amazoncognito.com` | No (valor por defecto) |
| `VITE_SUPABASE_URL` / `VITE_SUPABASE_ANON_KEY` | `https://clxhnjoxszyzdhcjhxru.supabase.co` y la clave *publishable* del proyecto `syncpass4.0` | No: solo utilidad legacy. Los paneles leen la API, no Supabase directo. |

> La clave *publishable* es pública a propósito (viaja en el bundle); la
> protection real la da RLS y el backend, que es quien escribe en la base.

Plantilla en [`web/.env.example`](../.env.example).

## 4. Desplegar con el CLI (camino más rápido)

```bash
cd web
npm ci                     # o npm install
npx vercel link            # elegir el proyecto (syncpass_cl)
npx vercel env add VITE_API_URL production   # si no está yet
npx vercel --prod          # build + publicación
```

Salida esperada: una URL `https://syncpass-<hash>-lito16.vercel.app` y el
alias de producción `https://syncpasscl.vercel.app`.

## 5. Desplegar desde GitHub (despliegue automático)

1. En Vercel: **Add New → Project → Import** el repositorio
   `karlobreque/SyncPass-EVA3`.
2. En **Configure Project**:
   - Framework Preset: **Vite**
   - Root Directory: **web**
   - Build Command: `npm run build`
   - Output Directory: `dist`
   - Node.js Version: **22.x**
3. **Settings → Environment Variables**: cargar las variables del punto 3 para
   *Production*, *Preview* y *Development*.
4. Con esto, cada `push` a `main` (y cada PR) genera un despliegue
   automático; no hace falta el CLI.

> La opción por CLI y la de GitHub pueden convivir: el CLI publica al mismo
> proyecto y GitHub publica los despliegues automáticos.

## 6. Cognito: registrar el dominio de Vercel (paso obligatorio)

La web inicia sesión con Cognito Hosted UI y el `redirect_uri` es
`window.location.origin + '/'`. Si el dominio no está en el cliente de Cognito,
Cognito responde `redirect_mismatch` y el login no funciona.

En la consola de **AWS Cognito → User Pools → `us-east-1_lLYEkDgbK` →
App clients → `5hd36m6qsssbl237dmalv18pv1`**:

- **Allowed callback URLs** → agregar:
  - `https://syncpasscl.vercel.app/`
  - `https://<tu-dominio-personalizado>/` (si usas uno)
- **Allowed sign-out URLs** → agregar las mismas URLs.

> **Ojo con la URL que muestra la CLI.** `vercel deploy` imprime una
> `https://syncpass-<hash>-<cuenta>.vercel.app` que **cambia en cada
> despliegue**. Registrarla no sirve: el alias de producción
> (`https://syncpasscl.vercel.app/`) es el que usa la gente y el que hay que
> autorizar. Si el login falla con `redirect_mismatch`, casi siempre es eso.

Verificación rápida del enlistado (si devuelve `redirect_mismatch`, todavía
falta registrarlo):

```bash
curl -s -o /dev/null -w "%{http_code} %{redirect_url}\n" \
  "https://us-east-1llyekdgbk.auth.us-east-1.amazoncognito.com/oauth2/authorize?client_id=5hd36m6qsssbl237dmalv18pv1&response_type=code&scope=openid+email+profile&redirect_uri=https%3A%2F%2Fsyncpasscl.vercel.app%2F&state=abc"
# 302 .../login?...   -> OK
# 302 .../error?error=redirect_mismatch  -> falta registrarlo
```

## 7. Backend y CORS

La web llama a la API desde el navegador, así que el backend debe:

1. **Estar arriba**: el API Gateway devuelve `503` si la instancia EC2 detrás no
   responde. Se verifica con:

   ```bash
   curl -i https://qap5hv2lia.execute-api.us-east-1.amazonaws.com/api/actuator/health
   # 401 = el gateway está vivo y exige token (normal)
   # 503 = el gateway está vivo pero el backend EC2 está caído -> hay que iniciar la instancia
   ```

2. **Permitir el origen de Vercel**: el backend usa
   `syncpass.cors.allowed-origins` (por defecto `*`). Si en la EC2 está
   configurado con una lista, hay que sumar el dominio:

   ```bash
   SYNCPASS_CORS_ALLOWED_ORIGINS=https://syncpasscl.vercel.app,https://<dominio-personalizado>
   ```

## 8. Verificación final

```bash
# 1) La web responde y el bundle apunta a la API correcta
curl -s https://syncpasscl.vercel.app | head -5
curl -s https://syncpasscl.vercel.app/assets/<hash>.js | grep -o 'https://[^"]*amazonaws.com[^"]*'

# 2) El rewrite SPA funciona (no debe dar 404)
curl -s -o /dev/null -w "%{http_code}\n" https://syncpasscl.vercel.app/dashboard

# 3) Login manual: entrar con una cuenta Cognito y revisar cada panel
```

Lista de control:

| Prueba | Resultado esperado |
| --- | --- |
| `/` | Pantalla de acceso institucional |
| `/dashboard` | 200 (rewrite SPA), no 404 |
| Login con Cognito | Entra al panel del rol |
| Panel Docente | Proyectos y eventos de la API |
| Panel Voluntario | Solo los eventos donde es responsable |
| Panel Beneficiario | Eventos e inscripciones |
| Cliente Supabase en el bundle | `VITE_SUPABASE_URL` y la clave *publishable* embebidas; `GET https://clxhnjoxszyzdhcjhxru.supabase.co/rest/v1/rol` responde 200 |

### Datos del proyecto Supabase

| Dato | Valor |
| --- | --- |
| Proyecto | `syncpass4.0` |
| Project ref | `clxhnjoxszyzdhcjhxru` |
| URL | `https://clxhnjoxszyzdhcjhxru.supabase.co` |
| Tipo de clave | `publishable` (pública, va en el bundle) |
| Esquema | `web/supabase/schema.sql`, `web/supabase/rls.sql`, `web/supabase/reset.sql` |

La base la escribe el **backend**, no el navegador: para que los datos de la
web terminen en Supabase, el backend debe arrancar con el perfil `supabase`
(ver `android/backend/.env.example` con `SUPABASE_DB_URL`,
`SUPABASE_DB_USER` y `SUPABASE_DB_PASSWORD`).

## 9. Problemas frecuentes

| Síntoma | Causa | Solución |
| --- | --- | --- |
| `404` en todas las rutas | Proyecto con **Root Directory `.`** | Fijar Root Directory en `web` (o borrar el proyecto y recrearlo desde `web/`) |
| `404` solo en `/dashboard` u otras rutas profundas | Falta el rewrite SPA | `web/vercel.json` con `rewrites: [{ "source": "/(.*)", "destination": "/index.html" }]` |
| Login: `redirect_mismatch` | El dominio no está en el cliente de Cognito | Punto 6 |
| Login: `invalid_request` con `redirect_uri` | Falta la barra final `/` | Registrar la URL **con** `/` final |
| Login: `redirect_mismatch` en un despliegue nuevo | Se registró la URL con hash que imprime la CLI | Registrar el **alias** `https://syncpasscl.vercel.app/` |
| Paneles: "Error al cargar datos: Failed to fetch" | El gateway devuelve 5xx **sin cabeceras CORS**, así que el navegador oculta el error real | Verificar con `curl` + token (punto 7) y corregir el backend; si hace falta, agregar `Access-Control-Allow-Origin` a las respuestas de error del gateway |
| El backend "está arriba" pero la web no carga nada | La API escucha solo en `127.0.0.1` o el puerto está cerrado en el firewall/grupo de seguridad | `sudo ss -ltnp \| grep 8081` y `sudo ufw allow 8081/tcp`; el gateway debe apuntar a una IP **alcanzable desde AWS** (la pública de la instancia, no una IP de Tailscale/CGNAT `100.64/10`) |
| Paneles vacíos o error 503 | El backend EC2 está caído | Iniciar la instancia y revisar el gateway (punto 7) |
| `Failed to resolve import` en el build | Node menor a 20.19 | Ajustar Node.js Version del proyecto a `22.x` |
| Cambiar la API no tiene efecto | Las variables se embeben en build | Redeploy tras cambiar la variable |
