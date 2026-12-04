# Alcance del proyecto

## 1. Objetivo del MVP

Entregar una aplicación Android nativa que permita gestionar el ciclo básico de una actividad comunitaria —proyecto, evento, inscripción, acreditación QR con validación GPS y encuesta— operando de forma local cuando no haya backend disponible. Las asistencias y encuestas se sincronizan al recuperar conexión; los CRUD guardados offline quedan en Room y su cola remota es deuda pendiente (P-16).

## 2. Alcance incluido

### 2.1 Módulos funcionales

| Módulo | Incluido en el MVP |
| --- | --- |
| Autenticación | Login Cognito, restauración de sesión y fallback local por alias cuando la API no responde. |
| Administración | Listado, alta, edición y baja de usuarios; catálogo de roles. |
| Proyectos | CRUD de proyectos con fechas, estado y responsable. |
| Eventos | CRUD de eventos, cupos, recinto, dirección, región, comuna, responsables docentes/voluntarios y radio GPS cerrado (20/40/60/80/100 m), validando que queden dentro del período del proyecto. Las coordenadas se configuran después del alta. |
| Responsables | Asignación múltiple de docentes y voluntarios a proyectos y eventos, con historial de altas y bajas. |
| Inscripciones | Inscripción, cancelación, reactivación y pase QR. |
| Acreditación | Escaneo QR con cámara, validación de evento e inscripción. |
| Validación GPS | Radio cerrado (20/40/60/80/100 m), tolerancia por precisión y bloqueo fuera de rango. |
| Encuestas | Calificación, utilidad y comentarios. |
| Informes | Asistencias, faltantes, porcentajes, encuestas, promedio y comentarios. |
| Offline-first | Room, cola `pending_action` para asistencias/encuestas, WorkManager y botón de sincronización; los CRUD offline quedan en Room (P-16). |
| Notificaciones locales | Aviso de sincronización pendiente, completada o con error desde WorkManager. |
| Modo local | Seed ficticio, Room y fallback automático; sin selector de perfiles en el login. |

### 2.2 Vistas incluidas

- Login institucional con Cognito (sin accesos directos).
- Dashboard por rol.
- Panel Administrador: usuarios y roles.
- Panel Docente: resumen, proyectos, eventos e informes.
- Panel Voluntario: eventos, inscritos y escáner GPS/QR.
- Panel Beneficiario: eventos, mis inscripciones, pase QR, encuesta y perfil.
- Diálogos de creación/edición y confirmación.

Ver wireframes y trazabilidad en [MOCKUPS.md](../../mockups/MOCKUPS.md).

## 3. Fuera de alcance

| Elemento | Motivo |
| --- | --- |
| API Spring Boot desplegada en EC2 | Implementada en `backend/`; el despliegue en EC2 depende de la instancia y las credenciales. |
| API Gateway | Opcional según la rúbrica; la web ya usa un gateway para el backend desplegado. |
| Notificaciones push/recordatorios | Las notificaciones locales de sincronización sí están implementadas; el push queda fuera del MVP. |
| Exportación PDF/CSV | Mejora posterior; hoy el informe es textual en pantalla. |
| Portal web administrativo | El alcance de la app Android es móvil. La web React/Vite comparte backend y Supabase en `../../web`; no forma parte del APK, pero sí del monorepositorio y de la entrega EVA3. |
| Integración con calendario o mapas externos | Mejora futura. |
| Firma digital o biometría | No requerida para acreditar presencia. |
| Datos reales de beneficiarios | Restricción académica: solo datos ficticios. |

## 4. Supuestos y restricciones

1. El dispositivo del voluntario tiene GPS y cámara funcionales.
2. El docente indica la ubicación con región y comuna; las coordenadas GPS son opcionales y se configuran después desde la tarjeta del evento, con la ubicación actual o un enlace de Google Maps.
3. Los eventos sin coordenadas se consideran válidos y registran `SIN_VALIDACION`.
4. La conectividad puede ser intermitente; la app no debe perder operaciones.
5. Supabase y las instancias EC2 pueden no estar disponibles durante la demo.
6. Los datos sembrados son ficticios y no representan personas reales.
7. La app usa Retrofit contra la API Spring Boot para sincronizar asistencias y encuestas; conserva PostgREST/Supabase como respaldo cuando está configurado.

## 5. Estado frente a la rúbrica

| Criterio de la rúbrica | Estado | Evidencia / observación |
| --- | --- | --- |
| Base de datos Supabase configurada y conectada | **Parcial / sin datos** | Esquema canónico y migración aditiva en `backend/src/main/resources/db/`; el entorno local usa H2. Evidencia 2026-12-03: Supabase tiene 11 tablas pero **0 filas** y **RLS desactivado**; además faltan `proyecto_responsable` y `evento_responsable` respecto del esquema del repo. Falta aplicar esquema/seed, cargar datos y habilitar RLS. |
| API REST Spring Boot en AWS EC2 | **Implementado / falta evidencia de health** | `backend/` con Spring Boot, seguridad Cognito y contrato `/api/supabase/...`. Instancia EC2 `i-075e326db78dd0985` y API Gateway verificados (responde `401` sin token; integraciones a `34.227.221.114:8080`). Evidencia 2026-12-03: proceso `cursos-0.1-SNAPSHOT.jar` (PID 2345, puerto 8080), nombre histórico del backend; el repo lo renombra a `syncpass-api`. Falta capturar `curl /api/health`. |
| Autenticación y roles con AWS Cognito | **Implementado** | Login, grupos `cognito:groups`, restauración de sesión y paneles por rol. |
| App 100% Kotlin | **Implementado** | Todo el código de la app está en Kotlin. |
| Al menos 2 APIs nativas de Android | **Implementado** | Cámara (CameraX + ML Kit) y geolocalización (LocationManager). WorkManager como API de background. |
| MVVM estricto | **Implementado** | ViewModels exponen `StateFlow`; `LoginScreen` observa `LoginUiState`/`LoginViewModel`; repositorios centralizan datos. |
| Login MVVM | **Implementado** | `AuthRepository`, `LoginUiState` y `LoginViewModel`; 5 pruebas unitarias. |
| AAB firmado | **Implementado** | `signingConfigs` condicional y `app-release.aab` verificado con `jarsigner`. |
| Persistencia local y offline-first | **Implementado** | Room 2.8.5, seed local y caché de proyectos/eventos/inscripciones/usuarios. |
| Mecanismo explícito de sincronización | **Implementado** | Botón “Sincronizar ahora” en dashboard + contador de pendientes + WorkManager. |
| Notificaciones locales | **Implementado** | Canal `syncpass_sync`, permiso `POST_NOTIFICATIONS` y avisos de pendiente/éxito/error. |
| `/docs/ARQUITECTURA.md` con C4 (C1, C2, C3) | **Implementado** | Diagramas Mermaid y explicación de contenedores/componentes. |
| `/docs/ALCANCE.md` con RF, RNF, casos de uso y flujos | **Implementado** | Este documento + `REQUISITOS.md`. |
| Mockups de todas las vistas y trazabilidad | **Implementado** | `../../mockups/MOCKUPS.md` con wireframes y estado por vista. |
| Unit tests | **Implementado** | 78 pruebas JUnit Android + pruebas de integración y permisos del backend Spring Boot. |
| Cobertura JaCoCo ≥ 30% | **Implementado** | 82,4% instrucciones y 94,0% líneas en el perímetro JVM declarado. La UI Compose requiere pruebas instrumentadas; ver `METODOLOGIA.md`. |
| Defensa individual | **Pendiente** | Preparar explicación de MVVM, offline-first, GPS, Cognito y C4. |

## 6. Criterios de aceptación del MVP

El MVP se considera aceptado cuando:

1. La app compila y genera APK debug sin errores.
2. Se puede iniciar sesión con Cognito.
3. Si la API no responde, la app usa Room y conserva los datos cacheados.
4. Cada rol accede únicamente a su panel.
5. El docente puede crear un evento con región, comuna, al menos un responsable y radio permitido, sin exigir GPS, siempre que quede dentro del período del proyecto.
6. El docente puede cambiar los responsables de un proyecto o evento y consultar el historial de cambios.
7. El beneficiario puede inscribirse y obtener su QR.
8. El voluntario puede escanear el QR y registrar asistencia.
9. Fuera del radio GPS la asistencia se bloquea con un mensaje claro.
10. Un evento sin coordenadas registra `SIN_VALIDACION` sin romper el flujo.
11. Las métricas del docente reflejan asistencias y encuestas.
12. Las asistencias y encuestas offline quedan pendientes y se pueden sincronizar; los CRUD offline permanecen en Room hasta implementar P-16.
13. Las pruebas unitarias pasan y el reporte JaCoCo supera el 30%.
14. El docente puede configurar, cambiar o quitar el GPS de un evento desde su tarjeta, con la ubicación actual o un enlace, sin que sea obligatorio al crear.

## 7. Entregables

- Código fuente Android Kotlin.
- APK debug.
- Suite de pruebas unitarias y reporte JaCoCo.
- Documentación en `/docs` (problema, requisitos, alcance, tecnologías, arquitectura, metodología, avances, cambios, mockups y credenciales).
- Guion de demo, cuentas ficticias y script `tools/demo_80s.py` para regenerar el video (~90 s) cuando se solicite; el MP4 no se versiona.
- Web React/Vite complementaria en `../../web`, con login Cognito y paneles por rol; comparte la API Spring Boot y la base Supabase con la app.
- Mockups compartidos en `../../mockups`, fuera de `android/` y `web/`.

## 8. Roadmap posterior al MVP

> Registro central y priorizado:
> [`../../docs/comun/PENDIENTES.md`](../../docs/comun/PENDIENTES.md).

| Prioridad | Actividad | Resultado esperado |
| --- | --- | --- |
| Alta | Desplegar el backend Spring Boot en la EC2 definitiva y alinear `RolesFilter`. | Cumplir el contenedor backend y la seguridad por rol. |
| Alta | Aplicar esquema/seed en Supabase, cargar datos y habilitar RLS con políticas; validar el flujo completo. | Sincronización real verificada. |
| Alta | Pruebas instrumentadas de GPS/cámara y sincronización. | Cobertura end-to-end. |
| Media | Exportación de informes PDF/CSV. | Evidencia entregable a coordinación. |
| Media | Recordatorios push de eventos. | Mayor participación (las notificaciones locales de sync ya están). |
| Media | Panel de auditoría de asistencias. | Trazabilidad reforzada. |
| Media | Sincronizar las coordenadas GPS configuradas desde la tarjeta con el esquema remoto. | Validación consistente entre dispositivos. |
| Media | Consolidar la web React (`../../web`) con el backend compartido. | Una sola fuente de datos para móvil y web. |
| Media | Agregar CI/E2E para Android, web y backend. | Verificación automática en cada release. |
| Baja | Mapas y sugerencia de recinto. | Mejor experiencia de configuración. |

## 9. Gestión de cambios de alcance

Todo cambio debe:

1. Registrarse en [CAMBIOS.md](CAMBIOS.md) con motivo e impacto.
2. Actualizar los requisitos afectados en [REQUISITOS.md](REQUISITOS.md).
3. Indicar si modifica el MVP, el modelo de datos o la compatibilidad offline.
4. Añadir o ajustar pruebas cuando corresponda.

---

## 10. Anexo — Requerimientos, casos de uso y flujos

> El detalle normativo completo está en [`REQUISITOS.md`](REQUISITOS.md). Este
> anexo deja explícitos en `ALCANCE.md` los elementos que pide la rúbrica.

### 10.1 Requerimientos funcionales

| ID | Requerimiento |
| --- | --- |
| Área | Resumen |
| --- | --- |
| Acceso | Login Cognito; si la API no responde, continuar con Room. |
| Administración | Gestionar usuarios y roles (administrador). |
| Proyectos | Crear, editar y eliminar proyectos. |
| Eventos | Crear, editar y eliminar eventos dentro del período del proyecto. |
| Responsables | Asignar docentes y voluntarios responsables con historial. |
| Inscripciones | Inscribir, cancelar y reactivar beneficiarios; generar pase QR. |
| Acreditación | Acreditar asistencia con QR y validación GPS por radio. |
| Encuestas | Responder encuestas de satisfacción y utilidad. |
| Informes | Consultar informes de asistencia, faltantes y encuestas. |
| Offline | Encolar asistencias y encuestas; los CRUD offline quedan en Room (P-16). |

> Los IDs canónicos (`RF-01`…`RF-46`) están en
> [`REQUISITOS.md`](REQUISITOS.md); esta tabla es un resumen sin IDs para no
> duplicar numeración.

### 10.2 Requerimientos no funcionales

| ID | Requerimiento |
| --- | --- |
| RNF-01 | App 100% Kotlin sobre Android 7.0+ (API 24). |
| RNF-02 | MVVM + Hilt: la UI no accede a Room, HTTP ni GPS directamente. |
| RNF-03 | Offline-first: Room como fuente local y cola `pending_action`. |
| RNF-04 | Seguridad: Cognito, HTTPS y tokens fuera del código. |
| RNF-05 | Rendimiento: consultas Room y listas con `Flow`. |
| RNF-06 | Calidad: pruebas unitarias, JaCoCo ≥ 30% y documentación C4. |

### 10.3 Casos de uso

| ID | Caso de uso | Actor |
| --- | --- | --- |
| CU-01 | Iniciar sesión (Cognito) | Todos |
| CU-02 | Gestionar usuarios y roles | Administrador |
| CU-03 | Gestionar proyectos, eventos y responsables | Docente |
| CU-04 | Acreditar asistencia con QR + GPS | Voluntario |
| CU-05 | Inscribirse, mostrar QR y responder encuesta | Beneficiario |

### 10.4 Flujos principales

```text
Login → Cognito/demo → Dashboard por rol
Docente → Proyecto → Evento → QR + GPS → Informe
Voluntario → Evento → Inscritos → Escanear QR → Asistencia
Beneficiario → Evento → Inscripción → Pase QR → Encuesta
Offline → Room + pending_action → Sincronizar → API/Supabase
```
