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
