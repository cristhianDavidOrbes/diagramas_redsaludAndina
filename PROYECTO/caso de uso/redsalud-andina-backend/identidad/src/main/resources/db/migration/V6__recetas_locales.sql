ALTER TABLE receta.recetas_medicas
    ADD COLUMN firma_algoritmo VARCHAR(32),
    ADD COLUMN firma_base64 TEXT,
    ADD COLUMN firma_clave_publica TEXT,
    ADD COLUMN encolada_farmacia BOOLEAN NOT NULL DEFAULT FALSE,
    ADD CONSTRAINT recetas_farmacia_estado_coherente CHECK (NOT (enviada_farmacia AND encolada_farmacia));

CREATE TABLE receta.pedidos_farmacia (
    receta_id VARCHAR(64) PRIMARY KEY REFERENCES receta.recetas_medicas(receta_id),
    encolada_en TIMESTAMPTZ NOT NULL DEFAULT now()
);
