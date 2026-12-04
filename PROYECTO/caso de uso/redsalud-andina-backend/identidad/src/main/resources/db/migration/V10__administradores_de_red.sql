CREATE TABLE identidad.administradores_red (
    usuario_id VARCHAR(64) PRIMARY KEY
        REFERENCES identidad.usuarios_clinicos (usuario_id) ON DELETE CASCADE
);

INSERT INTO identidad.usuarios_clinicos (usuario_id, rol, centro_id, especialidad)
VALUES ('ADMIN-RED-1', 'ADMIN', 'CENTRO-01', 'NINGUNA');

INSERT INTO identidad.administradores_red (usuario_id) VALUES ('ADMIN-RED-1');
