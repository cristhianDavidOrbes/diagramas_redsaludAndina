ALTER TABLE legado.historial_read_model
    ADD COLUMN origen VARCHAR(32) NOT NULL DEFAULT 'NO_REGISTRADO';

-- Registro ficticio persistido para probar localmente la consulta de historial.
INSERT INTO legado.historial_read_model
    (paciente_id, resumen_antecedentes, sincronizado_en, ttl_segundos, origen)
VALUES
    ('PAC-001', 'Historial local de prueba de RedSalud Andina.',
     CURRENT_TIMESTAMP, 300, 'DATOS_PRUEBA_LOCALES')
ON CONFLICT (paciente_id) DO NOTHING;
