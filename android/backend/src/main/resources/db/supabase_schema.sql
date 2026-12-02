-- ============================================================
-- SyncPass · Esquema canónico para Supabase (PostgreSQL)
-- ============================================================
-- Uso: proyecto Supabase nuevo o reconstrucción controlada.
-- Para una base que YA existe (la que usa la web), aplicar solo
-- db/migracion_eva3.sql, que es aditiva y no borra datos.
--
-- Los nombres de rol coinciden con los grupos de Cognito:
-- Administrador / Docente / Voluntario / Beneficiario.
-- ============================================================

CREATE TABLE IF NOT EXISTS rol (
    id_rol SERIAL PRIMARY KEY,
    nombre TEXT NOT NULL UNIQUE,
    descripcion TEXT
);

CREATE TABLE IF NOT EXISTS usuario (
    id_usuario SERIAL PRIMARY KEY,
    id_rol INT NOT NULL REFERENCES rol (id_rol),
    nombre_usuario TEXT NOT NULL,
    nombre_mostrar TEXT NOT NULL,
    correo TEXT NOT NULL UNIQUE,
    estado TEXT NOT NULL DEFAULT 'ACTIVO',
    cognito_sub TEXT,
    fecha_creacion TIMESTAMPTZ DEFAULT now()
);

CREATE TABLE IF NOT EXISTS unidad_vecinal (
    id_unidad SERIAL PRIMARY KEY,
    nombre TEXT NOT NULL,
    direccion_referencial TEXT,
    latitud NUMERIC(10, 6),
    longitud NUMERIC(10, 6)
);

CREATE TABLE IF NOT EXISTS area_tematica (
    id_area SERIAL PRIMARY KEY,
    nombre TEXT NOT NULL UNIQUE,
    descripcion TEXT
);

CREATE TABLE IF NOT EXISTS proyecto (
    id_proyecto SERIAL PRIMARY KEY,
    id_coordinador INT NOT NULL REFERENCES usuario (id_usuario),
    id_unidad INT NOT NULL REFERENCES unidad_vecinal (id_unidad),
    id_area INT NOT NULL REFERENCES area_tematica (id_area),
    titulo TEXT NOT NULL,
    descripcion TEXT,
    fecha_inicio DATE NOT NULL,
    fecha_termino DATE NOT NULL,
    estado TEXT NOT NULL DEFAULT 'ACTIVO',
    creado_por TEXT,
    creado_en TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS proyecto_responsable (
    id_proyecto INT NOT NULL REFERENCES proyecto (id_proyecto) ON DELETE CASCADE,
    id_usuario INT NOT NULL REFERENCES usuario (id_usuario),
    rol TEXT NOT NULL,
    asignado_en TIMESTAMPTZ NOT NULL DEFAULT now(),
    asignado_por TEXT,
    PRIMARY KEY (id_proyecto, id_usuario)
);

CREATE TABLE IF NOT EXISTS evento (
    id_evento SERIAL PRIMARY KEY,
    id_proyecto INT NOT NULL REFERENCES proyecto (id_proyecto) ON DELETE CASCADE,
    nombre TEXT NOT NULL,
    descripcion TEXT,
    fecha_inicio TIMESTAMP NOT NULL,
    fecha_termino TIMESTAMP NOT NULL,
    cupos_maximos INT NOT NULL DEFAULT 25,
    recinto TEXT,
    direccion TEXT,
    region TEXT,
    comuna TEXT,
    latitud NUMERIC(10, 6),
    longitud NUMERIC(10, 6),
    radio_validacion_metros INT NOT NULL DEFAULT 100,
    estado TEXT NOT NULL DEFAULT 'PROGRAMADO',
    creado_por TEXT,
    creado_en TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS evento_responsable (
    id_evento INT NOT NULL REFERENCES evento (id_evento) ON DELETE CASCADE,
    id_usuario INT NOT NULL REFERENCES usuario (id_usuario),
    rol TEXT NOT NULL,
    asignado_en TIMESTAMPTZ NOT NULL DEFAULT now(),
    asignado_por TEXT,
    PRIMARY KEY (id_evento, id_usuario)
);

CREATE TABLE IF NOT EXISTS inscripcion (
    id_inscripcion SERIAL PRIMARY KEY,
    id_usuario INT NOT NULL REFERENCES usuario (id_usuario),
    id_evento INT NOT NULL REFERENCES evento (id_evento) ON DELETE CASCADE,
    estado TEXT NOT NULL DEFAULT 'INSCRITO',
    fecha_inscripcion TIMESTAMPTZ DEFAULT now(),
    CONSTRAINT uq_inscripcion_usuario_evento UNIQUE (id_usuario, id_evento)
);

CREATE TABLE IF NOT EXISTS asistencia (
    id_asistencia SERIAL PRIMARY KEY,
    id_inscripcion INT NOT NULL UNIQUE REFERENCES inscripcion (id_inscripcion) ON DELETE CASCADE,
    fecha_marcacion TIMESTAMP NOT NULL,
    latitud NUMERIC(10, 6),
    longitud NUMERIC(10, 6),
    estado_validacion TEXT NOT NULL,
    estado_sincronizacion TEXT NOT NULL DEFAULT 'SINCRONIZADO',
    identificador_operacion TEXT UNIQUE,
    registrado_por TEXT
);

CREATE TABLE IF NOT EXISTS encuesta (
    id_encuesta SERIAL PRIMARY KEY,
    id_inscripcion INT NOT NULL UNIQUE REFERENCES inscripcion (id_inscripcion) ON DELETE CASCADE,
    calificacion INT NOT NULL CHECK (calificacion BETWEEN 1 AND 5),
    utilidad TEXT NOT NULL,
    comentarios TEXT,
    fecha_respuesta TIMESTAMPTZ DEFAULT now(),
    estado_sincronizacion TEXT NOT NULL DEFAULT 'SINCRONIZADO',
    identificador_operacion TEXT
);

CREATE INDEX IF NOT EXISTS idx_evento_proyecto ON evento (id_proyecto);
CREATE INDEX IF NOT EXISTS idx_inscripcion_evento ON inscripcion (id_evento);
CREATE INDEX IF NOT EXISTS idx_proyecto_responsable_usuario ON proyecto_responsable (id_usuario);
CREATE INDEX IF NOT EXISTS idx_evento_responsable_usuario ON evento_responsable (id_usuario);

-- Catálogo de roles. Los nombres deben coincidir con los grupos de Cognito.
INSERT INTO rol (nombre, descripcion) VALUES
    ('Administrador', 'Administra el sistema completo'),
    ('Docente', 'Crea y coordina proyectos y supervisa actividades'),
    ('Voluntario', 'Recibe a los asistentes por lista pre-establecida'),
    ('Beneficiario', 'Participa en actividades y responde encuestas')
ON CONFLICT (nombre) DO NOTHING;
