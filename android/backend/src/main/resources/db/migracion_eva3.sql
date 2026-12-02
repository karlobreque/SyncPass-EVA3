-- ============================================================
-- SyncPass · Migración EVA3 sobre la base Supabase existente
-- ============================================================
-- IMPORTANTE: este archivo NO recrea las tablas que ya usa la web.
-- Solo agrega lo que falta para que web y Android compartan el mismo
-- backend y el mismo esquema. Es seguro ejecutarlo más de una vez.
-- ============================================================

-- 1. Datos de auditoría y contacto que usa la app Android.
ALTER TABLE usuario ADD COLUMN IF NOT EXISTS cognito_sub TEXT;
ALTER TABLE usuario ADD COLUMN IF NOT EXISTS fecha_creacion TIMESTAMPTZ DEFAULT now();

ALTER TABLE proyecto ADD COLUMN IF NOT EXISTS creado_por TEXT;
ALTER TABLE proyecto ADD COLUMN IF NOT EXISTS creado_en TIMESTAMPTZ;

ALTER TABLE evento ADD COLUMN IF NOT EXISTS region TEXT;
ALTER TABLE evento ADD COLUMN IF NOT EXISTS comuna TEXT;
ALTER TABLE evento ADD COLUMN IF NOT EXISTS creado_por TEXT;
ALTER TABLE evento ADD COLUMN IF NOT EXISTS creado_en TIMESTAMPTZ;

-- 2. Idempotencia de la cola offline de Android.
ALTER TABLE asistencia ADD COLUMN IF NOT EXISTS identificador_operacion TEXT;
ALTER TABLE asistencia ADD COLUMN IF NOT EXISTS registrado_por TEXT;
ALTER TABLE asistencia ADD COLUMN IF NOT EXISTS estado_sincronizacion TEXT DEFAULT 'SINCRONIZADO';

ALTER TABLE encuesta ADD COLUMN IF NOT EXISTS fecha_respuesta TIMESTAMPTZ DEFAULT now();
ALTER TABLE encuesta ADD COLUMN IF NOT EXISTS estado_sincronizacion TEXT DEFAULT 'SINCRONIZADO';
ALTER TABLE encuesta ADD COLUMN IF NOT EXISTS identificador_operacion TEXT;

CREATE UNIQUE INDEX IF NOT EXISTS uq_asistencia_identificador
    ON asistencia (identificador_operacion)
    WHERE identificador_operacion IS NOT NULL;

-- 3. Responsables múltiples (docentes y voluntarios) de proyectos y eventos.
--    Son tablas nuevas, no reemplazan ninguna existente.
CREATE TABLE IF NOT EXISTS proyecto_responsable (
    id_proyecto INT NOT NULL REFERENCES proyecto (id_proyecto) ON DELETE CASCADE,
    id_usuario INT NOT NULL REFERENCES usuario (id_usuario),
    rol TEXT NOT NULL,
    asignado_en TIMESTAMPTZ NOT NULL DEFAULT now(),
    asignado_por TEXT,
    PRIMARY KEY (id_proyecto, id_usuario)
);

CREATE TABLE IF NOT EXISTS evento_responsable (
    id_evento INT NOT NULL REFERENCES evento (id_evento) ON DELETE CASCADE,
    id_usuario INT NOT NULL REFERENCES usuario (id_usuario),
    rol TEXT NOT NULL,
    asignado_en TIMESTAMPTZ NOT NULL DEFAULT now(),
    asignado_por TEXT,
    PRIMARY KEY (id_evento, id_usuario)
);

CREATE INDEX IF NOT EXISTS idx_proyecto_responsable_usuario ON proyecto_responsable (id_usuario);
CREATE INDEX IF NOT EXISTS idx_evento_responsable_usuario ON evento_responsable (id_usuario);

-- 4. Verificación rápida.
SELECT 'usuario' AS tabla, COUNT(*) FROM usuario
UNION ALL SELECT 'proyecto', COUNT(*) FROM proyecto
UNION ALL SELECT 'evento', COUNT(*) FROM evento
UNION ALL SELECT 'inscripcion', COUNT(*) FROM inscripcion;
