package co.edu.ucc.redsalud.episodio.persistencia.jpa;

import co.edu.ucc.redsalud.episodio.persistencia.CambioClinicoRepository;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcOperations;

public class CambioClinicoPostgresAdapter implements CambioClinicoRepository {

    private final JdbcOperations jdbc;

    public CambioClinicoPostgresAdapter(JdbcOperations jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<CampoActual> bloquearCampo(String id, Campo campo) {
        String sql = """
                SELECT paciente_id, %s, COALESCE(%s, actualizado_en)
                FROM episodio.episodios_clinicos WHERE episodio_id = ? FOR UPDATE
                """.formatted(columna(campo), reloj(campo));
        return jdbc.query(sql, (rs, fila) -> new CampoActual(
                rs.getString(1), rs.getString(2), rs.getTimestamp(3).toInstant()), id).stream().findFirst();
    }

    @Override
    public void actualizarCampo(String id, Campo campo, String valor, Instant sello) {
        String sql = """
                UPDATE episodio.episodios_clinicos
                SET %s = ?, %s = ?, actualizado_en = GREATEST(actualizado_en, ?), version = version + 1
                WHERE episodio_id = ?
                """.formatted(columna(campo), reloj(campo));
        Timestamp fecha = Timestamp.from(sello);
        jdbc.update(sql, valor, fecha, fecha, id);
    }

    private String columna(Campo campo) {
        return campo == Campo.NOTA_EVOLUCION ? "nota_evolucion" : "signos_vitales";
    }

    private String reloj(Campo campo) {
        return campo == Campo.NOTA_EVOLUCION ? "nota_sello" : "signos_sello";
    }
}
