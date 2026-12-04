# SyncPass Móvil

Aplicación Android nativa en Kotlin para la gestión de proyectos de vinculación con el medio, inscripción de beneficiarios, acreditación de asistencia mediante QR y validación de presencia por GPS.

> **Estado del entregable:** MVP `1.11.0` con Login MVVM, backend compartido con la web, fallback a Room, notificaciones locales de sincronización y web React en `../../web`.
> **Versión actual:** app Android `1.11.0` (`versionCode 9`) · web `1.10.0` · repositorio/documentación `1.10.4` · ramas `main`/`develop` · último tag `v1.10.4`; el tag y AAB de `1.11.0` están pendientes (P-17).

---

## 1. Índice de documentación

### 1.1 Documentos de la entrega

| Documento | Contenido |
| --- | --- |
| [REGISTRO.md](REGISTRO.md) | **Registro de trabajo:** sesiones, cambios, verificación y pendientes. |
| [ARQUITECTURA.md](ARQUITECTURA.md) | Modelo C4 (C1, C2, C3), offline-first, seguridad y datos. |
| [ALCANCE.md](ALCANCE.md) | Alcance del MVP, RF/RNF, casos de uso y estado frente a la rúbrica. |
| [REQUISITOS.md](REQUISITOS.md) | Requerimientos funcionales/no funcionales, reglas y criterios de aceptación. |
| [TECNOLOGIAS.md](TECNOLOGIAS.md) | Stack, versiones, APIs nativas y justificación técnica. |
| [METODOLOGIA.md](METODOLOGIA.md) | Forma de trabajo, Definition of Done, testing y uso de IA. |
| [CAMBIOS.md](CAMBIOS.md) | Resumen de versiones y compatibilidad. |
| [MAP.md](MAP.md) | **Mapa del proyecto:** archivo, responsabilidad y cuándo tocarlo. |
| [users.md](users.md) | Usuarios, dataset local de respaldo y login Cognito. |

### 1.2 Diseño y material compartido

| Documento | Contenido |
| --- | --- |
| [MOCKUPS.md](../../mockups/MOCKUPS.md) | Wireframes y trazabilidad visual. |
| [mockups/index.html](../../mockups/index.html) | Presentación interactiva **22 pantallas Android + 11 Web**. |
| [Guías del curso](../../docs/guias/README.md) | Transcripciones y estado de actividades de las guías. |
| [PROBLEMATICA.md](../../docs/comun/PROBLEMATICA.md) | Contexto y problema compartido con la web. |
| [RUBRICA_EVA3.md](../../docs/comun/RUBRICA_EVA3.md) | Rúbrica de la Prueba 3. |
| [USO_IA.md](../../docs/comun/USO_IA.md) | Uso controlado de IA y auditoría documental. |
| [Credenciales](../../docs/comun/README.md#credenciales) | Cuentas Cognito entregadas por canal privado (no versionadas). |

### 1.3 Archivo histórico

Documentos conservados por trazabilidad, no necesarios para la entrega:

| Documento | Motivo |
| --- | --- |
| [AVANCES.md](archivo/AVANCES.md) | Bitácora antigua; reemplazada por `REGISTRO.md` y `CAMBIOS.md`. |
| [DEMO_AUTOMATICA.md](archivo/DEMO_AUTOMATICA.md) | Guía opcional de grabación del video. |
| [GITFLOW.md](archivo/GITFLOW.md) | Flujo anterior; el vigente es `../../../docs/GITFLOW.md`. |

---

## 2. Inicio rápido

### Requisitos

- Android Studio con JDK 17 o superior (el proyecto compila con JDK 27).
- Android SDK con `compileSdk 37`.
- Dispositivo o emulador con Android 7.0 (API 24) o superior.
- GPS y cámara para probar los flujos de asistencia.

### Compilar

```bash
./gradlew :app:assembleDebug
```

APK generado en `app/build/outputs/apk/debug/app-debug.apk`.

### Generar el AAB firmado

Configurar `keystore.properties` a partir de `keystore.properties.example` y ejecutar:

```bash
./gradlew :app:bundleRelease
jarsigner -verify app/build/outputs/bundle/release/app-release.aab
```

AAB generado en `app/build/outputs/bundle/release/app-release.aab`. El keystore
real no se versiona.

### Ver los mockups

Abrir en el navegador:

```bash
xdg-open ../../mockups/index.html
```

El archivo incluye un toggle **Android / Web** y los QR se generan en el navegador.

### Pruebas y cobertura

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:jacocoDebugUnitTestReport
```

Reporte HTML: `app/build/reports/jacoco/jacocoDebugUnitTestReport/html/index.html`.
Estado actual: **78 pruebas**, 0 fallos; 82,4% instrucciones y 94,0% líneas en
el perímetro de dominio medido.

---

## 3. Modo local/demo

La app consume la API Spring Boot compartida con la web. Si `API_BASE_URL` está
configurada pero el health no responde, o si no hay backend configurado:

1. Siembra datos ficticios en Room la primera vez que arranca.
2. Mantiene el login Cognito y asocia el correo a un perfil local de respaldo.
3. Ejecuta altas, bajas, modificaciones, inscripciones, QR, asistencia, encuestas e informes contra la base local.
4. Envía asistencias y encuestas a la API Spring Boot (`API_BASE_URL`) y conserva la cola `pending_action` para reintentos offline.

> El login **no muestra accesos directos**; los perfiles `@syncpass.cl` son solo
> el dataset local de respaldo. Ver [users.md](users.md).

---

## 4. Demostración sugerida (5–8 minutos)

1. **Login con Cognito**: entrar con una cuenta del rol que se quiera mostrar.
2. **Crear o editar un evento** eligiendo región, comuna y radio (20/40/60/80/100 m). No se piden coordenadas ni ubicación actual.
3. **Configurar la ubicación GPS** del evento desde su tarjeta: **“Usar mi ubicación actual”** o pegar un enlace de Google Maps. Es opcional.
4. **Login con Cognito Beneficiario**, inscribirse al evento y abrir el **pase QR**.
5. **Login con Cognito Voluntario**, abrir el escáner del evento con GPS.
6. Mostrar el estado **“Ubicación validada”** con distancia y precisión.
7. Escanear el QR del beneficiario: la asistencia queda registrada.
8. Si el evento tiene coordenadas y el teléfono está fuera del radio, el registro se **bloquea** con el mensaje de distancia.
9. Volver al panel Docente y mostrar **Informes** actualizados.
10. Mostrar el botón **Sincronizar ahora** y el aviso de modo local.

> Para una demo sin permisos de GPS se puede usar el evento **“Taller de Smartphone Básico”**, que no tiene coordenadas y registra la asistencia como `SIN_VALIDACION`. El evento **“Trámites Digitales en Línea”** conserva coordenadas del seed y radio de 100 m para demostrar el bloqueo/validación GPS. Los eventos nuevos se crean sin coordenadas y pueden georreferenciarse después desde su tarjeta.

---

## 5. Funcionalidades implementadas

- Autenticación con AWS Cognito y sesión persistente.
- Fallback a Room cuando el backend no responde.
- Perfiles demo con formato **Rol - Nombre Apellido** y correos corporativos `@syncpass.cl`.
- Saludo personalizado con el nombre del perfil en los cuatro paneles.
- Modo oscuro con selector **Automático / Claro / Oscuro**, persistente entre sesiones.
- El tema claro/oscuro se comparte visualmente con la web (`web/docs/DISENO.md`) y los mockups.
- Gestión de usuarios y roles (administrador), con visibilidad global solo para el administrador.
- CRUD de proyectos y eventos (docente), con responsables docentes/voluntarios, historial de asignaciones, región, comuna, radio cerrado y validación del período del proyecto.
- Aislamiento por docente: cada docente ve solo sus proyectos y eventos; cada voluntario, solo sus eventos asignados.
- Generación y lectura de códigos QR de asistencia: el beneficiario obtiene su pase al inscribirse y el voluntario lo escanea para acreditar.
- Validación GPS con radio de 20/40/60/80/100 m, tolerancia por precisión y bloqueo fuera de rango.
- Configuración del punto GPS del evento desde su tarjeta: ubicación actual o enlace de Google Maps, con aviso de precisión y opción de quitar. No se exige al crear.
- Inscripción/cancelación de beneficiarios y encuesta de satisfacción.
- Métricas e informes por evento y proyecto, con desglose de inscritos/asistencias/encuestas por evento en el resumen del docente.
- Resumen docente con bloques diferenciados por color: próximo evento, proyectos activos y detalle por evento.
- Dataset con eventos pasados de métricas contrastantes (muy buenas y muy malas) y futuros solo programados, para análisis y toma de decisiones.
- Proyecto compartido por dos docentes (`104`) para probar responsables múltiples y visibilidad compartida.
- Grabación automática de la demo en MP4 vertical de ~90 s, por segmentos y sin mostrar el login.
- Persistencia offline con Room y cola explícita de sincronización.
- Notificaciones locales de sincronización pendiente, completada o con error (Android 13+ pide permiso).
- Inyección de dependencias con **Hilt**: Room, OkHttp y el repositorio se construyen en módulos y se inyectan en los ViewModels.
- Repositorio como interfaz (`domain/repository`) con implementación inyectable, lo que permite pruebas con dobles.
- **Flow** en Room para proyectos, eventos, inscripciones e inscritos: la UI se actualiza sola al cambiar la caché.
- **Retrofit** (`SupabaseApi`) y una capa `SupabaseDataSource` separada del repositorio.
- Prueba de ViewModel con repositorio falso (`AdminViewModelTest`).
- Sincronización manual desde un icono compacto con contador de pendientes y automática con WorkManager.
- Pruebas unitarias y reporte JaCoCo.

## 6. Limitaciones conocidas

- **Supabase** tiene proyecto y esquema documentado, pero este entorno no incluye
  credenciales de la base; para pruebas locales se usa el backend Spring Boot con
  H2 y datos ficticios.
- **API Spring Boot** implementada en [`../backend`](../backend). El
  despliegue en EC2 depende de la instancia y las variables de entorno; la app ya
  consume el contrato `/api/supabase/...`.
- La sincronización web↔móvil está verificada localmente con pruebas de
  integración; falta repetirla contra la instancia Supabase real.
- La cobertura JaCoCo se enfoca en lógica de dominio testeable en JVM; las
  pantallas Compose y `LocationProvider` requieren pruebas instrumentadas/manuales.
- **Web y mockups:** la web React está en [`../../web`](../../web) y los mockups
  compartidos en [`../../mockups`](../../mockups), fuera del proyecto Android.

El detalle y el plan de cierre están en [ALCANCE.md](ALCANCE.md) y [archivo/AVANCES.md](archivo/AVANCES.md).

---

## 7. Estructura del proyecto

```text
android/
├── app/src/main/java/cl/kcorp/syncpass/
│   ├── data/
│   │   ├── auth/         # Cognito, JWT y sesión
│   │   ├── local/        # Room: entidades, DAO, seed y mappers
│   │   ├── location/     # GPS y validador Haversine puro
│   │   ├── model/        # Modelos de dominio
│   │   ├── remote/       # API Spring, Supabase de respaldo y health check
│   │   ├── repository/   # Implementación inyectable del repositorio
│   │   └── sync/         # WorkManager y cola pendiente
│   ├── di/               # Módulos Hilt: Room, red y repositorio
│   ├── domain/
│   │   └── repository/   # Contrato SyncPassRepository
│   ├── ui/
│   │   ├── components/   # Componentes reutilizables
│   │   ├── dashboard/    # Contenedor por rol y sincronización
│   │   ├── login/        # Login Cognito
│   │   ├── panels/       # Paneles Admin/Docente/Voluntario/Beneficiario
│   │   ├── scanner/      # Cámara + ML Kit
│   │   └── theme/        # Tema Compose
│   ├── MainActivity.kt
│   └── SyncPassApplication.kt  # @HiltAndroidApp y seed inicial
├── app/src/test/         # Pruebas unitarias JVM
└── docs/                 # Documentación del proyecto
```

---

## 8. Autoría y contexto académico

Proyecto desarrollado para la asignatura de Desarrollo de Aplicaciones Móviles Nativas (Duoc UC), Evaluación 3. Los datos de demostración son ficticios y no contienen información personal real.
