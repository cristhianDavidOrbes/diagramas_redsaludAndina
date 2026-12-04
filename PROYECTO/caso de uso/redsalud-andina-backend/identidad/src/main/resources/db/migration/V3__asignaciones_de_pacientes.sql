CREATE TABLE identidad.pacientes_asignados (
    usuario_id  VARCHAR(64) NOT NULL REFERENCES identidad.usuarios_clinicos (usuario_id) ON DELETE CASCADE,
    paciente_id VARCHAR(64) NOT NULL,
    PRIMARY KEY (usuario_id, paciente_id)
);

-- Asignaciones sintéticas para las cuentas clínicas de la demostración.
INSERT INTO identidad.pacientes_asignados (usuario_id, paciente_id)
SELECT usuario_id, 'PAC-001'
FROM identidad.usuarios_clinicos
WHERE (usuario_id = 'MED-RURAL-1' AND rol = 'MEDICO_RURAL')
   OR (usuario_id = 'ESP-CARD-1' AND rol = 'ESPECIALISTA');
