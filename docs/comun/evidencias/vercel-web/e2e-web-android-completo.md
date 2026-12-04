# Prueba E2E completa: web (Vercel) ↔ Android, docente y voluntario (2026-12-04)

> **Objetivo:** comprobar de punta a punta que un proyecto o evento creado en
> **cualquiera de los dos lados** aparece en el otro, con los roles **Docente** y
> **Voluntario**.
>
> **Entornos usados:**
> - Web: `https://syncpasscl.vercel.app` (Vercel) → API Gateway → backend EC2.
> - Android: emulador contra el mismo backend por `http://<ip>:8080`.
> - Para el caso del voluntario: backend local con el código actual (el
>   desplegado en EC2 corre un jar histórico sin la feature de responsables).

## 1. Causa raíz y correcciones aplicadas

| # | Problema | Corrección |
| --- | --- | --- |
| 1 | `SpringBackendDataSource.mapObjects` descartaba la respuesta del backend | Ya corregido en `d36b9a9` (bajado con `git pull`) |
| 2 | La app nunca refrescaba: `refreshEventos()` existía sin ninguna llamada | `refresh(session)` en los ViewModels + botón "Actualizar" + refresco al cambiar de pestaña y al volver a la app |
| 3 | La web creaba proyecto/evento sin responsables | La web asigna al creador y el evento hereda los voluntarios del proyecto |
| 4 | La app daba el backend por "caído" en el despliegue real | `RemoteAvailability` ahora sondea `/actuator/health` y, si no está expuesto (404/500) o exige token (401/403), cae a un endpoint de datos |

> El punto 4 era necesario: en el despliegue con Cognito + API Gateway,
> `/api/actuator/health` responde **500 "No static resource"**, así que la app
> nunca veía el backend y se quedaba en Room.

## 2. Resultados

| Flujo | Resultado |
| --- | --- |
| **Web → Android (Docente)** | ✅ Proyecto `E2E Web 092440` y evento `E2E Evento Web 092440` creados en la UI de Vercel, visibles en el panel del docente del emulador |
| **Android → Web (Docente)** | ✅ Proyecto `E2E and Android 063329` creado en el emulador (`POST /api/supabase/proyectos` → 200), visible en la web de Vercel |
| **Web → Android (Voluntario)** | ✅ Evento `E2E Evento Voluntario 063723` creado en la web; el backend lo guarda con `DOCENTE` + `VOLUNTARIO` y el panel del voluntario en Android lo muestra |
| **Botón "Actualizar"** | ✅ Trae lo creado después sin cambiar de pestaña ni reiniciar |
| **Login en producción** | ✅ Cognito en `https://syncpasscl.vercel.app` (alias registrado) |

## 3. Evidencia de red

```text
# Web (Vercel) -> API Gateway -> backend EC2
POST /api/supabase/proyectos?idCoordinador=7   200
body: {"titulo":"...","docentes_ids":[7],"voluntarios_ids":[]}

# Android -> mismo backend
POST http://<ip>:8080/api/supabase/proyectos?idCoordinador=7   200
GET  http://<ip>:8080/api/supabase/eventos/proyecto/2          200

# Evento creado en la web (backend local con el codigo actual)
evento: #10 "E2E Evento Voluntario 063723" proy=2
         resp=[docente@duocuc.cl(DOCENTE), voluntario@duocuc.cl(VOLUNTARIO)]
```

## 4. Capturas

| Archivo | Qué demuestra |
| --- | --- |
| `vercel-panel-proyectos.png` | Web en producción con el proyecto `E2E and Android 063329` **creado en Android** (flujo Android → Web). |
| `android-evento-web.png` | Evento creado en la web visible en el panel del docente de Android (flujo Web → Android). |
| `android-voluntario-evento.png` | Evento `E2E Evento Voluntario 063723` creado en la web, visible en el panel del **voluntario** en Android. |

## 5. Despliegue del backend con la feature de responsables

El backend que corre en la EC2 era un jar histórico (`cursos-0.1-SNAPSHOT.jar`)
**sin la feature de responsables**: no persistía `proyecto_responsable`/
`evento_responsable` y sus respuestas no incluían `docentes`, `voluntarios` ni
`responsables` (aunque la web sí enviaba `docentes_ids`/`voluntarios_ids`).

Se resolvió en el backend real (`D:\proye5.0-syncpass\fs2-api-main`, proyecto
Spring Boot `com.duoc.cursos`):

| Cambio | Detalle |
| --- | --- |
| Tablas | `proyecto_responsable` y `evento_responsable` (las crea Hibernate con `ddl-auto: update`) |
| Contrato | `Proyecto.docentes` / `Proyecto.voluntarios` y `Evento.responsables` con `id_usuario`, `nombre`, `correo`, `rol` |
| Entrada | `docentes_ids` y `voluntarios_ids` al crear o actualizar (proyecto y evento) |
| Herencia | Un evento sin responsables hereda los de su proyecto |
| Por defecto | Un proyecto sin ids deja al coordinador como docente responsable |

Dos detalles que costaron tiempo y conviene no repetir:

1. Los ids de entrada **no** pueden llevar `@JsonIgnore`: con esa anotación
   Jackson ignora la propiedad y nunca llega al setter (por eso solo se
   guardaba el coordinador por defecto). Va `@JsonProperty(access = WRITE_ONLY)`.
2. Con `orphanRemoval = true` en la colección inversa, si la colección del padre
   no se sincroniza con las filas nuevas, Hibernate las borra al hacer flush.

Despliegue en la EC2 (`ec2-100-56-227-171.compute-1.amazonaws.com`, usuario
`ec2-user`):

```bash
./gradlew bootJar
scp -i miclaveweb.pem build/libs/cursos-0.0.1-SNAPSHOT.jar \
  ec2-user@ec2-100-56-227-171.compute-1.amazonaws.com:/home/ec2-user/cursos-0.0.1-SNAPSHOT.jar.new
# en el servidor: backup del jar anterior, swap, reinicio y verificacion
sudo fuser -k 8080/tcp; pkill -9 java; sleep 4
nohup java -jar cursos-0.0.1-SNAPSHOT.jar > app.log 2>&1 &
curl -s http://localhost:8080/api/health
```

Verificación tras el despliegue (a través del API Gateway, que es lo que usan
la web y Android):

```text
proyecto: #25 "E2E Android Real 071125" coord=docente@duocuc.cl
          docentes=[docente@duocuc.cl] voluntarios=[voluntario@duocuc.cl]
evento:   #30 "E2E Evento Cierre 071429" proy=25
          resp=[docente@duocuc.cl(DOCENTE), voluntario@duocuc.cl(VOLUNTARIO)]
```

### Cadena completa contra el despliegue real

1. **Android** crea el proyecto `E2E Android Real 071125` con el voluntario
   asignado → el backend guarda `docentes` y `voluntarios`.
2. La **web en Vercel** muestra ese proyecto.
3. La **web** crea el evento `E2E Evento Cierre 071429` dentro de él → hereda el
   voluntario.
4. El **voluntario** en Android ve ese evento en su panel.

Para que el móvil llegue a ese backend, `API_BASE_URL` en `local.properties`
debe apuntar a `http://<ip-ec2>:8080` (sin `/api`: las rutas ya lo incluyen) o
al API Gateway `https://qap5hv2lia.execute-api.us-east-1.amazonaws.com`.
