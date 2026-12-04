# Guía · Propuesta de arquitectura AI-ready

> **Importante:** este documento es la **propuesta del PDF del curso**, no el
> estado real de SyncPass-EVA3. Lo que está implementado se contrasta en
> [`ESTADO_ACTIVIDADES.md`](ESTADO_ACTIVIDADES.md) y en
> [`../comun/USO_IA.md`](../comun/USO_IA.md).
>
> **Fuente:** `guias-androidkotlin/guia-login.pdf (PROPUESTA_ARQUITECTURA_IA.md)`.
> **Transcripción:** automática (PDF/OCR) para facilitar la lectura y la búsqueda.
> Puede contener errores de reconocimiento; el archivo original es la referencia.
> **Uso:** material de estudio de las guías de Android/Kotlin del curso.

---

PROPUESTA_ARQUITECTURA_IA.md

Propuesta senior: organización de archivos y modelo de
datos "AI-ready"
Estado: propuesta, no aplicada. Alcance: el módulo :app de Android (Kotlin, Compose,
Hilt, Retrofit, DataStore). Fecha: 2026-11-26. Relación con otros documentos:
GUIA_LOGIN.md   sigue siendo la fuente de verdad de lo que hoy está implementado; este
documento describe cómo debería evolucionar. Si se adopta cualquier cambio, se
actualiza la guía en el mismo commit (en sus dos copias: app y claudio ).

0. Resumen ejecutivo
1. Estructura predecible: una feature = una carpeta con las mismas cuatro capas
   siempre ( data/remote , data/repository , domain , presentation ). Hoy login sigue
   ese patrón pero main tiene MainViewModel / MainScreen en la raíz de la feature: se
   propone moverlos a presentation/ para que un agente pueda inferir dónde va cada
   archivo sin preguntar.

2. Datos con ADTs: sustituir "banderas + campos nullable" ( isLoading , errorMessage:
   String? , profile: UserProfile? , token "" ) por jerarquías cerradas ( sealed

  interface     + data object / data class ). Un estado imposible deja de compilar.

3. Repo legible por IA: contratos explícitos, AGENTS.md , ADR cortos, plantillas por rol,
  comandos de verificación y reglas de "no tocar sin permiso". La IA produce mejor
  código cuando el repositorio tiene menos ambigüedad, no cuando el prompt es más
  largo.

1. Principios rectores

 Principio                    Regla concreta

 Dependencias hacia             presentation → domain ← data . domain no importa Retrofit, Hilt ni
 adentro                      Compose. data no importa composables.

 Co-localización              Todo lo que cambia junto vive junto: DTO, mapper y API de una feature
                              en la misma carpeta.

 Tipos antes que              Si dos campos pueden contradecirse, son un sealed interface .
 banderas

 Frontera explícita           El JSON nunca sale de data/ ; el DTO nunca llega a presentation/ .
                              Siempre hay un mapper.

 Una fuente de verdad           GUIA_LOGIN.md = implementación actual; este documento = dirección;
                                libs.versions.toml = versiones.

 Código aburrido              Sin DSL internos, sin reflectión, sin "magia", sin imports comodín.
                              Preferir 3 líneas claras a 1 inteligente.

2. Organización de archivos

2.1 Estructura objetivo

 text                                                                                           Copiar

 app/src/main/java/com/viajando/app/

 ├── AppApplication.kt                          # @HiltAndroidApp

 ├── MainActivity.kt                            # @AndroidEntryPoint + setContent

 ├── core/                                        # transversal, NO conoce features

 │      ├── di/RepositoryModule.kt

 │      ├── model/                                # (nuevo) tipos compartidos

 │      │    ├── AppError.kt

 │      │    ├── DataResult.kt

 │      │    └── Ids.kt                           # value classes: AuthToken, UserId

 │      ├── network/

 │      │    ├── NetworkModule.kt

 │      │    ├── AuthInterceptor.kt

 │      │    └── ApiErrorMapper.kt                # (nuevo) HttpException/IOException → AppError

 │      └── session/

 │           ├── Session.kt                       # (nuevo) ADT de sesión

 │           └── SessionManager.kt

 ├── features/

 │     ├── login/

 │     │    ├── data/remote/{AuthApi,LoginRequest,LoginResponse}.kt

 │     │    ├── data/repository/AuthRepositoryImpl.kt

 │     │    ├── domain/{AuthRepository,User}.kt

 │     │    └── presentation/{LoginUiState,LoginViewModel,LoginScreen}.kt

 │     └── main/

 │          ├── data/remote/{UserApi,UserMeResponse,UserMeMapper}.kt          # mapper explícito

 │          ├── data/repository/UserRepositoryImpl.kt

 │          ├── domain/{UserProfile,UserRepository}.kt

 │          └── presentation/{MainUiState,MainViewModel,MainScreen}.kt # mover desde feat
 └── navigation/

       ├── AppNavigation.kt

       └── SessionViewModel.kt

2.2 Reglas de nombrado y tamaño

 Elemento               Regla

 Paquetes               minúsculas, sin underscores,
                         com.viajando.app.<capa>.<feature>.<subcapa> .

 Pantalla /              <Feature>Screen.kt , <Feature>ViewModel.kt ,
 ViewModel /             <Feature>UiState.kt .
 Estado

 Red                     <Recurso>Api.kt , <Recurso>Request.kt , <Recurso>Response.kt o
                         ...Dto.kt .

 Mapper                  <Origen>Mapper.kt con fun UserMeDto.toDomain(): UserProfile .

 Repositorio            interfaz XRepository en domain/ , implementación
                         XRepositoryImpl en data/repository/ .

 Un archivo = una       Una declaración pública por archivo. Excepción: una familia sealed
 idea                   completa va junta en <Nombre>.kt .

 Límite blando          200 líneas por archivo; si se pasa, extraer componentes o mapper, no
                        "doblar" el archivo.

 Comentarios            Explican por qué (ej. el cachedToken evita runBlocking ), no qué hace
                        una línea obvia.

2.3 Reglas de importación (son las que más ahorran contexto a la IA)

• features/login/** no importa features/main/** y viceversa. Compartir se hace
  subiendo a core/ .

• core/** no importa features/** . Si core necesita algo de una feature, el diseño está
  mal.

• domain/** solo depende de Kotlin y de core/model/ .

 • AuthInterceptor lee el token de un proveedor en memoria
   ( SessionManager.currentToken() ), nunca hace runBlocking sobre DataStore.

 • La cabecera Authorization se agrega solo en el interceptor, nunca en las anotaciones
      @GET / @POST .

3. Modelo de datos con ADTs

Aquí "ADT" significa algebraic data types: tipos cerrados con variantes explícitas. En Kotlin
se expresan con sealed interface , data class y data object . La ventaja frente a data
class   con banderas: el compilador prohíbe los estados inválidos y la IA puede
enumerar todas las variantes sin adivinar.

3.1 Frontera DTO → dominio (ya existe, se formaliza)

 • DTO: @Serializable , inmutable, val , con @SerialName para snake_case ,
      ignoreUnknownKeys = true   y telefono: String? tal cual viene del API.

 • Dominio: modelo limpio, con invariantes ya resueltas ( UserProfile ), sin anotaciones
   de serialización.

 • Mapper: función de extensión pura en data/remote/ ( UserMeDto.toDomain() ). Sin
   mappers dentro del ViewModel ni del Composable.

Además, IDs y tokens como value classes para no mezclar String s:

  kotlin                                                                              Copiar

  @JvmInline value class UserId(val value: String)

  @JvmInline value class AuthToken(val value: String)

3.2 Sesión: de token: String a ADT

Hoy Session(token = "", username = "") usa cadenas vacías como "no logueado". Eso
permite estados ambiguos (token vacío con username lleno). Propuesta:

  kotlin                                                                              Copiar

  // core/session/Session.kt
  sealed interface Session {

        data object Guest : Session

        data class Authenticated(val token: AuthToken, val username: String) : Session

  }

SessionManager.session: Flow<Session>      mapea DataStore a Guest si el token está en
blanco; currentToken(): AuthToken? se deriva de (session as?

Session.Authenticated)?.token . AppNavigation    decide startDestination con un when
exhaustivo sobre Session .

3.3 Errores y resultado tipados

Hoy el repositorio devuelve Result<UserProfile> de runCatching y la UI muestra
error.message . Eso filtra texto de excepción al usuario y pierde el tipo de error. Propuesta:

  kotlin                                                                             Copiar

  // core/model/AppError.kt
  sealed interface AppError {

       data object Network : AppError

       data object Unauthorized : AppError

       data class Server(val code: Int) : AppError

       data object Unknown : AppError

  }

  // core/model/DataResult.kt
  sealed interface DataResult<out T> {

       data class Success<out T>(val value: T) : DataResult<T>

       data class Failure(val error: AppError) : DataResult<Nothing>

  }

ApiErrorMapper.kt   convierte IOException → Network , HttpException(401) → Unauthorized ,
HttpException(4xx/5xx) → Server(code) , resto → Unknown . El repositorio traduce antes de

devolver; la UI solo ve AppError y decide el mensaje. Un 401 en /users/me puede
entonces disparar logout automático sin parsear cadenas.

  kotlin                                                                             Copiar

  override suspend fun getMe(): DataResult<UserProfile> = try {

       DataResult.Success(userApi.getMe().item.toDomain())

  } catch (throwable: Throwable) {

       DataResult.Failure(throwable.toAppError())

  }

3.4 Estado de UI: ADT en vez de tres campos

Hoy MainUiState(profile: UserProfile?, isLoading: Boolean, errorMessage: String?)
admite combinaciones imposibles ( isLoading = true y error, profile y error). Propuesta:

  kotlin                                                                             Copiar

  // presentation/MainUiState.kt
  sealed interface MainUiState {

       data object Loading : MainUiState

         data class Content(val profile: UserProfile) : MainUiState

         data class Error(val error: AppError) : MainUiState

  }

El Composable usa when exhaustivo (sin else ):

  kotlin                                                                              Copiar

  when (val state = uiState) {

         MainUiState.Loading -> CircularProgressIndicator()

         is MainUiState.Content -> ProfileContent(state.profile)

         is MainUiState.Error -> ErrorContent(state.error, onRetry = viewModel::loadProfile
  }

Lo mismo para login: Editing , Submitting , Error(AppError) . La navegación exitosa
sigue siendo un evento único ( SharedFlow con replay = 1 ), no un flag dentro del
estado, tal como ya hace la implementación actual.

3.5 Reglas de nulabilidad y presentación

 • telefono: String? se mantiene nullable en dominio. El formateo a — ocurre en
      presentation/   ( formatPhone(profile.telefono) ), no en el mapper: es una decisión de
   UI.

 • fecha_nacimiento se guarda como String en el DTO; si se llega a mostrar, se parsea a
      Instant / LocalDate   en el mapper de dominio con un serializer explícito, nunca en el
   Composable.

 • active , deleted_at , created_at , updated_at se ignoran en el dominio mientras no
   haya caso de uso; ignoreUnknownKeys ya cubre campos nuevos del backend.

 • La contraseña vive en TextFieldState dentro del composable
   ( OutlinedSecureTextField ); nunca entra en un UiState que pueda loguearse ni en
   DataStore.

4. Cómo trabajar bien con IA

4.1 AGENTS.md en la raíz (nuevo, ~40 líneas)

Contenido mínimo propuesto:

  text                                                                                Copiar

  # Contexto para agentes

  ## Comandos

  - Compilar: ./gradlew :app:assembleDebug

  - Tests: ./gradlew :app:testDebugUnitTest

  - Verificación completa: ./gradlew :app:assembleDebug :app:testDebugUnitTest

  ## Mapa

  - core/: red, sesión, DI y tipos compartidos. No importa features/.

  - features/<nombre>/: data/remote, data/repository, domain, presentation.

  - GUIA_LOGIN.md: fuente de verdad del flujo implementado.

  - PROPUESTA_ARQUITECTURA_IA.md: dirección de arquitectura (no aplicada).

  ## Reglas

  - Una tarea por sesión; si hay duda, pregunta antes de editar.

  - No cambiar libs.versions.toml, el plugin de Kotlin ni compileSdk sin permiso explíci
  - No aplicar org.jetbrains.kotlin.android (AGP 9.4.1 ya trae Kotlin).

  - No poner Authorization en anotaciones Retrofit; es del AuthInterceptor.

  - No usar runBlocking en el interceptor; usar currentToken().

  - No guardar contraseñas; no exponer mensajes de excepción al usuario.

  - Todo cambio de datos lleva su mapper y su test de repositorio con un API fake.

  - Antes de terminar: ejecutar la verificación, listar archivos tocados y qué no se toc

4.2 Decisiones registradas ( docs/adr/ , un archivo por decisión)

Plantilla corta: contexto → decisión → consecuencias. Decisiones ya tomadas que
conviene dejar escritas:

1. 0001-no-kotlin-plugin.md : AGP 9+ rechaza org.jetbrains.kotlin.android .

2. 0002-compile-sdk-37-1.md : Compose 1.13.0 exige minor API 1.

3. 0003-token-en-memoria.md : cachedToken evita runBlocking en el hilo de red.

4. 0004-datastore-sin-cifrar.md : DataStore Preferences no cifra; riesgo aceptado para el
   token actual, a revisar.

5. 0005-guia-como-fuente.md : la guía se actualiza en el mismo commit que el código.

4.3 Plantillas por rol ( docs/templates/ )

Cuatro snippets pequeños y copiables: Dto.kt , Mapper.kt , RepositoryImpl.kt ,
UiState.kt . Se revisan en el mismo PR que el código. Su función no es generar código

mágico sino fijar el patrón: cuando la IA ve un archivo nuevo, debe parecerse a la
plantilla.

4.4 Patrón de prompt para tareas con IA

1. Contexto: "Lee AGENTS.md , GUIA_LOGIN.md y el árbol de features/main/ ."

2. Tarea acotada: "Refactoriza solo MainUiState , MainViewModel y MainScreen al ADT de
   la sección 3.4."

3. Plan antes de edits: que repita qué archivos tocará y qué supuestos asume.

4. Diff pequeño: un cambio lógico por commit; nada de "arreglos de paso".

5. Verificación obligatoria: ./gradlew :app:assembleDebug :app:testDebugUnitTest .

6. Reporte: archivos tocados, decisiones, lo que no tocó.

4.5 Guardrails automáticos

• Versiones congeladas en gradle/libs.versions.toml ; el agente no las edita sin
    permiso.

• Formateo automático (ktfmt o detekt) en CI: el estilo no debe ser tema de conversación
    con la IA.

• Tests de repositorio con FakeUserApi / FakeAuthApi ; sin red real en unit tests.

• CI ejecuta build + tests + lint en cada PR; el agente ve el fallo y corrige, no "confía en
    que compila".

• Sin secretos en el repo; la contraseña de la guía está enmascarada a propósito.

4.6 Definición de done para una tarea hecha con IA

•     El cambio respeta la capa correcta y no rompe reglas de importación.

•     Si hay datos nuevos, hay DTO → mapper → dominio → UI, sin DTO en presentation/ .

•     Si hay estados nuevos, son variantes de un sealed interface con when exhaustivo.

•     No hay String como error de dominio ni banderas contradictorias.

•     Hay test del repositorio con fake y test del mapper.

•       ./gradlew :app:assembleDebug :app:testDebugUnitTest     pasa.

•       GUIA_LOGIN.md   (y su copia) se actualizó si el cambio afecta al flujo documentado.

5. Plan de migración por fases

 Fase       Cambio                            Riesgo       Criterio de aceptación

 0          Crear AGENTS.md , docs/           Nulo         Un agente nuevo compila sin
            adr/ , docs/templates/            (solo        preguntar dónde va cada archivo.
                                              docs)

 1           Session ADT + mover              Bajo (toca     startDestination usa when
             MainViewModel / MainScreen       imports)     sobre Session ; no hay token =
            a presentation/                                "" .

 2           AppError , DataResult ,          Medio        No hay errorMessage: String? ni
            mapper de errores,                (toca UI)     isLoading en UiState; mensajes
             MainUiState / LoginUiState                    desde AppError .
            ADT

  Fase       Cambio                               Riesgo       Criterio de aceptación

  3          Extraer módulos                      Alto          ./gradlew build pasa; app solo
              :core:model ,                       (Gradle/     orquesta navegación.
               :core:network ,                    Hilt)
               :core:session ,
               :feature:login ,
               :feature:home

  4          Tests + CI + formateo                Bajo          ./gradlew
                                                               :app:testDebugUnitTest en CI;
                                                               cobertura de mapper y repositorios.

Regla de oro durante la migración: cada fase termina con BUILD SUCCESSFUL y con la
guía actualizada. No se hacen dos fases en el mismo commit.

6. Riesgos y compensaciones
 • Más archivos y más código: el ADT añade variantes y mappers. Se compensa con
   plantillas y con menos if defensivos en la UI.

 • Añadir una variante obliga a tocar la UI: es el punto, no el defecto: el compilador te
   obliga a decidir qué mostrar.

 • Coste de modularizar: Hilt/KSP y Gradle aumentan el tiempo de configuración. Solo
   hacer la fase 3 cuando haya más de una feature real.

 • Riesgo de "documentación que se queda vieja": por eso AGENTS.md manda actualizar
      GUIA_LOGIN.md   en el mismo commit. Si la guía y el código divergen, la IA deja de ser
   fiable.

7. Estado actual frente a la propuesta

  Tema             Hoy (guía ejecutada)                      Propuesta

  Estructura        main con ViewModel/Screen en la          main/presentation/ como en
                   raíz                                      login

  Sesión            data class Session(token:                sealed interface Session con
                   String, username: String)                 Guest / Authenticated

  Errores           Result<T> + Throwable.message            DataResult<T> + AppError tipado

  UiState           data class con isLoading /               sealed interface con Loading /
                    errorMessage                             Content / Error

  Mapper           conversión inline en el repositorio       UserMeDto.toDomain() explícito y
                                                             testeable

  Contexto          GUIA_LOGIN.md                            AGENTS.md + ADR + plantillas + CI
  IA

Este archivo es solo una propuesta: no se modificó ningún archivo de código ni se
aplicó ninguna de sus fases.

Para construir una aplicación Android moderna, offline-first, robusta y escalable
siguiendo la arquitectura MVVM, Clean Architecture (o modularización por capas/
características) y Jetpack Compose, aquí tienes la guía completa con la selección de
librerías, la estructura de proyecto modularizada, las reglas de nombrado y cómo
organizar el módulo de Login.
