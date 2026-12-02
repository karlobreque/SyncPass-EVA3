# Seguridad de la web

## 1. Autenticación

- Se delega en **AWS Cognito Hosted UI** con OIDC (`authorization code`).
- `react-oidc-context` administra el ciclo de sesión y la renovación silenciosa.
- La web no almacena contraseñas ni ejecuta el flujo de credenciales.
- El `access_token` se envía como `Authorization: Bearer` en cada llamada.

## 2. Sesión y tokens

| Aspecto | Implementación actual | Riesgo / recomendación |
| --- | --- | --- |
| Persistencia | `WebStorageStateStore` en `localStorage`. | Riesgo XSS; para producción usar `sessionStorage` o memoria + refresh. |
| Cierre de sesión | `auth.removeUser()` + endpoint `logout` de Cognito. | Correcto. |
| Renovación | `automaticSilentRenew: true`. | Depende de la configuración del cliente Cognito. |
| Claims | `useRole` lee `cognito:groups`. | La UI solo pinta; la API debe autorizar. |

## 3. Autorización

- La API Gateway valida el token (sin token → `401`).
- La autorización fina debe vivir en el backend (`RolesFilter`).
- Reglas esperadas:

| Recurso | Administrador | Docente | Voluntario | Beneficiario |
| --- | --- | --- | --- | --- |
| Usuarios/roles | ✅ | ❌ | ❌ | ❌ |
| Proyectos/eventos (lectura) | ✅ | ✅ | ✅ | ✅ |
| Proyectos/eventos (escritura) | ✅ | ✅ | ❌ | ❌ |
| Inscripciones | ✅ | ❌ | ❌ | ✅ |
| Asistencias | ✅ | ✅ | ✅ | ❌ |
| Encuestas | ✅ | ❌ | ❌ | ✅ |

## 4. Hallazgos de la verificación real (2026-12-02)

| Hallazgo | Severidad | Recomendación |
| --- | --- | --- |
| Un beneficiario/voluntario/docente puede listar usuarios en la API desplegada. | Alta | Desplegar el `RolesFilter` del backend local. |
| `POST /usuarios` sin cuerpo devuelve 500. | Media | Validar rol y cuerpo antes de persistir. |
| Token en `localStorage`. | Media | Evaluar `sessionStorage`/memoria. |
| CORS abierto (`*`) en el backend local. | Baja en demo | Restringir a los dominios de la web en producción. |

## 5. Buenas prácticas ya aplicadas

- No se versionan `.env` ni claves.
- La `anon key` de Supabase no se usa en los paneles.
- Los errores de la API se muestran sin exponer tokens.
- El botón de tema tiene `aria-label` y foco visible.
