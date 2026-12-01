CREATE TABLE apoyo.sst_informe_auditoria (
    id UUID PRIMARY KEY,
    asignacion_id UUID NOT NULL REFERENCES apoyo.sst_asignacion(id),
    tipo VARCHAR(16) NOT NULL CHECK (tipo IN ('GENERAL', 'EVIDENCIAS')),
    generado_en TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    generado_uid VARCHAR(255) NOT NULL,
    generado_nombre VARCHAR(255) NOT NULL,
    huella VARCHAR(64) NOT NULL
);

CREATE INDEX sst_informe_asignacion_idx
    ON apoyo.sst_informe_auditoria(asignacion_id, generado_en DESC);
