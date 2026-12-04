# Usuarios, roles y login

> **Documento interno de evaluación.**
> Todas las cuentas, nombres, correos y datos asociados son **ficticios**. No corresponden a personas reales ni deben usarse fuera del contexto académico.
>
> **Última actualización:** 2026-12-04
>
> **Cuentas Cognito:** no se versionan por seguridad. Se entregan por canal
> privado; ver la sección “Credenciales” de
> [`docs/comun/README.md`](../../docs/comun/README.md#credenciales).
> Los correos `@syncpass.cl` son el **dataset local de respaldo**; no son
> cuentas Cognito y ya no se eligen desde el login.

---

## 1. Contraseña de demostración

> **No versionada.** La contraseña de las cuentas Cognito se entrega por canal
> privado y no debe subirse al repositorio. Ver
> [`docs/comun/README.md#credenciales`](../../docs/comun/README.md#credenciales).

El login de la app funciona **solo con Cognito**. Si la API no responde, el
correo autenticado se asocia a un perfil local (`demoAlias`) para que la app
pueda seguir operando con Room; no hay un selector de perfiles en la pantalla
de login.

---

## 2. Dataset local de respaldo

Estos perfiles viven en Room y se usan cuando no hay backend disponible. No
aparecen como accesos directos en el login; el acceso es siempre con Cognito.

| Rol | Perfiles disponibles | Uso principal |
| --- | --- | --- |
| Administrador | Vicente Rojas, Camila Fuentes | Gestionar usuarios y revisar todos los paneles. |
| Docente | Andrés Morales, Paula Herrera, Rodrigo Salinas | Crear proyectos/eventos, asignar responsables, ver QR e informes. |
| Voluntario | Matías Contreras, Fernanda Ríos, Javier Peña | Acreditar asistencia con QR + GPS. |
| Beneficiario | Jorge Aquino, Ana Rojas, Bruno Silva, Carla Méndez | Inscribirse, mostrar QR y responder la encuesta. |

Perfiles y correos corporativos:

| Rol | Nombre | Correo |
| --- | --- | --- |
| Administrador | Vicente Rojas | `vicente.rojas@syncpass.cl` |
| Administrador | Camila Fuentes | `camila.fuentes@syncpass.cl` |
| Docente | Andrés Morales | `andres.morales@syncpass.cl` |
| Docente | Paula Herrera | `paula.herrera@syncpass.cl` |
| Docente | Rodrigo Salinas | `rodrigo.salinas@syncpass.cl` |
| Voluntario | Matías Contreras | `matias.contreras@syncpass.cl` |
| Voluntario | Fernanda Ríos | `fernanda.rios@syncpass.cl` |
| Voluntario | Javier Peña | `javier.pena@syncpass.cl` |
| Beneficiario | Jorge Aquino | `jorge.aquino@syncpass.cl` |
| Beneficiario | Ana Rojas | `ana.rojas@syncpass.cl` |
| Beneficiario | Bruno Silva | `bruno.silva@syncpass.cl` |
| Beneficiario | Carla Méndez | `carla.mendez@syncpass.cl` |

> Todos los perfiles demo usan el dominio `@syncpass.cl` y sirven como
> respaldo local. Los perfiles adicionales (por ejemplo, beneficiarios de otros
> talleres) se crean automáticamente en Room si el backend no está disponible.

## 2.1 Perfiles, responsables y voluntarios

- **Administrador → Usuarios** permite crear, editar y eliminar perfiles de docentes, voluntarios y beneficiarios.
- Los docentes pueden asignar **docentes y voluntarios responsables** a proyectos y eventos.
- Cada cambio de responsable queda en el **Historial de responsables** del proyecto o evento.
- Al eliminar un usuario, se retiran sus asignaciones actuales; el historial conserva el nombre registrado.

---

## 3. Cómo entrar

Solicitar las cuentas Cognito por canal privado; no están versionadas
([`docs/comun/README.md#credenciales`](../../docs/comun/README.md#credenciales)).

1. Escribir el correo y la contraseña entregados por el responsable.
2. Si es el primer ingreso, Cognito puede pedir cambio de contraseña y datos adicionales.
3. Al autenticar, la app lee los grupos `cognito:groups` del token y abre el panel del rol.
4. Si el backend no responde, la app mantiene la sesión y usa Room con el
   perfil local asociado al correo; se muestra “Sin conexión · Room”.

Si el rol no está reconocido, la app muestra “No se reconoció tu rol. Contacta al administrador.”

---

## 4. Dataset de demostración

La base local se siembra automáticamente **solo si Room está vacía**.

| Elemento | Identificador | Detalle |
| --- | --- | --- |
| Proyecto docente 1 | `101` | “Alfabetización Digital para Vecinos” (Andrés Morales). |
| Proyecto docente 2 | `102` | “Taller de Huerto Comunitario” (Paula Herrera). |
| Proyecto docente 3 | `103` | “Talleres Digitales Nocturnos” (Rodrigo Salinas). |
| Proyecto compartido | `104` | “Ciudadanía Digital para Adultos Mayores” (Andrés Morales y Paula Herrera). |
| Eventos | `201`–`212` | 7 pasados con registros completos y 5 futuros solo programados. |
| Beneficiarios | `4`–`22` | 14 beneficiarios de ejemplo; el base es `jorge.aquino@syncpass.cl`. |
| Inscripciones | `301`–`405` | 105 inscripciones con asistencias y encuestas de ejemplo. |

> Cada docente solo ve su proyecto y sus eventos; el administrador ve todos.
>
> Si la app ya tenía datos de una versión anterior, el seed no se ejecuta. Para forzar el dataset: desinstalar la app o borrar sus datos desde Ajustes.

---

## 5. Guion corto por rol

### Administrador

1. Entrar con la cuenta Cognito del grupo `Administrador`.
2. Revisar **Usuarios**: editar un usuario y guardar.
3. Cambiar a las pestañas Docente, Voluntario y Beneficiario para mostrar que el administrador puede supervisar todo.

### Docente

1. Entrar con una cuenta Cognito del grupo `Docente`.
2. Ir a **Proyectos** y editar el proyecto asignado (por ejemplo, “Alfabetización Digital para Vecinos”).
3. Verificar docentes y voluntarios a cargo; agregar o quitar un voluntario.
4. Abrir **Historial de responsables** y mostrar la alta o baja registrada.
5. Ir a **Eventos** y editar “Trámites Digitales en Línea”.
6. Verificar que la región y la comuna se eligen desde listas (Metropolitana de Santiago / Maipú).
7. Definir radio de 100 m desde el selector y guardar.
8. Ir a **Informes** y mostrar asistencias, encuestas y comentarios.

> El evento `202` conserva coordenadas GPS del seed para demostrar la validación. Los eventos nuevos no piden GPS: quedan con `SIN_VALIDACION` hasta configurarlo más adelante.

### Beneficiario

1. Entrar con una cuenta Cognito del grupo `Beneficiario`.
2. Ir a **Eventos** e inscribirse en “Trámites Digitales en Línea”.
3. Abrir **“Mostrar QR”** o la pestaña **Mi pase QR**.
4. Compartir el QR para que el voluntario lo escanee.

### Voluntario

1. Entrar con una cuenta Cognito del grupo `Voluntario`.
2. Abrir **Escanear QR** en “Trámites Digitales en Línea”.
3. Verificar la tarjeta GPS: distancia, precisión y estado.
4. Escanear el QR del beneficiario.
5. Confirmar “Asistencia confirmada” o el bloqueo si está fuera del radio.
6. Repetir con el evento sin coordenadas para mostrar `SIN_VALIDACION`.

---

## 6. Recomendaciones de seguridad

1. **No publicar este documento** en repositorios públicos ni en entregables abiertos.
2. **Rotar la contraseña** de las cuentas Cognito después de la evaluación; es una credencial compartida.
3. **No versionar** `local.properties` ni claves de Supabase.
4. **Revocar cualquier token expuesto.** Se detectó un token de GitHub en un archivo externo al proyecto (`~/GitHub/GitHub-KarlObreque.md`); no se utilizó, pero debe revocarse y rotarse desde GitHub.
5. Usar exclusivamente datos ficticios en capturas, videos y demo.
6. Cerrar sesión al terminar la demostración en dispositivos compartidos.
7. Revisar los permisos de ubicación y cámara antes de grabar; la app los solicita en contexto.

---

## 7. Preguntas frecuentes

**¿Dónde está el acceso rápido demo?**
Se retiró en la versión 1.11.0. El login es solo con Cognito; los perfiles
`@syncpass.cl` quedan como respaldo local cuando la API no responde.

**¿Qué pasa si el backend está caído?**
La app detecta el health, sigue con la sesión Cognito y usa Room; muestra el
aviso “Sin conexión · Room”. Las asistencias y encuestas quedan en cola.

**¿Qué pasa si escaneo un QR de otro evento?**
La app lo rechaza con “El QR no corresponde a este evento”.

**¿Qué pasa si el evento no tiene coordenadas?**
La asistencia se registra como `SIN_VALIDACION` y se cuenta en las métricas. Así se conserva el flujo QR anterior. Los eventos nuevos se crean sin coordenadas; puedes configurarlas después desde la tarjeta del evento con **“Configurar ubicación GPS”** (ubicación actual o enlace de Google Maps).

**¿Puedo escribir cualquier radio?**
No. El formulario solo permite **20, 40, 60, 80 o 100 m**. Si un evento antiguo tiene otro valor, se ajusta al permitido más cercano.

**¿Qué pasa si estoy fuera del radio?**
La asistencia se bloquea y se muestra la distancia calculada y el radio permitido. No se registra nada.

**¿Los datos se pierden al cerrar la app?**
No. Room conserva los datos locales. Las operaciones pendientes quedan en `pending_action` hasta que se sincronicen.

**¿Dónde veo quién cambió los responsables?**
En cada tarjeta de proyecto o evento, botón **“Historial de responsables”**.

**¿Puedo entrar con otro voluntario?**
Sí, usando otra cuenta Cognito del grupo `Voluntario`.

---

## 8. Contacto y responsabilidad

- **Responsable del proyecto:** autor del entregable SyncPass Móvil.
- **Contexto:** asignatura de Desarrollo de Aplicaciones Móviles Nativas, Duoc UC, Evaluación 3.
- **Uso permitido:** demostración y evaluación académica.
- **Datos:** ficticios; cualquier parecido con personas reales es coincidencia.
