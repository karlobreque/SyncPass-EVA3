# Usuarios, roles y acceso a la demo

> **Documento interno de evaluación.**
> Todas las cuentas, nombres, correos y datos asociados son **ficticios**. No corresponden a personas reales ni deben usarse fuera del contexto académico.
>
> **Última actualización:** 2026-12-02
>
> **Cuentas Cognito:** no se versionan por seguridad. Se entregan por canal
> privado; ver la sección “Credenciales” de
> [`docs/comun/README.md`](../../docs/comun/README.md#credenciales).
> Los correos `@syncpass.cl` de este documento son perfiles del **acceso rápido local**, no cuentas Cognito.

---

## 1. Contraseña de demostración

> **No versionada.** La contraseña de las cuentas Cognito se entrega por canal
> privado y no debe subirse al repositorio. Ver
> [`docs/comun/README.md#credenciales`](../../docs/comun/README.md#credenciales).

El **acceso rápido demo** de la app no solicita contraseña: crea una sesión
local con el rol seleccionado.

---

## 2. Cuentas de demostración

El acceso rápido permite elegir un **rol** y luego uno de sus **perfiles ficticios**. Hay al menos dos perfiles por rol.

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

> Todos los perfiles demo usan el dominio corporativo `@syncpass.cl` y se muestran como **Rol - Nombre Apellido** en el acceso rápido.
>
> Los perfiles adicionales (por ejemplo, beneficiarios de otros talleres) se crean automáticamente en Room al entrar por primera vez con ellos.

## 2.1 Perfiles, responsables y voluntarios

- **Administrador → Usuarios** permite crear, editar y eliminar perfiles de docentes, voluntarios y beneficiarios.
- Los docentes pueden asignar **docentes y voluntarios responsables** a proyectos y eventos.
- Cada cambio de responsable queda en el **Historial de responsables** del proyecto o evento.
- Al eliminar un usuario, se retiran sus asignaciones actuales; el historial conserva el nombre registrado.

---

## 3. Cómo entrar

### 3.1 Acceso rápido local (recomendado para la demo)

1. Abrir la app sin credenciales de Supabase configuradas.
2. En la pantalla de login, bajar hasta **“Acceso rápido de demostración”**.
3. Elegir el rol en la fila de botones. Por defecto aparece **Administrador**.
4. Elegir uno de los perfiles listados para ese rol.
5. La app abre el panel correspondiente con datos ficticios locales.

Este acceso:

- No requiere internet, Cognito ni Supabase.
- Permite probar distintos docentes y voluntarios sin crear cuentas.
- Sirve para recorrer todos los flujos del MVP.
- No reemplaza el login institucional; solo se muestra cuando Supabase no está configurado.

### 3.2 Login institucional con Cognito

Solicitar las cuentas Cognito por canal privado; no están versionadas
([`docs/comun/README.md#credenciales`](../../docs/comun/README.md#credenciales)).

1. Escribir el correo y la contraseña entregados por el responsable.
2. Si es el primer ingreso, Cognito puede pedir cambio de contraseña y datos adicionales.
3. Al autenticar, la app lee los grupos `cognito:groups` del token y abre el panel del rol.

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

1. Entrar con el botón de Administrador.
2. Revisar **Usuarios**: editar un usuario y guardar.
3. Cambiar a las pestañas Docente, Voluntario y Beneficiario para mostrar que el administrador puede supervisar todo.

### Docente

1. Entrar como Docente y elegir el perfil **Andrés Morales**.
2. Ir a **Proyectos** y editar “Alfabetización Digital para Vecinos”.
3. Verificar docentes y voluntarios a cargo; agregar o quitar un voluntario.
4. Abrir **Historial de responsables** y mostrar la alta o baja registrada.
5. Ir a **Eventos** y editar “Trámites Digitales en Línea”.
6. Verificar que la región y la comuna se eligen desde listas (Metropolitana de Santiago / Maipú).
7. Definir radio de 100 m desde el selector y guardar.
8. Ir a **Informes** y mostrar asistencias, encuestas y comentarios.

> El evento `202` conserva coordenadas GPS del seed para demostrar la validación. Los eventos nuevos no piden GPS: quedan con `SIN_VALIDACION` hasta configurarlo más adelante.

### Beneficiario

1. Entrar con el botón de Beneficiario.
2. Ir a **Eventos** e inscribirse en “Trámites Digitales en Línea”.
3. Abrir **“Mostrar QR”** o la pestaña **Mi pase QR**.
4. Compartir el QR para que el voluntario lo escanee.

### Voluntario

1. Entrar con el botón de Voluntario.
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

**¿Por qué no veo el bloque de acceso demo?**
Porque `SUPABASE_URL` y `SUPABASE_ANON_KEY` están configurados. En ese caso se usa el login Cognito y, si el backend responde, el flujo remoto.

**¿Puedo usar el login demo con Supabase configurado?**
No. El acceso demo se oculta a propósito para no mezclar una sesión local con datos remotos.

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
Sí. En el acceso demo elige el rol **Voluntario** y luego el perfil que quieras probar.

---

## 8. Contacto y responsabilidad

- **Responsable del proyecto:** autor del entregable SyncPass Móvil.
- **Contexto:** asignatura de Desarrollo de Aplicaciones Móviles Nativas, Duoc UC, Evaluación 3.
- **Uso permitido:** demostración y evaluación académica.
- **Datos:** ficticios; cualquier parecido con personas reales es coincidencia.
