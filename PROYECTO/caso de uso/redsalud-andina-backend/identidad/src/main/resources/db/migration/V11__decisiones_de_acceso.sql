CREATE TABLE identidad.decisiones_acceso (
    decision_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id VARCHAR(64) NOT NULL,
    recurso_id TEXT,
    motivo TEXT,
    razon TEXT NOT NULL,
    permitido BOOLEAN NOT NULL,
    evaluado_en TIMESTAMPTZ NOT NULL
);
