# Documentación de la web

| Documento | Contenido |
| --- | --- |
| [ARQUITECTURA.md](ARQUITECTURA.md) | C4: contexto, contenedores, componentes y flujos. |
| [TECNOLOGIAS.md](TECNOLOGIAS.md) | Stack, versiones, decisiones y entorno. |
| [ALCANCE.md](ALCANCE.md) | Alcance, RF, RNF, casos de uso y criterios de aceptación. |
| [MODELO_DATOS.md](MODELO_DATOS.md) | Tipos, contrato JSON, endpoints y relaciones. |
| [DISENO.md](DISENO.md) | Tema visual compartido con Android y mockups. |
| [SEGURIDAD.md](SEGURIDAD.md) | Cognito, tokens, autorización y hallazgos. |
| [PRUEBAS.md](PRUEBAS.md) | Build, autenticación real, contrato API y responsive. |
| [INTEGRACION_BACKEND.md](INTEGRACION_BACKEND.md) | API Spring Boot compartida y despliegue. |
| [DESPLIEGUE-VERCEL.md](DESPLIEGUE-VERCEL.md) | Publicación en Vercel: ajustes, variables, Cognito y verificación. |
| [CAMBIOS.md](CAMBIOS.md) | Historial de cambios de la web. |

## Enlaces del monorepositorio

- Mockups compartidos: [`../../mockups/index.html`](../../mockups/index.html)
- App Android y backend: [`../../android/`](../../android/)
- Documentación Android: [`../../android/docs/README.md`](../../android/docs/README.md)
- Guías del curso: [`../../docs/guias/README.md`](../../docs/guias/README.md)
- Documentación compartida: [`../../docs/comun/README.md`](../../docs/comun/README.md)
- Pendientes del proyecto: [`../../docs/comun/PENDIENTES.md`](../../docs/comun/PENDIENTES.md)
- Credenciales Cognito: [`../../docs/comun/README.md#credenciales`](../../docs/comun/README.md#credenciales)

## Estado

- Login Cognito con `react-oidc-context` y **Context** de sesión (`OidcProvider` + `useAuth`).
- Ruteo protegido con **Wouter**: `/`, `/dashboard`, `/admin`, `/docente`, `/voluntario`, `/beneficiario`.
- Guardas de sesión (`RequireAuth`) y de rol (`RequireRole`).
- Arquitectura **Atomic Design**: `ui`, `atoms`, `molecules`, `organisms` y `templates`.
- Paneles por rol: Administrador, Docente, Voluntario y Beneficiario.
- Consumo de la API `/api/supabase/...` con Bearer token.
- Tests unitarios con **Vitest + Testing Library** y cobertura V8 (perímetro medido).
- Tema claro/oscuro alineado a Android (`1.10.0`).
- Responsive para móvil, tablet y escritorio.
