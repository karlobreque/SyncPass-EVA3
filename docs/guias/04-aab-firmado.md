# Guía 04 · Firmar un AAB

> **Fuente:** `guias-androidkotlin/aab.png`.
> **Transcripción:** automática (PDF/OCR) para facilitar la lectura y la búsqueda.
> Puede contener errores de reconocimiento; el archivo original es la referencia.
> **Uso:** material de estudio de las guías de Android/Kotlin del curso.

---

Guia: generar un AAB firmado (Android App Bundle)

Video tutorial generado con Remotion: video-tutorial/out/app-signing-tutorial.mp4 (90 s, con glosario de

conceptos; proyecto y fuente en video-tutoriat/ ).

Para que un agente de IA ejecute la firma y pregunte los datos que falten sino es para ti: FIRMAR_CON_IA.md .
## Objetivo: generar app/buiid/outputs/bundle/release/app-release .aab , firmado con una clave de subida
(upload key), listo para subir a Google Play.

Importante

* Esta guia asume que /a app nunca se ha publicado. Si ya esta dada de alta en Google Play, debes usar el
upload key existente: generar uno nuevo puede bloquear las actualizaciones.

* Con Play App Signing, la clave que firmard los APK instalados por los usuarios la guarda Google. La clave de
esta guia solo firma el AAB que subes.

+ Haz una copia de seguridad de app/keystore/ y de las contrasefias. Si se pierden, Google no puede
cambiar el upload key de forma sencilla.

Requisitos

« JDK 17 0 superior ( java -version ). En este proyecto hay JDK 21.

* Android SDK con plataforma 37 y build-tools 37 instalados.

* Gradle Wrapper incluido (|./gradtew ).

‘* /keytool y jarsigner (incluidos en el JDK).

## Paso 1 — Crear el keystore de subida

Desde la raiz del proyecto:

BASH Copiar

mkdir -p app/keystore

export STORE PASS="$(openss1 rand -base64 24)"

export KEY_PASS="B(openss1 rand -base64 24)"

keytool -genkeypair -v \

-keystore app/keystore/upload-keystore. jks \

-storetype JKS \

-alias upload \

-keyalg RSA -keysize 2048 -validity 10000 \

-storepass "SSTORE PASS" -keypass "SKEY_PASS" \

-dname "CN=<redactado>, OU=AppFirmada, O=<redactado>, L=<redactado>, ST=<redactado>, C=CL, EMAILADDRES

Usa contrasefias largas y distintas: el formato 3ks se indica explicitamente porque el valor por defecto de

keytool es PKCS12, que no permite contrasefias distintas para el keystore y para la clave (avisa e ignora =

keypass ). El alias debe ser upload (el que se usa mas abajo).

Datos del titular: nombre en cw , ciudad/regién en L/ st, pais C=CL , correo en EMATLADDRESS y teléfono

en 010.2.5.4.26 (atributo X.500 telephoneNumber ). El + va escapado (\+) porque keytool lo usa como

separador de RDN; al listar el certificado se muestra entre comillas, pero el valor guardado es <telefono-redactado>.

## Paso 2 — Guardar las credenciales fuera del control de versiones
BASH Copiar
cat > app/keystore/upload-keystore.properties <<EOF
storeFile=keystore/upload-keystore. jks
storePassword=<redactado>
keyAlias=upload
keyPassword=<redactado>
EOF

Afiade a .gitignore (el .jks yel .properties nunca deben subirse):

GITIGNORE Copiar

/app/keystore/* .jks

/app/keystore/* .properties
La ruta storeFite es relativa al modulo app , por eso empieza con keystore/ .

## Paso 3 — Configurar la firma en app/buitd. grade. kts

Afiade el import de java-util.Properties y, dentro del bloque android , la lectura del archivo, el

signingConfigs y la referencia desde buildTypes. release :

KOTLIN Copiar

import java.util.Properties

android {

val keystorePropertiesFile = file("keystore/upload-keystore. properties")
val keystoreProperties = Properties()
if (keystorePropertiesFile.exists()) {
keystorePropertiesFile.inputStream().use { keystoreProperties.load(it) }
5)
signingContigs {
create("upload") {
storeFile = file(
keystoreProperties.getProperty("storeFile", "keystore/upload-keystore. jks")
)
storePassword = <redactado>"storePassword", “")
keyAlias = keystoreProperties.getProperty("keyAlias", "upload”)
keyPassword = <redactado>"keyPassword", "")
+
5)
buildtypes {
release {
signingContig = signingContigs.getByName("uptoad)
// ... el resto de 1a configuracion existente (optimization, etc.)
+
5)

a)

Los valores por defecto vacios permiten seguir compilando debug sin credenciales; el build de release

fallara con un mensaje de contrasefia incorrecta si falta el archivo de propiedades.

## Paso 4 — Generar el bundle firmado
BASH Copiar
-/gradlew bundleRelease

## Resultado esperado: BUILD SUCCESSFUL y el archivo app/buiild/outputs/bundle/release/app-release ab .

## Paso 5 — Verificar la firma
BASH Copiar
jarsigner -verify -verbose -certs app/build/outputs/bundle/release/app-release.aab
keytool -list -v -keystore app/keystore/upload-keystore. jks -alias upload
keytool -printcert -jarfile app/build/outputs/bundle/release/app-release.aab

jarsigner debe terminar con jar verified . Los avisos de cadena no validada y de firma sin timestamp

son normales en un certificado autofirmado de subida.

Para comparar el certificado, usa keytool -printcert -jarfile : jarsigner -verify confirma la firma pero

no imprime la huella SHA-256 del certificado en este JDK. Las lineas SHA256: de keytool -list (keystore)

yde keytool -printcert -jarfite (AAB) deben ser idénticas.

## Paso 6 — Subir a Google Play (cuando corresponda)

Consola de Google Play — Produccién — Crear versién — subir app-release.aab . En la primera subida se

activa Play App Signing; en las siguientes, Google exige que el certificado de subida sea el mismo.

## Paso 7 (opcional) — Probar en un teléfono Android

El .aab_no se instala directamente: es un formato para Google Play. Para probarlo en un dispositivo,

genera un APK universal desde el bundle:

BASH Copiar

curl -fsSL -o bundletool.jar \

https: //github.com/google/bundletool/releases/download/1.18.3/bundletool-all-1.18.3.jar

export STORE PASS="$(grep ‘AstorePassword=" app/keystore/upload-keystore.properties | cut -d= -f2-)"

export KEY_PASS="B(grep ‘AkeyPassword=<redactado> app/keystore/upload-keystore.properties | cut -d= -f2-)"

java -jar bundletool.jar build-apks \

--bundLe=app/bui 1d/outputs/bundle/release/app-release.aab \

--output=appfirmada.apks --mode=universal \

--ks=app/keystore/upload-keystore. jks \

--ks-pass=pass:"$STORE PASS" --ks-key-alias=upload --key-pass=pass:"SKEY_PASS"

unzip -o -j appfirmada.apks universal.apk -d app/outputs

adb install -r app/outputs/universal.apk
Si en el teléfono ya esta instalada la version debug , desinstdlala antes: tiene otra firma y Android rechazara
la actualizaciOn ( INSTALL_FATLED_UPDATE_INCOMPATIBLE ).

Para una prueba rapida sin firma de release también puedes instalar directamente app/build/outputs/apk/

debug/app-debug.apk .

Correcciones aplicadas durante la ejecucion

1, Paso 1 — keystore PKCS12: la primera ejecucion cre6 un keystore PKCS12 y keytool ignoré  -keypass
("Different store and key passwords not supported”). Correcci6n: afiadir |-storetype JKS al comando
keytool y regenerar el keystore junto con upload-keystore. properties . Repetido desde el paso 1.

2. Paso 5 — huella del certificado: jarsigner -verify valid6 la firma, pero no mostré la huella SHA-256
para comparar con el keystore. Correccién: usar keytool -printcert -jarfile <aab> y comparar esa
huella con la de keytool -list -v -keystore ... -alias upload . Repetido el paso 5.

3. Paso 1 — datos del titular: el primer certificado tenia los datos genéricos de la plantilla. Correcci6n:
regenerar el keystore con CN=<redactado>, L=<redactado>, ST=<redactado>, C=CL,
EMATLADDRESS=<correo-redactado> y teléfono en 01D.2.5.4.20 ; luego repetir el build del AAB y del APK
universal. El + del teléfono debe escaparse como \+ porque keytoot lo interpreta como separador.

## Resultado de esta ejecucion

+ AAB firmado: app/build/outputs/bundie/release/app-release.aab (~1,8 MB).

« Titular del certificado: (CN=<redactado>, OU=AppFirmada, O=<redactado>, L=<redactado>, ST=<redactado>,
C=CL, EMAILADDRESS=<redactado>, OID.2.5.4.20="<telefono-redactado>" .

* Verificacién: jar verified ; huella SHA-256 del AAB e igual a la del alias upload :

39: 7:47 :07:B9:BE:F7:B0:FA:A2:3E:A9:A2:36:72:A6:19:62:A7:6E:5F:C3:02:20:CA:EF:11:6E:9D:0A:03:64 .

+ Contrasefias generadas aleatoriamente y guardadas solo en app/keystore/upload-keystore. properties
(ignorado por Git).

‘* | ./gradlew assembleDebug sigue funcionando después de afiadir la firma de release.

+ APK universal generado y verificado: app/outputs/universal.apk (firmado con el mismo certificado
upload que el AAB; probado e iniciado correctamente en el emulador).

Agente: firmar una app Android y generar un AAB
Instrucci6n para un asistente de IA. Cépiala en tu agente (AGENTS.md , CLAUDE.md , etc.) 0 pégala en la
conversaci6n cuando quieras firmar una app. No inventes datos: si faltan, pregunta.

## Objetivo

Generar app/build/outputs/bund1e/release/app-release ab , firmado con una upload key, y dejar

constancia verificable de la firma. Opcionalmente generar un APK universal para probar en un dispositivo.

0. gEs para ti (perfil por defecto)?

Antes de ejecutar nada, pregunta una sola vez:

| cEste proyecto es para ti (<redactado> / AppFirmada) o es para otra persona/app?

Si responde que si

Usa estos valores sin volver a preguntar:

Variable Valor por defecto

nombre <redactado>

email <correo-redactado>

telefono (solo digitos, sin +) <telefono-redactado>

ciudad (L) Santiago

region ( ST) Santiago

pais (C) cL.

organizacion (0) <redactado>

unidad ( OU ) AppFirmada

applicationtd com.viajando.apptirmada

alias upload

keystore app/keystore/upload-keystore. jks
DN resultante: CN=<redactado>, OU=AppFirmada, 0=<redactado>, L=<redactado>, ST=<redactado>, C=CL,
EMAILADDRESS=<redactado>, OID.2.5.4.20="<telefono-redactado>"

Si responde que no, o hay duda

Entra en modo entrevista (seccién 1). No asumas ningun dato del perfil anterior.

1. Modo entrevista

Pregunta solo lo que haga falta. Puedes hacer todas las preguntas en un bloque, pero no continues hasta

tener respuestas.

Datos del titular del certificado

1. Nombre y apellido (va en cw ).

2. Correo electrénico ( EMATLADDRESS ).

3. Teléfono con cédigo de pais. Guardalo sin el + en la variable telefono (el + se afiade escapado en el
comando).

4. Ciudad (L ), regién/estado ( st) y pais (¢ , dos letras; por ejemplo cL ).

5. Organizacién (0) y unidad (ou ). Sino hay, usar el nombre para 0 y Desarrollo para OU, o permitir
omitirlos.

Datos de la app y de la clave

1. Nombre de la app y applicationid (Iéelo de app/build. grade. kts ; sino coincide con lo que dice el
usuario, confirma cual usar).

2. gLa app ya est publicada en Google Play?

* Si: no generes una clave nueva. Pide la ruta del keystore existente, el alias y las contrasefias. Mejor:
pide al usuario que coloque é! mismo app/keystore/upload-keystore. properties y tu solo léelo.
Detente si no estan: regenerar la clave romperia las actualizaciones.

+ No: genera una clave nueva.

3. Contrasefias aleatorias o proporcionadas por el usuario? Por defecto, aleatorias con openss1 rand -
base64 24.

4. Alias del keystore (por defecto upload ).

5. Ruta del keystore (por defecto app/keystore/upload-keystore. jks ).

6. Vigencia en dias (por defecto 1999 ) y algoritmo (por defecto RSA 2048).

7. Generar también APK universal para prueba? Por defecto, si.

Confirmaci6n obligatoria

Muestra un resumen y pide confirmacién explicita antes de tocar archivos:

Text Copiar

Titular CN=<redactado>, L=<redactado>, ST=<redactado>, C=<pais>

Contacto <email> / +<telefono>

‘App <applicationId>

Clave: <nueva | existente> en <keystore>, alias <alias>

salidas app-release.aab [+ universal. apk]

eContirmas? (si/no)

Si no confirma, no ejecutes nada.

2. Procedimiento automatico

Trabaja desde la raiz del proyecto Android. Usa siempre ./gradlew .

Paso A — Comprobar entorno
BASH Copiar
java -version
adb devices
1s app/build. gradle.kts

Si falta la plataforma del SDK indicada en compiteSdk , instdlala antes con sdkmanager 0 avisa al usuario.

Paso B — Generar el keystore (solo si es clave nueva)

BASH Copiar

mkdir -p app/keystore

export STORE PASS="$(openss1 rand -base64 24)" # 0 el valor dado por el usuario

export KEY_PASS="B(openss1 rand -base64 24)"

keytool -genkeypair -v \

-keystore "{{keystore}}" \

-storetype JKS \

-alias "{{alias}}" \

~keyalg RSA -keysize 2048 -validity {{validez}} \

-storepass "SSTORE PASS" -keypass "SKEY_PASS" \

-dname "CN=<redactado>, OU={{unidad}}, O=<redactado>, L=<redactado>, ST=<redactado>, C={{pais}}, E

Reglas:

‘* <storetype JKS es obligatorio si se quieren contrasefias distintas. Con PKCS12, keytool ignora -
keypass y avisa.

+ El + del teléfono se escribe como + ; si el usuario no da teléfono, omite todo el fragmento ,
01D.2.5.4.20=....

+ Nunca imprimas $STORE_PASS ni SKEY_PASS en la salida ni en logs.

Paso C — Credenciales y .gitignore
BASH Copiar
cat > app/keystore/upload-keystore.properties <<EOF
storeFile={{ruta_relativa_al_keystore desde_app}}
storePassword=<redactado>
keyAlias={{alias}}
keyPassword=<redactado>
EOF

Aseguirate de que .gitignore contenga:

GITIGNORE Copiar

/app/keystore/* .jks

/app/keystore/* .properties
La ruta storeFite es relativa al modulo app, por ejemplo keystore/upload-keystore. jks .

Paso D — Configurar Gradle

Afiade a app/build.gradle.kts :

KOTLIN Copiar

import java.util.Properties

android {

val keystorePropertiesFile = file("keystore/upload-keystore. properties")
val keystoreProperties = Properties()
if (keystorePropertiesFile.exists()) {
keystorePropertiesFile.inputStream().use { keystoreProperties.load(it) }
5)
signingContigs {
create("upload") {
storeFile = file(
keystoreProperties.getProperty("storeFile", "keystore/upload-keystore. jks")
)
storePassword = <redactado>"storePassword", “")
keyAlias = keystoreProperties.getProperty("keyAlias", "upload”)
keyPassword = <redactado>"keyPassword", "")
+
5)
buildtypes {
release {
signingContig = signingContigs.getByName("uptoad)
// conservar optimization / minify existentes
+
5)

a)

No reemplaces la configuracién existente: solo afiade lo nuevo.

Paso E — Build y verificaci6n
BASH Copiar
-/gradlew bundleRelease
jarsigner -verify -verbose -certs app/build/outputs/bundle/release/app-release.aab
keytool -list -v -keystore "{{keystore}}" -alias "{{alias}}" \

~storepass "SSTORE PASS"

keytool -printcert -jarfile app/build/outputs/bundle/release/app-release.aab
Comprueba:

1, BUILD SUCCESSFUL .

2. jar verified .

3. Que las lineas sHA256: del keystore y del AAB sean idénticas. jarsigner no imprime la huella: usa
keytool -printcert -jarfile para eso.

Paso F — APK universal (si se pidi6)

BASH Copiar

java -jar bundletool.jar build-apks \

--bundLe=app/bui 1d/outputs/bundle/release/app-release.aab \

--output=appfirmada.apks --mode=universal \

--ks="{{keystore}}" \

~-ks-pass=pass:"$STORE_PASS" \

--ks-key-alias="{{alias}}" \

~-key-pass=pass: "SKEY_PASS”

unzip -o -j appfirmada.apks universal.apk -d app/outputs

adb install -r app/outputs/universal.apk
Sino esta bundietoot.jar , descargalo de https://github.com/google/bundletool/releases (se us6 1.18.3).
Paso G — No romper el debug

BASH Copiar

-/gradlew assembleDebug
Paso H — Actualizar documentacién
Si el titular cambio respecto al perfil por defecto, actualiza GUTA FIRMADO_AAB.md con los nuevos datos del
certificado y la nueva huella. No dejes datos personales en una app de otra persona.

3. Reglas de seguridad (no negociables)

1, Nunca muestres contrasefias en la respuesta, en echo , en --info ni en capturas. Solo guardalas en
app/keystore/upload-keystore. properties .

2. Sila app ya esta publicada, exige el keystore existente. No generes uno nuevo aunque el usuario insista
sin entender el riesgo; explica que bloquearia las actualizaciones.

3. Haz una copia de seguridad de app/keystore/ y recuérdalo al usuario.

4. Verifica que los secretos estén en | .gitignore antes de terminar.

5. Usa ./gradiew , no un Gradle global.

6. Siel titular no es el usuario duefio del proyecto, pregunta; no reutilices el perfil por defecto "por

®& saas Inicio Misavisos Publicaciones _Archivos », nunca las contrasefias.
4. Fallos conocidos y correcci6n
Sintoma Correcci6n
Different store and key passwords not Anadir -storetype JKS y regenerar.
supported
jarsigner no muestra SHA-256 Usar keytool -printcert -jarfile <aab>.
INSTALL_FATLED_UPDATE_INCOMPATIBLE Desinstalar la versién con otra firma antes de instalar.
compileSdk no instalado Instalar la plataforma con sdkmanager
“platforms; android-xX" .

configuration cache viejo Gradle lo invalida al cambiar build.gradle.kts 0 el
-properties .

El AAB no se instala en el movil Es normal: convertirlo con bundletool --
mode=universal .

5. Salida esperada del agente

Al terminar, responde con algo como:

Text Copiar

Firmado Ml

- AAB: app/build/outputs/bundle/release/app-release .aab

- Universal APK: app/outputs/universal.apk (si aplica)

- Titular: CN=<redactado>, L=<redactado>, ST=<redactado>, C=..., EMATLADDRESS=..

~ SHA-256:

- Verificacion: jar verified + huellas coincidentes

~ Debug: BUILD SUCCESSFUL

- Secretos: en app/keystore/ y excluidos por .gitignore

Recordatorio: guarda una copia del keystore y las contrasenas

---

> **Redacción:** se ocultaron correo, teléfono, nombre del titular, contraseñas y huellas del ejemplo original.

