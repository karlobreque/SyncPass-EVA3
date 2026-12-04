# Arquitectura de la web

> **Alcance:** frontend React de `web/`. Comparte backend Spring Boot y base
> Supabase con la app Android, pero tiene su propia organización interna.

## 1. C4 — Nivel 1: Contexto

```mermaid
flowchart LR
    admin([Administrador])
    docente([Docente])
    voluntario([Voluntario])
    beneficiario([Beneficiario])

    web["SyncPass Web<br/>React + Vite"]
    cognito["AWS Cognito<br/>Hosted UI + OIDC"]
    gateway["API Gateway<br/>Cognito Authorizer"]
    ec2["Spring Boot / EC2"]
    supabase[("Supabase<br/>PostgreSQL")]

    admin -->|Usuarios y supervisión| web
    docente -->|Proyectos, eventos e informes| web
    voluntario -->|Asistencias| web
    beneficiario -->|Inscripciones y encuestas| web

    web -->|Login OIDC| cognito
    web -->|HTTPS + Bearer| gateway
    gateway -->|Valida JWT| cognito
    gateway -->|/api/*| ec2
    ec2 -->|JDBC| supabase
```

- La web es una SPA que se sirve estática (Vercel) y no tiene backend propio.
- Cognito es la autoridad de identidad; la web nunca maneja contraseñas.
- La API Gateway/EC2 valida el token y aplica las reglas de negocio.
- Supabase es la persistencia del backend, no se consulta desde los paneles.
- En desarrollo, `VITE_API_URL` puede apuntar directo a Spring Boot
  (`http://localhost:8081/api`) sin gateway; el diagrama muestra producción.

## 2. C4 — Nivel 2: Contenedores

```mermaid
flowchart TB
    subgraph browser["Navegador"]
        spa["App.tsx<br/>Wouter Router"]
        oidc["OIDC Provider<br/>react-oidc-context"]
        guards["Guardas<br/>RequireAuth + RequireRole"]
        apiClient["apiFetch<br/>Bearer + JSON"]
        panels["Paneles por rol<br/>organisms"]
    end

    cognito["AWS Cognito"]
    gateway["API Gateway"]
    ec2["Spring Boot / EC2"]
    supabase[("Supabase PostgreSQL")]

    spa --> oidc
    oidc -->|Redirect + token| cognito
    spa --> guards
    guards -->|sesión + rol válido| panels
    panels --> apiClient
    apiClient -->|HTTPS + Bearer| gateway
    gateway -->|Valida JWT| cognito
    gateway -->|"/api/*"| ec2
    ec2 --> supabase
```

### Flujo de autenticación

```mermaid
sequenceDiagram
    participant U as Usuario
    participant W as Web
    participant C as Cognito
    participant A as API

    U->>W: Iniciar sesión
    W->>C: authorize (PKCE/code)
    C-->>W: code
    W->>C: token
    C-->>W: id_token + access_token
    W->>A: Authorization: Bearer access_token
    A-->>W: { "data": ... }
```

### Flujo de datos

```text
Panel → syncpassApi.ts → apiFetch → API Spring Boot → Supabase
                                   ↘ error { message, status }
```

## 3. C4 — Nivel 3: Componentes

```mermaid
flowchart LR
    subgraph app["Aplicación"]
        appRoot["App.tsx + Wouter"]
        guards["routing/<br/>RequireAuth + RequireRole"]
        home["pages/Home.tsx"]
        dash["pages/Dashboard.tsx"]
    end

    subgraph auth["Autenticación"]
        provider["OidcProvider"]
        config["auth/authConfig.ts"]
        role["hooks/useRole.ts"]
        jwt["utils/jwt.ts"]
    end

    subgraph atomic["Atomic Design"]
        ui["ui/<br/>Button · Card · Badge"]
        atoms["atoms/<br/>Spinner · ThemeToggle"]
        molecules["molecules/<br/>AppHeader · AuthCard"]
        templates["templates/<br/>Auth · Dashboard"]
        organisms["organisms/<br/>Paneles por rol"]
    end

    subgraph data["Datos"]
        api["lib/api.ts"]
        contract["lib/syncpassApi.ts"]
        supabase["lib/supabase.ts (legacy)"]
    end

    appRoot --> guards
    guards --> home
    guards --> dash
    home --> templates
    dash --> templates
    templates --> molecules
    molecules --> atoms
    molecules --> ui
    home --> provider
    dash --> organisms
    dash --> role
    organisms --> contract
    organisms --> ui
    contract --> api
    provider --> config
    role --> jwt
```

## 4. Responsabilidades

| Componente | Responsabilidad |
| --- | --- |
| `auth/OidcProvider.tsx` | Context de autenticación (`AuthProvider` + `useAuth`) que comparten rutas, hooks y páginas. |
| `App.tsx` | Monta `Router`, rutas protegidas y el toggle de tema. |
| `routing/RequireAuth.tsx` | Redirige al login si no hay sesión válida. |
| `routing/RequireRole.tsx` | Redirige a `/dashboard` si el rol no coincide. |
| `pages/Home.tsx` | Muestra el login o redirige a `/dashboard` si ya hay sesión. |
| `pages/Dashboard.tsx` | Header, nombre/rol y selección del panel. |
| `hooks/useRole.ts` | Deriva el rol desde los grupos de Cognito. |
| `utils/jwt.ts` | Decodifica claims sin validar la firma (la valida Cognito/API). |
| `lib/api.ts` | URL base, `Authorization`, errores y `{data}`. |
| `lib/syncpassApi.ts` | Contrato tipado con la API y funciones por recurso. |
| `components/organisms/*` | Paneles por rol: estado local, formularios y acciones. |
| `components/ui/*` | Primitivas reutilizables: botón, tarjeta y badge. |
| `components/atoms`, `molecules`, `templates` | Spinner, toggle, header, tarjeta de login y layouts. |
| `hooks/useTheme.ts` | Tema claro/oscuro persistido en `localStorage`. |
| `index.css` | Tokens del tema Android, componentes y responsive. |

## 5. Reglas de dependencia

```text
App (Wouter) → RequireAuth/RequireRole → Pages → Templates → Organisms
                                                       → Molecules → Atoms/UI
Organisms → syncpassApi → apiFetch
                       ↘ types
Auth (OIDC) → useRole → Guards
```

- Los paneles no llaman a `fetch` directamente.
- Los paneles no importan Supabase.
- El token solo se usa en `apiFetch`.
- Las rutas privadas pasan siempre por `RequireAuth`; las rutas por rol, por
  `RequireRole`.
- El diseño se expresa con clases semánticas (`.app-card`, `.btn-primary`,
  `.pill-tabs`, `.app-input`) y variables CSS.

## 6. Alcance C4 y contrato compartido

Se documentan **C1 (contexto)**, **C2 (contenedores)** y **C3 (componentes)**.
No se usa C4 nivel 4 (diagrama de código) para no duplicar el detalle de
`src/lib/syncpassApi.ts` y `MAP.md`; el contrato JSON se mantiene en
`MODELO_DATOS.md`.

El backend Spring Boot y sus endpoints `/api/supabase/...` son los mismos que
consume Android. La web no tiene fallback offline: si la API no responde,
muestra el error de red correspondiente.

## 7. Limitaciones actuales

- No hay E2E ni capturas responsive automatizadas.
- No hay estado global ni caché (React Query/SWR).
- No es offline-first: la web requiere conexión.
- El token se persiste en `localStorage` mediante `WebStorageStateStore`;
  para producción se recomienda `sessionStorage` o memoria + refresh silencioso.
