# Guía · Tech stack y login genérico (PDF)

> **Fuente:** `guias-androidkotlin/guia-login.pdf (desde Tech Stack hasta Paso 14)`.
> **Transcripción:** automática (PDF/OCR) para facilitar la lectura y la búsqueda.
> Puede contener errores de reconocimiento; el archivo original es la referencia.
> **Uso:** material de estudio de las guías de Android/Kotlin del curso.

---

1. Selección de Librerías (Tech Stack)

Para cumplir con todos tus requisitos, este es el stack estándar de la industria respaldado
por Google:

 • Inyección de Dependencias: Hilt (Dagger Hilt). Es el estándar para Android moderno.

 • Base de Datos Local (Offline): Room. Excelente integración con Corrutinas y Flow.

 • Red (API REST): Retrofit2 + OkHttp3. Con Kotlinx Serialization o Gson para el
   parseo de JSON.

 • Gestión de Estado (MVVM): Jetpack ViewModel + Kotlin Coroutines + Kotlin Flows
   ( StateFlow para el uiState ).

 • UI & Componentes Reutilizables: Jetpack Compose + Material Design 3.

 • Navegación: Jetpack Navigation Compose. Permite navegar entre pantallas de forma
   tipada (Type-Safe Navigation con Kotlin Serialization).

2. Estructura del Proyecto (Modularización por Features)

Para lograr una arquitectura escalable donde los módulos sean independientes,
utilizaremos Multi-módulos. Dividiremos los módulos en dos tipos principales: Core/Data
(compartidos) y Features (independientes por funcionalidad, empezando por login ).

  text                                                                              Copiar

  MiProyecto/

  │

  ├── app/                          # Módulo principal (Application, NavHost global)

  │

  ├── core/                         # Módulos compartidos transversales

  │      ├── network/               # Configuración de Retrofit, OkHttp, interceptores

  │      ├── database/              # Instancia de Room Database compartida (si aplica) o po
  │      └── ui/                    # Componentes visuales genéricos (Design System estilo
  │

  └── features/                     # Módulos de funcionalidad (Features)

         └── login/                 # Módulo independiente de Login

            ├── data/               # Repositorios, DataSource Local (Room) y Remoto (Retrof
            ├── domain/             # Modelos de dominio, UseCases (si usas Clean Architect

           └── presentation/       # Pantallas (Screens), ViewModels y su uiState con Jetpa

3. Reglas de Nombrado (Naming Conventions)

Para mantener la consistencia en todo el código, aplica estas reglas:

 • Paquetes: En minúsculas y sin guiones bajos (ej: com.tuempresa.login.presentation ).

 • Activities / NavHost: Sufijo Activity (ej: MainActivity ).

 • Jetpack Compose Screens: Sufijo Screen (ej: LoginScreen ). Los componentes
   reutilizables pequeños llevan sustantivos directos (ej: AppButton , AppTextField ).

 • ViewModels: Nombre de la feature + ViewModel (ej: LoginViewModel ).

 • UI State: Nombre de la feature + UiState (ej: LoginUiState ). Debe ser una clase
   inmutable o sealed interface.

 • Room (Bases de datos):

    • Entidades: Sufijo Entity (ej: UserEntity ).

    • DAOs: Sufijo Dao (ej: UserDao ).

    • Base de datos: Sufijo Database (ej: AppDatabase ).

 • Retrofit (Red):

    • Modelos de red (DTOs): Sufijo Response o Dto (ej: UserLoginResponse ).

    • Interfaces API: Sufijo Api o ApiService (ej: AuthApi ).

 • Repositorios: Sufijo Repository para la interfaz y RepositoryImpl para la
   implementación.

4. Ejemplo Práctico: El Módulo login

Dentro de tu módulo features/login , la estructura interna y los componentes clave se
organizan de la siguiente manera:
A. Presentation ( LoginUiState + LoginViewModel + LoginScreen )

El uiState se maneja mediante un StateFlow reactivo que consume Compose de forma
limpia.

  kotlin                                                                            Copiar

  // LoginUiState.kt
  data class LoginUiState(

      val email: String = "",

      val password: String = "",

      val isLoading: Boolean = false,

      val errorMessage: String? = null,

       val isLoginSuccess: Boolean = false
)

// LoginViewModel.kt
@HiltViewModel
class LoginViewModel @Inject constructor(

       private val loginRepository: LoginRepository // Inyectado con Hilt
) : ViewModel() {

       private val _uiState = MutableStateFlow(LoginUiState())

       val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

       fun onEmailChanged(newEmail: String) {

            _uiState.update { it.copy(email = newEmail, errorMessage = null) }

       }

       fun onPasswordChanged(newPassword: String) {

            _uiState.update { it.copy(password = newPassword, errorMessage = null) }

       }

       fun login() {

            viewModelScope.launch {

                 _uiState.update { it.copy(isLoading = true) }

                 try {

                      // Lógica Offline-First (ej: verificar local o consumir API)
                      loginRepository.login(uiState.value.email, uiState.value.password)

                      _uiState.update { it.copy(isLoading = false, isLoginSuccess = true) }

                 } catch (e: Exception) {

                      _uiState.update { it.copy(isLoading = false, errorMessage = e.localize
                 }

            }

       }

}

// LoginScreen.kt (Vista con Jetpack Compose)
@Composable
fun LoginScreen(

       viewModel: LoginViewModel = hiltViewModel(),

       onNavigateToHome: () -> Unit
) {

       val state by viewModel.uiState.collectAsState()

       // Si el login es exitoso, navegamos a la siguiente pantalla
       LaunchedEffect(state.isLoginSuccess) {

            if (state.isLoginSuccess) {

                 onNavigateToHome()

            }

       }

       Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

            OutlinedTextField(

                 value = state.email,

                 onValueChange = { viewModel.onEmailChanged(it) },

                     label = { Text("Correo electrónico") }

              )

              // ... Campos adicionales y Botón
              Button(

                     onClick = { viewModel.login() },

                     enabled = !state.isLoading

              ) {

                     Text(if (state.isLoading) "Cargando..." else "Iniciar Sesión")

              }

              state.errorMessage?.let { error ->

                     Text(text = error, color = MaterialTheme.colorScheme.error)

              }

         }

  }

B. Navegación Simple con Navigation Compose

En el módulo principal ( app ) o en el coordinador de navegación del feature, defines las
rutas de forma sencilla:

  kotlin                                                                                 Copiar

  @Composable
  fun AppNavigation() {

         val navController = rememberNavController()

         NavHost(navController = navController, startDestination = "login_screen") {

              composable("login_screen") {

                     LoginScreen(

                          onNavigateToHome = {

                               navController.navigate("home_screen") {

                                    // Limpiamos el backstack para que el usuario no pueda volver
                                    popUpTo("login_screen") { inclusive = true }

                               }

                          }

                     )

              }

              composable("home_screen") {

                     // HomeScreen()
              }

         }

  }

  ---

  ### 5. Referencia de la API de Login

  #### Curl

  ```curl

  curl --url 'https://app.claudioviajando.com/api/auth/login' \

      -H 'Content-Type: application/json' \

      --data-raw '{"username":"claudio.dcv@gmail.com","password":"***********"}'

Response

  json                                                                             Copiar

  {
         "access_token": "jwtTokenString",
         "token_type": "Bearer",
         "expires_in": 43200,
         "user": {
             "id": "1",
             "username": "claudiodcv",
             "email": "claudio.dcv@gmail.com",
             "nombre": "Claudio",
             "apellido": "Viajando",
             "fecha_nacimiento": "1988-01-01T00:00:00.000Z",
             "telefono": null,
             "roles": [
                 "superadmin"
             ]
         }
  }

JWT Token String

  json                                                                             Copiar

  {
      "username": "claudiodcv",
      "roles": [
         "superadmin"
      ],
      "tv": 0,
      "iss": "https://app.claudioviajando.com",
      "sub": "1",
      "iat": 1795725686,
      "exp": 1795768886
  }

Guía paso a paso: Login → Main Screen (Android,
Compose, MVVM, Hilt, Retrofit)
Esta guía es la receta ya ejecutada en este proyecto ( app ) siguiendo únicamente sus
pasos. Cada paso dice qué archivo crear o editar y qué contenedor pegar; ver la nota final
para el resultado verificado.

Estado real del proyecto al escribir esta guía, antes de aplicarla ( /Users/

claudio.viajando/src/personales/app ):

 • Es un proyecto Android con un solo módulo :app , package com.viajando.app , AGP
     9.4.1 , compileSdk 37   (se usa 37.1 por Compose 1.13.0 ), minSdk 27 .

 • Sí tiene archivos Kotlin, pero solo los de prueba de la plantilla ( ExampleUnitTest.kt y
     ExampleInstrumentedTest.kt ): no tiene Compose ni MainActivity       y el Gradle no
     declara el plugin de Kotlin (AGP 9.4.1 ya lo incluye). Hay que crear desde cero todo el
     código de main .

 • Sí tiene themes.xml (MaterialComponents con DarkActionBar ) y el
     AndroidManifest.xml    sin activity declarada.

Resultado al terminar: pantalla de Login → si el API responde 200, guarda el token en
DataStore → navega a Main ya autenticado → el Home consume /users/me con el token y
muestra el perfil → al cerrar y reabrir la app entra directo a Main (sesión persistida).

Versiones verificadas en Maven Central / Google Maven el 2026-11-26: Kotlin 2.3.20 , KSP
2.3.14    (compilado con Kotlin 2.3.20), Compose BOM 2026.11.01 , Hilt 2.60.1 ,
Navigation Compose 2.10.2 , Lifecycle 2.11.1 , DataStore 1.3.0 , Retrofit 3.0.0 , OkHttp
4.12.0    (la versión soportada por Retrofit 3), kotlinx-serialization 1.13.0 , Coroutines
1.11.0 .

Importante con AGP 9.4.1: Kotlin viene integrado en el plugin de Android, así que no se
aplica org.jetbrains.kotlin.android . Compose 1.13.0 (del BOM indicado) exige
compileSdk 37.1+ . La receta de abajo ya incluye ambos ajustes: fue validada con ./

gradlew :app:assembleDebug     en una copia del proyecto y después ejecutada en el proyecto
real (ver la nota final).

Paso 0 — Validar el API antes de tocar código
 •     Reemplaza TU_PASSWORD_REAL en el siguiente curl por tu contraseña y comprueba
     que el endpoint responde (no hace falta editar GUIA.md ):

  bash                                                                                 Copiar

  curl --url 'https://app.claudioviajando.com/api/auth/login' \

      -H 'Content-Type: application/json' \

      --data-raw '{"username":"claudio.dcv@gmail.com","password":"TU_PASSWORD_REAL"}'

 •     Confirma que el JSON devuelve access_token , token_type , expires_in y
     user.username   (ver GUIA.md , sección 5).

 •     Verifica que el emulador/dispositivo tenga internet y que Android Studio use JDK

     17+.

     Si el API devuelve 401/403, no sigas: cualquier código que escribas después fallará por
     credenciales, no por la app.

Paso 1 — Agregar plugins y dependencias

1.1 Reemplazar gradle/libs.versions.toml

 •      Abre gradle/libs.versions.toml y déjalo así (conservo las entradas que ya existían):

 toml                                                                                     Copiar

 [versions]
 agp = "9.4.1"
 kotlin = "2.3.20"
 ksp = "2.3.14"
 hilt = "2.60.1"
 hiltNavigationCompose = "1.4.0"
 composeBom = "2026.11.01"
 activityCompose = "1.13.0"
 lifecycle = "2.11.1"
 navigation = "2.10.2"
 datastore = "1.3.0"
 retrofit = "3.0.0"
 okhttp = "4.12.0"
 serialization = "1.13.0"
 coroutines = "1.11.0"
 coreKtx = "1.19.1"
 junit = "4.13.2"
 junitVersion = "1.3.0"
 espressoCore = "3.7.0"
 appcompat = "1.6.1"
 material = "1.10.0"

 [libraries]
 androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "core
 junit = { group = "junit", name = "junit", version.ref = "junit" }

 androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "junitVe
 androidx-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", v
 androidx-appcompat = { group = "androidx.appcompat", name = "appcompat", version.ref =
 material = { group = "com.google.android.material", name = "material", version.ref =

 androidx-activity-compose = { group = "androidx.activity", name = "activity-compose",
 androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref
 androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }

 androidx-compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }

 androidx-compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-too
 androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3
 androidx-lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle
 androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecyc

  androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-com
  androidx-hilt-navigation-compose = { group = "androidx.hilt", name = "hilt-navigation
  androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-pre

  hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hi
  hilt-android-compiler = { group = "com.google.dagger", name = "hilt-android-compiler"
  kotlinx-coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-corou
  kotlinx-serialization-json = { group = "org.jetbrains.kotlinx", name = "kotlinx-seria
  retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retro
  retrofit-kotlinx-serialization = { group = "com.squareup.retrofit2", name = "converte
  okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }

  logging-interceptor = { group = "com.squareup.okhttp3", name = "logging-interceptor",

  [plugins]
  android-application = { id = "com.android.application", version.ref = "agp" }

  kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin"
  kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref
  ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }

  hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }

     AGP 9.0+ incluye soporte Kotlin: no declares ni apliques org.jetbrains.kotlin.android (el
     build falla con "plugin is no longer required since AGP 9.0"). El plugin de Compose Compiler
     debe tener la misma versión que Kotlin ( 2.3.20 ), igual que kotlin-serialization . El de
     KSP 2.3.14 es el último estable y está compilado contra Kotlin 2.3.20 ; no mezcles KSP
     2.3.x con Kotlin 2.4.x.

1.2 Editar build.gradle.kts (raíz)

 •      Déjalo así:

  kotlin                                                                                  Copiar

  plugins {

         alias(libs.plugins.android.application) apply false
         alias(libs.plugins.kotlin.compose) apply false
         alias(libs.plugins.kotlin.serialization) apply false
         alias(libs.plugins.ksp) apply false
         alias(libs.plugins.hilt) apply false
  }

1.3 Editar app/build.gradle.kts

 •      Reemplaza el bloque plugins , agrega buildFeatures , sube Java a 17 y reemplaza el
     bloque dependencies :

  kotlin                                                                                  Copiar

  plugins {

         alias(libs.plugins.android.application)

     alias(libs.plugins.kotlin.compose)

     alias(libs.plugins.kotlin.serialization)

     alias(libs.plugins.ksp)

     alias(libs.plugins.hilt)

}

android {

     namespace = "com.viajando.app"
     compileSdk {

          version = release(37) { minorApiLevel = 1 }

     }

     defaultConfig {

          applicationId = "com.viajando.app"
          minSdk = 27
          targetSdk = 37
          versionCode = 1
          versionName = "1.0"
          testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
     }

     buildTypes {

          release {

               optimization {

                    enable = true
                    packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")

               }

          }

     }

     buildFeatures {

          compose = true
     }

     compileOptions {

          sourceCompatibility = JavaVersion.VERSION_17

          targetCompatibility = JavaVersion.VERSION_17

     }

}

dependencies {

     implementation(libs.androidx.core.ktx)

     implementation(libs.androidx.appcompat)

     implementation(libs.material)

     // Compose + Material 3
     implementation(platform(libs.androidx.compose.bom))

     implementation(libs.androidx.compose.ui)

     implementation(libs.androidx.compose.ui.tooling.preview)

     implementation(libs.androidx.compose.material3)

     implementation(libs.androidx.activity.compose)

     debugImplementation(libs.androidx.compose.ui.tooling)

         // MVVM / navigation / estado
         implementation(libs.androidx.lifecycle.runtime.compose)

         implementation(libs.androidx.lifecycle.viewmodel.compose)

         implementation(libs.androidx.navigation.compose)

         implementation(libs.kotlinx.coroutines.android)

         // DI
         implementation(libs.hilt.android)

         ksp(libs.hilt.android.compiler)

         implementation(libs.androidx.hilt.navigation.compose)

         // Red + JSON
         implementation(libs.retrofit)

         implementation(libs.retrofit.kotlinx.serialization)

         implementation(libs.okhttp)

         implementation(libs.logging.interceptor)

         implementation(libs.kotlinx.serialization.json)

         // Sesión persistente (offline-first del login)
         implementation(libs.androidx.datastore.preferences)

         testImplementation(libs.junit)

         androidTestImplementation(libs.androidx.espresso.core)

         androidTestImplementation(libs.androidx.junit)

  }

 •      Haz Sync Now. Si Gradle pide descargar JDK 17, acepta.

     Dos detalles de este bloque que causan fallos si se omiten: AGP 9.0+ ya trae Kotlin integrado
     (dejar kotlin.android rompe la configuración) y Compose 1.13.0 exige compileSdk
     37.1+ ; por eso se usa minorApiLevel = 1 . Debes tener instalado el platform android-37.1

     (o subir a 37.2 ).

1.4 ¿Qué hace cada librería nueva y cómo aporta a la solución?

Las entradas androidx-core-ktx , appcompat , material , junit , androidx-junit y
espresso-core      ya venían en la plantilla: se conservan, pero no forman parte de la solución
nueva.

Plugins

  Plugin                  Qué hace                          Aporte en esta solución

     kotlin-              Compilador del Compose            Transforma las funciones
  compose                 Compiler, acoplado a la versión    @Composable en código; sin él no
                          de Kotlin ( 2.3.20 ).             compila ni el Login ni el Home.

     kotlin-              Genera los serializadores para    Permite convertir el JSON del login y
  serialization           las clases @Serializable .        de /users/me en DTOs tipados.

  Plugin         Qué hace                            Aporte en esta solución

  ksp            Procesador de anotaciones de        Ejecuta el compilador de Hilt ( hilt-
                 Kotlin (sustituye a kapt ).         android-compiler ) durante el build.

  hilt           Plugin de Gradle que genera el      Hace posibles @HiltAndroidApp ,
                 componente de inyección y            @AndroidEntryPoint y los
                 conecta Application/Activity.       ViewModels inyectados.

Librerías

  Librería      Qué hace                                             Aporte en esta solución

  androidx-     BOM: no añade código, fija un set de versiones       Evita mezclar versiones (
  compose-bom   compatibles de Compose.                               1.13.0 , Material3 1.5
                                                                     de ahí viene el requisito d
                                                                      compileSdk 37.1+ .

  androidx-     Runtime base de Compose: Modifier , layouts y        Base de Column , Text
  compose-ui     ComposeView .                                        Scaffold y del conteni
                                                                     que renderiza MainActi

  androidx-     @Preview y herramientas de inspección en             Permite previsualizar Log
  compose-ui-   Android Studio ( tooling solo en                     Home sin desplegar la ap
  tooling-       debugImplementation ).
  preview /
  androidx-
  compose-ui-
  tooling

  androidx-     Componentes y sistema de temas Material 3.            Button ,
  compose-                                                            OutlinedTextField ,
  material3                                                           OutlinedSecureTextFi
                                                                      CircularProgressIndi
                                                                      MaterialTheme : la UI d
                                                                     Login, el Home y sus esta
                                                                     de carga/error.

  androidx-     Puente entre ComponentActivity y Compose              MainActivity renderiz
  activity-     ( setContent {} ).                                   Compose directamente,
  compose                                                            layout XML.

  androidx-     collectAsStateWithLifecycle() .                      El uiState del login y d
  lifecycle-                                                         perfil se recolecta solo
  runtime-                                                           mientras la UI está activa
  compose                                                            trabajo innecesario y fug

  androidx-     Primitivas para usar ViewModel desde                 Base sobre la que Hilt en
  lifecycle-    composables.                                          LoginViewModel ,
  viewmodel-                                                          MainViewModel y
  compose                                                             SessionViewModel a la
                                                                     pantalla.

Librería         Qué hace                                              Aporte en esta solución

androidx-        NavHost , composable() ,                              Navegación Login → Hom
navigation-      rememberNavController() , popUpTo() .                  startDestination seg
compose                                                                sesión y back stack limpi
                                                                       que "atrás" no vuelva al l

androidx-        hiltViewModel() para obtener ViewModels               Conecta Hilt con Compos
hilt-            inyectados en composables (en 1.4.0 el import         ciclo de vida de las rutas.
navigation-      está en
compose          androidx.hilt.lifecycle.viewmodel.compose ,
                 artefacto que llega transitivamente).

androidx-        Almacén clave-valor asíncrono expuesto como           Persiste access_token
datastore-        Flow<Preferences> .                                   username : sesión tras
preferences                                                            reiniciar, decisión de pan
                                                                       inicial y token para el
                                                                       interceptor.

hilt-android     Anotaciones y runtime de inyección de                 Inyecta AuthApi , User
                 dependencias ( @Inject , @Module ,                    repositorios y
                  @Singleton ).                                         SessionManager sin fac
                                                                       manuales.

hilt-            Genera el grafo/componente de Hilt en tiempo de       Hace que @HiltAndroid
android-         compilación (se ejecuta con KSP).                     y @AndroidEntryPoint
compiler                                                               realmente funcionen.

kotlinx-         Corrutinas y primitivas reactivas:                    Llamadas suspend a Re
coroutines-       viewModelScope , launch , StateFlow , map ,          eventos de navegación y
android           stateIn .                                            exposición del estado de

kotlinx-         Motor JSON con @Serializable ,                        Mapea access_token ,
serialization-   @SerialName , ignoreUnknownKeys ,                     wrapper item , telefo
json             coerceInputValues .                                   null y los campos
                                                                        snake_case del API.

retrofit         Cliente HTTP tipado: @POST , @GET , funciones         Implementa POST auth/
                  suspend .                                            login y GET users/me

retrofit-        Convertidor entre Retrofit y kotlinx.serialization.   Permite usar los DTOs
kotlinx-                                                               @Serializable
serialization                                                          directamente como cuer
                                                                       respuesta.

okhttp           Motor HTTP subyacente de Retrofit; soporte de         Registra AuthIntercept
                 interceptores.                                        que añade Authorizati
                                                                       Bearer <token> a las ru
                                                                       protegidas.

logging-         Imprime requests/responses; se habilita al            Verifica en Logcat que la
interceptor      descomentar el bloque de                              cabecera Bearer se envía
                  HttpLoggingInterceptor en NetworkModule .            diagnostica 401/403.

Paso 2 — Configurar Application, Manifest y tema

2.1 Crear app/src/main/java/com/viajando/app/AppApplication.kt

  kotlin                                                                           Copiar

  package com.viajando.app

  import android.app.Application

  import dagger.hilt.android.HiltAndroidApp

  @HiltAndroidApp
  class AppApplication : Application()

2.2 Reemplazar app/src/main/AndroidManifest.xml

  xml                                                                              Copiar

  <?xml version="1.0" encoding="utf-8"?>
  <manifest xmlns:android="http://schemas.android.com/apk/res/android"
        xmlns:tools="http://schemas.android.com/tools">

        <uses-permission android:name="android.permission.INTERNET" />

        <application
           android:name=".AppApplication"
           android:allowBackup="true"
           android:dataExtractionRules="@xml/data_extraction_rules"
           android:fullBackupContent="@xml/backup_rules"
           android:icon="@mipmap/ic_launcher"
           android:label="@string/app_name"
           android:roundIcon="@mipmap/ic_launcher_round"
           android:supportsRtl="true"
           android:theme="@style/Theme.App">

           <activity
                android:name=".MainActivity"
                android:exported="true"
                android:label="@string/app_name"
                android:theme="@style/Theme.App">
                <intent-filter>
                    <action android:name="android.intent.action.MAIN" />
                    <category android:name="android.intent.category.LAUNCHER" />
                </intent-filter>
           </activity>
        </application>
  </manifest>

2.3 Cambiar el tema a NoActionBar

 •         En app/src/main/res/values/themes.xml y en app/src/main/res/values-night/
      themes.xml , cambia el parent         de:

     xml                                                                                     Copiar

     parent="Theme.MaterialComponents.DayNight.DarkActionBar"

a:

     xml                                                                                     Copiar

     parent="Theme.MaterialComponents.DayNight.NoActionBar"

     Compose dibuja su propia barra; con DarkActionBar puedes ver dos barras superpuestas.

Paso 3 — Crear la estructura de paquetes
 •         En Android Studio, crea esta estructura dentro de app/src/main/java/com/viajando/
      app/      (Project view → New > Package , o crea los archivos con la ruta completa):

     text                                                                                    Copiar

     com.viajando.app/

     ├── AppApplication.kt                  (ya creado)

     ├── MainActivity.kt                          (paso 9)

     ├── core/

     │      ├── di/

     │      │    └── RepositoryModule.kt          (pasos 6 y 10)

     │      ├── network/

     │      │    ├── AuthInterceptor.kt           (paso 4)

     │      │    └── NetworkModule.kt             (paso 4)

     │      └── session/

     │           └── SessionManager.kt            (paso 5)

     ├── features/

     │      ├── login/

     │      │    ├── data/remote/

     │      │    │     ├── AuthApi.kt             (paso 4)

     │      │    │     ├── LoginRequest.kt        (paso 4)

     │      │    │     └── LoginResponse.kt       (paso 4)

     │      │    ├── data/repository/

     │      │    │     └── AuthRepositoryImpl.kt (paso 6)

     │      │    ├── domain/

     │      │    │     ├── AuthRepository.kt      (paso 6)

     │      │    │     └── User.kt                (paso 6)

     │      │    └── presentation/

     │      │          ├── LoginUiState.kt        (paso 7)

     │      │          ├── LoginViewModel.kt      (paso 7)

     │      │          └── LoginScreen.kt         (paso 7)

     │      └── main/

  │        ├── data/remote/

  │        │   ├── UserApi.kt          (paso 10)

  │        │   └── UserMeResponse.kt   (paso 10)

  │        ├── data/repository/

  │        │   └── UserRepositoryImpl.kt (paso 10)

  │        ├── domain/

  │        │   ├── UserProfile.kt      (paso 10)

  │        │   └── UserRepository.kt   (paso 10)

  │        ├── MainUiState.kt          (paso 10)

  │        ├── MainViewModel.kt        (pasos 8 y 10)

  │        └── MainScreen.kt           (pasos 8 y 10)

  └── navigation/

       ├── SessionViewModel.kt         (paso 9)

       └── AppNavigation.kt            (paso 9)

Paso 4 — Capa de red (Retrofit + Kotlin Serialization)

4.1 features/login/data/remote/LoginRequest.kt

  kotlin                                                       Copiar

  package com.viajando.app.features.login.data.remote

  import kotlinx.serialization.Serializable

  @Serializable
  data class LoginRequest(

       val username: String,

       val password: String

  )

4.2 features/login/data/remote/LoginResponse.kt

  kotlin                                                       Copiar

  package com.viajando.app.features.login.data.remote

  import kotlinx.serialization.SerialName

  import kotlinx.serialization.Serializable

  @Serializable
  data class LoginResponse(

       @SerialName("access_token") val accessToken: String,

       @SerialName("token_type") val tokenType: String,

       @SerialName("expires_in") val expiresIn: Long,

       val user: UserDto

  )

  @Serializable
  data class UserDto(

        val id: String,

        val username: String,

        val email: String,

        val nombre: String,

        val apellido: String,

        @SerialName("fecha_nacimiento") val fechaNacimiento: String? = null,

        val telefono: String? = null,

        val roles: List<String> = emptyList()

  )

      ignoreUnknownKeys = true   (paso 4.4) evita que un campo nuevo del backend rompa el
  parseo. telefono: null se mapea sin problema al ser nullable.

4.3 features/login/data/remote/AuthApi.kt

  kotlin                                                                              Copiar

  package com.viajando.app.features.login.data.remote

  import retrofit2.http.Body

  import retrofit2.http.POST

  interface AuthApi {

        @POST("auth/login")
        suspend fun login(@Body request: LoginRequest): LoginResponse

  }

  El baseUrl termina en /api/ , por lo que auth/login resuelve a https://
  app.claudioviajando.com/api/auth/login .

4.4 core/network/NetworkModule.kt

  kotlin                                                                              Copiar

  package com.viajando.app.core.network

  import com.viajando.app.features.login.data.remote.AuthApi

  import com.viajando.app.features.main.data.remote.UserApi

  import dagger.Module

  import dagger.Provides

  import dagger.hilt.InstallIn

  import dagger.hilt.components.SingletonComponent

  import kotlinx.serialization.json.Json

  import okhttp3.MediaType.Companion.toMediaType

  import okhttp3.OkHttpClient

  import retrofit2.Retrofit

  import retrofit2.converter.kotlinx.serialization.asConverterFactory

  import javax.inject.Singleton

  @Module
  @InstallIn(SingletonComponent::class)
  object NetworkModule {

      @Provides
      @Singleton
      fun provideOkHttpClient(authInterceptor: AuthInterceptor): OkHttpClient = OkHttpC
            .addInterceptor(authInterceptor)

            // Para debug: .addInterceptor(HttpLoggingInterceptor().apply {
            //      level = HttpLoggingInterceptor.Level.BODY
            // })
            .build()

      @Provides
      @Singleton
      fun provideRetrofit(client: OkHttpClient): Retrofit {

            val json = Json {

                 ignoreUnknownKeys = true
                 coerceInputValues = true
            }

            return Retrofit.Builder()

                 .baseUrl("https://app.claudioviajando.com/api/")

                 .client(client)

                 .addConverterFactory(json.asConverterFactory("application/json".toMediaTy
                 .build()

      }

      @Provides
      @Singleton
      fun provideAuthApi(retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.j

      @Provides
      @Singleton
      fun provideUserApi(retrofit: Retrofit): UserApi = retrofit.create(UserApi::class.j
  }

4.5 core/network/AuthInterceptor.kt

  kotlin                                                                          Copiar

  package com.viajando.app.core.network

  import com.viajando.app.core.session.SessionManager

  import okhttp3.Interceptor

  import okhttp3.Response

  import javax.inject.Inject

  class AuthInterceptor @Inject constructor(

      private val sessionManager: SessionManager

  ) : Interceptor {

      override fun intercept(chain: Interceptor.Chain): Response {

              val token = sessionManager.currentToken()

              val request = if (token.isNullOrBlank()) {

                   chain.request()

              } else {

                   chain.request().newBuilder()

                       .header("Authorization", "Bearer $token")

                       .build()

              }

              return chain.proceed(request)

         }

  }

  El interceptor lee la copia en memoria de SessionManager , no DataStore directamente: así
  no hay runBlocking en el hilo de red. Hilt lo inyecta en provideOkHttpClient(...) porque
  tiene @Inject constructor .

Paso 5 — Sesión persistente con DataStore

5.1 core/session/SessionManager.kt

  kotlin                                                                            Copiar

  package com.viajando.app.core.session

  import android.content.Context

  import androidx.datastore.core.DataStore

  import androidx.datastore.preferences.core.Preferences

  import androidx.datastore.preferences.core.edit

  import androidx.datastore.preferences.core.stringPreferencesKey

  import androidx.datastore.preferences.preferencesDataStore

  import dagger.hilt.android.qualifiers.ApplicationContext

  import kotlinx.coroutines.flow.Flow

  import kotlinx.coroutines.flow.map

  import kotlinx.coroutines.flow.onEach

  import javax.inject.Inject

  import javax.inject.Singleton

  private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(

  data class Session(

         val token: String,

         val username: String

  )

  @Singleton
  class SessionManager @Inject constructor(

         @param:ApplicationContext private val context: Context

  ) {

         private val dataStore = context.sessionDataStore

         private val tokenKey = stringPreferencesKey("access_token")

        private val usernameKey = stringPreferencesKey("username")

        // Copia en memoria para que el interceptor de OkHttp no tenga que hacer runBlocki
        @Volatile
        private var cachedToken: String? = null

        fun currentToken(): String? = cachedToken

        val session: Flow<Session> = dataStore.data
             .map { prefs ->

                  Session(

                       token = prefs[tokenKey].orEmpty(),

                       username = prefs[usernameKey].orEmpty()

                  )

             }

             .onEach { cachedToken = it.token.takeIf { token -> token.isNotBlank() } }

        suspend fun save(token: String, username: String) {

             cachedToken = token // disponible de inmediato para la primera petición auten
             dataStore.edit { prefs ->

                  prefs[tokenKey] = token

                  prefs[usernameKey] = username

             }

        }

        suspend fun clear() {

             cachedToken = null
             dataStore.edit { prefs ->

                  prefs.remove(tokenKey)

                  prefs.remove(usernameKey)

             }

        }

  }

  El private val Context.sessionDataStore debe ser top-level (fuera de la clase), tal como
  está escrito. Esto es lo que permite que la sesión sobreviva a rotación de pantalla y a cierre
  de la app. El uso de @param:ApplicationContext evita el aviso de Kotlin 2.3 sobre el destino
  de la anotación. cachedToken se actualiza en save() / clear() y también cuando
      AppNavigation    recolecta session.first() al arrancar, así el token está listo antes de que
  aparezca el Home.

Paso 6 — Dominio y repositorio

6.1 features/login/domain/User.kt

  kotlin                                                                                   Copiar

  package com.viajando.app.features.login.domain

  data class User(

      val id: String,

      val username: String,

      val email: String,

      val nombre: String,

      val apellido: String,

      val roles: List<String>

  )

6.2 features/login/domain/AuthRepository.kt

  kotlin                                                                        Copiar

  package com.viajando.app.features.login.domain

  interface AuthRepository {

      suspend fun login(username: String, password: String): Result<User>

  }

6.3 features/login/data/repository/AuthRepositoryImpl.kt

  kotlin                                                                        Copiar

  package com.viajando.app.features.login.data.repository

  import com.viajando.app.core.session.SessionManager

  import com.viajando.app.features.login.data.remote.AuthApi

  import com.viajando.app.features.login.data.remote.LoginRequest

  import com.viajando.app.features.login.domain.AuthRepository

  import com.viajando.app.features.login.domain.User

  import javax.inject.Inject

  import javax.inject.Singleton

  @Singleton
  class AuthRepositoryImpl @Inject constructor(

      private val authApi: AuthApi,

      private val sessionManager: SessionManager

  ) : AuthRepository {

      override suspend fun login(username: String, password: String): Result<User> = ru
           val response = authApi.login(LoginRequest(username, password))

           // Guardamos la sesión ANTES de devolver el resultado: así la navegación
           // a Main nunca ocurre sin token persistido.
           sessionManager.save(response.accessToken, response.user.username)

           User(

               id = response.user.id,

               username = response.user.username,

               email = response.user.email,

               nombre = response.user.nombre,

                 apellido = response.user.apellido,

                 roles = response.user.roles

            )

      }

  }

6.4 core/di/RepositoryModule.kt

  kotlin                                                                             Copiar

  package com.viajando.app.core.di

  import com.viajando.app.features.login.data.repository.AuthRepositoryImpl

  import com.viajando.app.features.login.domain.AuthRepository

  import com.viajando.app.features.main.data.repository.UserRepositoryImpl

  import com.viajando.app.features.main.domain.UserRepository

  import dagger.Binds

  import dagger.Module

  import dagger.hilt.InstallIn

  import dagger.hilt.components.SingletonComponent

  import javax.inject.Singleton

  @Module
  @InstallIn(SingletonComponent::class)
  abstract class RepositoryModule {

      @Binds
      @Singleton
      abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

      @Binds
      @Singleton
      abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository

  }

  El binding de UserRepository se usa en el paso 10; puedes dejarlo desde el principio o
  agregarlo cuando crees esos archivos.

Paso 7 — Feature Login (UiState + ViewModel + Screen)

7.1 features/login/presentation/LoginUiState.kt

  kotlin                                                                             Copiar

  package com.viajando.app.features.login.presentation

  data class LoginUiState(

      val username: String = "",

      val password: String = "",

      val isLoading: Boolean = false,

      val errorMessage: String? = null
  )

7.2 features/login/presentation/LoginViewModel.kt

  kotlin                                                                         Copiar

  package com.viajando.app.features.login.presentation

  import androidx.lifecycle.ViewModel

  import androidx.lifecycle.viewModelScope

  import com.viajando.app.features.login.domain.AuthRepository

  import dagger.hilt.android.lifecycle.HiltViewModel

  import kotlinx.coroutines.flow.MutableSharedFlow

  import kotlinx.coroutines.flow.MutableStateFlow

  import kotlinx.coroutines.flow.SharedFlow

  import kotlinx.coroutines.flow.StateFlow

  import kotlinx.coroutines.flow.asSharedFlow

  import kotlinx.coroutines.flow.asStateFlow

  import kotlinx.coroutines.flow.update

  import kotlinx.coroutines.launch

  import javax.inject.Inject

  @HiltViewModel
  class LoginViewModel @Inject constructor(

      private val authRepository: AuthRepository

  ) : ViewModel() {

      private val _uiState = MutableStateFlow(LoginUiState())

      val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

      private val _loginSuccess = MutableSharedFlow<Unit>(replay = 1)

      val loginSuccess: SharedFlow<Unit> = _loginSuccess.asSharedFlow()

      fun onUsernameChanged(value: String) {

           _uiState.update { it.copy(username = value, errorMessage = null) }

      }

      fun onPasswordChanged(value: String) {

           _uiState.update { it.copy(password = value, errorMessage = null) }

      }

      fun login() {

           if (_uiState.value.isLoading) return
           viewModelScope.launch {

               _uiState.update { it.copy(isLoading = true, errorMessage = null) }

               val result = authRepository.login(

                    username = _uiState.value.username.trim(),

                    password = _uiState.value.password

               )

                   result.fold(

                        onSuccess = {

                              _uiState.update { it.copy(isLoading = false) }

                              _loginSuccess.emit(Unit)

                        },

                        onFailure = { error ->

                              _uiState.update {

                                   it.copy(

                                        isLoading = false,

                                        errorMessage = error.message ?: "No se pudo iniciar sesió
                                   )

                              }

                        }

                   )

             }

        }

  }

      replay = 1   evita perder el evento de éxito si la pantalla todavía no está recolectando; poner
      isLoading = false       antes de navegar deja el uiState consistente.

7.3 features/login/presentation/LoginScreen.kt

  kotlin                                                                                    Copiar

  package com.viajando.app.features.login.presentation

  import androidx.compose.foundation.layout.Arrangement

  import androidx.compose.foundation.layout.Column

  import androidx.compose.foundation.layout.Spacer

  import androidx.compose.foundation.layout.fillMaxSize

  import androidx.compose.foundation.layout.fillMaxWidth

  import androidx.compose.foundation.layout.height

  import androidx.compose.foundation.layout.padding

  import androidx.compose.foundation.text.input.rememberTextFieldState

  import androidx.compose.material3.Button

  import androidx.compose.material3.MaterialTheme

  import androidx.compose.material3.OutlinedSecureTextField

  import androidx.compose.material3.OutlinedTextField

  import androidx.compose.material3.Scaffold

  import androidx.compose.material3.Text

  import androidx.compose.runtime.Composable

  import androidx.compose.runtime.LaunchedEffect

  import androidx.compose.runtime.getValue

  import androidx.compose.runtime.snapshotFlow

  import androidx.compose.ui.Modifier

  import androidx.compose.ui.unit.dp

  import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

  import androidx.lifecycle.compose.collectAsStateWithLifecycle

  @Composable

fun LoginScreen(

       onLoginSuccess: () -> Unit,

       viewModel: LoginViewModel = hiltViewModel()
) {

       val state by viewModel.uiState.collectAsStateWithLifecycle()

       val passwordFieldState = rememberTextFieldState()

       LaunchedEffect(Unit) {

            snapshotFlow { passwordFieldState.text.toString() }

                   .collect { viewModel.onPasswordChanged(it) }

       }

       LaunchedEffect(Unit) {

            viewModel.loginSuccess.collect { onLoginSuccess() }

       }

       Scaffold { padding ->

            Column(

                   modifier = Modifier

                        .fillMaxSize()

                        .padding(padding)

                        .padding(16.dp),

                   verticalArrangement = Arrangement.Center

            ) {

                   Text(

                        text = "Iniciar sesión",

                        style = MaterialTheme.typography.headlineMedium

                   )

                   Spacer(Modifier.height(16.dp))

                   OutlinedTextField(

                        value = state.username,

                        onValueChange = viewModel::onUsernameChanged,

                        label = { Text("Usuario o correo") },

                        singleLine = true,

                        modifier = Modifier.fillMaxWidth()

                   )

                   Spacer(Modifier.height(8.dp))

                   OutlinedSecureTextField(

                        state = passwordFieldState,

                        label = { Text("Contraseña") },

                        modifier = Modifier.fillMaxWidth()

                   )

                   Spacer(Modifier.height(16.dp))

                   Button(

                        onClick = viewModel::login,

                        enabled = !state.isLoading &&

                              state.username.isNotBlank() &&

                             state.password.isNotBlank(),

                         modifier = Modifier.fillMaxWidth()

                  ) {

                         Text(if (state.isLoading) "Ingresando..." else "Iniciar sesión")

                  }

                  state.errorMessage?.let { message ->

                         Spacer(Modifier.height(8.dp))

                         Text(text = message, color = MaterialTheme.colorScheme.error)

                  }

             }

        }

  }

  Material 3 de Compose 1.13.0 depreca PasswordVisualTransformation ; por eso se usa
      OutlinedSecureTextField     con un TextFieldState , sincronizado con el uiState mediante
      snapshotFlow .

Paso 8 — Feature Main (ya logueado)

8.1 features/main/MainViewModel.kt

  kotlin                                                                                  Copiar

  package com.viajando.app.features.main

  import androidx.lifecycle.ViewModel

  import androidx.lifecycle.viewModelScope

  import com.viajando.app.core.session.SessionManager

  import dagger.hilt.android.lifecycle.HiltViewModel

  import kotlinx.coroutines.flow.MutableSharedFlow

  import kotlinx.coroutines.flow.SharedFlow

  import kotlinx.coroutines.flow.SharingStarted

  import kotlinx.coroutines.flow.StateFlow

  import kotlinx.coroutines.flow.asSharedFlow

  import kotlinx.coroutines.flow.map

  import kotlinx.coroutines.flow.stateIn

  import kotlinx.coroutines.launch

  import javax.inject.Inject

  @HiltViewModel
  class MainViewModel @Inject constructor(

        private val sessionManager: SessionManager

  ) : ViewModel() {

        val username: StateFlow<String> = sessionManager.session

             .map { it.username }

             .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

        private val _loggedOut = MutableSharedFlow<Unit>()

         val loggedOut: SharedFlow<Unit> = _loggedOut.asSharedFlow()

         fun logout() {

              viewModelScope.launch {

                   sessionManager.clear()

                   _loggedOut.emit(Unit)

              }

         }

  }

  El private val en el constructor es obligatorio: sin él, sessionManager es solo un
  parámetro y logout() no compila ( Unresolved reference 'sessionManager' ).

8.2 features/main/MainScreen.kt

  kotlin                                                                               Copiar

  package com.viajando.app.features.main

  import androidx.compose.foundation.layout.Arrangement

  import androidx.compose.foundation.layout.Column

  import androidx.compose.foundation.layout.Spacer

  import androidx.compose.foundation.layout.fillMaxSize

  import androidx.compose.foundation.layout.fillMaxWidth

  import androidx.compose.foundation.layout.height

  import androidx.compose.foundation.layout.padding

  import androidx.compose.material3.Button

  import androidx.compose.material3.MaterialTheme

  import androidx.compose.material3.OutlinedButton

  import androidx.compose.material3.Scaffold

  import androidx.compose.material3.Text

  import androidx.compose.runtime.Composable

  import androidx.compose.runtime.LaunchedEffect

  import androidx.compose.runtime.getValue

  import androidx.compose.ui.Modifier

  import androidx.compose.ui.unit.dp

  import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

  import androidx.lifecycle.compose.collectAsStateWithLifecycle

  @Composable
  fun MainScreen(

         onLogout: () -> Unit,

         viewModel: MainViewModel = hiltViewModel()
  ) {

         val username by viewModel.username.collectAsStateWithLifecycle()

         LaunchedEffect(Unit) {

              viewModel.loggedOut.collect { onLogout() }

         }

         Scaffold { padding ->

           Column(

                  modifier = Modifier

                         .fillMaxSize()

                         .padding(padding)

                         .padding(16.dp),

                  verticalArrangement = Arrangement.Center

           ) {

                  Text(

                         text = "Sesión iniciada",

                         style = MaterialTheme.typography.headlineMedium

                  )

                  Spacer(Modifier.height(8.dp))

                  Text(text = "Bienvenido, $username")

                  Spacer(Modifier.height(24.dp))

                  Button(

                         onClick = { /* aquí tu primera pantalla autenticada */ },

                         modifier = Modifier.fillMaxWidth()

                  ) {

                         Text("Continuar")

                  }

                  Spacer(Modifier.height(8.dp))

                  OutlinedButton(

                         onClick = viewModel::logout,

                         modifier = Modifier.fillMaxWidth()

                  ) {

                         Text("Cerrar sesión")

                  }

           }

      }

  }

Paso 9 — Navegación y arranque

9.1 navigation/SessionViewModel.kt

  kotlin                                                                              Copiar

  package com.viajando.app.navigation

  import androidx.lifecycle.ViewModel

  import com.viajando.app.core.session.SessionManager

  import dagger.hilt.android.lifecycle.HiltViewModel

  import javax.inject.Inject

  @HiltViewModel

  class SessionViewModel @Inject constructor(

         val sessionManager: SessionManager

  ) : ViewModel()

9.2 navigation/AppNavigation.kt

  kotlin                                                                           Copiar

  package com.viajando.app.navigation

  import androidx.compose.foundation.layout.Box

  import androidx.compose.foundation.layout.fillMaxSize

  import androidx.compose.material3.CircularProgressIndicator

  import androidx.compose.runtime.Composable

  import androidx.compose.runtime.LaunchedEffect

  import androidx.compose.runtime.getValue

  import androidx.compose.runtime.mutableStateOf

  import androidx.compose.runtime.remember

  import androidx.compose.runtime.setValue

  import androidx.compose.ui.Alignment

  import androidx.compose.ui.Modifier

  import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

  import androidx.navigation.compose.NavHost

  import androidx.navigation.compose.composable

  import androidx.navigation.compose.rememberNavController

  import com.viajando.app.features.login.presentation.LoginScreen

  import com.viajando.app.features.main.MainScreen

  import kotlinx.coroutines.flow.first

  @Composable
  fun AppNavigation(

         viewModel: SessionViewModel = hiltViewModel()
  ) {

         val navController = rememberNavController()

         var startDestination by remember { mutableStateOf<String?>(null) }

         // Decidimos la pantalla inicial leyendo el token guardado.
         LaunchedEffect(Unit) {

              val session = viewModel.sessionManager.session.first()

              startDestination = if (session.token.isNotBlank()) "home" else "login"
         }

         val destination = startDestination

         if (destination == null) {

              Box(

                     modifier = Modifier.fillMaxSize(),

                     contentAlignment = Alignment.Center

              ) {

                     CircularProgressIndicator()

              }

              return
         }

      NavHost(navController = navController, startDestination = destination) {

           composable("login") {

                LoginScreen(

                     onLoginSuccess = {

                          navController.navigate("home") {

                               // El usuario no puede volver al login con "atrás"
                               popUpTo("login") { inclusive = true }

                          }

                     }

                )

           }

           composable("home") {

                MainScreen(

                     onLogout = {

                          navController.navigate("login") {

                               popUpTo("home") { inclusive = true }

                          }

                     }

                )

           }

      }

  }

9.3 MainActivity.kt

  kotlin                                                                            Copiar

  package com.viajando.app

  import android.os.Bundle

  import androidx.activity.ComponentActivity

  import androidx.activity.compose.setContent

  import androidx.compose.foundation.layout.fillMaxSize

  import androidx.compose.material3.MaterialTheme

  import androidx.compose.material3.Surface

  import androidx.compose.ui.Modifier

  import com.viajando.app.navigation.AppNavigation

  import dagger.hilt.android.AndroidEntryPoint

  @AndroidEntryPoint
  class MainActivity : ComponentActivity() {

      override fun onCreate(savedInstanceState: Bundle?) {

           super.onCreate(savedInstanceState)

           setContent {

                MaterialTheme {

                     Surface(modifier = Modifier.fillMaxSize()) {

                          AppNavigation()

                     }

                }

              }

         }

  }

Paso 10 — Perfil del usuario en el Home ( /users/me )

El interceptor del paso 4.5 ya envía Authorization: Bearer <token> . Ahora consumimos el
endpoint autenticado y mostramos los datos en MainScreen .

Response de referencia:

  json                                                                          Copiar

  {
         "item": {
              "id": "1",
              "username": "claudiodcv",
              "email": "claudio.dcv@gmail.com",
              "nombre": "Claudio",
              "apellido": "Viajando",
              "fecha_nacimiento": "1988-01-01T00:00:00.000Z",
              "telefono": null,
              "active": true,
              "deleted_at": null,
              "created_at": "2026-10-06T22:16:57.705Z",
              "updated_at": "2026-10-11T18:21:24.619Z",
              "roles": [
                   "superadmin"
              ]
         }
  }

10.1 features/main/data/remote/UserMeResponse.kt

  kotlin                                                                        Copiar

  package com.viajando.app.features.main.data.remote

  import kotlinx.serialization.SerialName

  import kotlinx.serialization.Serializable

  @Serializable
  data class UserMeResponse(

         val item: UserMeDto

  )

  @Serializable
  data class UserMeDto(

         val id: String,

         val username: String,

        val email: String,

        val nombre: String,

        val apellido: String,

        @SerialName("fecha_nacimiento") val fechaNacimiento: String? = null,

        val telefono: String? = null,

        val active: Boolean = true,

        @SerialName("deleted_at") val deletedAt: String? = null,

        @SerialName("created_at") val createdAt: String? = null,

        @SerialName("updated_at") val updatedAt: String? = null,

        val roles: List<String> = emptyList()

  )

  La respuesta viene envuelta en item , por eso el DTO raíz tiene esa única propiedad.
      ignoreUnknownKeys = true    (paso 4.4) absorbe campos nuevos del backend.

10.2 features/main/data/remote/UserApi.kt

  kotlin                                                                                 Copiar

  package com.viajando.app.features.main.data.remote

  import retrofit2.http.GET

  interface UserApi {

        @GET("users/me")
        suspend fun getMe(): UserMeResponse

  }

  Con baseUrl = https://app.claudioviajando.com/api/ , users/me resuelve a https://
  app.claudioviajando.com/api/users/me . No pongas la cabecera Authorization       aquí: la
  agrega el interceptor. El provider provideUserApi(...) ya está en el NetworkModule del
  paso 4.4.

10.3 features/main/domain/UserProfile.kt

  kotlin                                                                                 Copiar

  package com.viajando.app.features.main.domain

  data class UserProfile(

        val id: String,

        val username: String,

        val email: String,

        val nombre: String,

        val apellido: String,

        val telefono: String?,

        val roles: List<String>

  )

10.4 features/main/domain/UserRepository.kt

  kotlin                                                                          Copiar

  package com.viajando.app.features.main.domain

  interface UserRepository {

      suspend fun getMe(): Result<UserProfile>

  }

10.5 features/main/data/repository/UserRepositoryImpl.kt

  kotlin                                                                          Copiar

  package com.viajando.app.features.main.data.repository

  import com.viajando.app.features.main.data.remote.UserApi

  import com.viajando.app.features.main.domain.UserProfile

  import com.viajando.app.features.main.domain.UserRepository

  import javax.inject.Inject

  import javax.inject.Singleton

  @Singleton
  class UserRepositoryImpl @Inject constructor(

      private val userApi: UserApi

  ) : UserRepository {

      override suspend fun getMe(): Result<UserProfile> = runCatching {

           val dto = userApi.getMe().item

           UserProfile(

                id = dto.id,

                username = dto.username,

                email = dto.email,

                nombre = dto.nombre,

                apellido = dto.apellido,

                telefono = dto.telefono,

                roles = dto.roles

           )

      }

  }

  El binding @Binds para UserRepository ya está en RepositoryModule (paso 6.4).

10.6 features/main/MainUiState.kt

  kotlin                                                                          Copiar

  package com.viajando.app.features.main

  import com.viajando.app.features.main.domain.UserProfile

 data class MainUiState(

     val profile: UserProfile? = null,

     val isLoading: Boolean = false,

     val errorMessage: String? = null
 )

10.7 Reemplazar features/main/MainViewModel.kt

 kotlin                                                                          Copiar

 package com.viajando.app.features.main

 import androidx.lifecycle.ViewModel

 import androidx.lifecycle.viewModelScope

 import com.viajando.app.core.session.SessionManager

 import com.viajando.app.features.main.domain.UserRepository

 import dagger.hilt.android.lifecycle.HiltViewModel

 import kotlinx.coroutines.flow.MutableSharedFlow

 import kotlinx.coroutines.flow.MutableStateFlow

 import kotlinx.coroutines.flow.SharedFlow

 import kotlinx.coroutines.flow.SharingStarted

 import kotlinx.coroutines.flow.StateFlow

 import kotlinx.coroutines.flow.asSharedFlow

 import kotlinx.coroutines.flow.asStateFlow

 import kotlinx.coroutines.flow.map

 import kotlinx.coroutines.flow.stateIn

 import kotlinx.coroutines.flow.update

 import kotlinx.coroutines.launch

 import javax.inject.Inject

 @HiltViewModel
 class MainViewModel @Inject constructor(

     private val sessionManager: SessionManager,

     private val userRepository: UserRepository

 ) : ViewModel() {

     val username: StateFlow<String> = sessionManager.session

          .map { it.username }

          .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

     private val _uiState = MutableStateFlow(MainUiState())

     val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

     private val _loggedOut = MutableSharedFlow<Unit>()

     val loggedOut: SharedFlow<Unit> = _loggedOut.asSharedFlow()

     fun loadProfile() {

          if (_uiState.value.isLoading) return
          viewModelScope.launch {

              _uiState.update { it.copy(isLoading = true, errorMessage = null) }

              userRepository.getMe().fold(

                      onSuccess = { profile ->

                            _uiState.update { it.copy(isLoading = false, profile = profile) }

                      },

                      onFailure = { error ->

                            _uiState.update {

                                 it.copy(

                                      isLoading = false,

                                      errorMessage = error.message ?: "No se pudo cargar el perf
                                 )

                            }

                      }

                 )

            }

       }

       fun logout() {

            viewModelScope.launch {

                 sessionManager.clear()

                 _loggedOut.emit(Unit)

            }

       }

 }

     loadProfile()    se llama desde el Home al entrar. Si el token expiró, Retrofit lanza un
     HttpException    (401) y fold muestra el error con botón de reintento.

10.8 Reemplazar features/main/MainScreen.kt

 kotlin                                                                                     Copiar

 package com.viajando.app.features.main

 import androidx.compose.foundation.layout.Arrangement

 import androidx.compose.foundation.layout.Column

 import androidx.compose.foundation.layout.Spacer

 import androidx.compose.foundation.layout.fillMaxSize

 import androidx.compose.foundation.layout.fillMaxWidth

 import androidx.compose.foundation.layout.height

 import androidx.compose.foundation.layout.padding

 import androidx.compose.material3.Button

 import androidx.compose.material3.CircularProgressIndicator

 import androidx.compose.material3.MaterialTheme

 import androidx.compose.material3.OutlinedButton

 import androidx.compose.material3.Scaffold

 import androidx.compose.material3.Text

 import androidx.compose.runtime.Composable

 import androidx.compose.runtime.LaunchedEffect

 import androidx.compose.runtime.getValue

 import androidx.compose.ui.Modifier

 import androidx.compose.ui.unit.dp

 import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun MainScreen(

       onLogout: () -> Unit,

       viewModel: MainViewModel = hiltViewModel()
) {

       val username by viewModel.username.collectAsStateWithLifecycle()

       val uiState by viewModel.uiState.collectAsStateWithLifecycle()

       val error = uiState.errorMessage

       val profile = uiState.profile

       LaunchedEffect(Unit) {

            viewModel.loadProfile()

       }

       LaunchedEffect(Unit) {

            viewModel.loggedOut.collect { onLogout() }

       }

       Scaffold { padding ->

            Column(

                   modifier = Modifier

                        .fillMaxSize()

                        .padding(padding)

                        .padding(16.dp),

                   verticalArrangement = Arrangement.Center

            ) {

                   Text(

                        text = "Sesión iniciada",

                        style = MaterialTheme.typography.headlineMedium

                   )

                   Spacer(Modifier.height(8.dp))

                   Text(text = "Bienvenido, $username")

                   Spacer(Modifier.height(24.dp))

                   when {

                        uiState.isLoading -> {

                             CircularProgressIndicator()

                        }

                        error != null -> {

                             Text(text = error, color = MaterialTheme.colorScheme.error)

                             Spacer(Modifier.height(8.dp))

                             Button(

                                    onClick = viewModel::loadProfile,

                                    modifier = Modifier.fillMaxWidth()

                             ) {

                                    Text("Reintentar")

                             }

                         }

                         profile != null -> {

                              Text(text = "Nombre: ${profile.nombre} ${profile.apellido}")

                              Text(text = "Usuario: @${profile.username}")

                              Text(text = "Email: ${profile.email}")

                              Text(text = "Teléfono: ${profile.telefono ?: "—"}")

                              Text(text = "Roles: ${profile.roles.joinToString()}")

                         }

                  }

                  Spacer(Modifier.height(24.dp))

                  OutlinedButton(

                         onClick = viewModel::logout,

                         modifier = Modifier.fillMaxWidth()

                  ) {

                         Text("Cerrar sesión")

                  }

             }

        }

 }

    Se usa val error / val profile locales para que Kotlin pueda hacer smart cast dentro del
     when . Para verificar la cabecera en Logcat, descomenta el HttpLoggingInterceptor    del
     NetworkModule .

Paso 11 — Compilar y probar
•      Compila:

 bash                                                                                    Copiar

 ./gradlew :app:assembleDebug

•      Instala y abre en emulador/dispositivo:

 bash                                                                                    Copiar

 ./gradlew :app:installDebug

•      Prueba el flujo:

1. Al abrir debe aparecer Login (no hay token guardado).

2. Ingresa claudio.dcv@gmail.com y tu contraseña real.

3. Si el API responde bien: navega a Main con el mensaje Bienvenido, claudiodcv .

4. En el Home debe cargarse el perfil desde /users/me : nombre, usuario, email, teléfono

    y roles.

5. Mata la app desde el administrador de tareas y vuelve a abrirla: debe entrar directo a
    Main y el perfil se carga igual (el token se recupera de DataStore).

6. Pulsa Cerrar sesión: vuelve a Login. Mata y reabre: debe pedir login otra vez.

•     Si algo falla, mir logs:

 bash                                                                                      Copiar

 adb logcat | grep -E "AndroidRuntime|OkHttp|App"

Paso 12 — Checklist de verificación
•         curl   al login devuelve 200 con access_token .

•         Sync Now   sin errores de plugins ni de versiones.

•         ./gradlew :app:assembleDebug    termina en BUILD SUCCESSFUL .

•     Login muestra error legible si las credenciales están mal (no se cuelga).

•     El botón se deshabilita mientras isLoading = true .

•     Main se ve sin action bar duplicada.

•     El Home muestra los datos de /users/me (incluye Teléfono: — cuando viene null ).

•     El interceptor añade Authorization: Bearer <token> (verificable con
    HttpLoggingInterceptor       en Logcat).

•     La sesión persiste al reiniciar la app y se borra con logout.

•     Back desde Main no vuelve al Login (se usa popUpTo(inclusive = true) ).

Paso 13 — Errores comunes

 Síntoma                                   Causa probable          Solución

    Unresolved reference: ksp              Falta el plugin KSP o   Verifica alias(libs.plugins.ks
                                           el ksp(...)             ksp(libs.hilt.android.compil

    The                                    Plugin de Kotlin        Quita alias(libs.plugins.kotl
 'org.jetbrains.kotlin.android'            aplicado con AGP 9+     raíz y de app (Kotlin ya viene inte
 plugin is no longer required
 since AGP 9.0

    [Compose] Compiler version             Compose Compiler        kotlin-compose y kotlin-ser
 mismatch                                  distinto de Kotlin      2.3.20 (AGP 9 trae el compilado

 Síntoma                              Causa probable             Solución

    requires libraries and            Compose 1.13.0             Usa version = release(37) {
 applications ... compile             con compileSdk              37.2 ) e instala ese platform.
 against version 37.1 or later        37.0

    Unresolved reference              Falta private val          Declara private val sessionMa
 'sessionManager'                     en el constructor de
                                       MainViewModel

    Unresolved reference:             Falta el converter de      Asegura
 asConverterFactory                   Retrofit                   implementation(libs.retrofit

    Serializer has not been           Falta plugin de            Aplica alias(libs.plugins.kot
 found for class                      serialization               app .

    401 Unauthorized en el login      Contraseña                 Repite el curl del paso 0; revisa
                                      equivocada o usuario
                                      bloqueado

    401 Unauthorized en /users/       Falta la cabecera          Confirma que AuthInterceptor
 me                                    Authorization o el        y que sessionManager.currentT
                                      token expiró               el HttpLoggingInterceptor .

 Hilt: cannot find generated          Falta                      Revisa Application y MainActivity;
 component / HiltActivity no           @HiltAndroidApp o         clean ).
 inyecta                               @AndroidEntryPoint

 Al reiniciar vuelve a Login          El token no se guardó      Confirma que sessionManager.s
                                                                 de emitir loginSuccess .

    Incompatible JVM target           Java 11 configurado        Sube compileOptions a VERSIO

 Dos barras superpuestas              Tema con                   Cambia el parent a NoActionBa
                                       DarkActionBar

Paso 14 — Siguientes pasos (después de que esto funcione)
•     Renovación de token / manejo de 401: el interceptor ya envía Bearer <token> ;
    agregar un interceptor que detecte 401, limpie la sesión y vuelva a Login (o
    implemente refresh si el backend lo soporta).

•     Room offline-first real: guardar el User en Room y mostrar el perfil cacheado
    cuando no haya red, siguiendo GUIA.md sección 2.

•     Navegación type-safe: migrar de rutas "login" / "home" a @Serializable +
     composable<LoginRoute>() , como sugiere GUIA.md      sección 1.

•     Multi-módulo: cuando el login esté estable, extraer core/ y features/ a módulos
    Gradle independientes según GUIA.md sección 2.

•     Seguridad: no guardes contraseñas; la contraseña de GUIA.md está enmascarada a

   propósito. El token se guarda en DataStore Preferences, que no está cifrado: si
   manejaras datos sensibles, usa Keystore / una solución cifrada en lugar de asumir que
   DataStore es seguro por sí mismo.

Nota final

Este documento es la receta, validada compilando una copia temporal del proyecto y
ya ejecutada en este proyecto ( app ) siguiendo únicamente sus pasos: ./gradlew
:app:assembleDebug   y ./gradlew :app:installDebug terminaron en BUILD SUCCESSFUL sin
warnings, la app se abrió en emulator-5554 y el Home mostró el perfil de /users/me
( Sesión iniciada , Bienvenido, claudiodcv , Nombre: Claudio Viajando , Usuario:
@claudiodcv , Email: claudio.dcv@gmail.com , Teléfono: — , Roles: superadmin ). Los

archivos de código de esta carpeta son los generados por la guía; el proyecto claudio no
fue modificado.
