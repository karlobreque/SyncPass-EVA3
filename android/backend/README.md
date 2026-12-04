# SyncPass API (Spring Boot)

API REST única para la app Android y la web `syncpassweb4.0`. Implementa el
mismo contrato que ya consume la web (`/api/supabase/...` con respuestas
`{ "data": ... }`) y persiste en la misma base Supabase/PostgreSQL.

## 1. Ejecutar en local (sin credenciales)

```bash
cd backend
./gradlew bootRun
```

- API: `http://localhost:8081/api`
- Salud: `http://localhost:8081/api/actuator/health`
- Perfil `local`: H2 en memoria + datos ficticios (`schema.sql` y `data.sql`).

Prueba rápida:

```bash
curl http://localhost:8081/api/supabase/eventos
curl http://localhost:8081/api/supabase/roles
```

## 2. Ejecutar contra Supabase

Antes de arrancar, aplica la migración aditiva en el SQL Editor de Supabase:

```text
backend/src/main/resources/db/migracion_eva3.sql
```

Luego configura las variables (usa la cadena JDBC del pooler de Supabase):

```bash
export SPRING_PROFILES_ACTIVE=supabase
export SUPABASE_DB_URL='jdbc:postgresql://<host>:5432/postgres?sslmode=require&stringtype=unspecified'
export SUPABASE_DB_USER='postgres'
export SUPABASE_DB_PASSWORD='<password>'
./gradlew bootRun
```

`stringtype=unspecified` permite enviar fechas ISO como texto sin cambiar el
tipo de las columnas existentes.

## 3. Autenticación Cognito

En local la validación está apagada. Para producción:

```bash
export COGNITO_ENABLED=true
export COGNITO_REGION=us-east-1
export COGNITO_USER_POOL_ID=us-east-1_xxxx
export COGNITO_CLIENT_ID=xxxx
```

El filtro valida firma RS256 contra el JWKS del User Pool, `iss`, `exp` y
`token_use`/`client_id`. Los grupos `cognito:groups` se usan para asignar el rol
al crear el usuario en `/supabase/usuarios/me`.

### Autorización por rol (`RolesFilter`)

| Recurso | Administrador | Docente | Voluntario | Beneficiario |
| --- | --- | --- | --- | --- |
| Usuarios y roles | ✅ | ❌ | ❌ | ❌ |
| Proyectos/eventos (lectura) | ✅ | ✅ | ✅ | ✅ |
| Proyectos/eventos (escritura) | ✅ | ✅ | ❌ | ❌ |
| Inscripciones (escritura) | ✅ | ❌ | ❌ | ✅ |
| Asistencias (escritura) | ✅ | ✅ | ✅ | ❌ |
| Encuestas (escritura) | ✅ | ❌ | ❌ | ✅ |
| `/usuarios/me` y login | ✅ | ✅ | ✅ | ✅ |

Sin grupos reconocidos se responde `403`. En el perfil `local` el filtro queda
desactivado junto con Cognito para poder probar el contrato sin credenciales.

## 4. Contrato compartido con la web

| Método | Ruta | Uso |
| --- | --- | --- |
| GET | `/supabase/roles` | Catálogo de roles. |
| GET | `/supabase/usuarios` | Listado de usuarios. |
| GET | `/supabase/usuarios/correo/{correo}` | Buscar por correo (login). |
| POST | `/supabase/usuarios/me` | Buscar o crear el usuario de Cognito. |
| POST/PUT/DELETE | `/supabase/usuarios[/{id}]` | CRUD administrativo. |
| GET | `/supabase/proyectos` | Proyectos (filtro `idCoordinador`). |
| GET | `/supabase/proyectos/coordinador/{id}` | Proyectos de un docente. |
| POST/PUT/DELETE | `/supabase/proyectos[/{id}]` | CRUD de proyectos. |
| GET | `/supabase/eventos` | Eventos (filtros `idProyecto`, `idVoluntario`). |
| GET | `/supabase/eventos/proyecto/{id}` | Eventos de un proyecto. |
| GET | `/supabase/eventos/voluntario/{id}` | Eventos asignados a un voluntario. |
| POST/PUT/DELETE | `/supabase/eventos[/{id}]` | CRUD de eventos. |
| GET | `/supabase/inscripciones/usuario/{id}` | Inscripciones del beneficiario. |
| GET | `/supabase/inscripciones/evento/{id}` | Inscritos de un evento. |
| POST | `/supabase/inscripciones` | Inscribir (`idUsuario`, `idEvento`). |
| DELETE | `/supabase/inscripciones/{idUsuario}/{idEvento}` | Cancelar inscripción. |
| GET | `/supabase/asistencias/evento/{id}` | Asistencias del evento. |
| POST | `/supabase/asistencias` | Registrar asistencia (idempotente). |
| GET | `/supabase/encuestas/evento/{id}` | Encuestas del evento. |
| POST | `/supabase/encuestas` | Guardar/actualizar encuesta. |
| POST | `/supabase/sync/lote` | Lote de acciones mixtas (endpoint disponible). |
| GET | `/actuator/health` | Health usado por Android para decidir online/Room. |

La app Android usa los alias idempotentes `POST /supabase/sync/asistencias` y
`POST /supabase/sync/encuestas`; el endpoint de lote queda disponible para
clientes que agrupen varias acciones.

### Coordinación con la web

La web ya apunta a una API desplegada. Para usar este backend sin duplicar
código, basta cambiar su variable de entorno:

```bash
VITE_API_URL=https://<host-del-backend>/api
```

No hay que tocar componentes ni el esquema: la web seguirá leyendo las mismas
rutas y las mismas tablas.

## 5. Despliegue en AWS EC2

```bash
./gradlew bootJar
java -jar build/libs/syncpass-api-1.0.0.jar
```

O con Docker:

```bash
docker build -t syncpass-api .
docker run -p 8081:8081 --env-file .env syncpass-api
```

Detrás de un API Gateway, el backend escucha en `8081` y el gateway enruta
`/api/{proxy+}` hacia `http://<ec2>:8081/api/{proxy+}`.

## 6. Pruebas

```bash
./gradlew test
```

- `ApiIntegrationTest`: contexto completo, H2, envelope `{data}`, idempotencia
  de asistencia, encuesta y lote de sincronización.
- `AsistenciaServiceTest`: reglas de idempotencia sin levantar el servidor.

## 7. Dataset local para probar todos los roles

El perfil `local` siembra datos suficientes para probar la web y la app sin
Supabase ni EC2:

| Rol | Cuenta | Datos que ve |
| --- | --- | --- |
| Administrador | `pinkyfloresflores@gmail.com` | Todos los usuarios, proyectos y eventos. |
| Docente | `docente@duocuc.cl` | Proyectos “Proyecto Demo Web EVA3” y “Alfabetización Digital”. |
| Docente 2 | `docente2@duocuc.cl` | Proyecto “Huerto Urbano”. |
| Voluntario | `voluntario@duocuc.cl` | Eventos asignados de ambos docentes. |
| Beneficiario | `je.aquino@duocuc.cl` | Inscripción, asistencia y encuesta en eventos de prueba. |

La contraseña se entrega por canal privado; no se versiona.

### Flujo verificado

Se probó con tokens Cognito reales contra el backend H2:

- Admin: listar roles/usuarios, crear, editar y eliminar un usuario.
- Docente: crear proyecto, crear evento, editar evento y verificar persistencia.
- Docente 2: ver su proyecto y crear un evento.
- Voluntario: ver eventos asignados, registrar asistencia y confirmar idempotencia.
- Beneficiario: inscribirse, responder encuesta y verificar ambos registros.

Resultado: **21/21 comprobaciones PASS**.
