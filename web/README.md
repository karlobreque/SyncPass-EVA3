# SyncPass Web 4.0

> **Versión web:** `1.10.0` · ruteo protegido con Wouter, Atomic Design y pruebas unitarias.
>
> Frontend React + TypeScript + Vite para SyncPass. Consume AWS Cognito para el
login y la API Spring Boot para los datos. La app Android comparte el mismo
backend y la misma base Supabase.

## Requisitos

- Node.js `20.19+` o `22.12+` (Vite 8).
- Variables de entorno (ver `.env.example`).

## Ejecutar

```bash
npm ci
npm run dev
```

Build de producción:

```bash
npm run build
npm run preview
```

## Documentación propia

Aunque comparte backend con Android, la web mantiene su propia documentación en
[`docs/`](docs/README.md):

| Documento | Contenido |
| --- | --- |
| [ARQUITECTURA.md](docs/ARQUITECTURA.md) | C4: contexto, contenedores, componentes y flujos. |
| [TECNOLOGIAS.md](docs/TECNOLOGIAS.md) | Stack, versiones y decisiones técnicas. |
| [ALCANCE.md](docs/ALCANCE.md) | RF, RNF, casos de uso y criterios de aceptación. |
| [MODELO_DATOS.md](docs/MODELO_DATOS.md) | Tipos, endpoints y relaciones. |
| [DISENO.md](docs/DISENO.md) | Tema compartido con Android y mockups. |
| [SEGURIDAD.md](docs/SEGURIDAD.md) | Cognito, tokens y autorización. |
| [PRUEBAS.md](docs/PRUEBAS.md) | Build, API real y responsive. |
| [INTEGRACION_BACKEND.md](docs/INTEGRACION_BACKEND.md) | Contrato y despliegue. |
| [DESPLIEGUE-VERCEL.md](docs/DESPLIEGUE-VERCEL.md) | Paso a paso para publicar en Vercel y que funcione. |
| [CAMBIOS.md](docs/CAMBIOS.md) | Historial de la web. |

## Variables principales

| Variable | Uso |
| --- | --- |
| `VITE_API_URL` | Base de la API REST, con sufijo `/api`. |
| `VITE_AWS_REGION` | Región de Cognito. |
| `VITE_COGNITO_USER_POOL_ID` | User Pool de Cognito. |
| `VITE_COGNITO_CLIENT_ID` | Cliente de Cognito. |
| `VITE_COGNITO_DOMAIN` | Dominio de la Hosted UI. |
| `VITE_SUPABASE_URL` | Solo utilidad legacy; no la usan los paneles. |
| `VITE_SUPABASE_ANON_KEY` | Solo utilidad legacy. |

`VITE_API_URL` apunta por defecto a la API Gateway existente. Para usar el
backend Spring Boot:

```bash
VITE_API_URL=https://<host-backend>/api
```

Las variables se embeben en build time: tras cambiarlas hay que redeployar.

## Autenticación

- `Home.tsx` bloquea la aplicación hasta que `react-oidc-context` tiene una
  sesión válida de Cognito.
- `apiFetch` agrega `Authorization: Bearer <access_token>`.
- La API responde `401` sin token y `403` si el rol no tiene permiso.

## Tema y modo oscuro

- El tema replica la paleta de Android (`#FF5C5C`, `#EEF0F3`, tarjetas blancas).
- Toggle **Claro/Oscuro** persistente (`localStorage`) con la paleta
  `DarkColorScheme` de Android.
- Componentes base: `.app-card`, `.btn-primary`, `.btn-secondary`, `.app-input`,
  `.pill-tabs`, `.status-chip`.
- Los mockups también tienen toggle de tema.

## Responsive

- Login en una columna con tarjeta `max-w-md`.
- Header con nombre truncado y chip de rol oculto en móvil.
- Tabs con scroll horizontal y paneles con padding adaptativo.
- Tablas con scroll interno; sin scroll horizontal de página.
- Ver [PRUEBAS.md](docs/PRUEBAS.md) para el estado de las capturas.

## Documentación compartida

- [Problemática](../docs/comun/PROBLEMATICA.md)
- [Rúbrica EVA3](../docs/comun/RUBRICA_EVA3.md)
- [Credenciales Cognito](../docs/comun/README.md#credenciales) (por canal privado)

## Mockups

Los mockups son compartidos con Android y viven en la raíz del monorepositorio:

- [Presentación interactiva](../mockups/index.html) (Android/Web + tema).
- [Trazabilidad de vistas](../mockups/MOCKUPS.md).

## Scripts

```bash
npm run dev      # desarrollo
npm run build    # typecheck + build
npm run lint     # oxlint
npm run preview  # previsualizar build
```
