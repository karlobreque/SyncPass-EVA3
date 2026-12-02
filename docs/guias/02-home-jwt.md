# Guía 02 · Home con datos del JWT

> **Fuente:** `guias-androidkotlin/home.png`.
> **Transcripción:** automática (PDF/OCR) para facilitar la lectura y la búsqueda.
> Puede contener errores de reconocimiento; el archivo original es la referencia.
> **Uso:** material de estudio de las guías de Android/Kotlin del curso.

---

## 02 — Home con datos del JWT (post-login)
## Prerrequisito: docs/@1_login.md funcionando (login 200 ~ isSuccess ). Objetivo: al entrar, mostrar en Home
Jo que trae el access token (JWT) sin pedir nada mds al backend. Restricciones: docs/easo.md §5.1 (solo
datos ficticios, MVP sin publicacién).
0. Qué trae el JWT (ejemplo real de forma)
Payload decodificado (la parte del medio del token):
JSON Copiar
t
"username": "claudiodev",
"roles": ["superadmin"],
"iss": "https://172-233-15-74.ip. Linodeusercontent.con",
"iat": 1791481004,
"exp": 1791484604
z
Qué significa cada claim:
Claim Qué es en simple
username Usuario logueado (vale username o email segtin api.md ). Lo mostramos como titulo.
roles Lista de roles ( superadmin , ...). Define qué puede ver/hacer. En Home la mostramos como texto/
chips.
iss Emisor que firmé el token (tu backend). Sirve para verificar que viene del servidor correcto.
sub Sujeto = id del usuario ( 1 ). Es el identificador para pedir sus eventos mas adelante.
iat Issued-at: cuando se emitié (epoch segundos). Lo formateamos a fecha legible.
exp Expiracién (epoch segundos). Aqui exp - iat = 3600 =1 hora, igual que expires in de api.md.
Si_now >= exp , hay que volver a login.
Decodificar + verificar. En el cliente decodificamos el payload solo para mostrar. La verificacin real de firma y
expiracién se hace en el backend en cada request. Nunca confies en roles del cliente para seguridad.
## Paso 1 — Modelo + decodificador (sin libreria extra)
No agregamos dependencia JWT: el payload es Base64URL(ISON) , lo decodificamos con
android, util.Base64 + Gson (Gson ya lo trae el Paso 1 del 01).
Estructura nueva:
covico Copiar
core/jut/
SessionUser.kt // data class con los claims
JutDecoder.kt // object que decodifica access_token -> SessionUser
Archivo: (core/jwt/SessionUser KE
KOTLIN Copiar
package com.rojas.syncpass.core. jwt
// data class = solo datos conparables/copiables (ver 01 Paso 3). Calca los claims del JWT.
// roles con default vacio para no crashear si el backend no lo manda
data class SessionUser(
val username: String = "™,
val roles: List<String> = emptyList(),
val iss: String = "™,
val sub: String = "™,
val iat: Long = 6,
val exp: Long = @
re
// Derivado: segundos restantes. Negativo = expirado
val secondsRemaining: Long get() = exp - (System.currentTimeMillis() / 1900)
val isExpired: Boolean get() = secondsRemaining <= 0
z
Archivo: core/jwt/3wtDecoder . KE
KOTLIN Copiar
package com.rojas.syncpass.core. jwt
import android.util.Base64
import com.google.gson.Gson
// object = singleton sin estado: una sola funcion pura decode(), sin dependencias
// Es object (no class) porque no necesita instancia, configuracién ni ciclo de vida
object JwtDecoder {
private val gson = Gson()
// Un WT = header.payload.signature separados por '.'. Solo nos interesa [1] (payload)
// Base64.URL_SAFE = alfabeto URL (-_ en vez de +/) y sin padding extra.
// vunCatching = si el token viene roto, devuelve failure en vez de crashear (ver 01 AuthRepositor
fun decode(accessToken: String): Result<SessionUser> = runCatching {
val parts = accessToken.split(".")
require(parts.size == 3) { "Token sin formato JWT" }
val json = String(Base64.decode(parts[1], Base64.URL_SAFE), Charsets.UTF_8)
gson.from3son(json, SessionUser: :class. java)
r
z
Por qué no interface ni class : no hay contrato que otro implemente ni dependencias que inyectar en tests
para este MVP. Si mafiana verificas firma con clave publica, ahi si pasaria a class JwtVerifier(key) testeable.
## Paso 2 — Pasar el token de Login a Home (cambio minimo al 01)
Hoy (LoginViewodet solo marca |issuccess = true y el token se pierde. Cambio:
Archivo: (ui/login/Loginuistate.kt — agregar:
KOTLIN Copiar
data class Loginvistate(
// ... 10 que ya tienes ...
val authToken: String? = null, // <- agregado 62: guarda el access token del 200
val isSuccess: Boolean = false
)
Archivo: | ui/login/LoginViewNodel.kt — en onsuccess :
KOTLIN Copiar
sonSuccess { response ->
// pntes: it.copy(isLoading = false, isSuccess = true)
// Bhora: ademas guarda el token para Llevarlo a Home (memoria; DataStore va en 03)
_uistate.update {
it.copy(isLoading = false, isSuccess = true, authToken = response.access_token)
r
z
Archivo: ui/login/Loginscreen.kt — el callback ahora lleva el token:
KOTLIN Copiar
// antes: onLoginSuccess: () -> Unit
// Bhora: onLoginSuccess: (token: String) -> Unit
@composable
fun LoginScreen(
ViewModel: LoginViewHodel = viewModel(),
onLoginSuccess: (token: String) -> Unit = {}
VEY
@composable
fun Logincontent (
state: LoginUistate,
// ... 10 que ya tienes ...
onLoginSuccess: (token: String) -> Unit = {}
re
LaunchedEffect (state.isSuccess, state.authToken) ¢
val token = state.authToken
if (state.isSuccess @& !token.isNullOrBlank()) onLoginSuccess(token)
r
// ... resto igual ...
z
## Paso 3 — Home: estado + ViewModel
covico Copiar
ui/home/
Honevistate. kt // data class inmutable
HomeViewModel.kt // class : ViewModel, decodifica el token
HomeScreen. kt // stateful + content stateless + preview sin ViewModel
Archivo: | ui/home/HomeUistate KE
KOTLIN Copiar
package com. rojas. syncpass.ui.home
import com.rojas.syncpass.core. jwt.SessionUser
// data class inmutable = una sola fuente de verdad para 1a Home (ver @1: inmutabilidad para UDF)
data class HomeUistate(
val user: SessionUser? = null,
val decodeError: String? = null
)
Archivo: |ui/home/HomeViewModel.kt — aqui viven DOS clases juntas (mismo archivo, mismo package):

1. HomeViewModel (el duefio del estado) y 2) HomeViewModelFactory (su receta de construcci6n, al final del
archivo). Van juntas porque la factory existe solo para este ViewModel; separarla en otro archivo seria
ruido. Alternativa valida: ui/7home/HoneViewNodelFactory.kt aparte si el equipo prefiere un archivo por
clase — el codigo es idéntico, solo cambia el archivo.

KOTLIN Copiar
package com. rojas. syncpass.ui.home
import androidx. lifecycle. ViewModeL
import androidx.ifecycle.ViewModelProvider // <- import agregado para la Factory
import com.rojas.syncpass.core. jwt. JutDecoder
import kotlinx.coroutines.flow.MutableStateF Low
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateF low
import kotlinx.coroutines.flow.update
// class + ViewModel con parénetro token: una instancia por Home, sobrevive a rotacién
// Es class (no object) porque cada login tiene un token distinto; un object filtraria usuarios.
class HomeViewNodel(accessToken: String) : ViewModel() {
// Backing property igual que en login: privada mutable, plblica solo lectura
private val _uiState = MutableStateF low(HomeUistate())
val uiState: StateFlow<Homelistate> = _uistate.asStateFlow()
init {
// Se decodifica una vez al crear. Sin corrutina: es CPU local, no red
JutDecoder . decode(accessToken)
onSuccess { user -> uiState.update { it.copy(user = user) } }
onFailure { _uiState.update { it.copy(decodeError = "Sesion invalida. Vuelve a ingresar."
r
z
z
// ~--~ Va en el MISMO archivo HomeViewModel.kt, debajo del ViewModel (no en HomeScreen.kt,
// no en NainActivity): la factory se define donde vive lo que construye. Quien la USA es
// HomeScreen.kt con viewModel(factory = HomeViewModelFactory(accessToken)) (ver Paso 4)
// class : ViewModelProvider .Factory porque DEBE guardar el token y crear ViewModels
// No es object: cada Home tiene su token. No es data class: no se compara, solo construye.
class HomeViewModelFactory(private val accessToken: String) : ViewYodelProvider.Factory {
@Suppress("UNCHECKED CAST") // seguro: esta factory solo se usa con HomeViewModel
override fun <T : View“odel> create(modelClass: Class<T>): T {
return HomeViewModel(accessToken) as T // aqui St usamos el constructor con parametro
r
z
Correccién aplicada (crash real en clase): HomeScreen usaba viewNodel() sin factory para un
HomeViewModel(accessToken) con pardmetro. El factory por defecto solo crea ViewModels sin argumentos, asi
que al entrar a Home Ia app cerraba ( cannot create an instance of class HomeViewNodel ). Si ves ese error
en Logcat, siempre es factory faltante ante ViewModel con parémetros.
Por qué hace falta un Factory (explicaci6n para estudiantes)
El problema: tti no creas el ViewModel con HoneViewModel(token) a mano (eso romperia el scope que
sobrevive a rotaci6n). Lo crea el sistema cuando llamas viewsode1() . Pero el sistema solo sabe hacer
HomeViewNodel() sin argumentos (como con LoginViewModel , que tiene default o ningun parametro). Si tu
ViewModel exige un parametro obligatorio ( accessToken ), el sistema no sabe qué pasarle y crashea.
La soluci6n — Factory = ‘receta de construccién'’: le entregas al sistema un objeto que si sabe construirlo.
Es el patron Factory clasico: en vez de decir cémo con new , entregas quién sabe hacerlo:
Y en la pantalla ( ui/nome/HomeScreen.kt , NO en el archivo del ViewModel) se lo pasas al sistema:
KOTLIN Copiar
val viewModel: HomeViewModel = viewModel(factory = HomeViewMode Factory (accessToken) )
Cémo funciona por dentro, paso a paso:

1. Primera vez que se dibuja HomeScreen , viewModel(factory) pregunta al ViewNodelStore : 'Zya hay un
HomeViewModel?' No hay — llama a factory. create (HomeViewModel: :elass.java) — nace con tu token ~
se guarda en el store.

2. Rotas el teléfono: la Activity se destruye, pero el store se conserva — la nueva pantalla pide

Viewtodel(factory) — ya existe — reutiliza el mismo, la factory no se usa de nuevo.

3. Haces logout y el token cambia: como la factory es distinta, conviene usar viewModel(factory, key =

accessToken) para que cada sesién tenga su instancia y no se reutilice el usuario anterior.
Regla para decidir siempre: ctu ViewModel tiene algtin parémetro sin default (token, id, repository sin
default)? + necesita Factory. {No tiene parametros 0 todos tienen default (como LoginViewModet )? +
Viewtode1() solo basta.
## Paso 4 — Home: pantalla reutilizando autncara
Archivo: | ui/home/HomeScreen.. KE
KOTLIN Copiar
package com. rojas. syncpass.ui.home
import androidx.compose. foundation. layout Arrangement
import androidx. compose. foundation. Layout column
import androidx.compose. foundation. layout. filtMaxSize
import androidx. compose. foundation. Layout. filiMaxWidth
import androidx. compose. foundation. layout .padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose. runtime .Composable
import androidx.compose.runtime.collectAsstate
import androidx.compose.runtime.getValue
import androidx.compose.ui.ALignment
import androidx.compose.ui.Modifier
import androidx.compose.ui tooling. preview. Preview
import androidx.compose.ui.unit.dp
import com.rojas.syncpass.core. jwt.SessionUser
import com.rojas.syncpass.ui.components.Authcard
import com.rojas.syncpass.ui.theme.SyncPassTheme
import java. text .SimpleDateFormat
import java.util.Date
import java.util.Locale
// Stateful: pide el ViewHodel CON su factory (1leva el token). Sin factory crashea al entrar
// Ver HomeViewModelFactory en Paso 3 y nota de la correccion
@composable
fun HomeScreen(accessToken: String, onLogout: () -> Unit = {}) {
val viewModel: HomeViewModel = androidx. Lifecycle. viewmodel. compose. viewodel(
factory = HomeViewYodelFactory(accessToken)
)
val state by viewYodel.uiState.collectAsstate()
HomeContent (state = state, onLogout = onLogout)
z
// Stateless: dibuja segin HomeUistate. Es lo que usa el preview con datos ficticios
@composable
fun HomeContent (state: HomeUiState, onLogout: () -> Unit = {}) {
cotumn(
modifier = Modifier.fillMaxSize().padding(16.dp),
verticalarrangement = Arrangement .Center,
horizontalAlignment = Alignment .centerHorizontally
dt
authCard(title = "Bienvenido") {
// Todo esto es el children (ColumnScope) del Card, igual que en login
val user = state.user
if (user != null) {
// Text con username + id: lo que el JWT dice que eres.
Text("Usuario: S{user.username}", style = MaterialTheme. typography. tit leMedium)
Text ("ID (sub): S{user.sub}", style = NaterialTheme. typography .bodyMedium)
// roles: lista del claim. En MVP como texto; luego como chips/filtros
Text (
"Roles: ${user.roles.joinToString()}",
style = NaterialThene. typography. bodyMedium
)
Text("Emisor: S{user.iss}", style = NaterialTheme. typography. bodySmall)
// iat/exp vienen en epoch-segundos: se formatean a fecha legible solo para mostrar
Text ("Emitido: ${formatEpoch(user.iat)}", style = MaterialTheme. typography .bodySmall)
Text ("Expira: ${formatEpoch(user.exp)}", style = MaterialTheme. typography. bodySmal1)
if (user.isExpired) {
Text ("Sesion expirada, vuelve a ingresar.", color = MaterialTheme.colorSchene. erro
+
} else {
Text(state.decodeError ?: "Cargando sesion...")
+
Button(onClick = onLogout, modifier = Modifier.fillMaxwidth()) {
Text ("Cerrar sesién")
+
+
r
z
// Helper solo de presentacién: epoch-segundos -> fecha local. No es légica de negocio
private fun formatEpoch(epochSeconds: Long): String {
Af (epochSeconds <= 9) return "="
val fmt = SimpleDateFormat("dd-MM-yyyy HH:mn", Locale. getDefault())
return fmt. format (Date(epochSeconds * 1000))
z
// Preview SIN token real ni ViewModel: SessionUser ficticio directo (caso §5.1).
@Preview(showBackground = true)
@composable
private fun HomeContentPreview() ¢
SyncPassThene {
HomeContent (
state = Homevistate(
user = SessionUser(
username = "claudiodcv",
roles = ListOf("superadmin"),
iss = "https: //172-233-45-71. ip. Linodeusercontent..com",
sub = "4",
iat = 1791481004,
exp = 1791484604
)
)
)
r
z
## Paso 5 — Navegacion minima en mainactivity (sin libreria)
Para el MVP no agregamos Navigation-Compose: dos rutas en memoria.
KOTLIN Copiar
// Mainactivity. kt
import androidx. compose. runtime.getValue
import androidx.compose.runtine.mutableStateot
import androidx.compose. runtime. saveable. remenberSaveable
import androidx.compose.runtime.setValue
import com.rojas.syncpass.ui.home.HomeScreen
import com.rojas.syncpass.ui. login. LoginScreen
class MainActivity : ComponentActivity() {
override fun onCreate(savedinstanceState: Bundle?) {
setContent {
syncPassTheme {
// rememberSaveable = sobrevive a rotacién (detalle abajo). Tipo explicito String?
// para que el delegado infiera bien (sin esto: TypeVariable/Any)
var token: String? by rememberSaveable { mutableStateOf<String?>(null) }
// Copia a val local: el smart cast Sf funciona en locales, NO en delegadas
// Por eso NO se usa ‘token!!': se usa currentToken ya acotado a String
val currentToken: String? = token
if (currentToken == null) {
LoginScreen(onLoginSuccess = { t -> token = t })
} else {
HomeScreen(accessToken = currentToken, onLogout = { token = null })
+
+
+
r
z
Errores que evita esta forma (Ios que salieron en clase):
1. Property delegate must have getValue/setValue: faltaban import getValue y import SetValue. by los
exige ((getVatue para leer, setVatue extra para var ). Las 4 lineas de imports de arriba son obligatorias.
2. Smart cast impossible / type mismatch Any vs String: token. es propiedad delegada, el compilador no
puede acotarla con i# (token == nut1) ni inferir su tipo solo ((var token by ... sin tipo da TypeVariable/
Any). Solucién doble: tipo explicito ‘String? en la declaracién + copia a vat currentToken local, que si
admite smart cast y llega al tse como String no-nulo sin 11.
Cémo recuerda el token de una vista a otra: token no vive en Login ni en Home, vive arriba de ambas, en el
setContent de MainActivity. Flujo: login OK  onLoginsuccess(t) escribe token = ¢ — el estado cambia >
Compose recompone el setContent — ahora currentToken != null — se dibuja HomeScreen(token) en vez
de Loginsereen . Logout hace ‘token = nutty se vuelve al login. Es navegacién por estado: no hay libreria,
solo un if sobre un estado recordado. remenberSaveable ademds lo conserva ante rotaci6n (lo guarda en el
SavedState de la Activity); ante muerte de proceso el Bundle solo conserva tipos simples (String si) y ante cierre
total se pierde (la persistencia real con DataStore va en el 03).
Cuando haya 3+ destinos (eventos, QR, encuestas) migrar a navigation-compose . Para login~home el if es
suficiente y evita una dependencia.
## Paso 6 — Probar

1. Login con juan perez / Password123 — debe navegar a Home y mostrar username, roles, Sub, iss,
fechas de |iat/exp .

2. Compara con el payload que pegaste: mismo username , roles=[superadmin] , exp-iat=3600 .

3. Token roto (pega abe.def en preview/fake): debe mostrar Sesién invalida .

4. Expirado: si isexpired es true, muestra aviso y pide re-login (el control real lo hard el backend con 401).

5. Rotacién en Home: los datos siguen (viven en HoneViewModel , no en remember ).

6. Claro/oscuro: Authcard ya lo hereda, verifica ambos.

## Checklist 02

‘+ (wtDecoder decodifica el “access token’ real del login sin crash con token roto.

+ Home muestra username, roles, sub, iss, iat/exp formateados desde el JWT, sin request extra.

+ LogincontentPreview y HomeContentPreview usan solo datos ficticios, sin LoginViewMode1() construido
en preview.

* _ Navegacién login-home y logout funcionan; rotacion no pierde sesién en memoria.

+ _ Ningun secreto nuevo en duro; el token vive en memoria (persistencia segura va en 03).

## Nota — Cerrar sesion: qué hace hoy y qué falta
Hoy el logout si funciona para el MVP, no es un botén muerto. Cadena completa:
1, HomeContent tiene Button(onclick = onLogout) — llama el onLogout que recibié por pardmetro.
2. HomeScreen lo reenvia tal cual ( HomeContent (state, onLogout) ), sin légica propia.
3. MainActivity lo definid como onLegout = { token = null } — borra el token en memoria > Compose
recompone el ‘setContent — currentToken == null — vuelve a (LoginScreen .
Pruébalo: presiona "Cerrar sesién" y debes volver al login; rota antes y después, igual funciona. Lo que falta
{y por eso parece "a medias") es el logout real con persistencia, que va en el @3_session.md : borrar el
access token guardado en DataStore, cancelar sincronizaciones pendientes y, si el backend tiene endpoint
de logout/invalidacién, llamarlo. Con solo memoria, al matar la app la sesi6n ya se pierde sola; con
DataStore habra que borrarla explicito.
Pasos siguientes (hacia el offline-first del caso §3.4)
## 03 — Sesi6n persistente (DataStore)
Hoy el token vive en renemberSaveable : sobrevive a rotacién pero muere con la app. El 03 guarda el
access_token en DataStore (clave-valor asincrono, reemplazo moderno de SharedPreferences): auto-login
al abrir, logout que borra de verdad, y control de exp (si el token expiré 0 el backend responde 401, se
vuelve al login solo).
## 04 — Room: Ia base local (qué es y qué hara)
Qué es Room: capa de persistencia local sobre SQLite. No escribes SQL a mano para lo tipico: defines
@Entity (tablas), @Dao (consultas) y @Database (la base). Es el "modo offline-first" que exige el caso §2.4/
§3.4: la app debe funcionar al 100% sin sefial en las unidades vecinales y sincronizar después.
Qué guardara (del caso §3.2):

Entity Qué es en simple Clave para syne

Proyecto Ficha del proyecto comunitario (titulo, area, unidad vecinal, id servidor + |updatedAt

fechas, estado)
Evento Taller/actividad (proyecto asociado, fecha/hora, cupos, recinto, id _+ descarga periédica del
coordenadas) backend
Asistencia Cada marcacién QR (evento, asistente, timestamp, validacién) is synced: Boolean +
timestamp

Encuesta Valoracién 1-5 + utilidad + comentario + fecha de envio is synced: Boolean
Cémo funcionara: en terreno todo se escribe a Room (lectura QR —~ Asistencia(is synced=fatse) ). Al
recuperar sefial, un worker sube por lotes ( batch sync ) lo no sincronizado via Retrofit, marca

is synced=true con sus timestamps , y descarga catalogo nuevo (sincronizaci6n bidireccional del caso §3.4).

El login/Home de este 02 no cambia: solo gana que la Home mostrara pendientes de sincronizacién y la
sesién vendrd de DataStore en vez de memoria.
Contrato: does/api.md . Contexto: docs/easo.md. Base UI: docs/01_1ogin.md .
