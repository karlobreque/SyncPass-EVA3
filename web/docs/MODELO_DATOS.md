# Modelo de datos y contrato de la web

La web no tiene base de datos propia. Consume la API Spring Boot, que persiste en
Supabase. Los tipos viven en `src/lib/syncpassApi.ts`.

## 1. Tipos principales

| Tipo | Campos clave | Uso |
| --- | --- | --- |
| `Rol` | `id_rol`, `nombre`, `descripcion` | Catálogo de roles. |
| `Usuario` | `id_usuario`, `id_rol`, `rol_nombre`, `nombre_usuario`, `nombre_mostrar`, `correo`, `estado`, `fecha_creacion` | Login y administración. |
| `Proyecto` | `id_proyecto`, `id_coordinador`, `id_unidad`, `id_area`, `titulo`, `descripcion`, `fecha_inicio`, `fecha_termino`, `estado`, `docentes`, `voluntarios` | Gestión docente. |
| `Evento` | `id_evento`, `id_proyecto`, `nombre`, `descripcion`, `fecha_inicio`, `fecha_termino`, `cupos_maximos`, `recinto`, `direccion`, `region`, `comuna`, `latitud`, `longitud`, `radio_validacion_metros`, `estado`, `responsables` | Gestión docente/voluntario. |
| `Inscripcion` | `id_inscripcion`, `id_usuario`, `id_evento`, `estado`, `fecha_inscripcion`, `asistencia`, `encuesta` | Beneficiario e informes. |
| `Asistencia` | `id_asistencia`, `id_inscripcion`, `fecha_marcacion`, `latitud`, `longitud`, `estado_validacion`, `estado_sincronizacion`, `identificador_operacion`, `registrado_por` | Voluntario e informes. |
| `Encuesta` | `id_encuesta`, `id_inscripcion`, `calificacion`, `utilidad`, `comentarios`, `fecha_respuesta`, `estado_sincronizacion`, `identificador_operacion` | Beneficiario e informes. |
| `MetricasEvento` | `totalInscritos`, `totalAsistencias`, `porcentajeAsistencia`, `encuestasRespondidas`, `porcentajeEncuestas`, `satisfaccionPromedio`, `comentarios` | Informes. |

## 2. Formato del contrato

- JSON en `snake_case` (ej. `id_usuario`, `fecha_inicio`).
- Respuestas exitosas: `{ "data": ... }`; `apiFetch` devuelve `json.data ?? json`.
- Errores: `{ "message": "...", "status": ... }`.
- Fechas: ISO 8601 (`YYYY-MM-DD` o `YYYY-MM-DDTHH:mm`).
- IDs numéricos entrelazados (`id_proyecto`, `id_evento`, `id_usuario`).

## 3. Endpoints usados

| Método | Ruta | Función web |
| --- | --- | --- |
| GET | `/supabase/usuarios/correo/{correo}` | Buscar usuario al iniciar sesión. |
| POST | `/supabase/usuarios/me` | Crear el usuario de Cognito si no existe. |
| GET | `/supabase/roles` | Catálogo de roles. |
| GET/POST/PUT/DELETE | `/supabase/usuarios[/{id}]` | Administración. |
| GET | `/supabase/proyectos` | Catálogo de proyectos. |
| GET | `/supabase/proyectos/coordinador/{id}` | Proyectos del docente. |
| POST/PUT/DELETE | `/supabase/proyectos[/{id}]` | CRUD de proyectos. |
| GET | `/supabase/eventos` | Catálogo de eventos. |
| GET | `/supabase/eventos/proyecto/{id}` | Eventos del proyecto. |
| POST/PUT/DELETE | `/supabase/eventos[/{id}]` | CRUD de eventos. |
| GET | `/supabase/inscripciones/usuario/{id}` | Inscripciones del beneficiario. |
| GET | `/supabase/inscripciones/evento/{id}` | Inscritos del evento. |
| POST | `/supabase/inscripciones` | Inscribirse. |
| DELETE | `/supabase/inscripciones/{usuario}/{evento}` | Cancelar. |
| GET | `/supabase/asistencias/evento/{id}` | Asistencias del evento. |
| POST | `/supabase/asistencias` | Registrar asistencia. |
| GET | `/supabase/encuestas/evento/{id}` | Encuestas del evento. |
| POST | `/supabase/encuestas` | Guardar encuesta. |

## 4. Relaciones

```text
Rol 1 ── N Usuario
Usuario 1 ── N Proyecto (coordinador)
Usuario N ── N Proyecto (proyecto_responsable: DOCENTE/VOLUNTARIO)
Usuario N ── N Evento (evento_responsable: DOCENTE/VOLUNTARIO)
Proyecto 1 ── N Evento
Usuario N ── N Evento (inscripción)
Inscripción 1 ── 1 Asistencia
Inscripción 1 ── 1 Encuesta
```

## 5. Transformaciones relevantes

- `normalizarInscripcion` acepta `id_usuario`/`id_evento` o los objetos anidados
  `usuario`/`evento`.
- Las métricas se calculan en el frontend a partir de inscripciones,
  asistencias y encuestas del evento.
- Las respuestas de proyectos/eventos pueden incluir objetos anidados
  (`coordinador`, `unidad`, `area`, `proyecto`) y los responsables
  (`docentes`, `voluntarios`, `responsables`); la web solo usa los campos que
  necesita.
- `proyecto_responsable` y `evento_responsable` forman parte del esquema
  canónico del backend; la instancia Supabase desplegada debe aplicar la
  migración para tenerlos (P-02).
