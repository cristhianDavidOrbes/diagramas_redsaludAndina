package co.edu.ucc.redsalud.auditoria.archivo.postgres;

import co.edu.ucc.redsalud.auditoria.archivo.ArchivoWormPort;
import co.edu.ucc.redsalud.auditoria.trazas.TrazaAccesoClinico;
import java.sql.Timestamp;
import org.springframework.jdbc.core.JdbcOperations;

public class ArchivoAuditoriaPostgres implements ArchivoWormPort {

    private final JdbcOperations jdbc;

    public ArchivoAuditoriaPostgres(JdbcOperations jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void archivarCompliance(TrazaAccesoClinico traza) {
        jdbc.update("""
                INSERT INTO auditoria.archivo_local (traza_id, ocurrido_en, huella)
                VALUES (?, ?, ?)
                """, traza.trazaId(), Timestamp.from(traza.ocurridoEn()), traza.hashActual());
    }
}
