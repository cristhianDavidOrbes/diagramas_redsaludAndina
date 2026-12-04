CREATE TABLE identidad.credenciales_locales (
    usuario_id VARCHAR(64) PRIMARY KEY
        REFERENCES identidad.usuarios_clinicos (usuario_id) ON DELETE CASCADE,
    clave_bcrypt VARCHAR(60) NOT NULL
);
