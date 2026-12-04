CREATE TABLE episodio.adjuntos_locales (
    adjunto_id        UUID PRIMARY KEY,
    episodio_id       VARCHAR(64) NOT NULL REFERENCES episodio.episodios_clinicos (episodio_id) ON DELETE CASCADE,
    nombre_archivo    TEXT NOT NULL,
    nonce             BYTEA NOT NULL CHECK (octet_length(nonce) = 12),
    contenido_cifrado BYTEA NOT NULL CHECK (octet_length(contenido_cifrado) >= 16),
    creado_en         TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_adjuntos_locales_episodio ON episodio.adjuntos_locales (episodio_id);
