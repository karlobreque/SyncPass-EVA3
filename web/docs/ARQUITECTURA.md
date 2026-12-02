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
    gateway -->|/api/{proxy+}| ec2
    ec2 -->|JDBC| supabase
```

- La web es una SPA que se sirve estática (Vercel) y no tiene backend propio.
- Cognito es la autoridad de identidad; la web nunca maneja contraseñas.
- La API Gateway/EC2 valida el token y aplica las reglas de negocio.
- Supabase es la persistencia del backend, no se consulta desde los paneles.

## 2. C4 — Nivel 2: Contenedores

```mermaid
flowchart TB
    subgraph browser["Navegador"]
        spa["SPA React<br/>Home + Dashboard"]
        oidc["OIDC Provider<br/>react-oidc-context"]
        apiClient["apiFetch<br/>Bearer + JSON"]
        panels["Paneles por rol"]
    end

    cognito["AWS Cognito"]
    gateway["API Gateway"]
    ec2["Spring Boot / EC2"]
    supabase[("Supabase PostgreSQL")]

    spa --> oidc
    oidc -->|Redirect + token| cognito
    spa --> panels
    panels --> apiClient
    apiClient -->|HTTPS + Bearer| gateway
    gateway -->|Valida JWT| cognito
    gateway -->|"/api/{proxy+}"| ec2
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
        appRoot["App.tsx"]
        home["pages/Home.tsx"]
        dash["pages/Dashboard.tsx"]
        theme["useTheme + ThemeToggle"]
    end

    subgraph auth["Autenticación"]
        provider["OidcProvider"]
        config["auth/authConfig.ts"]
        role["hooks/useRole.ts"]
        jwt["utils/jwt.ts"]
    end

    subgraph panels["Paneles"]
        admin["AdminPanel"]
        docente["DocentePanel"]
        voluntario["VoluntarioPanel"]
        beneficiario["BeneficiarioPanel"]
    end

    subgraph data["Datos"]
        api["lib/api.ts"]
        contract["lib/syncpassApi.ts"]
        supabase["lib/supabase.ts (legacy)"]
    end

    subgraph ui["UI"]
        components["components/*"]
        styles["index.css + Tailwind"]
    end

    appRoot --> home
    appRoot --> theme
    home --> provider
    home --> dash
    dash --> role
    dash --> admin
    dash --> docente
    dash --> voluntario
    dash --> beneficiario
    admin --> contract
    docente --> contract
    voluntario --> contract
    beneficiario --> contract
    contract --> api
    provider --> config
    role --> jwt
    styles --> appRoot
```

## 4. Responsabilidades

| Componente | Responsabilidad |
| --- | --- |
| `App.tsx` | Monta la app, el tema y el toggle claro/oscuro. |
| `pages/Home.tsx` | Decide login vs dashboard; muestra la tarjeta de acceso. |
| `pages/Dashboard.tsx` | Header, nombre/rol y selección del panel. |
| `hooks/useRole.ts` | Deriva el rol desde los grupos de Cognito. |
| `utils/jwt.ts` | Decodifica claims sin validar la firma (la valida Cognito/API). |
| `lib/api.ts` | URL base, `Authorization`, errores y `{data}`. |
| `lib/syncpassApi.ts` | Contrato tipado con la API y funciones por recurso. |
| `components/panels/*` | Estado local, formularios y acciones por rol. |
| `hooks/useTheme.ts` | Tema claro/oscuro persistido en `localStorage`. |
| `index.css` | Tokens del tema Android, componentes y responsive. |

## 5. Reglas de dependencia

```text
Pages → Panels → syncpassApi → apiFetch
                 ↘ types
Auth (OIDC) → useRole → Dashboard
```

- Los paneles no llaman a `fetch` directamente.
- Los paneles no importan Supabase.
- El token solo se usa en `apiFetch`.
- El diseño se expresa con clases semánticas (`.app-card`, `.btn-primary`,
  `.pill-tabs`, `.app-input`) y variables CSS.

## 6. Limitaciones actuales

- No hay router: no existen URLs profundas por panel.
- No hay estado global ni caché (React Query/SWR).
- No es offline-first: la web requiere conexión.
- No hay pruebas unitarias/E2E todavía.
- El token se persiste en `localStorage` mediante `WebStorageStateStore`;
  para producción se recomienda `sessionStorage` o memoria + refresh silencioso.
