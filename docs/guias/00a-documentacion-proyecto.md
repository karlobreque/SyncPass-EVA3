# Guía · Documentación del proyecto Android

> **Fuente:** `guias-androidkotlin/guia-login.pdf (sección docs/)`.
> **Transcripción:** automática (PDF/OCR) para facilitar la lectura y la búsqueda.
> Puede contener errores de reconocimiento; el archivo original es la referencia.
> **Uso:** material de estudio de las guías de Android/Kotlin del curso.

---

Publicaciones
14 publicaciónes publicada(s).

     Guia Login
                                                                                                Publicado

      Android Kotlin

          Escuchar        1×            Spanish (Spain)+Ngu…

     Aquí tienes la estructura completa, detallada y explicada de la carpeta de
     documentación ( docs/ ) que debes crear en la raíz de tu proyecto Android.

     Cada sección incluye el nombre exacto del archivo, qué propósito tiene (pensado para
     que una IA lo entienda a la perfección) y ejemplos reales y listos para usar adaptados a
     tu app offline-first con MVVM, Room, Retrofit, Hilt y Jetpack Compose.

     Estructura de la carpeta docs/ en tu proyecto

       text                                                                                     Copiar

       MiProyecto/

       ├── README.md                                    # Presentación general y guía rápida

       └── docs/

      ├── 01_SCOPE_AND_REQUIREMENTS.md      # Alcance, Requerimientos Funcionales y No Func
      ├── 02_BUSINESS_RULES.md              # Reglas de negocio y validaciones estrictas

      ├── 03_USE_CASES_AND_FLOWS.md         # Casos de uso, flujos y casos borde

      ├── ARCHITECTURE.md                   # Estructura MVVM, Clean Architecture y Hilt

      ├── DATA_FLOW.md                      # Estrategia Offline-First (Room + Retrofit)

      ├── DATABASE.md                       # Modelos, tablas y esquemas de Room

      ├── API_ENDPOINTS.md                  # Contratos y consumo con Retrofit / OkHttp

      └── DESIGN_SYSTEM.md                  # Componentes visuales estilo React (Jetpack Co

Detalle de cada archivo con su explicación y ejemplos
1. README.md (En la raíz del proyecto)

 • Qué hace: Es la puerta de entrada al repositorio. Explica rápidamente qué es el
   proyecto, qué tecnologías usa y cómo compilarlo.

 • Ejemplo de contenido:

  markdown                                                                           Copiar

  # Mi App Android Offline-First

  Aplicación móvil desarrollada bajo Clean Architecture y MVVM, diseñada para funcionar

  ## Tech Stack
  * **UI:** Jetpack Compose + Material Design 3 (Componentes modulares).

  * **Arquitectura:** MVVM + Multi-módulos + Inyección de dependencias con Hilt.

  * **Base de Datos:** Room (Offline-First).

  * **Red:** Retrofit2 + OkHttp3.

  * **Navegación:** Jetpack Navigation Compose (Type-Safe).

  ## Documentación Técnica
  Toda la especificación de negocio, arquitectura y diseño se encuentra en la carpeta [

2. docs/01_SCOPE_AND_REQUIREMENTS.md

 • Qué hace: Define los límites del proyecto (qué se hace y qué NO se hace) para evitar que
   la IA invente características innecesarias (over-engineering).

 • Ejemplo de contenido:

  markdown                                                                           Copiar

  # Scope & Requirements

  ## Alcance (Scope)
  * **In-Scope (Fase actual):** Módulo de Login, persistencia local con Room, sincroniza
  * **Out-of-Scope:** Recuperación de contraseña, autenticación biométrica, soporte para

  ## Requerimientos Funcionales (RF)
  * **RF-01:** El usuario debe iniciar sesión con email y contraseña.

  * **RF-02:** La app debe permitir operar sin internet leyendo los datos cacheados en

  ## Requerimientos No Funcionales (RNF)
  * **RNF-01 (Rendimiento):** Las consultas a Room no deben superar los 100ms en el hilo
  * **RNF-02 (Seguridad):** Los tokens de sesión se almacenan en `EncryptedSharedPrefere

3. docs/02_BUSINESS_RULES.md

 • Qué hace: Establece las leyes lógicas y validaciones que la IA debe programar
   obligatoriamente en los ViewModels y estados de la UI.

 • Ejemplo de contenido:

  markdown                                                                         Copiar

  # Business Rules (Reglas de Negocio)

  * **RN-01 (Validación de Inputs):**
    - El campo `email` debe coincidir con una expresión regular de correo válido.

    - El campo `password` requiere mínimo 8 caracteres, 1 mayúscula y 1 número.

    - El botón de envío en la UI debe estar deshabilitado (`enabled = false`) si alguna
  * **RN-02 (Bloqueo de doble petición):** Si `uiState.isLoading == true`, el `ViewMode

4. docs/03_USE_CASES_AND_FLOWS.md

 • Qué hace: Describe paso a paso cómo interactúa el usuario y qué debe hacer la
   aplicación ante situaciones normales o fallos (vital para que la IA sepa qué estados
   poner en el UiState ).

 • Ejemplo de contenido:

  markdown                                                                         Copiar

  # Use Cases & Edge Cases

  ## Caso de Uso: Iniciar Sesión (Login)
  1. **Flujo Principal:**
     - El usuario ingresa credenciales en `LoginScreen`.

     - Presiona "Ingresar". El `ViewModel` emite `UiState(isLoading = true)`.

     - El Repositorio consulta a Retrofit. Si es exitoso, guarda en Room y emite `isLogi
     - La UI detecta el cambio y ejecuta la navegación a `HomeScreen`.

  ## Casos Borde (Edge Cases)
  * **CB-01 (Sin conexión a internet):**
    - Retrofit lanza `IOException`.

    - El Repositorio recurre a Room (si hay datos previos) o emite un estado de error co

5. docs/ARCHITECTURE.md

 • Qué hace: Explica cómo está estructurado el código, la modularización y el rol de Hilt.

 • Ejemplo de contenido:

  markdown                                                                         Copiar

  # Architecture Blueprint

  El proyecto utiliza **Multi-módulos**:

  * `:app`: Contenedor principal y `NavHost` global.

  * `:core:network`: Configuración centralizada de Retrofit y OkHttp.

  * `:core:database`: Instancia global de Room Database.

  * `:core:ui`: Sistema de diseño visual compartido (estilo React).

  * `:features:login`: Módulo independiente que contiene sus propias capas (`data`, `dom

  La inyección de dependencias se gestiona en su totalidad mediante **Hilt** (`@HiltView

6. docs/DATA_FLOW.md

 • Qué hace: Detalla la estrategia Offline-First y el flujo de datos reactivo con Flows.

 • Ejemplo de contenido:

  markdown                                                                             Copiar

  # Data Flow (Estrategia Offline-First)

  * **Single Source of Truth (SSOT):** La UI **nunca** llama directamente a Retrofit.

  * **Flujo reactivo:**
    `Jetpack Compose UI` <--observa-- `StateFlow (UiState)` <--consume-- `ViewModel` <-
  * El repositorio implementa lectura local prioritaria en Room y actualización en segu

7. docs/DATABASE.md

 • Qué hace: Documenta las tablas de Room para que la IA sepa qué entidades y DAOs
   crear o consultar.

 • Ejemplo de contenido:

  markdown                                                                             Copiar

  # Database Schema (Room)

  * **Entidad `UserEntity` (@Entity):**
    - `id`: String (Primary Key)

    - `email`: String

    - `token`: String

    - `lastSyncTimestamp`: Long

  * **DAO `UserDao` (@Dao):**
    - `observeUser(): Flow<UserEntity?>`
    - `insertUser(user: UserEntity)`

8. docs/API_ENDPOINTS.md

 • Qué hace: Lista los contratos de la API REST que consume Retrofit.

 • Ejemplo de contenido:

  markdown                                                                             Copiar

  # API Endpoints (Retrofit)

  * **Base URL:** Configurada desde `core:network`.

  * **AuthApi:**
    - `POST /api/v1/auth/login`
      - Body: `LoginRequestDto(email, password)`
      - Response: `LoginResponseDto(token, user)`

9. docs/DESIGN_SYSTEM.md

 • Qué hace: Define cómo construir componentes visuales reutilizables en Jetpack
   Compose (estilo componentes atómicos tipo React).

 • Ejemplo de contenido:

  markdown                                                                         Copiar

  # Design System (Jetpack Compose)

  Ubicado en el módulo `:core:ui`. Los componentes deben ser puros y reutilizables:

  * `AppButton`: Botón estilizado corporativo con estados de carga (`isLoading`).

  * `AppTextField`: Campo de texto estandarizado con soporte para errores visuales.

  * Las pantallas (`*Screen`) reciben su `uiState` y lambdas para eventos, manteniendo
