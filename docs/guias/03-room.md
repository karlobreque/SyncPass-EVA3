# Guía 03 · Android Kotlin y Room

> **Fuente:** `guias-androidkotlin/androidkotlin-room.png`.
> **Transcripción:** automática (PDF/OCR) para facilitar la lectura y la búsqueda.
> Puede contener errores de reconocimiento; el archivo original es la referencia.
> **Uso:** material de estudio de las guías de Android/Kotlin del curso.

---

INITIAL.md — Configuraci6n inicial Room + MVVM (TodoList)
Alcance: solo configuracién inicial. No se implements cédigo de negocio (sin Entity, DAO, Database, Repository,
ViewModel ni pantalla).
Proyecto base: Empty Activity en Kotlin + Compose, paquete com.rojas. room . Objetivo pedido: ejemplo
simple de TodoList con Room, arquitectura MVVM y capas DTO + DAO, en Android 37 (API 37).
1. Estado de partida (antes de tocar nada)

‘© app/build.gradle.kts : conpileSdk = release(36) + minorApiLevel 1, targetSdk = 36, minSdk = 27,, sin
Room, sin KSP aplicado.

* (gradle/Libs. versions. tomt : sin entradas de Room nide lifecyele-viewnodel-compose / | lifecycte-
Tuntime-compose .

+ Elalias del plugin KSP ( com.google.devtools.ksp ) ya existia declarado en el catdlogo, pero no estaba
aplicado en el médulo ‘app .

2. Cambios realizados (qué, d6nde, antes > después, por qué)
2.1 app/build. gradte.kts:7-9 — compilesdk 36.1 > 37
Antes:
KOTLIN Copiar
compileSdk {
version = release(36) { minorApiLevel = 1 }
z
Después:

KOTLIN Copiar
®& saas_ Inicio Misavisos Publicaciones. Archivos 3) KA
Por qué: pediste dejar el proyecto en Android 37. compilesdk define contra qué version del SDK compila el
cédigo (APIs disponibles). Se alinea con targetSdk = 47 para no mezclar comportamientos. Requisito: tener

instalada la plataforma SDK 37 en el SDK Manager; si no esta, el Sync falla y hay que instalarla.
2.2 app/build.gradte.kts:11-44 — targetsdk 36 > 37
Antes: targetSdk = 36 . Después: targetSdk = 27. minsdk = 27 no se tocd.
Por qué se cambia: lo pediste (Android 37) y ademas conviene que | targetSdk acompafie a compilesdk .
targetSdk no es solo "numero": le dice al sistema "esta app ya conoce y acepta los cambios de
comportamiento de esa versi6n", por lo que el sistema deja de aplicar modos de compatibilidad viejos.
Por qué aparece el aviso del editor: El mensaje It looks like you just edited the targetSdk from 36 to
37... es una inspecci6n informativa estandar del IDE, no un error de compilacion. Aparece siempre que se
sube targetSdk porque subirlo puede activar nuevos comportamientos en tiempo de ejecucion (permisos,
notificaciones, trabajo en segundo plano, edge-to-edge, restricciones de APIs, etc.). El IDE te pide que
revises la documentacién de cambios de comportamiento y que uses el Android SDK Upgrade Assistant
antes de dar el cambio por bueno. Verlo es lo esperado; no significa que el cambio esté mal.
Qué se revis6:
+ El cambio fue intencional y esté documentado aqui (era requisito tuyo: Android 37).
+ No hay en el proyecto, a nivel de configuracién, APIs obsoletas evidentes que choquen con 37:
NainActivity , AndroidManifest.xml y dependencias Compose/Material3 se mantienen igual.

+ Lo que queda pendiente (no ejecutable desde este entorno, requiere el IDE con GUI): correr Android
Studio + Tools + Android SDK Upgrade Assistant , seleccionar el salto 36 ~ 37, aplicar sus
recomendaciones y probar en emulador/dispositivo API 37. No se pudo verificar la lista exacta de
cambios de comportamiento de API 37 desde aqui, asi que esa revision queda como paso obligatorio
antes de publicar.

Decisién: se mantiene targetSdk = 37 . Si en tu maquina el Upgrade Assistant reporta algo que te obligue a
un ajuste (permiso, windowSoftInputMode , backup rules, etc.), lo documentamos como enmienda a este
archivo.

2.3 app/build.gradle.kts:1-5 — se aplica el plugin KSP

Antes: solo android.application + kotlin.compose . Después: se suma alias (ibs plugins .ksp) .

Por qué: Room genera su implementacién mediante anotaciones (@entity, @Dao, @Database ). Ese codigo
lo genera roon-compiter via KSP. Sin aplicar el plugin, las dependencias Room quedan a medio instalar y el

@0a0_ nunca se implementa. El alias ya existia en el catalogo ( 1ibs. versions. tom1:29 ); solo faltaba aplicarlo

en sap.
2.4 gradle/libs.versions.toml:8-9 — nuevas versiones

‘+ room = "2.7.4" : version estable. Se partio de 2.6.4 , pero el build fallo en :app:kspDebugkot1in con

unexpected jvm Signature V (incompatibilidad del room-compiter 2.6.1 con este KSP); subir a 2.7.4 lo
corrigié y ‘assenbledebug compila. Fija una sola version para room-runtime , room-ktx y room-compiler
para que no se mezclen.

‘* | LifecycleVieumode compose = "2.44.0" : se iguala a |lifecycleRuntimeKtx = "2.41.0" para evitar mezclar
versiones de Lifecycle.

2.5 gradle/libs.versions.tom1:30-34 + app/build.gradle.kts:46-51 — dependencias Room + MVVM
Dependencia Para qué
androidx.room:room-runtime Motor Room / SQLite. Sin esto no hay base de datos.
( implementation )
androidx.room:room-ktx. Soporte Kotlin: suspend y Flow en el DAO. Es lo que permite
( implementation ) observar la lista de tareas reactivamente.
androidx.room:room-compiler ( ksp ,no Procesador de anotaciones. Genera el cédigo del DAO/DB. Va
implementation ) como |kSp(112)) porque solo se usa en compilacién, no se
empaqueta.
androidx. Lifecycle: lifecycte- Viewodel() en Compose. Es el puente View ~ ViewModel del
viewmode1l-compose ( implementation ) MVM.
androidx. Lifecycle: lifecycle-runtime- col lectAsstatewithLifecyele() . Observa el StateFlow del
compose ( implementation ) ViewModel respetando el ciclo de vida.
Por qué ksp(...) y no |implementation(...) para el compiler: si se pone como implementation , el artefacto
del compilador terminaria en el APK sin aportar nada en ejecucién. Como sp , solo acttia en tiempo de
compilaci6n.
Lo que NO se tocé y por qué:

‘* minsdk = 27 : se conserva para no reducir compatibilidad; Room y Lifecycle lo soportan.

‘* (namespace , applicationId , versioncode/Nane : identidad del proyecto, nada que ver con Room.

‘* |AndroidNanifest .xmt : Room local no necesita permisos (no es red ni almacenamiento externo). No se
agrega nada.

‘© (Compileoptions Java 44, buildFeatures. compose : se dejan como estaban.

3. Conceptos (DTO, DAO, MVVM) — resumen para el ejemplo TodoList

+ DTO (Data Transfer Object): objeto solo de datos que viaja entre capas. En este ejemplo sera la @entity
Task(id, titulo, hecho) : representa una fila de la tabla y circula DB ~ Repository > ViewModel — UI. No
tiene lgica SQL ni de pantalla.

+ DAO (Data Access Object): interfaz @bao con @Insert , @Update, @Delete y @Query . Es la Unica capa
que escribe SQL. Room la implementa por ti (via KSP). La UI nunca toca SQL; solo llama al DAO
indirectamente via Repository/ViewModel.

+ MVVM: Wodel = Room + Repository (datos); ViewModel = estado ( StateFlow<List<Task>> ) y eventos
( agregar/toggte/borrar ), sobrevive a rotacién; View = Compose que solo observa estado y emite
eventos.

4. Verificaci6n pendiente (hacer en tu maquina)

1. SDK Manager — instalar ‘Android SDK Platform 37 si falta.

2. ‘Syne Now en Android Studio.

3. Tools + Android SDK Upgrade Assistant — revisar salto 36 — 37.

4, Probar en emulador API 37: agregar / marcar / borrar tarea (cuando exista el cédigo), mas rotacién de
pantalla.
