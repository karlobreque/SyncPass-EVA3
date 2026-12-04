# Arquitectura del sistema

## 1. Principios

1. **MVVM estricto:** la UI no conoce Room, HTTP ni GPS; solo observa estado y emite eventos.
2. **Repository como única fuente de verdad:** decide entre remoto, caché y almacenamiento local.
3. **Offline-first:** toda operación crítica debe completarse sin red y sincronizarse después.
4. **Dominio testeable:** reglas de negocio puras (GPS, métricas, mapeos) separadas de Android.
5. **Degradación controlada:** si Supabase/EC2 no responde, la app sigue operando con datos locales.
6. **Trazabilidad:** cada asistencia registra inscripción, fecha, coordenadas y estado de validación.

---

## 2. C4 — Nivel 1: Contexto

```mermaid
flowchart LR
    admin([Administrador])
    docente([Docente / Coordinador])
    voluntario([Voluntario])
    beneficiario([Beneficiario])

    app["SyncPass Móvil<br/>Android nativo (Kotlin)"]

    cognito["AWS Cognito<br/>Identidad y grupos"]
    gateway["API Gateway<br/>HTTPS + Cognito Authorizer"]
    supabase[("Supabase<br/>PostgreSQL + PostgREST")]
    ec2["API Spring Boot<br/>AWS EC2"]
    sensors["Sensores del dispositivo<br/>GPS y cámara"]

    admin -->|Gestiona usuarios| app
    docente -->|Proyectos, eventos e informes| app
    voluntario -->|Acredita asistencias| app
    beneficiario -->|Se inscribe y responde encuestas| app

    app -->|Login, tokens y grupos| cognito
    app -->|CRUD REST/HTTPS + Bearer| gateway
    gateway -->|Valida JWT| cognito
    gateway -->|/api/*| ec2
    app -.->|"PostgREST (respaldo)"| supabase
    ec2 -->|JDBC/HTTPS| supabase
    app -->|Ubicación y QR| sensors
```

**Lectura del contexto**

- La app es el punto de interacción de los cuatro roles.
- Cognito es la autoridad de identidad; la app solo consume tokens y grupos.
- La API Spring Boot (`backend/`) es el backend principal y persiste en Supabase.
- Supabase/PostgREST queda como respaldo directo cuando la API no está configurada;
  si está configurada pero no responde, la app usa Room.
- En desarrollo, `API_BASE_URL` puede apuntar directo a Spring Boot
  (`10.0.2.2`/LAN) sin API Gateway; el diagrama muestra el camino de producción.
- GPS y cámara son APIs nativas del dispositivo, no servicios externos.

---

## 3. C4 — Nivel 2: Contenedores

```mermaid
flowchart TB
    subgraph device["Dispositivo Android"]
        ui["UI Compose<br/>Screens + Components"]
        vm["ViewModels<br/>StateFlow + UiState"]
        repo["SyncPassRepository<br/>Fuente de verdad"]
        room[("Room / SQLite<br/>caché + pending_action")]
        springRemote["SpringBackendDataSource<br/>Retrofit / API compartida"]
        supabaseRemote["SupabaseDataSource<br/>respaldo PostgREST"]
        availability["RemoteAvailability<br/>health + estado online/offline"]
        auth["Auth<br/>CognitoAuthManager + JwtUtils + SessionTokenStore"]
        loc["LocationProvider<br/>LocationManager"]
        scan["QrScannerScreen<br/>CameraX + ML Kit"]
        worker["SyncWorker<br/>WorkManager"]
    end

    cognito["AWS Cognito"]
    gateway["API Gateway<br/>Cognito Authorizer"]
    supabase[("Supabase PostgreSQL<br/>PostgREST")]
    ec2["API Spring Boot / EC2<br/>/api/supabase/..."]

    ui --> vm
    vm --> repo
    repo --> room
    repo --> springRemote
    repo --> supabaseRemote
    repo --> availability
    vm --> auth
    vm --> loc
    ui --> scan
    scan -->|"QR leído"| vm
    worker --> repo
    auth -->|"HTTPS"| cognito
    springRemote -->|"HTTPS/JSON + Bearer"| gateway
    availability -.->|"GET /api/actuator/health"| gateway
    gateway -->|"Valida JWT"| cognito
    gateway -->|"/api/*"| ec2
    supabaseRemote -.->|"PostgREST (respaldo)"| supabase
    ec2 -->|"JDBC"| supabase
```

### 3.1 Responsabilidades por contenedor

| Contenedor | Responsabilidad | Tecnología |
| --- | --- | --- |
| UI Compose | Renderizar estado y capturar eventos del usuario. | Jetpack Compose, Material 3. |
| ViewModels | Orquestar casos de uso, validar y exponer `StateFlow`. | Kotlin, coroutines. |
| SyncPassRepository | Única puerta de acceso a datos; remoto con fallback local. | Interfaz + `DefaultSyncPassRepository` `@Singleton` inyectado por Hilt. |
| Room | Caché offline, seed y cola de pendientes. | Room 2.8.5. |
| API Gateway | Recibe HTTPS, valida el JWT de Cognito y enruta `/api/{proxy+}` a EC2. | API Gateway + Cognito Authorizer. |
| Remote DataSource | CRUD y sincronización contra la API Spring Boot; Supabase/PostgREST como respaldo. | Retrofit + OkHttp + Gson. |
| RemoteAvailability | Comprueba `/api/actuator/health` y decide si se usa remoto o Room. | Kotlin + OkHttp (timeout 5 s, caché 10 s). |
| Auth | Login Cognito, decodificación JWT y sesión. | AWS SDK 2.77.0. |
| LocationProvider | Lectura GPS con precisión y antigüedad. | `LocationManager`. |
| QrScannerScreen | Vista de cámara y decodificación QR. | CameraX + ML Kit. |
| SyncWorker | Reintento de sincronización en background. | WorkManager. |

### 3.2 Flujo de datos resumido

```text
Usuario → Compose → ViewModel → Repository ─┬→ RemoteAvailability (health)
                                            ├→ Room (fuente offline)
                                            ├→ API Spring Boot (si health OK)
                                            └→ Supabase/PostgREST (respaldo)
                                       ↓
                              StateFlow → Compose
```

El repositorio comprueba `RemoteAvailability` antes de salir a la red: si el
health de la API no responde, usa Room aunque el dispositivo tenga wifi/5G. Si
hay remoto, intenta la operación contra la API Spring Boot y actualiza la caché;
si la API no está configurada, usa Supabase. Las asistencias y encuestas
diferidas se guardan en `pending_action` y se envían por los alias
`/api/supabase/sync/asistencias` y `/sync/encuestas`. Los CRUD de proyectos,
eventos y usuarios se guardan en Room cuando no hay backend, pero todavía no se
encolan para sincronización remota (ver ADR-14).

---

## 4. C4 — Nivel 3: Componentes de la app

```mermaid
flowchart LR
    subgraph view["Capa View"]
        login["LoginScreen"]
        dashboard["DashboardScreen"]
        admin["AdminPanel"]
        docente["DocentePanel"]
        voluntario["VoluntarioPanel"]
        benef["BeneficiarioPanel"]
        scanner["QrScannerScreen"]
        components["Common.kt / QrCode.kt"]
    end

    subgraph viewmodel["Capa ViewModel"]
        mLogin["MainActivity + sesión"]
        loginVm["LoginViewModel"]
        mAdmin["AdminViewModel"]
        mDocente["DocenteViewModel"]
        mVol["VoluntarioViewModel"]
        mBen["BeneficiarioViewModel"]
        mDash["DashboardViewModel"]
    end

    subgraph domain["Dominio y datos"]
        repo["SyncPassRepository"]
        validator["LocationValidator<br/>(Kotlin puro)"]
        models["Models.kt"]
        mappers["Mappers.kt"]
    end

    subgraph local["Data Sources"]
        dao["SyncPassDao"]
        db[("SyncPassDatabase")]
        seed["LocalSeed"]
        springRemote["SpringBackendDataSource<br/>(contrato API web)"]
        supabaseRemote["SupabaseDataSource<br/>(respaldo)"]
        backendRemote["BackendSyncDataSource<br/>(asistencias/encuestas)"]
        backendApi["SyncPassBackendApi"]
        availability["RemoteAvailability<br/>(health)"]
        client["SupabaseClient"]
        api["SupabaseApi (Retrofit)"]
        config["SupabaseConfig / BackendConfig"]
        location["LocationProvider"]
        authRepo["AuthRepository / DefaultAuthRepository"]
        cognito["CognitoAuthManager + SessionTokenStore"]
        sync["SyncScheduler / SyncWorker"]
    end

    login --> loginVm
    loginVm --> authRepo
    mLogin --> authRepo
    dashboard --> mDash
    admin --> mAdmin
    docente --> mDocente
    voluntario --> mVol
    benef --> mBen
    scanner --> mVol

    mAdmin --> repo
    mDocente --> repo
    mVol --> repo
    mVol --> validator
    mVol --> location
    mBen --> repo
    mDash --> repo
    mDash --> sync
    mLogin --> cognito

    repo --> dao
    repo --> springRemote
    repo --> supabaseRemote
    repo --> backendRemote
    repo --> availability
    repo --> seed
    repo --> mappers
    repo --> models
    authRepo --> cognito
    springRemote --> backendApi
    availability --> backendApi
    backendRemote --> backendApi
    supabaseRemote --> client
    client --> api
    api --> config
    dao --> db
```

### 4.1 Componentes clave

| Componente | Rol | Depende de |
| --- | --- | --- |
| `MainActivity` | Decide login vs. dashboard y restaura sesión. | AuthRepository, JwtUtils. |
| `LoginViewModel` | Valida credenciales, gestiona carga/error y desafío de contraseña. | AuthRepository. |
| `AuthRepository` | Frontera de autenticación; hoy envuelve Cognito. | CognitoAuthManager. |
| `DashboardScreen` | Contenedor por rol, aviso “Sin conexión · Room” y sincronización manual. | DashboardViewModel. |
| `AdminViewModel` | CRUD de usuarios y roles. | SyncPassRepository. |
| `DocenteViewModel` | Proyectos, eventos, QR e informes. | SyncPassRepository. |
| `VoluntarioViewModel` | Escaneo, validación GPS y acreditación. | Repository, LocationValidator. |
| `BeneficiarioViewModel` | Inscripciones, QR y encuestas. | SyncPassRepository. |
| `SyncPassRepository` | Orquesta remoto/local, caché, flujos y cola. | Room, SpringBackendDataSource, SupabaseDataSource, BackendSyncDataSource, RemoteAvailability, Gson. |
| `SpringBackendDataSource` | Adapta el contrato PostgREST a `/api/supabase/...` y cachea responsables remotos. | SyncPassBackendApi. |
| `BackendSyncDataSource` | Envía asistencias y encuestas a la API Spring Boot. | SyncPassBackendApi, SessionTokenStore. |
| `RemoteAvailability` | Comprueba el health y expone `ONLINE/OFFLINE/LOCAL_ONLY`. | SyncPassBackendApi, ConnectivityManager. |
| `SyncPassBackendApi` | Contrato Retrofit del backend `/api/supabase/...`. | Retrofit, Gson. |
| `SupabaseDataSource` | Respaldo directo contra PostgREST. | SupabaseClient. |
| `SupabaseApi` | Contrato Retrofit de PostgREST. | OkHttp, Gson. |
| `LocationValidator` | Calcula Haversine y decide el estado. | Kotlin stdlib. |
| `LocalSeed` | Datos ficticios iniciales. | SyncPassDao. |
| `SyncWorker` | Reintenta pendientes. | Repository, WorkManager. |

### 4.2 Regla de dependencia

```text
View → ViewModel → Repository → DataSource
```

Nunca al revés. Las pantallas no importan `SyncPassDao`, `SupabaseClient` ni `LocationProvider`; el escáner solo entrega el texto del QR al ViewModel.

---

## 5. Estructura de paquetes

```text
cl.kcorp.syncpass
├── MainActivity.kt
├── SyncPassApplication.kt   @HiltAndroidApp + seed inicial
├── data
│   ├── auth          AuthRepository, CognitoAuthManager, JwtUtils, SessionTokenStore
│   ├── local         Entities, SyncPassDao, SyncPassDatabase, LocalSeed, Mappers
│   ├── location      LocationProvider, LocationValidator
│   ├── model         Models (Usuario, Proyecto, Evento, Inscripcion, etc.)
│   ├── remote        SyncPassBackendApi, SpringBackendDataSource, BackendSyncDataSource,
│   │                 RemoteAvailability, BackendConfig,
│   │                 SupabaseApi, SupabaseClient, SupabaseDataSource, SupabaseConfig
│   ├── repository    DefaultSyncPassRepository
│   └── sync          SyncScheduler, SyncWorker
├── di
│   ├── DatabaseModule      Room + DAO
│   ├── NetworkModule       OkHttp con logging debug
│   └── RepositoryModule    Interfaz → implementación
├── domain
│   └── repository    SyncPassRepository (contrato) + RemoteStatus
└── ui
    ├── components    Common, QrCode
    ├── dashboard     DashboardScreen, DashboardViewModel
    ├── login         LoginScreen, LoginUiState, LoginViewModel
    ├── panels        Admin, Docente, Voluntario, Beneficiario + ViewModels
    ├── scanner       QrScannerScreen
    └── theme         Color, Type, Theme
```

### 5.1 Inyección de dependencias con Hilt

```text
SyncPassApplication (@HiltAndroidApp)
        │
        ├── DatabaseModule ──► SyncPassDatabase ──► SyncPassDao
        ├── NetworkModule  ──► OkHttpClient ──► SupabaseClient / SyncPassBackendApi
        └── RepositoryModule ──► SyncPassRepository + RemoteAvailability + AuthRepository
                                      ▲
                                      │ @Inject constructor
                            DefaultSyncPassRepository / DefaultAuthRepository
                                      ▲
                                      │ @HiltViewModel
                  Admin / Docente / Voluntario / Beneficiario / Dashboard
```

- El repositorio deja de ser un `object` global: es un `@Singleton` con `Context`, base Room y cliente Supabase inyectados.
- Los ViewModels dependen de la interfaz `domain.repository.SyncPassRepository`, no de la implementación.
- `SyncWorker` obtiene el repositorio con un `@EntryPoint`, porque WorkManager corre fuera del grafo de Compose.
- El seed inicial se ejecuta en `SyncPassApplication.onCreate()` solo si la base está vacía.

### 5.2 Flujo reactivo y capa remota

```text
Room DAO (Flow) ──┐
                  ├── observarProyectos / observarEventos / observarInscripciones
responsable_cache ┘                 │
                                    ▼
                            ViewModel (StateFlow)
                                    ▲
                                    │
                          SyncPassRepository
                          ├── RemoteAvailability (health)
                          ├── Room (escritura y caché)
                          ├── SpringBackendDataSource ──► SyncPassBackendApi
                          └── SupabaseDataSource (respaldo)
                                    │
                              SupabaseClient ──► SupabaseApi (Retrofit)
```

- Las consultas `Flow` emiten al cambiar la tabla; la UI se actualiza sin llamar `load()` otra vez.
- `combinar`/`combine` une proyectos o eventos con sus responsables para que un cambio de asignación también se refleje.
- `SpringBackendDataSource` es la frontera principal: traduce el contrato
  PostgREST al backend `/api/supabase/...`; `SupabaseDataSource` queda como respaldo.
- `RemoteAvailability` decide si se sale a la red o se usa Room.
- `SupabaseApi` usa `@Url` porque PostgREST arma consultas dinámicas con `select`, `eq`, `in`, `order`, etc.

---

## 6. Modelo de datos

### 6.1 Entidades locales (Room)

```mermaid
erDiagram
    USUARIO_CACHE {
        int idUsuario PK
        int idRol
        string nombreUsuario
        string nombreMostrar
        string correo
        string estado
        string rolNombre
    }
    PROYECTO_CACHE {
        int idProyecto PK
        int idCoordinador
        int idUnidad
        int idArea
        string titulo
        string descripcion
        string fechaInicio
        string fechaTermino
        string estado
        string creadoPor
        string creadoEn
    }
    RESPONSABLE_CACHE {
        string tipoEntidad PK
        int idEntidad PK
        int idUsuario PK
        string rol
        string asignadoEn
        string asignadoPor
    }
    RESPONSABLE_HISTORIAL {
        long id PK
        string tipoEntidad
        int idEntidad
        int idUsuario
        string nombreUsuario
        string rol
        string accion
        string fecha
        string actor
    }
    EVENTO_CACHE {
        int idEvento PK
        int idProyecto FK
        string nombre
        string descripcion
        string fechaInicio
        string fechaTermino
        int cuposMaximos
        string recinto
        string direccion
        string region
        string comuna
        double latitud
        double longitud
        int radioValidacionMetros
        string estado
        string proyectoTitulo
        string creadoPor
        string creadoEn
    }
    INSCRIPCION_CACHE {
        int idInscripcion PK
        int idUsuario
        int idEvento
        string estado
        string fechaInscripcion
        string asistenciaEstado
        string asistenciaRegistradoPor
        string asistenciaFecha
        int encuestaCalificacion
        string encuestaUtilidad
        string encuestaComentarios
    }
    INSCRITO_CACHE {
        int idInscripcion PK
        int idEvento
        int idUsuario
        string nombre
        string correo
        string estado
        boolean asistio
        string asistenciaRegistradoPor
        string asistenciaFecha
    }
    PENDING_ACTION {
        long id PK
        string tipo
        string clave
        string payload
        long createdAt
        int intentos
    }

    USUARIO_CACHE ||--o{ RESPONSABLE_CACHE : "es asignado"
    PROYECTO_CACHE ||--o{ RESPONSABLE_CACHE : "tiene responsables"
    EVENTO_CACHE ||--o{ RESPONSABLE_CACHE : "tiene responsables"
    PROYECTO_CACHE ||--o{ RESPONSABLE_HISTORIAL : "registra cambios"
    EVENTO_CACHE ||--o{ RESPONSABLE_HISTORIAL : "registra cambios"
    PROYECTO_CACHE ||--o{ EVENTO_CACHE : contiene
    EVENTO_CACHE ||--o{ INSCRIPCION_CACHE : recibe
    USUARIO_CACHE ||--o{ INSCRIPCION_CACHE : realiza
    EVENTO_CACHE ||--o{ INSCRITO_CACHE : lista
```

### 6.2 Tablas remotas esperadas (Supabase/PostgreSQL)

| Tabla | Campos principales |
| --- | --- |
| `rol` | `id_rol`, `nombre`, `descripcion` |
| `usuario` | `id_usuario`, `id_rol`, `nombre_usuario`, `nombre_mostrar`, `correo`, `estado`, `cognito_sub`, `fecha_creacion` |
| `unidad_vecinal` | `id_unidad`, `nombre`, `direccion_referencial`, `latitud`, `longitud` |
| `area_tematica` | `id_area`, `nombre`, `descripcion` |
| `proyecto` | `id_proyecto`, `id_coordinador`, `id_unidad`, `id_area`, `titulo`, `descripcion`, `fecha_inicio`, `fecha_termino`, `estado`, `creado_por`, `creado_en` |
| `proyecto_responsable` | `id_proyecto`, `id_usuario`, `rol`, `asignado_en`, `asignado_por` |
| `evento` | `id_evento`, `id_proyecto`, `nombre`, `descripcion`, `fecha_inicio`, `fecha_termino`, `cupos_maximos`, `recinto`, `direccion`, `region`, `comuna`, `latitud`, `longitud`, `radio_validacion_metros`, `estado`, `creado_por`, `creado_en` |
| `evento_responsable` | `id_evento`, `id_usuario`, `rol`, `asignado_en`, `asignado_por` |
| `inscripcion` | `id_inscripcion`, `id_usuario`, `id_evento`, `estado`, `fecha_inscripcion` |
| `asistencia` | `id_asistencia`, `id_inscripcion`, `fecha_marcacion`, `latitud`, `longitud`, `estado_validacion`, `estado_sincronizacion`, `identificador_operacion`, `registrado_por` |
| `encuesta` | `id_encuesta`, `id_inscripcion`, `calificacion`, `utilidad`, `comentarios`, `fecha_respuesta`, `estado_sincronizacion`, `identificador_operacion` |

> El esquema canónico del repo (`backend/src/main/resources/db/supabase_schema.sql`)
> incluye `proyecto_responsable` y `evento_responsable`. La instancia Supabase
> desplegada todavía puede no tener aplicada la migración (ver P-02 en
> `docs/comun/PENDIENTES.md`). Android envía los responsables al backend y
> cachea en `responsable_cache` los que vienen en las respuestas remotas.
> El historial (`responsable_historial`) sigue siendo local.
>
> Las columnas de auditoría se escriben de forma *best-effort*: si el esquema remoto aún no
> las tiene, `retryWithoutUnknownColumns` retira la columna y la operación continúa.

### 6.3 Estados

| Entidad | Estados |
| --- | --- |
| Proyecto | `PLANIFICADO`, `EN_CURSO`, `FINALIZADO` |
| Evento | `PROGRAMADO`, `EN_CURSO`, `FINALIZADO`, `CANCELADO` |
| Inscripción | `INSCRITO`, `CANCELADO` |
| Asistencia | `VALIDADA`, `SIN_VALIDACION` |
| Sync | `PENDIENTE`, `SINCRONIZADO` |

### 6.4 Validación de fechas y auditoría

| Regla | Implementación |
| --- | --- |
| Término ≥ inicio | `FechaValidator` valida proyectos (`yyyy-MM-dd`) y eventos (`yyyy-MM-ddTHH:mm`); el mismo día/hora es válido. |
| Evento dentro del proyecto | `FechaValidator.rangoDentroDePeriodo` exige que el evento empiece en/después del inicio del proyecto y termine en/antes de su término. El último día se admite completo. |
| Selectores | `DateField` y `DateTimeField` (Material 3) evitan el ingreso manual de fechas y horas. |
| Docentes y voluntarios a cargo | Tabla `responsable_cache` con rol. El evento puede tener su propio equipo independiente del proyecto. |
| Auditoría | `creadoPor`/`creadoEn` en proyectos y eventos; `asistenciaRegistradoPor`/`asistenciaFecha` en la asistencia. |
| Ubicación del evento | Región y comuna se eligen desde `UbicacionesChile` con listas dependientes; no se escriben a mano. |
| Radio de validación | Catálogo cerrado `20`, `40`, `60`, `80`, `100` m; `normalizarRadio` ajusta valores antiguos al más cercano. |
| Coordenadas GPS | Son opcionales. El alta/edición no las pide; los eventos existentes las conservan y la validación sigue activa. |

### 6.5 Responsables e historial

| Regla | Implementación |
| --- | --- |
| Responsables múltiples | `responsable_cache` guarda `tipoEntidad`, `idEntidad`, `idUsuario` y `rol` (`DOCENTE` o `VOLUNTARIO`). |
| Proyectos | Docentes y voluntarios a cargo; la UI usa `DocentesMultiSelect` con distinto label. |
| Eventos | Lista propia de responsables, independiente del proyecto. |
| Cambios | `calcularCambiosResponsables` compara el conjunto actual con el nuevo y devuelve altas y bajas. |
| Historial | `responsable_historial` registra acción `AGREGADO`/`ELIMINADO`, persona, rol, fecha y actor. |
| Eliminación | Al borrar un usuario se retiran sus asignaciones actuales; el historial conserva el nombre registrado. |

> **Estado actual.** El backend y su esquema canónico ya incluyen
> `proyecto_responsable` y `evento_responsable`. Android envía las listas de
> responsables al crear/editar y cachea en `responsable_cache` las que devuelve
> el remoto. La instancia Supabase desplegada aún debe aplicar la migración
> (P-02); el historial de cambios sigue siendo local.

La base Room sube a **versión 10**; `fallbackToDestructiveMigration` reconstruye la
caché y el seed vuelve a sembrar los datos demo.

---

## 7. Validación GPS

### 7.1 Objetivo

Confirmar que el asistente está **en el lugar o cerca del lugar** del evento antes de acreditar su asistencia.

### 7.2 Componentes

| Componente | Responsabilidad |
| --- | --- |
| `LocationProvider` | Obtener latitud, longitud, precisión y antigüedad desde `LocationManager`. |
| `LocationSnapshot` | DTO inmutable de la lectura GPS. |
| `LocationValidator` | Lógica pura de distancia y decisión. |
| `UbicacionEventoDialog` | Fija o quita el punto de referencia del evento (ubicación actual o enlace). |
| `CoordenadasParser` / `UbicacionEventoValidator` | Interpreta enlaces y pares de coordenadas; advierte sobre precisión y radio. |
| `VoluntarioViewModel` | Orquesta lectura, validación, bloqueo y registro. |
| `GpsStatusCard` | Muestra estado, distancia y precisión antes de escanear. |

El **punto de referencia** se configura después de crear el evento, desde su tarjeta. El alta no exige coordenadas y el docente no necesita conocerlas: puede leer la ubicación actual estando en el recinto o pegar un enlace de Google Maps. La configuración se guarda primero en Room y luego se envía a Supabase cuando está disponible.

### 7.3 Distancia Haversine

La distancia se calcula sobre la esfera terrestre:

```text
Δφ = φ₂ − φ₁
Δλ = λ₂ − λ₁
a = sin²(Δφ/2) + cos(φ₁)·cos(φ₂)·sin²(Δλ/2)
c = 2·asin(min(1, √a))
d = R·c        con R = 6.371.000 m
```

Ventajas:

- No requiere Google Play Services.
- Es suficientemente precisa para los radios permitidos de 20 a 100 m.
- Es determinista y testeable sin emulador.

### 7.4 Regla de decisión

```text
radio = normalizarRadio(radioValidacionMetros > 0 ? radioValidacionMetros : 100)
        // valores permitidos: 20, 40, 60, 80, 100
si evento sin coordenadas → EVENTO_SIN_COORDENADAS (permite, SIN_VALIDACION)
si no hay lectura GPS → SIN_UBICACION (bloquea)
si precisión > 250 m → PRECISION_INSUFICIENTE (bloquea)
tolerancia = min(precisión, min(75 m, radio/2))
distanciaEfectiva = max(0, distancia − tolerancia)
si distanciaEfectiva ≤ radio → VALIDADA
si no → FUERA_DE_RADIO (bloquea)
```

### 7.5 Por qué no comparar solo `distancia ≤ radio`

Un GPS urbano puede informar ±30 m. Si el asistente está a 110 m de un evento con radio 100 m, rechazarlo sería un falso negativo. La tolerancia acotada evita ese problema sin permitir que una lectura de ±500 m valide desde cualquier lugar.

### 7.6 Estados y persistencia

| Estado | ¿Registra? | `estado_validacion` |
| --- | --- | --- |
| `VALIDADA` | Sí | `VALIDADA` |
| `EVENTO_SIN_COORDENADAS` | Sí | `SIN_VALIDACION` |
| `SIN_UBICACION` | No | — |
| `PRECISION_INSUFICIENTE` | No | — |
| `FUERA_DE_RADIO` | No | — |

### 7.7 Privacidad

- Las coordenadas se usan solo para la validación puntual.
- No se hace seguimiento continuo ni se guarda historial de rutas.
- El permiso se solicita en contexto, al abrir el escáner o capturar la ubicación del evento.

### 7.8 Cobertura de pruebas

`LocationValidatorTest` cubre:

- Distancia cero y distancia conocida Santiago–Valparaíso.
- Evento sin coordenadas.
- Ausencia de ubicación.
- Dentro del radio.
- Tolerancia por precisión cerca del borde.
- Fuera del radio.
- Precisión excesiva.
- Radio inválido.
- Frescura de la lectura.

`UbicacionEventoTest` cubre el otro extremo del flujo: lectura de enlaces y pares de coordenadas, rechazo de rangos inválidos, enlaces cortos y advertencia de precisión contra el radio. `UbicacionesChileTest` valida el catálogo territorial usado por el formulario.

---

## 8. Offline-first y sincronización

### 8.1 Estrategia

1. **Lectura:** `RemoteAvailability` comprueba el health; si responde, consulta la API y cachea en Room; si no, usa Room directamente.
2. **Escritura:** si hay remoto, intenta la operación y actualiza Room; ante un error de conectividad escribe local. Asistencias y encuestas se encolan; los CRUD de proyectos/eventos/usuarios quedan solo en Room (deuda documentada).
3. **Cola:** `pending_action` guarda tipo, clave idempotente, payload JSON y reintentos.
4. **Sincronización:** WorkManager y el botón manual drenan la cola.
5. **IDs:** los registros creados offline usan IDs negativos; los remotos son positivos.
6. **Demo:** los perfiles `@syncpass.cl` viven solo en Room y no se mezclan con usuarios del backend.

### 8.2 Flujo de sincronización

```mermaid
sequenceDiagram
    participant U as Usuario
    participant VM as DashboardViewModel
    participant R as SyncPassRepository
    participant DB as Room
    participant S as API Spring Boot

    U->>VM: Sincronizar ahora
    VM->>R: syncPending()
    R->>R: RemoteAvailability.isAvailable()
    R->>DB: pendingActions()
    loop Cada acción
        R->>S: POST asistencia/encuesta
        alt Éxito
            S-->>R: 2xx
            R->>DB: deletePending()
        else Error de red
            R->>DB: incrementAttempts()
        else Error 4xx permanente
            R->>DB: deletePending()
        end
    end
    R-->>VM: sincronizados
    VM->>DB: pendingCount()
    VM-->>U: mensaje y contador
```

### 8.3 Idempotencia

- Cada operación lleva `identificador_operacion` (UUID).
- La clave de la cola evita duplicados locales (`ASISTENCIA:<id>`).
- La base remota debe tener restricción única por inscripción/asistencia.
- Si el servidor responde duplicado, se considera éxito.

### 8.4 Conflictos

| Caso | Tratamiento |
| --- | --- |
| Misma inscripción editada en dos dispositivos | Gana la última escritura remota; la caché se refresca al consultar. |
| Asistencia repetida | Idempotente: no se duplica. |
| Evento eliminado en remoto | La operación falla con 4xx y se descarta de la cola. |
| Sin red prolongada | La cola permanece y WorkManager reintenta. |

---

## 9. Autenticación y roles

```mermaid
sequenceDiagram
    participant U as Usuario
    participant L as LoginScreen
    participant C as Cognito
    participant J as JwtUtils
    participant D as DashboardScreen

    U->>L: correo + contraseña
    L->>C: autenticar
    C-->>L: idToken, accessToken, refreshToken
    L->>J: decodificar cognito:groups
    J-->>L: Role
    L->>D: UserSession(role, email, name)
    D->>D: abrir panel según rol
```

- Roles: `Administrador`, `Docente`, `Voluntario`, `Beneficiario`.
- Si no hay grupo reconocido → `DESCONOCIDO` y mensaje de contacto.
- Si la API no responde, el correo Cognito se asocia a un perfil local (`demoAlias`) para continuar con Room. El login ya no muestra accesos directos.
- La restauración de sesión usa el SDK de Cognito con timeout de 5 s.

---

## 10. Flujos principales

### 10.1 Acreditación con QR + GPS

```mermaid
sequenceDiagram
    participant V as Voluntario
    participant UI as VoluntarioPanel
    participant L as LocationProvider
    participant VM as VoluntarioViewModel
    participant LV as LocationValidator
    participant R as SyncPassRepository
    participant DB as Room

    V->>UI: Abrir escáner del evento
    UI->>L: currentLocation()
    L-->>UI: LocationSnapshot
    UI->>VM: actualizarUbicacion()
    VM->>LV: validar(evento, snapshot)
    LV-->>VM: estado + distancia + precisión
    VM-->>UI: GpsStatusCard
    V->>UI: Escanear QR
    UI->>VM: processCode(qr, snapshot)
    VM->>LV: validar()
    alt Fuera de radio / sin GPS
        LV-->>VM: bloqueo
        VM-->>UI: mensaje con distancia
    else Válido o evento sin coordenadas
        VM->>R: registrarAsistencia(estadoValidacion)
        R->>DB: marcar asistencia
        R-->>VM: resultado
        VM-->>UI: confirmación
    end
```

### 10.2 Inscripción y encuesta

```text
Beneficiario → Eventos → Inscribirme
    → Repository.inscribirse()
    → Room (inscripción + inscrito)
    → pase QR generado
Beneficiario → Encuesta → calificación/comentarios
    → Repository.registrarEncuesta()
    → Room + pending_action
Docente → Informes → métricas agregadas
```

---

## 11. Decisiones de arquitectura (ADR)

| ID | Decisión | Alternativa descartada | Motivo |
| --- | --- | --- | --- |
| ADR-01 | Compose + MVVM | XML + Fragments | Menos código, estado reactivo y mejor testabilidad. |
| ADR-02 | Repository con fallback local | Llamadas directas desde ViewModels | Evita duplicación y permite offline. |
| ADR-03 | Room como caché y cola | Solo SharedPreferences | Consultas tipadas y relaciones. |
| ADR-04 | Validador Haversine puro | `Location.distanceBetween` dentro del ViewModel | Testeable en JVM y sin Android. |
| ADR-05 | IDs negativos offline | UUID como PK | Mantiene tipos `Int` y compatibilidad con el backend. |
| ADR-06 | API Spring Boot como remoto principal y Supabase/PostgREST como respaldo | Mantener solo PostgREST directo | Android y web comparten contrato; Supabase queda como salida de emergencia. |
| ADR-07 | WorkManager + botón manual | Solo background | La rúbrica exige sincronización explícita. |
| ADR-08 | Fallback local por alias de correo | Mock completo de Cognito | Mantiene el login real y permite operar con Room cuando la API no responde. |
| ADR-09 | Datos ficticios en seed | Datos reales | Restricción académica y privacidad. |
| ADR-10 | Hilt para inyección | Repositorio `object` global e `init(context)` | Elimina estado global, facilita pruebas y centraliza Room/red. |
| ADR-11 | Repositorio como interfaz | Depender de la clase concreta | Permite dobles de prueba y cambia la implementación sin tocar ViewModels. |
| ADR-12 | DAO con `Flow` | Recargar listas manualmente | La UI reacciona a Room y se elimina código de refresco. |
| ADR-13 | Retrofit con `@Url` | OkHttp manual o endpoints fijos | Tipa las llamadas sin perder las consultas dinámicas de PostgREST. |
| ADR-14 | Health check + fallback a Room | Intentar la red y esperar timeouts | Detecta API caída con wifi activo y evita bloquear la UI. |
| ADR-15 | Login solo Cognito | Acceso rápido a perfiles ficticios | Un único flujo de identidad; los perfiles `@syncpass.cl` quedan como respaldo local. |

---

## 12. Seguridad

- Autenticación delegada a Cognito; no se almacenan contraseñas.
- Tokens gestionados por el SDK.
- Comunicación HTTPS en release; el build debug permite HTTP solo para el backend
  local (`10.0.2.2` / `localhost`).
- Validación de rol en UI y en la lógica de negocio.
- No se registran coordenadas en logs.
- Las credenciales de demo están en `docs/users.md`; cualquier token real debe rotarse.
- El QR contiene `syncpass:asistencia:<idUsuario>:<idEvento>`; la app valida formato y pertenencia al evento.

## 13. Manejo de errores y observabilidad

| Situación | Comportamiento |
| --- | --- |
| Sin red o API caída | Se usa Room; asistencias/encuestas se encolan y se muestra “Sin conexión · Room”. |
| Backend no configurado | Modo local (`LOCAL_ONLY`) con datos del seed. |
| GPS denegado | Mensaje accionable; no se registra si el evento exige GPS. |
| QR inválido | Mensaje “QR no válido”. |
| QR de otro evento | Mensaje “El QR no corresponde a este evento”. |
| Asistencia duplicada | Se trata como éxito idempotente. |
| Error permanente de sync | Se descarta la acción y se continúa con las demás. |
| Error transitorio | Se incrementa el intento y se reintenta. |

## 14. Estado de Spring Boot/EC2

La evolución ya está implementada en el repositorio:

1. ✅ API Spring Boot en `android/backend/`.
2. ✅ Endpoints `/api/supabase/...` equivalentes a las tablas actuales.
3. ✅ App Android con Retrofit/`SyncPassBackendApi` apuntando a la API.
4. ✅ Contrato JSON y cola offline conservados.
5. ✅ Token de Cognito adjunto en cada request.
6. ✅ API Gateway desplegado; responde `401` sin token e integra a la EC2.
7. 🟡 Instancia EC2 confirmada (`i-075e326db78dd0985`, `34.227.221.114`) y
   proceso `cursos-0.1-SNAPSHOT.jar` activo en `:8080`; `cursos-api` es el
   nombre histórico del backend (el repo lo renombra a `syncpass-api`). Falta
   capturar `curl /api/health` y, opcionalmente, dejarlo como servicio systemd.

La separación por `DataSource` mantiene acotado cualquier cambio de endpoint.

> **Alcance C4:** se documentan C1 (contexto), C2 (contenedores) y C3
> (componentes). No se usa C4 nivel 4 (diagrama de clases/código) para no
> duplicar `MAP.md`; los modelos y entidades viven en la sección 6.

**Estado 2026-12-04 (Android 1.11.0):** `SpringBackendDataSource` consume el
mismo contrato que la web, `RemoteAvailability` comprueba el health y el
repositorio cae a Room cuando la API no responde. El login quedó solo con
Cognito; los perfiles `@syncpass.cl` son el dataset local de respaldo. La
sincronización remota de asistencias/encuestas sigue vigente; los CRUD offline
quedan pendientes de cola (P-16).
