CREATE TABLE auditoria.archivo_local (
    traza_id VARCHAR(64) PRIMARY KEY,
    ocurrido_en TIMESTAMPTZ NOT NULL,
    huella VARCHAR(64) NOT NULL,
    CONSTRAINT fk_archivo_traza FOREIGN KEY (traza_id)
        REFERENCES auditoria.trazas_acceso (traza_id) DEFERRABLE INITIALLY DEFERRED
);

CREATE FUNCTION auditoria.impedir_cambios_en_bitacora() RETURNS trigger
LANGUAGE plpgsql
AS $func$
BEGIN
    RAISE EXCEPTION 'La bitácora de auditoría es de solo inserción';
END;
$func$;

CREATE TRIGGER proteger_trazas
BEFORE UPDATE OR DELETE OR TRUNCATE ON auditoria.trazas_acceso
FOR EACH STATEMENT EXECUTE FUNCTION auditoria.impedir_cambios_en_bitacora();

CREATE TRIGGER proteger_archivo
BEFORE UPDATE OR DELETE OR TRUNCATE ON auditoria.archivo_local
FOR EACH STATEMENT EXECUTE FUNCTION auditoria.impedir_cambios_en_bitacora();
