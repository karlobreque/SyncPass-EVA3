# SyncPass Web 4.0

Frontend React + TypeScript + Vite para SyncPass. Consume AWS Cognito para el
login y una API REST para los datos. La versión Android comparte el mismo
contrato y la misma base Supabase.

## Requisitos

- Node.js 20+
- Variables de entorno (ver `.env.example`)

## Ejecutar

```bash
npm install
npm run dev
```

## Variables principales

| Variable | Uso |
| --- | --- |
| `VITE_SUPABASE_URL` | URL del proyecto Supabase (solo lectura pública/legacy). |
| `VITE_SUPABASE_ANON_KEY` | Anon key pública de Supabase. |
| `VITE_API_URL` | Base de la API REST, con sufijo `/api`. |
| `VITE_AWS_REGION` | Región de Cognito. |
| `VITE_COGNITO_USER_POOL_ID` | User Pool de Cognito. |
| `VITE_COGNITO_CLIENT_ID` | Cliente de Cognito. |
| `VITE_COGNITO_DOMAIN` | Dominio de la Hosted UI. |

`VITE_API_URL` apunta por defecto a la API Gateway existente. Para usar el
backend Spring Boot de este proyecto (ver `docs/INTEGRACION_BACKEND.md`):

```bash
VITE_API_URL=https://<host-backend>/api
```

Las variables se embeben en build time: después de cambiarlas hay que volver a
desplegar (Vercel → Redeploy).

## Autenticación

- `Home.tsx` bloquea la aplicación hasta que `react-oidc-context` tiene una
  sesión válida de Cognito.
- `apiFetch` agrega `Authorization: Bearer <access_token>` a todas las
  peticiones.
- La API responde `401` sin token y `403` si el rol no tiene permiso.

## Mockups

Los mockups son compartidos con la app Android y viven en la raíz del
monorepositorio, fuera de `web/` y `android/`:

- [Presentación interactiva](../mockups/index.html) (toggle Android/Web).
- [Trazabilidad de vistas](../mockups/MOCKUPS.md).

## Scripts

```bash
npm run dev      # desarrollo
npm run build    # typecheck + build
npm run lint     # oxlint
npm run preview  # previsualizar build
```
