-- Datos ficticios para el perfil local. Nunca se cargan contra Supabase.
-- Los nombres de rol coinciden con los grupos de Cognito y con la web.

INSERT INTO rol (nombre, descripcion) VALUES
    ('Administrador', 'Administra el sistema completo'),
    ('Docente', 'Crea y coordina proyectos y supervisa actividades'),
    ('Voluntario', 'Recibe a los asistentes por lista pre-establecida'),
    ('Beneficiario', 'Participa en actividades y responde encuestas');

INSERT INTO usuario (id_rol, nombre_usuario, nombre_mostrar, correo, estado) VALUES
    (1, 'admin', 'Ana Admin', 'admin@kcorp.cl', 'ACTIVO'),
    (2, 'docente', 'Diego Docente', 'docente@kcorp.cl', 'ACTIVO'),
    (3, 'voluntario', 'Valeria Voluntaria', 'voluntario@kcorp.cl', 'ACTIVO'),
    (4, 'beneficiario', 'Benjamín Beneficiario', 'beneficiario@kcorp.cl', 'ACTIVO');

INSERT INTO unidad_vecinal (nombre, direccion_referencial, latitud, longitud) VALUES
    ('Unidad Vecinal Centro', 'Av. Principal 123', -33.448900, -70.669300);

INSERT INTO area_tematica (nombre, descripcion) VALUES
    ('Medio ambiente', 'Proyectos ambientales y comunitarios');

INSERT INTO proyecto (id_coordinador, id_unidad, id_area, titulo, descripcion, fecha_inicio, fecha_termino, estado, creado_por, creado_en) VALUES
    (2, 1, 1, 'Huerto comunitario', 'Recuperación de un espacio común para cultivo urbano.', DATE '2026-03-01', DATE '2026-12-20', 'ACTIVO', 'docente@kcorp.cl', TIMESTAMP '2026-11-30 10:00:00');

INSERT INTO proyecto_responsable (id_proyecto, id_usuario, rol, asignado_en, asignado_por) VALUES
    (1, 2, 'DOCENTE', TIMESTAMP '2026-11-30 10:00:00', 'admin@kcorp.cl'),
    (1, 3, 'VOLUNTARIO', TIMESTAMP '2026-11-30 10:00:00', 'admin@kcorp.cl');

INSERT INTO evento (id_proyecto, nombre, descripcion, fecha_inicio, fecha_termino, cupos_maximos, recinto, direccion, region, comuna, latitud, longitud, radio_validacion_metros, estado, creado_por, creado_en) VALUES
    (1, 'Jornada de plantación', 'Plantación de almácigos y limpieza del terreno.', TIMESTAMP '2026-12-05 09:00:00', TIMESTAMP '2026-12-05 13:00:00', 25, 'Sede vecinal', 'Av. Principal 123', 'Metropolitana', 'Santiago', -33.448900, -70.669300, 100, 'PROGRAMADO', 'docente@kcorp.cl', TIMESTAMP '2026-11-30 10:05:00');

INSERT INTO evento_responsable (id_evento, id_usuario, rol, asignado_en, asignado_por) VALUES
    (1, 2, 'DOCENTE', TIMESTAMP '2026-11-30 10:05:00', 'docente@kcorp.cl'),
    (1, 3, 'VOLUNTARIO', TIMESTAMP '2026-11-30 10:05:00', 'docente@kcorp.cl');

INSERT INTO inscripcion (id_usuario, id_evento, estado, fecha_inscripcion) VALUES
    (4, 1, 'INSCRITO', TIMESTAMP '2026-11-30 11:00:00');

-- Cuentas Cognito reales para pruebas locales de la web.
-- La app Android usa el acceso demo, pero el backend H2 debe poder resolver
-- estas cuentas y tener datos asociados para que los paneles no queden vacíos.
INSERT INTO usuario (id_rol, nombre_usuario, nombre_mostrar, correo, estado) VALUES
    (1, 'admin.real', 'Administrador', 'pinkyfloresflores@gmail.com', 'ACTIVO'),
    (2, 'docente.real', 'Docente', 'docente@duocuc.cl', 'ACTIVO'),
    (2, 'docente2.real', 'Docente 2', 'docente2@duocuc.cl', 'ACTIVO'),
    (3, 'voluntario.real', 'Voluntario', 'voluntario@duocuc.cl', 'ACTIVO'),
    (4, 'beneficiario.real', 'Jorge Aquino', 'je.aquino@duocuc.cl', 'ACTIVO');

INSERT INTO proyecto (id_coordinador, id_unidad, id_area, titulo, descripcion, fecha_inicio, fecha_termino, estado, creado_por, creado_en)
SELECT u.id_usuario, 1, 1, 'Proyecto Demo Web EVA3',
       'Proyecto sembrado para probar las cuentas Cognito en local.',
       DATE '2026-12-01', DATE '2026-12-31', 'ACTIVO', 'docente@duocuc.cl', TIMESTAMP '2026-12-02 10:00:00'
FROM usuario u WHERE u.correo = 'docente@duocuc.cl';

INSERT INTO proyecto_responsable (id_proyecto, id_usuario, rol, asignado_en, asignado_por)
SELECT p.id_proyecto, u.id_usuario, 'DOCENTE', TIMESTAMP '2026-12-02 10:00:00', 'docente@duocuc.cl'
FROM proyecto p, usuario u
WHERE p.titulo = 'Proyecto Demo Web EVA3' AND u.correo = 'docente@duocuc.cl';

INSERT INTO proyecto_responsable (id_proyecto, id_usuario, rol, asignado_en, asignado_por)
SELECT p.id_proyecto, u.id_usuario, 'VOLUNTARIO', TIMESTAMP '2026-12-02 10:00:00', 'docente@duocuc.cl'
FROM proyecto p, usuario u
WHERE p.titulo = 'Proyecto Demo Web EVA3' AND u.correo = 'voluntario@duocuc.cl';

INSERT INTO evento (id_proyecto, nombre, descripcion, fecha_inicio, fecha_termino, cupos_maximos, recinto, direccion, region, comuna, latitud, longitud, radio_validacion_metros, estado, creado_por, creado_en)
SELECT p.id_proyecto, 'Evento Demo Web EVA3',
       'Evento para probar asistencia, QR e inscripción desde la web.',
       TIMESTAMP '2026-12-15 10:00:00', TIMESTAMP '2026-12-15 12:00:00',
       20, 'Sala Demo', 'Av. Demo 123', 'Metropolitana', 'Santiago',
       -33.448900, -70.669300, 100, 'PROGRAMADO', 'docente@duocuc.cl', TIMESTAMP '2026-12-02 10:05:00'
FROM proyecto p WHERE p.titulo = 'Proyecto Demo Web EVA3';

INSERT INTO evento_responsable (id_evento, id_usuario, rol, asignado_en, asignado_por)
SELECT e.id_evento, u.id_usuario, 'DOCENTE', TIMESTAMP '2026-12-02 10:05:00', 'docente@duocuc.cl'
FROM evento e, usuario u
WHERE e.nombre = 'Evento Demo Web EVA3' AND u.correo = 'docente@duocuc.cl';

INSERT INTO evento_responsable (id_evento, id_usuario, rol, asignado_en, asignado_por)
SELECT e.id_evento, u.id_usuario, 'VOLUNTARIO', TIMESTAMP '2026-12-02 10:05:00', 'docente@duocuc.cl'
FROM evento e, usuario u
WHERE e.nombre = 'Evento Demo Web EVA3' AND u.correo = 'voluntario@duocuc.cl';

INSERT INTO inscripcion (id_usuario, id_evento, estado, fecha_inscripcion)
SELECT u.id_usuario, e.id_evento, 'INSCRITO', TIMESTAMP '2026-12-02 11:00:00'
FROM usuario u, evento e
WHERE u.correo = 'je.aquino@duocuc.cl' AND e.nombre = 'Evento Demo Web EVA3';

-- ============================================================
-- Dataset ampliado para probar el flujo completo de cada rol.
-- ============================================================

-- Proyecto 2 del docente real: alfabetización digital.
INSERT INTO proyecto (id_coordinador, id_unidad, id_area, titulo, descripcion, fecha_inicio, fecha_termino, estado, creado_por, creado_en)
SELECT u.id_usuario, 1, 1, 'Alfabetización Digital',
       'Talleres de herramientas digitales para la comunidad.',
       DATE '2026-11-01', DATE '2026-12-31', 'ACTIVO', 'docente@duocuc.cl', TIMESTAMP '2026-11-01 09:00:00'
FROM usuario u WHERE u.correo = 'docente@duocuc.cl';

INSERT INTO proyecto_responsable (id_proyecto, id_usuario, rol, asignado_en, asignado_por)
SELECT p.id_proyecto, u.id_usuario, 'DOCENTE', TIMESTAMP '2026-11-01 09:00:00', 'docente@duocuc.cl'
FROM proyecto p, usuario u WHERE p.titulo = 'Alfabetización Digital' AND u.correo = 'docente@duocuc.cl';

INSERT INTO proyecto_responsable (id_proyecto, id_usuario, rol, asignado_en, asignado_por)
SELECT p.id_proyecto, u.id_usuario, 'VOLUNTARIO', TIMESTAMP '2026-11-01 09:00:00', 'docente@duocuc.cl'
FROM proyecto p, usuario u WHERE p.titulo = 'Alfabetización Digital' AND u.correo = 'voluntario@duocuc.cl';

-- Evento pasado con asistencia y encuesta.
INSERT INTO evento (id_proyecto, nombre, descripcion, fecha_inicio, fecha_termino, cupos_maximos, recinto, direccion, region, comuna, latitud, longitud, radio_validacion_metros, estado, creado_por, creado_en)
SELECT p.id_proyecto, 'Taller de Smartphone Básico',
       'Uso de cámara, aplicaciones y comunicación con la familia.',
       TIMESTAMP '2026-11-20 10:00:00', TIMESTAMP '2026-11-20 12:00:00',
       20, 'Sede Vecinal Los Aromos', 'Av. Los Aromos 456', 'Metropolitana', 'Santiago',
       -33.450000, -70.670000, 100, 'FINALIZADO', 'docente@duocuc.cl', TIMESTAMP '2026-11-10 10:00:00'
FROM proyecto p WHERE p.titulo = 'Alfabetización Digital';

INSERT INTO evento_responsable (id_evento, id_usuario, rol, asignado_en, asignado_por)
SELECT e.id_evento, u.id_usuario, 'DOCENTE', TIMESTAMP '2026-11-10 10:00:00', 'docente@duocuc.cl'
FROM evento e, usuario u WHERE e.nombre = 'Taller de Smartphone Básico' AND u.correo = 'docente@duocuc.cl';

INSERT INTO evento_responsable (id_evento, id_usuario, rol, asignado_en, asignado_por)
SELECT e.id_evento, u.id_usuario, 'VOLUNTARIO', TIMESTAMP '2026-11-10 10:00:00', 'docente@duocuc.cl'
FROM evento e, usuario u WHERE e.nombre = 'Taller de Smartphone Básico' AND u.correo = 'voluntario@duocuc.cl';

INSERT INTO inscripcion (id_usuario, id_evento, estado, fecha_inscripcion)
SELECT u.id_usuario, e.id_evento, 'INSCRITO', TIMESTAMP '2026-11-12 09:00:00'
FROM usuario u, evento e WHERE u.correo = 'je.aquino@duocuc.cl' AND e.nombre = 'Taller de Smartphone Básico';

INSERT INTO asistencia (id_inscripcion, fecha_marcacion, latitud, longitud, estado_validacion, estado_sincronizacion, identificador_operacion, registrado_por)
SELECT i.id_inscripcion, TIMESTAMP '2026-11-20 10:05:00', -33.450000, -70.670000,
       'VALIDADA', 'SINCRONIZADO', 'seed-asistencia-1', 'voluntario@duocuc.cl'
FROM inscripcion i, usuario u, evento e
WHERE i.id_usuario = u.id_usuario AND i.id_evento = e.id_evento
  AND u.correo = 'je.aquino@duocuc.cl' AND e.nombre = 'Taller de Smartphone Básico';

INSERT INTO encuesta (id_inscripcion, calificacion, utilidad, comentarios, estado_sincronizacion, identificador_operacion)
SELECT i.id_inscripcion, 5, 'MUY_UTIL', 'Muy buen taller, aprendí a usar mi teléfono.',
       'SINCRONIZADO', 'seed-encuesta-1'
FROM inscripcion i, usuario u, evento e
WHERE i.id_usuario = u.id_usuario AND i.id_evento = e.id_evento
  AND u.correo = 'je.aquino@duocuc.cl' AND e.nombre = 'Taller de Smartphone Básico';

-- Evento futuro para inscribirse y probar el QR.
INSERT INTO evento (id_proyecto, nombre, descripcion, fecha_inicio, fecha_termino, cupos_maximos, recinto, direccion, region, comuna, latitud, longitud, radio_validacion_metros, estado, creado_por, creado_en)
SELECT p.id_proyecto, 'Trámites Digitales en Línea',
       'Simulación de trámites y uso seguro de plataformas públicas.',
       TIMESTAMP '2026-12-20 15:00:00', TIMESTAMP '2026-12-20 17:00:00',
       25, 'Biblioteca Comunitaria', 'Av. Libros 789', 'Metropolitana', 'Santiago',
       -33.452000, -70.665000, 100, 'PROGRAMADO', 'docente@duocuc.cl', TIMESTAMP '2026-12-01 10:00:00'
FROM proyecto p WHERE p.titulo = 'Alfabetización Digital';

INSERT INTO evento_responsable (id_evento, id_usuario, rol, asignado_en, asignado_por)
SELECT e.id_evento, u.id_usuario, 'DOCENTE', TIMESTAMP '2026-12-01 10:00:00', 'docente@duocuc.cl'
FROM evento e, usuario u WHERE e.nombre = 'Trámites Digitales en Línea' AND u.correo = 'docente@duocuc.cl';

INSERT INTO evento_responsable (id_evento, id_usuario, rol, asignado_en, asignado_por)
SELECT e.id_evento, u.id_usuario, 'VOLUNTARIO', TIMESTAMP '2026-12-01 10:00:00', 'docente@duocuc.cl'
FROM evento e, usuario u WHERE e.nombre = 'Trámites Digitales en Línea' AND u.correo = 'voluntario@duocuc.cl';

-- Proyecto del segundo docente.
INSERT INTO proyecto (id_coordinador, id_unidad, id_area, titulo, descripcion, fecha_inicio, fecha_termino, estado, creado_por, creado_en)
SELECT u.id_usuario, 1, 1, 'Huerto Urbano',
       'Jornadas de cultivo y recuperación de espacios comunitarios.',
       DATE '2026-11-15', DATE '2026-12-30', 'ACTIVO', 'docente2@duocuc.cl', TIMESTAMP '2026-11-15 09:00:00'
FROM usuario u WHERE u.correo = 'docente2@duocuc.cl';

INSERT INTO proyecto_responsable (id_proyecto, id_usuario, rol, asignado_en, asignado_por)
SELECT p.id_proyecto, u.id_usuario, 'DOCENTE', TIMESTAMP '2026-11-15 09:00:00', 'docente2@duocuc.cl'
FROM proyecto p, usuario u WHERE p.titulo = 'Huerto Urbano' AND u.correo = 'docente2@duocuc.cl';

INSERT INTO proyecto_responsable (id_proyecto, id_usuario, rol, asignado_en, asignado_por)
SELECT p.id_proyecto, u.id_usuario, 'VOLUNTARIO', TIMESTAMP '2026-11-15 09:00:00', 'docente2@duocuc.cl'
FROM proyecto p, usuario u WHERE p.titulo = 'Huerto Urbano' AND u.correo = 'voluntario@duocuc.cl';

INSERT INTO evento (id_proyecto, nombre, descripcion, fecha_inicio, fecha_termino, cupos_maximos, recinto, direccion, region, comuna, latitud, longitud, radio_validacion_metros, estado, creado_por, creado_en)
SELECT p.id_proyecto, 'Jornada de Huerto',
       'Preparación de almácigos y limpieza del espacio comunitario.',
       TIMESTAMP '2026-12-10 09:30:00', TIMESTAMP '2026-12-10 12:30:00',
       30, 'Plaza Los Aromos', 'Av. Los Aromos 456', 'Metropolitana', 'Santiago',
       -33.455000, -70.660000, 100, 'PROGRAMADO', 'docente2@duocuc.cl', TIMESTAMP '2026-11-15 09:00:00'
FROM proyecto p WHERE p.titulo = 'Huerto Urbano';

INSERT INTO evento_responsable (id_evento, id_usuario, rol, asignado_en, asignado_por)
SELECT e.id_evento, u.id_usuario, 'DOCENTE', TIMESTAMP '2026-11-15 09:00:00', 'docente2@duocuc.cl'
FROM evento e, usuario u WHERE e.nombre = 'Jornada de Huerto' AND u.correo = 'docente2@duocuc.cl';

INSERT INTO evento_responsable (id_evento, id_usuario, rol, asignado_en, asignado_por)
SELECT e.id_evento, u.id_usuario, 'VOLUNTARIO', TIMESTAMP '2026-11-15 09:00:00', 'docente2@duocuc.cl'
FROM evento e, usuario u WHERE e.nombre = 'Jornada de Huerto' AND u.correo = 'voluntario@duocuc.cl';
