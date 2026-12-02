# Guía 01 · Login paso a paso

> **Fuente:** `guias-androidkotlin/login.png`.
> **Transcripción:** automática (PDF/OCR) para facilitar la lectura y la búsqueda.
> Puede contener errores de reconocimiento; el archivo original es la referencia.
> **Uso:** material de estudio de las guías de Android/Kotlin del curso.

---

## 01 — Login paso a paso (Compose + MVVM + Retrofit + .env)

## Objetivo: construir un formulario de login funcional que lleque a lo definido en docs/api.md . Restricciones y

contexto: ver docs/caso.md $3.3, §3.4, §5.1 (MVP académico, datos 100% ficticios, stack Kotlin + Compose + M3

+ MVVM + Room/SQLite + Retrofit, API 26+, 48x48dp, claro/oscuro).

0. A donde hay que llegar (base: api.ma )
BASH Copiar
curl -X POST https: //472-233-45-71.4p. Linodeusercontent .com/api/auth/ login \
-H "Content-Type: application/json" \
-d ‘{"username": "juan_perez", "password": "Password123"}'
# -> 200 {access token, token type: “Bearer”, expires in: 3600, user: {...}}
La app debe hacer exactamente ese post :

© BASE_URL = https://172-233-45-71. ip. Linodeusercontent .com/

‘© POST api/auth/Login

* body: { "username": "<username 0 email>", “password”: "<password>" }

* respuesta 200: access_token , token_type, expires_in, user

Regla innegociable de esta guia:

+ La URL jamas queda en duro en el source code. Viene desde .env — BuildConfig.API_BASE_URL —
‘AppContig .

* Usa solo datos ficticios. Ej: juan_perez / Passwordi23 .

Buenas practicas que aplica esta guia:

1. MVVM: Screen (Compose, tonta) — ViewModel (estado + eventos) — Repository — Retrofit .

2. Estado unidireccional con StateFlow + LoginUiState sellado o data class inmutable.

3. Componente reutilizable Authcard(content: @Composable ColumnScope.() -> Unit) — el formulario va
como children (slot API).

4. Validacién en ViewModel, no en el Composable.

5. Accesibilidad caso §3.3: dreas tactiles >48dp, contraste, modo claro/oscuro, feedback visual inmediato,
lenguaje simple.

## Paso 1 — Dependencias
Archivo: gradte/libs. versions. toml
Agrega versiones (valores sugeridos por Android Studio, oct-2026):

TOML Copiar

[versions]

# ... las que ya tienes ..

retrofit = "3.0.0"

okhttpLogging = "5.5.0"

gsonConverter = "3.0.0"

LifecycleViewmode Compose = "2.11.0"

coroutines = "1.11.0"

[libraries]

# ... las que ya tienes ..

retrofit = { group = “com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }

retrofit-gson = { group = "com.squareup.retrofit2", name = "converter-gson", version.ret = "gsonConver

okhttp-logging = { group = “com.squareup.okhttp3", name = “logging-interceptor", version.ref = "okhttp

Lifecycle-viewmodel-compose = { group = “androidx. lifecycle", name = "Lifecycle-viewmodel-compose", ve

# Icons del campo clave. ‘core’ trae Icons.Filled base; ‘extended’ trae Visibility/Visibilityorr

# Sin core: Unresolved reference ‘icons’. Sin extended: Unresolved reference ‘Visibility’

androidx-compose-material-icons-core = { group = "androidx.compose.material", name = "material-icons-c

androidx-compose-material-icons-extended = { group = “androidx.compose.material", name = "material-ico

coroutines-core = { group = “org. jetbrains.kotlinx", name = "kotlinx-coroutines-core", version.ref = "

coroutines-android = { group = “org. jetbrains.kotlinx", name = "kotLinx-coroutines-android", version.r
Archivo: app/build.gradie.kts

Cambio aplicado: la plantilla inicial no traia ‘buitdconfig = true (AGP 8+ lo trae desactivado por defecto, por

50 BuildConfig no existia). Se agrego para exponer API_BASE URL sin hardcodear. Sin este flag Gradle no

genera com.rojas.syncpass.BuildConfig y AppContig no compila.

KOTLIN Copiar

android {

u
buildFeatures {
compose = true
buildconfig = true // agregado: no existia en la plantilla inicial
5)
a)
dependencies {
// ... as que ya tienes ..
imp Lementation(1ibs. retrofit)
imp Lementation(1ibs.retrofit .gson)
imp ementation(1ibs.okhttp. Logging)
imp Lementation( Libs. Lifecycle. viewmodel.. compose)
imp Lementation( Libs .androidx.compose.material.icons.core)
imp Lementation( Libs .androidx.compose.material.icons.extended) // Visibility/Visibilityoff viven aq
imp Lementation(1ibs.coroutines.core)
imp Lementation(1ibs.coroutines. android)
a)
Sincroniza Gradle: ‘Syne Now .
Por qué asi: Retrofit + Gson es lo pedido en caso §5.1 ( Retrofit ). Logging solo en debug para no filtrar tokens.
lifecycle-viewmodel-compose permite viewHodel() en Compose sin Hilt (suficiente para MVP).
## Paso 2 — Variables de entorno con .env (nada en duro)
2.1.Crea .env (no se commitea)
En la raiz del proyecto ( SyncPass/.env ):
DOTENV Copiar
API_BASE_URL=https://172-233-15-74.ip. Linodeusercontent .com/
2.2 Crea .env.example (si se commitea)

‘SyncPass/.env.example :

DOTENV Copiar

# Copiar a .env y completar. Nunca commitear .env con valores reales

API_BASE_URL=https://TU_HOST_0_IP/

2.3 Ignora .env

Agrega a SyncPass/.gitignore (y verifica app/.gitignore ):
GITIGNORE Copiar
senv

2.4 Exp6n .env COMO BuildConfig.API_BASE_URL

Edita app/build.gradie.kts — arriba del bloque android { }:

KOTLIN Copiar

import java.util.Properties

val envFile = rootProject.file(".env")

val envProps = Properties()

if (envFile.exists()) {

envFile.inputStream().use { envProps.load(it) }

a)

// Prioridad: env > variable de entorno del sistema > fallback solo para compilar

val apiBaseUrl: String =

envProps. getProperty("API_BASE_URL")
2: System.getenv("API_BASE_URL")
2: "https: //172-233-45-71.4p. Linodeusercontent.com/"
android {
namespace = “com.rojas.syncpass"
u
defaultConfig {
buildConfigField("String", "API BASE URL", "\"$apiBaseUri\"")
5)
a)
2.5 Accede desde cédigo con un solo punto
Nuevo archivo: app/sre/main/java/com/rojas/syncpass/core/config/AppConfig. kt

KOTLIN Copiar

package com.rojas. syncpass.core. contig

import com.rojas.syncpass.BuildContig

object AppConfig {

val apiBaseUrl: String = BuildContig.API BASE URL.trim().let {
if (it.endswith("/")) it else "sit
5)

a)

Buena practica: todo el cdigo usa AppContig.apiBaseUrl . Sives “https://..." 0 "172-238..." enun .kt,

estd mal. Busca con: rg -n "172-233|https?://" app/src/main/java --glob ‘*.kt*

## Paso 3 — Estructura MVVM que vamos a crear
Crea estos paquetes/archivos (todo ficticio, sin datos reales):
copico Copiar
com.rojas.syncpass/
core/contig/AppConfig. kt // paso 2.5
data/remote/
AuthApiService. kt // POST api/auth/Login
AuthDtos. kt // LoginRequest / LoginResponse / UserDto
RetrofitCLient .kt // usa AppConfig.apiBaseUrl
data/repository/
AuthRepository. kt // expone Result<LoginResponse>
ui/components/
AuthCard. kt // Card reutilizable con stot content
ui/login/
Loginuistate.kt // estado inmutable
LoginViewModel. kt // validacion + llamada a repo
LoginScreen. kt // formulario como children de AuthCard
Qué es cada cosa (tipo Kotlin + rol):

Archivo Tipo Kotlin Qué es en simple

core/contig/ object Caja Unica de configuracién. Expone apiBaseUr1 desde

AppConfig. kt (singleton) BuildConfig . object =una sola instancia en toda la app, sin
new .Noes class porque no necesita estado por instancia.

data/remote/ 3x data class Moldes del JSON: LoginRequest (lo que envias),

AuthDtos. kt LoginResponse (Io que recibes: access token... ), UserDto
(usuario anidado). data class =solodatos+ copy()/
equals() gratis. No llevan légica.

data/remote/ interface Contrato HTTP: declara suspend fun login(@Body):

AuthapiService. kt LoginResponse con @POST. interface = solo firma, sin
cédigo. Retrofit la implementa por ti con proxies.

data/remote/ object Fabrica del cliente HTTP: construye OkHttp + Retrofit una vez

RetrofitClient.kt (singleton) (by lazy )con AppConfig.apiBaseUrl . object porque debe
ser Unico y compartido.

data/repository/ class normal Portero de datos: recibe la interface API por constructor y

‘AuthRepository. kt expone ‘suspend fun login(): Result. class (no
object ) para poder inyectar un fake en tests.

ui/components/ e@Composable Componente visual reutilizable: un Card M3 con titulo + hueco

AuthCard. kt fun (no es clase) content (slot). Funcién, no clase: Compose se escribe con
funciones que describen UI.

ui/ logins data class Foto del estado de la pantalla: textos, errores, isLoading ,

Loginuistate. kt inmutable isSuccess . Una sola fuente de verdad que el ViewModel emite
y la UI observa.

ui/ logins class : Cerebro de la pantalla: guarda el StateFlow<LoginUistate> ,

LoginViewModel. kt ViewModel() valida y llama al repository en viewModelScope . class que
hereda de ViewModel para sobrevivir a rotaci6n.

ui/login/ @Composable Pantalla: observa el estado y dibuja campos + botén dentro de

LoginScreen. kt fun (noes clase) Authard . Sin légica de negocio, solo eventos hacia el
ViewModel.

Regla rapida: data class = datos, interface = contrato sin codigo, object = Unico global, class =
instancia con ldgica testeable, @composable fun = pieza de UI.

Por qué elegimos cada tipo (criterio de decisién)

éPor qué class normal? AuthRepository , LoginViewModel : Porque necesitan instancias con
dependencias y ciclo de vida. AuthRepository(api) recibe la API por constructor: asi en tests pasas un fake
sin tocar produccion. Si fuera object , quedaria amarrado a un singleton global imposible de reemplazar.

LoginViewNodel debe ser class : Viewwodel() porque el sistema crea una instancia por pantalla y la

conserva ante rotacién (ver detalle abajo); un object viviria para siempre y filtraria estado entre pantallas, y
una data class no puede heredar ni manejar corrutinas.

Por qué data class ? > LoginRequest/Response/UserDto , LoginUiState : Porque son solo datos que se
comparan, copian y serializan. data class te da gratis equals/hashCode/toString/copy/componentN . Eso
permite state.copy(username = ...) sin mutar el original (inmutabilidad para UDF) y que Gson convierta
JSON <-> objeto sin cédigo manual. Una class normal te obligaria a escribir todo eso a mano; un object
No sirve porque necesitas miles de valores distintos, no uno Unico.

éPor qué object (singleton)? — AppContig , Retrofitctient : Porque debe existir uno solo y sin
pardmetros. AppConfig.apiBaseUr es configuracién global: no tiene sentido crear AppContig() dos veces.

RetrofitClient.authapi es costoso de crear (pool de conexiones OkHttp); con object + by lazy se crea

una vez y se comparte. Si fueran class , cada ViewModel crearia su propio Retrofit y agotarias sockets. Si
fueran data class , no tendrian sentido: no son valores comparables.

éPor qué interface ? > AuthApiService : Porque es un contrato sin implementacién que otro genera.
Declaras qué existe ( @P0ST 1ogin ) sin decir como se ejecuta por HTTP. Retrofit crea la implementacion con
proxies en runtime. Si fuera class , tendrias que escribir todo el codigo HTTP a mano. Ademas la
interface permite el truco clave de tests: AuthRepository(apiFake : AuthApiService) donde apiFake es un
anonimo que devuelve datos ficticios sin red.

Por qué fun @Composable y no clase? > AuthCard , LoginScreen : Porque Compose es declarativo por
funciones, no por objetos-vista como el viejo XML ( findView8yTd ). Una funcion anota qué dibujar segun el
estado; Compose la re-ejecuta (recompone) cuando el estado cambia. Una class View guardaria estado
mutable interno y romperia UDF. Por eso el slot es un parametro funcién content: @Composable
GolumnScope.() -> Unit : pasar UI como argumento solo es natural con funciones.

Qué significa 'inmutabilidad para UDF’: UDF (Unidirectional Data Flow) dice que los datos solo bajan

(ViewModel -> UI) y los eventos solo suben (UI -> ViewModel). Para que eso sea predecible, el estado

( Loginuistate ) es inmutable: ningun Composable lo modifica directo. Cuando pasa algo, el ViewModel crea

una copia nueva con ‘state.copy(username =...) y la emite por StateFtow . Compose ve un objeto nuevo y

recompone. Si el estado fuera mutable ( var compartido), dos partes podrian cambiarlo a Ia vez, la UI no

sabria qué cambio y tendrias carreras y recomposiciones perdidas. Inmutable = cada cambio es un objeto
nuevo, trazable y seguro entre hilos.
En resumen para decidir siempre:

1. ¢Es UI? > @Composable fun .

2. gEs solo datos comparables/copiables? ~ data class .

3. gEs contrato que otro implementa? > interface .

4, <Debe haber uno solo global sin dependencias? + object .

5. Necesita dependencias, herencia 0 ciclo de vida? ~ class .

Qué significa ‘el sistema crea una instancia por pantalla y la conserva ante rotacién’: cuando rotas el teléfono,

Android destruye y recrea la Activity y la composicién de Compose (por eso se pierde todo Jo guardado en

remember ). Pero el Viewwodel no vive dentro de la Activity: vive en un ViewModeistore aparte que el sistema
conserva durante el cambio de configuraci6n. Al recrearse, la nueva pantalla pide viewModet() y recibe la

‘misma instancia con su |StateFtow intacto (usuario ya escrito, loading, etc.). Solo se destruye cuando sales de

verdad de la pantalla (finish/back definitivo), llamando a onCieared() . Por eso el estado va en ViewModel y no

en /a UL.
Manifest — app/src/main/AndroidManifest xml :
XML Copiar
smanifest ...>
<uses-permission android:name="android. permission. INTERNET" />
<application android: label="@string/app_name" ...>
android: label="@string/app_name" : es el nombre visible de la app (launcher, recientes, titulo por defecto).

Apunta a @string/app_name (no texto en duro) para soportar traducci6n y que Play Store/launcher lo muestren

bien. Va en <application> y se hereda a las activities que no declaren el suyo propio. Cambio aplicado: se

quit6 android: theme="@style/Theme. SyncPass" del <activity> porque duplicaba el mismo tema ya
declarado en <app1ication> . Android Studio lo marca como redundante: a activity hereda el tema de la
aplicacién sino declara uno propio. Menos duplicaci6n = un solo lugar donde cambiar el tema.

## Paso 4 — DTOs + API (contrato de api.ma )

Archivo: data/remote/AuthDtos. kt

KOTLIN Copiar

package com.rojas. syncpass.data.remote

data class LoginRequest(

val username: String,
val password: String
)
data class LoginResponse(
val access token: String,
val token_type: String = "Bearer",
val expires in: Long = 3600,
val user: UserDto? = null
)
data class UserDto(
val id: Int? = null,
val username: String? = null,
val email: String? = null

)

Archivo: data/remote/AuthApiService. kt

KOTLIN Copiar

package com.rojas. syncpass.data.remote

import retrofit2.nttp.Body

import retrofit2.nttp.PosT

interface AuthApiService {

@POST("api/auth/ Login" )
suspend fun login(@Body body: LoginRequest): LoginResponse
a)
Archivo: data/remote/RetrofitClient.kt

KOTLIN Copiar

package com.rojas. syncpass.data.remote

import com.rojas.syncpass.BuildContig

import com.rojas.syncpass.core. contig. AppConfig

import okhttp3.OkHttpClient

import okhttp3. logging. HttpLoggingInterceptor

import retrofit2.Retrofit

import retrofit2.converter .gson.GsonConverterFactory

object RetrofitClient {

// by lazy = inicializacion perezosa y thread-safe: el bloque NO se ejecuta al cargar el object,
// sino 1a primera vez que alguien usa RetrofitClient.authApi. Asi no pagas el costo de crear
// OkHttp/Retrofit al abrir 1a app si nadie hace login, y las siguientes veces reutiliza 1a misma
// Anstancia (singleton). Sin lazy, se crearia al inicio aunque no se use
val authApi: AuthApiService by lazy {
// .apply = scope function: crea el objeto (HttpLoggingInterceptor()) y dentro del bloque
// el receptor es ese objeto como ‘this' IMPLICITO (no se escribe). Por eso ves solo
// “level = ...' y no ‘this. level = ...' ni ‘logging. level = ...': ambas formas valen,
// pero Kotlin te deja omitir ‘this' cuando no hay ambiguedad
// Equivale a: val logging = HttpLoggingInterceptor(); logging. level = ...; pero en una sola e
// que retorna el mismo objeto ya configurado. Si escribieras ‘this.level = ...' seria idéntic
val logging = HttpLoggingInterceptor().apply {
level = if (BuildContig. DEBUG)
Ht tpLoggingInterceptor Level. BODY
else
Ht tpLoggingInterceptor Level. NONE
+
val client = OkHttpClient .Builder()
addInterceptor (logging)
build()
Retrofit .Builder()
baseUrl(AppConfig.apiBaseUr1) // <- nunca hardcodeada
client (client)
addConverterFactory(GsonConverterFactory.create())
build()
create(AuthApiService: :class. java)
5)
a)
Por qué van OkHttp + Retrofit juntos: son dos capas distintas. Retrofit es la cara declarativa: conviertes una
interface con @POST/@Body en llamadas tipadas que devuelven data class (via Gson), sin armar JSON ni
hilos a mano. Pero Retrofit no sabe hacer HTTP real por si solo: por debajo delega en OkHttpClient, que es el
motor que abre conexiones, reusa sockets (connection pool), pone timeouts/reintentos y ejecuta interceptors

(aqui el logging, mafiana un interceptor que agregue Authorization: Bearer <token> ). Sin OkHttp explicito,

Retrofit usaria uno por defecto sin logging ni tuning; sin Retrofit, tendrias que usar OkHttp crudo y parsear

JSON a mano. Por eso: Retrofit = qué pides, OkHttp = cémo viaja.

Archivo: data/repository/AuthRepository. kt

KOTLIN Copiar

package com.rojas. syncpass.data.repository

import com.rojas.syncpass..data.remote. AuthApiService

import com.rojas.syncpass..data.remote.LoginRequest

import com.rojas.syncpass..data.remote.LoginResponse

// runCatching = ejecuta el bloque y atrapa cualquier excepcién devolviendo Result

// ~ si api. login() ok -> Result. success(LoginResponse)

// ~ si Talla (sin red, 401, timeout, JSON roto) -> Result.failure(excepcion), sin try/catch explicito

// El ViewHodel luego hace result.onSuccess { } / .onFailure { } para pasar a isSuccess o loginError.

class AuthRepository(private val api: AuthApiService) {

suspend fun login(username: String, password: String): Result<LoginResponse> =
runCatching {
api. login(LoginRequest (username. trim(), password))
+

a)

## Paso 5 — authcara : Card reutilizable que recibe el formulario como children
Archivo: | ui/components/AuthCard. kt

Requisito del caso §3.3: boton/area 248dp, legible con luz variable, claro/oscuro, feedback inmediato. Por
eso AuthCard centraliza estilo y el formulario entra por slot.

KOTLIN Copiar

package com.rojas. syncpass.ui.components

import androidx.compose. foundation. layout Arrangement

import androidx. compose. foundation. layout .column

import androidx.compose. foundation. Layout .ColumScope

import androidx. compose. foundation. layout .Spacer

import android. compose. foundation. layout .fi11MaxWidth

import androidx. compose. foundation. layout .height

import androidx compose. foundation. Layout . padding

import androidx.compose.material3.Card

import androidx.compose.material3.CardDefaults

import androidx.compose.materia13.MaterialTheme

import androidx.compose.material3.Text

import androidx. compose. runtime. Composable

import androidx.compose.ui.ALignment

import androidx.compose.ui.Modifier

import androidx. compose. ui. tooling. preview. Preview

import androidx.compose.ui.unit.dp

import com.rojas.syncpass..ui. theme. SyncPassTheme

feo

* card reutilizable para auth. El formulario se pasa como [content] (children)

* No sabe nada de login: solo layout + estilo

* @param title Titulo principal del card (obligatorio, ej: ‘SyncPass")

* @param modifier Modifier externo para que el padre controle tamaho/posicion

* Va primero entre los opcionales por convencion Compose. Se encadena con

* fillMaxWidth() interno: el padre puede sumar padding, click, etc. sin romper el ancho total.
* @param subtitle Texto secundario opcional (nullable + default null = si no lo pasas, no se dibuja)
* @param content Slot del formulario hijo. Tipo ‘@Composable ColumnScope.() -> Unit" significa:
* 1) ‘@Composable’ = es UI, se recompone cuando cambia su estado

* 2) '() -> Unit" = es una Tuncién sin retorno, solo dibuja (como children de React)

* 3) ‘ColumnScope.()' = funcion de extension con receptor ColumnScope: dentro del bloque

* puedes usar Modifier.weight(), align(), etc. como si estuvieras dentro del Column

* interno del Card. Sin ese receptor el hijo no podria repartir espacio ni alinearse
ecomposable

// Convencion Compose: ‘modifier’ es el primer parametro opcional (después de los obligatorios).

// Si 10 pones después de otro opcional como ‘subtitle’, el Linter avisa

// ‘Modifier parameter should be the first optional parameter’

fun Authcard(

title: String,
modifier: Modifier = Modifier,
subtitle: String? = null,
content: @Composable ColumnScope.() -> Unit
ve
// Card M3 = contenedor elevado con forma, color y sombra del tema (se adapta a claro/oscuro solo)
card(
modifier = modifier.fillMaxWidth(), // respeta el modifier del padre + ocupa todo el ancho
elevation = CardDefaults.cardElevation(detaultElevation = 4.dp), // sombra sutil
colors = CardDefaults.cardColors(
containerColor = MaterialTheme.colorScheme.surfaceContainerHigh // color M3, no hex en dur
)
dt
// Column interno = apila titulo, subtitulo y formulario con ritmo vertical
column
modifier = Modifier
FillMaxwidth()
padding(20.dp), // respiro interno fijo para uso en terreno con una mano
horizontalALignment = Alignment .centerHorizontally, // centra titulo/subtitulo
verticalArrangement = Arrangement.spacedBy(12.dp) // espacio uniforme entre hijos
dt
// Text titulo con estilo tipografico del tema (headlineSmall), hereda color onSurface
Text(
text = title,
style = MaterialTheme. typography head LineSmall
)
// Subtitulo solo si viene no-nulo y no-blanco: evita hueco vacio cuando no se usa
if (!subtitle.isNullorBlank()) {
Text(
text = subtitle,
style = MaterialTheme. typography. bodyMedium,
color = MaterialTheme.colorScheme.onSurfaceVariant // gris legible en ambas aparie
)
t
Spacer (Nodifier.height(4.dp)) // aire extra entre encabezado y formulario
content() // <- aqui se dibuja el formulario hijo dentro del ColumnScope
+
5)

a)

@Preview(showBackground = true)

@Preview(showBackground = true, uiMode = android.content.res.Contiguration.UI_MODE_NIGHT_YES)

e@Composable

private fun AuthCardPreview() {

SyncPassTheme {
Authcard(
title = "syncPass",
subtitle = "Vista previa con contenido ficticio"
dt
Text("Aqui va el formulario hijo")
+
5)
a)
Patron slot: content: @Composable ColumnScope.() -> Unit permite que LoginScreen, RegisterScreen ,
ForgotPasswordScreen reutilicen el mismo Card sin duplicar estilo.
## Paso 6 — Estado + ViewModel (validacion aqui, no en la UI)
Archivo: ui/login/Loginuistate. kt

KOTLIN Copiar

package com.rojas. syncpass.ui. login

data class LoginUiState(

val username: String = "",
val password: String = "",
val isPasswordVisible: Boolean = false,
val isLoading: Boolean = false,
val usernameError: String? = null,
val passwordError: String? = null,
val loginError: String? = null,
val isSuccess: Boolean = false
ve
val canSubmit: Boolean =
username.isNotBlank() && password. length >= 6 && !isLoading
a)
Archivo: ui/1ogin/LoginViewModel. kt

KOTLIN Copiar

package com.rojas. syncpass.ui. login

import androidx. lifecycle. ViewModel

import androidx. lifecycle. viewModelScope

import com.rojas.syncpass..data.remote.RetrofitClient

import com.rojas.syncpass.data.repository .AuthRepository

import kotLinx.coroutines.flow.MutableStateFlow

import kotLinx.coroutines.flow.StateFlow

import kotLinx.coroutines.flow.asStateFlow

import kotlinx.coroutines.flow.update

import kot Linx. coroutines. launch

// LoginViewodel = dueno del estado. La UI observa, el ViewModel decide

// Es ‘class : ViewHodel()' (no object/data class) para que el sistema cree UNA instancia por

// pantalla y la conserve ante rotacién, con viewModelScope que se cancela solo al salir

class LoginViewModel(

// repository por constructor con default = permite pasar un fake en tests sin tocar produccion
private val repository: AuthRepository = AuthRepository(RetrofitClient .authApi)

) + ViewModel() £

// CON guion (_uiState) = PRIVADO y MUTABLE: solo el ViewModel puede escribir
// MutableStateF low guarda el LoginUiState actual y notifica a cada update
private val _uiState = MutableStateFlow(LoginUiState())
// SIN guion (uiState) = PUBLICO y SOLO LECTURA: 1a UI observa pero no puede mutar directo
// asStateFlow() expone 1a vista inmutable. Patron backing property: escritura adentro, Lectura af
// Asi se cumple UDF: eventos suben (funciones onx), estado baja (uiState)
val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()
// onUsernameChange = evento de cada tecla en el campo usuario
// Guarda el texto nuevo y LIMPIA usernameError/loginError para que el error desaparezca al correg
// Por qué updatetcopy (ver nota abajo): crea un estado NUEVO inmutable en vez de mutar el actual
fun onUsernameChange(value: String) {
_uiState.update { it.copy(username = value, usernameError = null, loginError = null) }
5)
// onPasswordChange = idem para clave. Limpia passwordError/loginError al escribir de nuevo.
fun onPasswordChange(value: String) {
_uiState.update { it.copy(password = value, passwordError = null, loginError = null) }
5)
// onTogglePasswordVisibility = invierte el flag con !it.isPasswordVisible (toma el valor actual '
// Solo toca ese campo; copy conserva todo 1o demas.
fun onTogglePasswordVisibility() {
_uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
5)
// onloginClick = valida y luego llama a red. Flujo: lee snapshot, valida, loading, request, succe
fun onLoginClick() {
val current = _uiState.value // foto actual para validar sin suscribirse
val usernameError = if (current.username.isBlank()) "Ingresa tu usuario 0 correo" else null
val passwordError = if (current.password. length < 6) "Minimo 6 caracteres" else null
if (usernameError != null || passwordError != null) {
// Hay errores de formulario: los publica y NO Llama a red (return temprano)
_uiState.update { it.copy(usernameError = usernameError, passwordError = passwordError) }
return
+
// Sin errores: marca loading para deshabilitar boton (canSubmit) y mostrar spinner
_uiState.update { it.copy(isLoading = true, loginError = null) }
// viewodelScope. launch = corrutina atada al ViewModel: no bloquea UI y se cancela al salir.
viewModelScope. launch {
val result = repository. 1login(current.username, current. password)
result
onSuccess { response ->
// TODO paso siguiente: guardar response.access token en DataStore/Roon
_uiState.update { it.copy(isLoading = false, isSuccess = true) }
a
onFailure { e ->
// Mensaje genérico al usuario (no expone 401/timeout ni datos sensibles)
_uiState.update {
it.copy(
isLoading = false,
loginError = "No se pudo iniciar sesién. Revisa tus datos o tu conexion."
)
a)
a
+
5)
// onrrorShown = la Screen lo Llama tras mostrar el Snackbar para Limpiar loginError y no repetir
fun onErrorshown() {
_uiState.update { it.copy(loginError = null) }
5)

a)

// Por qué SIEMPRE ‘update { it.copy(...) }' y no mutar directo

// 4) LoginuiState es inmutable (val): no puedes hacer ‘state.username = x", no compila. Solo copy cre

// 2) ‘update { }' hace lecturatescritura ATOMICA y thread-safe: ‘it' es el valor mas reciente,

// evita carreras si dos corrutinas actualizan a la vez (vs '_uiState.value = ...' que puede pisars

// 3) Cada update emite un OBJETO NUEVO por StateFlow -> Compose detecta cambio y recompone

//— Mutar por dentro no emitiria nada y 1a UI quedaria desactualizada

// En corto: update = forma segura de publicar, copy = forma de crear el estado siguiente sin romper e

No guardes el token en memoria ni en SharedPreferences sin cifrar en la version final. Para este MVP basta

con issuccess ; el almacenamiento seguro (DataStore + offline-first con Room) es el siguiente documento.

## Paso 7 — Loginscreen : formulario como hijo de autncara
Archivo: ui/login/LoginScreen. kt

KOTLIN Copiar

package com.rojas. syncpass.ui. login

import androidx.compose. foundation. layout Arrangement

import androidx. compose. foundation. layout .column

import androidx.compose. foundation. layout .fi11MaxSize

import androidx. compose. foundation. layout .fi11MaxWidth

import androidx. compose. foundation. layout .height

import androidx compose. foundation. Layout . padding

import androidx. compose. foundation. text .Keyboardactions

import androidx. compose. foundation. text .Keyboardoptions

import androidx.compose.material. icons. Icons

import androidx.compose.material.icons.filled.Visibility

import androidx.compose.material.icons.filled.Visibilityort

import androidx.compose.materia13.Button

import androidx.compose.material3.CircularProgressIndicator

import androidx.compose.material3.Icon

import androidx.compose.material3.IconButton

import androidx.compose.materia13.MaterialTheme

import androidx.compose.material3. ut LinedTextField

import androidx.compose.material3.SnackbarHost

import androidx.compose.material3.SnackbarHostState

import androidx.compose.material3.Text

import androidx. compose. runtime. Composable

import androidx. compose. runtime. LaunchedEf tect

import androidx.compose.runtime.collectAsState

import androidx. compose. runtime. getValue

import androidx.compose.runtime.remember

import androidx.compose.ui.ALignment

import androidx.compose.ui.Modifier

import android. compose. ui. text input . ImeAction

import androidx. compose ui. text. input .KeyboardType

import androidx. compose ui. text. input .PasswordVisualTransformation

import androidx.compose ui. text. input .VisualTranstormation

import androidx. compose. ui. tooling. preview. Preview

import androidx.compose.ui.unit.dp

import androidx. lifecycle. viewmodel.compose.viewModel.

import com.rojas.syncpass..ui.components.AuthCard

import com.rojas.syncpass..ui. theme. SyncPassTheme

// LoginScreen = wrapper con estado: conecta ViewModel con UI. Sin dibujar directo

// @param viewModel se obtiene con viewModel() = el sistema crea UNA instancia por pantalla

// atada al ciclo de vida (sobrevive a rotacién). Nunca construir con LoginViewModel() a mano

// eso rompe el scope y en preview ni hay ViewModelStoreOwner (warning ‘Constructing a view model")

// @param onLoginSuccess callback al padre (navegar a Home)

e@Composable

fun LoginScreen(

ViewModel: LoginViewHodel = viewModel(),
onLoginSuccess: () -> Unit = {}
ve
// collectAsState() = suscribe el StateFlow; cada emision recompone con el estado nuevo
// ‘by’ delega para usar ‘state.username' directo en vez de ‘state.value.username'
val state by viewModel.uiState.collectAsstate()
LoginContent(
state = state,
onUsernameChange = viewModel: :onUsernameChange,
onPasswordChange = viewModel: :onPasswordChange,
onTogglePassword = viewModeL: : onTogglePasswordVisibility,
onLoginClick = viewModel: :onLoginClick,
onErrorShown = viewModel: :onErrorShown,
onLoginSuccess = onLoginSuccess
)

a)

// \oginContent = UI tonta y testeable: solo dibuja segun ‘state’, sin ViewModel ni red

// Todos 10s eventos entran como lambdas. Es lo que usa el preview con datos ficticios,

// asi ningun @Preview construye un ViewModel (eso dispara el warning de Compose)

ecomposable

fun LoginContent(

state: LoginUistate,
onUsernameChange: (String) -> Unit,
onPasswordChange: (String) -> Unit,
onTogglePassword: () -> Unit,
onLoginClick: () -> Unit,
onErrorShown: () -> Unit,
onLoginSuccess: () -> Unit = {}
ve
// SnackbarHostState en remember = sobrevive a recomposiciones (no a rotacion; el error vive en Vi
val snackbar = remember { SnackbarHostState() }
// LaunchedEffect (key) = efecto que se relanza cuando cambia la key. Aqui muestra el Snackbar
// wna vez por cada loginError nuevo y luego avisa onErrorShown() para Limpiarlo y no repetirto
LaunchedEffect (state. loginError) {
state. loginError?.let {
snackbar . showSnackbar (it)
onErrorShown()
+
5)
// Cuando isSuccess pasa a true, notifica una vez al padre para navegar. No navega la Content dire
LaunchedEffect (state.isSuccess) {
if (state.isSuccess) onLoginSuccess()
5)
// Column raiz = centra el Card en pantalla con margen exterior de 16dp.
Cotumn(
modifier = Modifier
TillMaxSize()
padding(46.dp),
verticalarrangement = Arrangement .center,
horizontalALignment = Alignment .CenterHorizontally
dt
Authcard(
title = "syncPass",
subtitle = "Inicia sesion para acreditar asistencia”
dt
// ~~~ Todo 10 de abajo es el ‘children’ (content: ColumnScope) del Card ---
// Gracias al receptor ColumnScope podriamos usar Modifier weight()/align() aqui si hicier
// Out linedTextField usuario: controlado (value viene del state, onValueChange va al View"
// singleLine + isError/supportingText = error bajo el campo. ImeAction.Next = pasa al sig
Out LinedTextField(
value = state.username,
onValueChange = onUsernameChange,
label = { Text("Usuario 0 correo") }, // label flotante M3, no placeholder en duro
singleLine = true,
isError = state.usernameError != null,
supportingText = { state.usernameError?.let { Text(it) } },
keyboardoptions = Keyboard0ptions(
keyboardType = KeyboardType.Email, // teclado con @ para una mano en terreno
imeaction = ImeAction.Next
Yo
modifier = Modifier.fillMaxWidth() // TillMaxWidth dentro del ColumnScope del Card
)
// Out linedTextField contrasena: visualTransformation oculta/muestra segun isPasswordVisip
// trailingIcon = IconButton con ojo + contentDescription accesible (lector de pantalla).
// KeyboardActions(onDone) = tecla Done del teclado dispara login, igual que el boton
Out LinedTextField(
value = state.password,
onValueChange = onPasswordChange,
label = { Text("Contrasena") },
singleLine = true,
isError = state.passwordError != null,
supportingText = { state.passwordError?.let { Text(it) } },
visualTransformation = if (state.isPasswordVisible)
VisualTransformation None
else
PasswordVisualTransformation(), // bullets +
trailingIcon = {
IconButton(onClick = onTogglePassword) {
Icon(
imageVector = if (state.isPasswordVisible)
Icons.Filled.Visibilityort
else
Icons. Filled.Visibility,
contentDescription = if (state. isPasswordVisible)
"Ocultar contrasefa" else "Mostrar contrasena”
)
a)
b
keyboardoptions = Keyboard0ptions(
keyboardType = KeyboardType.Password,
imeaction = ImeAction.Done
Yo
keyboardActions = KeyboardActions(
onDone = { onLoginClick() }
Yo
modifier = Modifier fillMaxwidth()
)
// Button Ingresar: enabled = canSubmit (derivado en UiState) evita taps invalidos
// height(48.dp) = minimo tactil caso §3.3/§5.1 para operar con una mano
// Si isLoading muestra CircularProgressIndicator en vez de texto (feedback inmediato)
Button(
onClick = onLoginClick,
enabled = state.canSubmit,
modifier = Modiier
-fiLMaxwidth()
sheight (48.dp)
dt
if (state.isLoading) {
// Progress dentro del boton con color onPrimary para contraste sobre el primario
CircularProgressIndicator (
color = MaterialTheme.colorScheme.onPrimary
)
} else {
Text ("Ingresar")
a
+
+
// SnackbarHost = punto donde LaunchedEffect muestra el snackbar de loginError (red/credencial
SnackbarHost(hostState = snackbar)
5)

a)

// Preview SIN ViewModel: usa LoginContent con estado ficticio. Construir LoginViewModel() aqui

// dispara ‘Constructing a view model in a composable' porque el preview no tiene scope de lifecycle

// y el ViewModel quedaria sin ViewodelStore. Asi se previsualiza igual sin ese warning

@Preview(showBackground = true)

e@Composable

private fun LoginContentPreview() {

SyncPassTheme {
Logincontent
state = LoginUiState(username = "juan_perez", password = "Password123"),
onUsernameChange = {},
onPasswordChange = {},
onTogglePassword = {},
onLoginClick = {},
onErrorShown = {}
)
5)
a)
## Paso 8 — Conecta en mainactivity
Reemplaza el Greeting de plantilla en MainActivity.Kt :

KOTLIN Copiar

package com.rojas. syncpass

import android.os.Bundle

import androidx.activity.ComponentActivity

import androidx.activity. compose. setContent

import androidx.activity.enableEdgeToEdge

import com.rojas.syncpass..ui. login. LoginScreen

import com.rojas.syncpass..ui. theme. SyncPassTheme

class MainActivity : ComponentActivity() {

override fun onCreate(savedInstanceState: Bundle?) {
super .onCreate(savedInstanceState)
enableEdgeToEdge( )
setContent {
SyncPassTheme {
LoginScreen(
onLoginSuccess = {
// TODO 62: navegar a Home / lista de eventos
a)
)
+
+
5)
a)
Borra Greeting y GreetingPreview de la plantilla.
## Paso 9 — Probar

1. Verifica que .env existe y BuildConfig se generO: Build > Rebuild Project y luego rg -n
"API_BASE_URL" app/build/generated -g '*.java" | head

2. Ejecuta en emulador/dispositivo con internet.

3. Prueba camino feliz con datos ficticios de api.md :

* usuario: juan_perez
* clave: Passwordi23
* Esperado: boton muestra loading — isSuccess = true (luego navegara).
4. Prueba errores:
+ campo vacio > mensaje bajo el campo.
+ clave <6 > Minimo 6 caracteres , boton deshabilitado.
+ sin internet — Snackbar No se pudo iniciar sesién... .
5. Contrasta con curl: la app debe enviar el mismo body que docs/api.md .
6. Revisa modo claro/oscuro y rotacién: el estado sobrevive porque vive en ViewModel , no en remember .
Comando util para confirmar que no hardcodeaste la URL:

BASH Copiar

rg -n "472-233-45-71| Linodeusercontent |BASE_URL\s*=" app/sre/main --glob '*.kt'

# Esperado: solo aparece en AppConfig.kt via BuildConfig, nunca literal en RetrofitClient u otros

## Checklist de aceptacion (para dar por listo el 01)

* _ Post llega a api/auth/login y con 200 marca isSuccess .

‘* _ Authcard reutilizable con content: @Composable ColumnScope.() -> Unit ; LoginScreen le pasa el
formulario como hijo.

+ _ Ningun .kt contiene la URL literal; todo pasa por .env — BuildConfig — AppConfig. .env esta en

-gitignore , env.example si commiteado.

* _ Validacién en ViewModel, estados 1oading / error / success con feedback visual inmediato.

* _ Boton y campos 248dp, funciona en claro/oscuro, lenguaje simple.

* _ Solo datos ficticios en cédigo, previews, capturas y logs (caso §5.1).

+ INTERNET declarado; sin crash sin conexion.

Siguiente (no parte de este doc)

‘* 02 home.md : llevar el access token a Home, decodificar el JWT y mostrar la sesion (navegacion por
estado + HomeViewModelFactory ).

* 03 session.md (planificado): guardar el token en DataStore, auto-login y logout real.

+ Mas adelante: lista de proyectos/eventos, caché Room + is synced , batch sync (caso §3.4).

Anexo — Explicacion de conceptos (por qué la guia esta hecha asi)

Esta seccion no es cédigo nuevo: es el "por qué" detras de cada decision, para que puedas defenderla en la
evaluacion.

1. MVVM (Model-View-ViewModel)

* View (UI): LoginScreen.kt . Solo dibuja y reenvia eventos ( onUsernameChange , onLoginCtick ). No valida,
no llama a red. Se dice que es "tonta" a propésito: asi es testeable y sobrevive a rotacion.

+ ViewModel: LoginViewModel.kt . Guarda el estado, valida reglas de negocio y orquesta la llamada al
repositorio. Sobrevive a cambios de configuracién (rotar el teléfono) porque no lo crea Compose, lo crea
el sistema.

* Model: AuthRepository + Retrofit + DTOs . Sabe como obtener/guardar datos, no sabe nada de
pantallas.

Flujo en una sola direccién (UDF — Unidirectional Data Flow):
copico Copiar
Evento UI -> ViewModel.update(state) -> StateFlow emite -> UI recompone
Si rompes esto (ej: llamar a Retrofit directo desde el Button ), mezclas capas y no puedes testear ni reutilizar.
2. vistate + StateFlow

‘+ LoginUistate es una data class inmutable con todo lo que la pantalla necesita: valores, errores,

isLoading , isSuccess . Una sola fuente de verdad.

‘* MutableStateFlow en privado + StateFlow publico en solo lectura: la UI observa pero no muta
directamente. Solo el ViewModel hace _uiState.update { it-copy(...) }.

* collectAsstate() convierte ese Flow en State de Compose: cada emision dispara recomposicion solo
de lo que cambio.

‘* ‘canSubmit derivado evita logica duplicada en el boton.

Por qué no var sueltos con remember : se pierden al rotar y se desincronizan entre campos.
3. Slot API/ chitdren en Compose ( authcara )

KOTLIN Copiar

fun AuthCard(..., content: @Composable ColumnScope.() -> Unit)

+ Es el equivalente a children en React/Web: el padre define marco (Card, padding, titulo, elevacion,

colores M3) y el hijo define contenido (formulario login, registro, recuperar clave).

‘* Columnscope.() como receptor permite que el hijo use Modifier.weight() , align() , etc., como si

estuviera dentro del Column del Card.

+ Beneficio caso §3.3: centralizas accesibilidad (padding 20dp, spacing 12dp, ‘surfaceContainerHigh que se

adapta a claro/oscuro) en un solo lugar. Si mafiana cambia el disefio, cambias AuthCard , no 5 pantallas.

Mal uso comtn: pasarle usernane/password al Card. No: el Card no debe saber nada de login.
4. Compose basico usado aqui

‘* @Composable : funcion que describe UI, no la crea imperativamente. Se re-ejecuta (recompone) cuando
cambia su estado observado.

* Modifier : cadena de decoradores (tamafo, padding, click). Orden importa.

FillMaxWidth() height (48.dp) garantiza area tactil minima pedida en caso §5.1.

‘© remember { SnackbarHostState() } : memoria local de composici6n (sobrevive a recomposiciones, no a
rotacién — por eso el error vive en ViewModel, no en remember).

© LaunchedEffect (key) : lanza una corrutina atada al ciclo de la composicion. Sirve para efectos
secundarios suspendidos (mostrar un Snackbar, navegar, llamar a onErrorshown ) que NO deben
ejecutarse durante la composicién misma (la composicién debe ser pura y sin efectos). Reglas: 1) se lanza
al entrar en composicion y se cancela al salir (si el Composable se va, la corrutina muere: sin fugas); 2) si
cambia la key, se cancela el anterior y se relanza (por eso LaunchedEffect(state.loginError) muestra el
Snackbar una sola vez por cada error nuevo y no en cada recomposicién); 3) vive en el scope de
composicién, NO en viewModetScope : para red usa el ViewModel, para UI usa LaunchedEffect. Error
tipico: llamar snackbar.showSnackbar() directo en el cuerpo del Composable (se relanzaria en cada
recomposici6n en loop).

‘* (@Preview : render sin emulador. Ponemos preview claro + oscuro para validar caso §3.3 sin correr la app.

‘* MaterialTheme.colorScheme / typography : nunca colores hex en duro; asi soportas modo oscuro gratis.

5. Retrofit + DTOs + Repository

‘* ‘AuthApiService : interfaz con anotaciones ( @P0ST , @Body ). Retrofit la implementa por ti con proxies.

suspend la hace compatible con corrutinas (no bloquea el hilo UI).

‘* LoginRequest / LoginResponse / UserDto : DTOs (Data Transfer Objects) que calcan el JSON de api.md .

snake case ( access _token ) se deja igual al backend para no configurar @SerializedName ; en dominio

interno ya usarias cametCase .

‘* (GsonconverterFactory : convierte JSON <-> data class automaticamente.

‘© OkHttp + HttpLogginginterceptor : capa HTTP real. Logging en BoDY solo si BuildConfig. DEBUG , sino

NONE para no filtrar access token en release.

* RetrofitClient como object + by lazy : singleton perezoso. Para MVP basta; en app real usarias Hilt/
Koin.

‘© ‘AuthRepository + runCatching -> Result : aisla el origen de datos. El ViewModel no sabe si viene de
Retrofit, Room o fake para tests. Mafiana agregas caché offline sin tocar el ViewModel.

6. Corrutinas ( viewMode1scope. launch )

‘+ viewMode1Scope lanza trabajo asincrono atado a la vida del ViewModel: si el usuario sale, se cancela solo,
no fuga memoria.

‘* suspend fun login() se ejecuta fuera del hilo principal; Retrofit-OkHttp ya lo hace en IO. La UI solo ve

isLoading=true -> false .

* Result.onSuccess / onFailure : manejo explicito sin try/eatch regado. El mensaje al usuario es

genérico ("Revisa tus datos 0 tu conexi6n") para no exponer detalles técnicos ni datos sensibles.
7. .env > Buildconfig > AppConfig (nada en duro)

+ .env : archivo local no versionado con secretos/entornos. Cada dev/CI tiene el suyo.

‘+ env. example : plantilla versionada sin valores reales, documenta qué variables existen.

‘© buildConfigrield("String", "API_BASE URL", ...) : Gradle lee .env en tiempo de compilacion y genera

BuildConfig.API_BASE URL como constante tipada. No es visible en el .kt , no se hardcodea.

‘© -AppConfiig : Unico punto de acceso en cédigo + normaliza trailing / (Retrofit exige base URL terminada
en /).Sives la IP literal fuera del build.gradle.kts 0 .env , es deuda técnica.

+ Prioridad env > System.getenv > fallback : permite compilar en CI sin .env (via secrets del runner) y
en local con .env.

Por qué no 1ocal. properties : sirve, pero .env es estandar multiplataforma y el caso pide explicitamente
"por ejemplo desde un .env". El mecanismo es el mismo: archivo ignorado + generacién en build.
8. Validaci6n y UX segtin caso §3.3

+ Validar en ViewModel ( username.isBlank() , password. length < 6) y exponer usernameError/
passwordError + supportingText : la UI solo muestra, no decide.

* ‘canSubmit deshabilita el botn: feedback preventivo, no solo correctivo.

* OutlinedTextField con KeyboardOptions (Email/Password , ImeAction.Next/Done ) +

KeyboardActions(onDone) : flujo con una mano en terreno.

* Mostrar/ocultar clave con PasswordVisualTransformation + contentDescription accesible.

© Snackbar para error de red + CircularProgressIndicator en bot6n para isLoading : "retroalimentacion
visual inmediata ante cada accion" que pide el caso.

* 48dp de alto en boton: minimo tactil §5.1 para operar con una mano y con luz variable.

9. Qué NO hace este doc (y por qué)

+ No guarda el token: hacerlo en SharedPreferences sin cifrar violaria buenas practicas. Va en 2 con
DataStore cifrado + Room para offline-first (caso §3.4: is synced, timestamps , batch sync).

+ No usa Hilt/Navigation: innecesario para un MVP de una pantalla; agrega friccién sin aporte. Se introduce
cuando haya 2+ destinos.

+ No loguea password ni access token : el interceptor en release esta en NONE y los previews usan datos
ficticios (caso §5.1: prohibicion de datos reales).

Glosario rapido:

Término En una frase

DTo Molde del JSON que viaja por red, no es tu modelo de dominio.

Repository Portero: la UI pide "login", él decide si va a red, caché 0 fake.

StateFlow Tubo observable de estado; emite, la UI recompone.

Slot Hueco content donde el padre recibe hijos sin conocerlos.

Buildconfig Clase generada en compilacién con constantes por variante (aqui, la URL).

UDF Los datos bajan, los eventos suben; nunca al revés.

Anexo — Troubleshooting: 3 issues were found when checking AAR metadata
Sintoma
Al sincronizar/compilar aparece:

Text Copiar

Dependency ‘androidx.core:core-ktx:1.49.1' requires ... compile against version 37 or later ...

:app is currently compiled against android-36.4

Recommended action: Update this project to use a newer compileSdk of 37

Afecta también a androidx.core:core:1.19.4 y androidx. lifecycle: 1ifecycle-runtime-compose-
android:2.11.0.
Qué pasé

© app/build.gradte.kts declara compileSdk = release(36) { minorApilevel = 1} ~ android-36.1.

* gradle/Libs.versions.toml trae coreKtx = 1.19.4 y lifecycleRuntimektx = 2.11.0, que en su AAR
metadata exigen compileSdk >= 37.

* Gradle valida esto en el check de metadata y falla. No es error de cédigo, es incompatibilidad libreria vs

compileSdk .

+ Recordar: compilesdk (con qué compilas) + targetSdk (comportamiento runtime) + minsdk (quién

puede instalar, aqui 28 ).
Cémo resolverlo (2 opciones)
Opcion A — Aplicada: subir compitesdk a 37.0 (no 37.1):

1. Tools > SDK Manager > instalar Android API 37 (Platform + Build-Tools).

2. EN app/build.gradie.kts (estado final del proyecto):

KOTLIN Copiar

compileSdk {

version = release(37) {
minorApiLevel = @
5)

a)

Equivale a android-37.0 . Se deja explicito minorApiLevel = @ para no caer en 87.4 . 3. Dejar targetSdk =
36 y minSdk = 28 como estan. Sync + Rebuild.
Por qué 37.0 yno 37.4:

© core-ktx 4.49.4 y Lifecycle 2.11.0 exigen >=37, con 37.6 basta.

+ AGP 9.2.4 esta probado hasta 37.0. Con 37.4 ( minorApiLevel = 4) sale el warning

suppressUnsupportedCompileSdk=37.1 y alin no hay AGP estable que lo soporte.

‘+ targetSdk se deja en 36 : subirlo a 37 cambia comportamiento en runtime y solo deja un warning de
lint en modo compatibilidad, sin bloquear el MVP.

Troubleshooting: unresolved reference retrofit2

Qué significa: el codigo ( AuthApiService.kt , RetrofitClient.kt | @
tiene Retrofit en el classpath, asi que Kotlin no lo encuentra. Nc . .

Por qué pasa (caso real de este proyecto): las versiones y alias si existen en grad1e/1ibs. versions. toml

(retrofit = 3.0.0, retrofit-gson , okhttp-logging , etc.), pero faltan los |imptementation(...) en el bloque

dependencies de app/build.gradle. kts . Sin esa linea, el artefacto se declara pero nunca se descarga ni se

pone en compilacion.

Como resolver: en app/build.gradie.kts agregar dentro de dependencies { }:

KOTLIN Copiar

imp lementation( libs. retrofit)

imp lementation(1ibs. retrofit .gson)

imp Lementation( Libs. okhttp. Logging)

imp Lementation( Libs. Lifecycle. viewmodel. compose)

imp lementation(1ibs.coroutines.core)

imp Lementation(1ibs.coroutines.android)

Luego Sync + Rebuild. Verifica en orden: 1) [versions] tiene la version, 2) [libraries] tiene el alias, 3)
dependencies tiene el implementation . Si falta el paso 3, veras exactamente este unresolved.

Opci6n B — Bajar librerias compatibles con 36 (si no puedes instalar SDK 37):

En gradle/libs. versions. toml :

TOML Copiar

corektx = "1.17.0"

LifecycleRuntimektx = "2.9.2"

Luego Sync.
Fuente contrato: docs/api.md . Contexto negocio/restricciones: docs/caso.md .
