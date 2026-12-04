# Tecnologías de la web

> **Proyecto:** SyncPass Web (`web/`).
> **Rol:** frontend de gestión por roles que consume la misma API Spring Boot y
> la misma base Supabase que la app Android.

## 1. Stack

| Capa | Tecnología | Versión | Uso |
| --- | --- | --- | --- |
| UI | React | `19.3.1` | Componentes y paneles por rol. |
| Lenguaje | TypeScript | `~7.0.2` | Tipos del contrato JSON y validación en compilación. |
| Build/dev | Vite | `8.3.5` | Servidor de desarrollo y build de producción. |
| Estilos | Tailwind CSS | `4.3.3` | Utilidades y tokens del tema. |
| UI primitives | Radix Slot + CVA + `cn` | `1.5.0` / `0.7.1` | Botones, tarjetas y badges reutilizables. |
| Ruteo | Wouter | `3.13.0` | Rutas profundas y guardas por sesión/rol. |
| Tipografía | Montserrat | Google Fonts | Sistema visual compartido con los mockups. |
| Autenticación | AWS Cognito + OIDC | `oidc-client-ts 3.5.0` / `react-oidc-context 3.3.1` | Login Hosted UI, tokens y sesión. |
| API | `fetch` nativo | — | Cliente HTTP tipado en `src/lib/api.ts`. |
| Supabase (legacy) | `@supabase/supabase-js` | `2.118.0` | Utilidad heredada; los paneles usan la API. |
| QR | `qrcode.react` | `4.2.0` | Pase QR del beneficiario y QR del evento. |
| Lector QR | `html5-qrcode` | `2.3.8` | Escaneo desde el navegador (cuando aplica). |
| Lint | Oxlint | `1.89.0` | Reglas de React/TypeScript. |
| Testing | Vitest + Testing Library + jsdom | `5.1.2` / `16.3.3` | Pruebas de hooks, componentes, rutas y páginas. |
| Cobertura | `@vitest/coverage-v8` | `5.1.2` | Reporte de cobertura con umbral mínimo de 30%. |

## 2. Decisiones técnicas

| Decisión | Motivo |
| --- | --- |
| Ruteo con Wouter | URLs profundas por rol y guardas reutilizables (`RequireAuth`, `RequireRole`) sin cargar un router pesado. |
| Atomic Design | `ui` y `atoms` para primitivas, `molecules` para composiciones, `organisms` para paneles y `templates` para layouts. |
| Sin gestor de estado global | El estado vive en cada panel con `useState`/`useEffect`; el token viene de `react-oidc-context`. |
| Sin cliente Supabase en paneles | La fuente de datos es la API Spring Boot; así la web y Android comparten reglas y seguridad. |
| Tailwind + variables CSS | Se usan tokens (`--brand`, `--surface`, etc.) para replicar el tema de Android y permitir modo oscuro. |
| `fetch` en lugar de Axios | Una sola función `apiFetch` centraliza URL, Bearer, errores y envelope `{data}`. |

## 3. Requisitos del entorno

- Node.js `20.19+` o `22.12+` (Vite 8).
- Variables de entorno de `.env.example`.
- Navegador moderno con ES2022, `fetch` y `matchMedia`.

## 4. Variables de entorno

| Variable | Obligatoria | Uso |
| --- | --- | --- |
| `VITE_API_URL` | No | Base de la API; por defecto la API Gateway actual. |
| `VITE_AWS_REGION` | No | Región de Cognito (`us-east-1` por defecto). |
| `VITE_COGNITO_USER_POOL_ID` | No | User Pool (valor por defecto incluido). |
| `VITE_COGNITO_CLIENT_ID` | No | Cliente OIDC (valor por defecto incluido). |
| `VITE_COGNITO_DOMAIN` | No | Dominio de la Hosted UI. |
| `VITE_SUPABASE_URL` | No | Solo utilidad legacy; no la usan los paneles. |
| `VITE_SUPABASE_ANON_KEY` | No | Solo utilidad legacy. |

Las variables se embeben en build time: tras cambiarlas hay que redeployar.

## 5. Comandos

```bash
npm ci
npm run dev
npm run build
npm run lint
npm test
npm run test:coverage
npm run preview
```
