# Pruebas y verificación de la web

## 1. Estrategia

| Nivel | Herramienta | Estado |
| --- | --- | --- |
| Compilación | `tsc -b` + Vite | ✅ |
| Lint | Oxlint | Pendiente de ejecutar en cada cambio. |
| Contrato API | Pruebas manuales con tokens Cognito | ✅ |
| UI/E2E | Pendiente (Playwright/Cypress) | ❌ |
| Unitarias | Pendiente (Vitest + Testing Library) | ❌ |
| Responsive | Revisión manual en 320/375/768/1280 px | Pendiente de capturas. |

## 2. Build

Ejecutado el 2026-12-02 con Node `v22.14.0`:

```bash
npm ci
npm run build
```

Resultado:

```text
✓ 58 modules transformed.
dist/index.html                   1.07 kB │ gzip: 0.54 kB
dist/assets/index-B3RVT93g.css   ~29 kB  │ gzip: ~7 kB
dist/assets/index-7FeWVMQJ.js    726.59 kB │ gzip: 212.65 kB
✓ built in 486ms
```

> Vite advierte que el bundle JS supera 500 kB. No bloquea la entrega; se puede
> resolver con code splitting por panel.

Lint:

```bash
npm run lint
```

Resultado: **0 errores** y 3 advertencias preexistentes (`useSupabase`,
`VoluntarioPanel` y `BeneficiarioPanel`).

## 3. Autenticación real con Cognito

Probado contra el User Pool `us-east-1_lLYEkDgbK` con las cuentas vigentes:

| Rol | Cuenta | Resultado |
| --- | --- | --- |
| Administrador | `pinkyfloresflores@gmail.com` | ✅ login y grupo `Administrador` |
| Docente | `docente@duocuc.cl` | ✅ login y grupo `Docente` |
| Docente | `docente2@duocuc.cl` | ✅ login y grupo `Docente` |
| Voluntario | `voluntario@duocuc.cl` | ✅ login y grupo `Voluntario` |
| Beneficiario | `je.aquino@duocuc.cl` | ✅ login y grupo `Beneficiario` |

## 4. Contrato API

Con los tokens reales se verificó:

| Prueba | Resultado |
| --- | --- |
| GET `/supabase/eventos` | ✅ 13 eventos |
| GET `/supabase/roles` | ✅ 4 roles |
| GET `/supabase/usuarios` (admin) | ✅ 5 usuarios |
| GET `/supabase/proyectos/coordinador/{id}` | ✅ 3 proyectos para `docente@duocuc.cl` |
| GET `/supabase/inscripciones/usuario/{id}` | ✅ 8 inscripciones para el beneficiario |
| GET `/supabase/asistencias/evento/1` | ✅ |
| GET `/supabase/encuestas/evento/1` | ✅ |
| Sin `Authorization` | ✅ `401 Unauthorized` |

### Hallazgos

| Hallazgo | Impacto | Acción |
| --- | --- | --- |
| Roles no administradores pueden `GET /supabase/usuarios` | Seguridad | Alinear el backend desplegado con `RolesFilter`. |
| `POST /supabase/usuarios` sin cuerpo devuelve 500 en vez de 403/400 | Robustez | Validar rol antes del cuerpo y devolver `403`/`400`. |
| `GET /supabase/eventos/voluntario/{id}` devuelve 500 | Funcional | Revisar endpoint en el backend desplegado. |

> Estos hallazgos son del **backend desplegado actual**, no de la interfaz web.
> En el backend local `backend/` las pruebas de `RolesFilter` sí pasan.

## 5. Responsive

Se aplicaron reglas para:

- Header con nombre truncado y chip de rol oculto en móvil.
- Tabs tipo pill con scroll horizontal en pantallas pequeñas.
- Paneles con padding `px-4` en móvil y `sm:px-6` en desktop.
- Tarjetas con radio menor y botones que permiten salto de línea.
- Tabla de usuarios con scroll horizontal interno.
- Login en una columna con tarjeta `max-w-md`.

Pendiente: capturas reales en 320 px, 375 px, 768 px y 1280 px.

## 6. Comandos útiles

```bash
npm run dev
npm run build
npm run lint
```

Para el backend local:

```bash
cd ../../android/backend
./gradlew test
./gradlew bootRun
```
