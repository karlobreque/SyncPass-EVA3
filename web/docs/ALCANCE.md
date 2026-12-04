# Alcance de la web

## 1. Objetivo

Entregar un frontend de gestión para SyncPass que permita a los cuatro roles
operar sobre los mismos datos de la app Android, usando Cognito para identidad y
la API Spring Boot como única fuente de verdad.

## 2. Alcance incluido

| Módulo | Incluido |
| --- | --- |
| Autenticación | Login Cognito Hosted UI, restauración de sesión y cierre. |
| Administración | Listado, alta, edición y baja de usuarios; catálogo de roles. |
| Proyectos | Listado por coordinador, alta, edición y baja. |
| Eventos | Listado por proyecto, alta, edición, baja y QR. |
| Inscripciones | Inscripción, cancelación y listado por usuario/evento. |
| Asistencias | Registro y consulta por evento. |
| Encuestas | Registro y consulta por evento. |
| Informes | Métricas de inscritos, asistencias, encuestas y satisfacción. |
| Tema | Claro/oscuro persistente y diseño alineado a Android. |
| Ruteo | Rutas profundas con Wouter y guardas por sesión/rol. |
| Pruebas | Unitarias con Vitest + Testing Library y cobertura V8 ≥ 30%. |
| Responsive | Uso en escritorio, tablet y móvil. |

## 3. Fuera de alcance

| Elemento | Motivo |
| --- | --- |
| Offline-first | La web requiere conexión; el offline vive en Android/Room. |
| Notificaciones push | No forman parte del flujo crítico. |
| Exportación PDF/CSV | Backlog. |
| Mapas o geolocalización del navegador | La ubicación se configura en Android/backend. |
| Multi-tenant | Un solo proyecto SyncPass. |
| PWA instalable | Se puede agregar después; hoy es una SPA web. |

## 4. Requerimientos funcionales

| ID | Requerimiento | Estado |
| --- | --- | --- |
| RF-WEB-01 | Iniciar sesión con Cognito y mostrar el panel según el grupo. | ✅ |
| RF-WEB-02 | Cerrar sesión y limpiar la sesión local. | ✅ |
| RF-WEB-03 | Administrador: listar, crear, editar y eliminar usuarios. | ✅ |
| RF-WEB-04 | Docente: listar sus proyectos y crear/editar/eliminar. | ✅ |
| RF-WEB-05 | Docente: listar eventos por proyecto y gestionarlos. | ✅ |
| RF-WEB-06 | Docente/Voluntario: consultar inscritos y asistencias. | ✅ |
| RF-WEB-07 | Beneficiario: inscribirse, cancelar y ver su QR. | ✅ |
| RF-WEB-08 | Beneficiario: responder la encuesta de satisfacción. | ✅ |
| RF-WEB-09 | Informes por evento con métricas y comentarios. | ✅ |
| RF-WEB-10 | Cambiar entre tema claro y oscuro. | ✅ |
| RF-WEB-11 | Mantener el tema elegido entre sesiones. | ✅ |
| RF-WEB-12 | Adaptar la interfaz a móvil, tablet y escritorio. | ✅ |
| RF-WEB-13 | Proteger rutas por sesión y rol con Wouter. | ✅ |

## 5. Requerimientos no funcionales

| ID | Requerimiento | Criterio |
| --- | --- | --- |
| RNF-WEB-01 | Responsive | Sin scroll horizontal en 320 px; tablas con scroll interno. |
| RNF-WEB-02 | Accesibilidad | Foco visible, `aria-label` en el toggle de tema y contraste AA. |
| RNF-WEB-03 | Seguridad | Token solo en `apiFetch`; API responde 401/403. |
| RNF-WEB-04 | Rendimiento | Build de Vite; se acepta warning de chunk > 500 kB por ahora. |
| RNF-WEB-05 | Compatibilidad | Navegadores modernos con ES2022 y `fetch`. |
| RNF-WEB-06 | Testing | Vitest + Testing Library con cobertura V8 ≥ 30% en el perímetro medido. |
| RNF-WEB-06 | Mantenibilidad | Tipos en `syncpassApi.ts`; componentes por panel. |
| RNF-WEB-07 | Consistencia visual | Tokens equivalentes a Android (`--brand`, `--bg`, `--surface`). |

## 6. Casos de uso principales

### CU-WEB-01 — Iniciar sesión

1. El usuario abre la web y pulsa **Iniciar sesión**.
2. Es redirigido a Cognito Hosted UI.
3. Cognito devuelve el código y la web obtiene los tokens.
4. `useRole` lee `cognito:groups` y `Dashboard` muestra el panel correcto.

**Alternativas:** token inválido → error de autenticación; sin grupos → mensaje
“No se reconoció tu rol”.

### CU-WEB-02 — Administrar usuarios

1. El administrador entra en **Usuarios**.
2. Lista, crea, edita o elimina un usuario.
3. La API valida el rol y persiste el cambio.
4. La tabla se actualiza con la respuesta.

### CU-WEB-03 — Gestionar proyectos y eventos

1. El docente entra en **Proyectos**.
2. Crea o edita un proyecto con fechas y estado.
3. Selecciona un proyecto y gestiona sus eventos.
4. Puede ver el QR del evento y sus métricas.

### CU-WEB-04 — Acreditar asistencia

1. El voluntario abre **Voluntario**.
2. Selecciona un evento y revisa los inscritos.
3. Registra la asistencia (la API es idempotente).
4. El informe del docente se actualiza al consultar métricas.

### CU-WEB-05 — Inscripción y encuesta

1. El beneficiario abre **Beneficiario**.
2. Se inscribe a un evento y obtiene su QR.
3. Cuando asistió, responde la encuesta.
4. El docente ve la respuesta en los informes.

## 7. Flujos

```text
Login → Cognito → Dashboard por rol
Admin → Usuarios → API
Docente → Proyectos → Eventos → QR/Informes → API
Voluntario → Eventos → Inscritos → Asistencia → API
Beneficiario → Eventos → Inscripción/QR/Encuesta → API
```

## 8. Criterios de aceptación

1. La web compila con `npm run build`.
2. El login con una cuenta Cognito válida abre el panel del rol.
3. Las acciones de escritura llegan a la API y se reflejan al recargar.
4. Sin token, la API responde 401.
5. La interfaz no genera scroll horizontal a 320 px.
6. El tema oscuro se mantiene al recargar.
