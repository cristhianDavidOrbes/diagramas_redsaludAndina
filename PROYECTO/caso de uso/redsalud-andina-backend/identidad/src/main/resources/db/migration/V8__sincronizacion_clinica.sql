ALTER TABLE episodio.episodios_clinicos ADD COLUMN nota_sello TIMESTAMPTZ;
ALTER TABLE episodio.episodios_clinicos ADD COLUMN signos_sello TIMESTAMPTZ;

UPDATE episodio.episodios_clinicos
SET nota_sello = actualizado_en, signos_sello = actualizado_en;

CREATE TABLE sincronizacion.cola_local (
    evento_id VARCHAR(64) PRIMARY KEY,
    agregado_id VARCHAR(64) NOT NULL,
    tipo_evento VARCHAR(64) NOT NULL,
    payload TEXT NOT NULL,
    encolado_en TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
