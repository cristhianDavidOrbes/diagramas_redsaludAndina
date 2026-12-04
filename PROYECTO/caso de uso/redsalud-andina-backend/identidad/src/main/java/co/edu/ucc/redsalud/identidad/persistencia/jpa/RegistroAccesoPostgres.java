package co.edu.ucc.redsalud.identidad.persistencia.jpa;

import co.edu.ucc.redsalud.identidad.auditoria.RegistroDenegacionPort;
import co.edu.ucc.redsalud.identidad.politica.DecisionAcceso;
import java.sql.Timestamp;
import java.util.List;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

public class RegistroAccesoPostgres implements RegistroDenegacionPort {

    private final JdbcOperations jdbc;

    public RegistroAccesoPostgres(JdbcOperations jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarDecision(DecisionAcceso decision) {
        jdbc.update("""
                INSERT INTO identidad.decisiones_acceso
                    (usuario_id, recurso_id, motivo, razon, permitido, evaluado_en)
                VALUES (?, ?, ?, ?, ?, ?)
                """, decision.usuarioId(), decision.recursoId(), decision.motivo(), decision.razon(),
                decision.permitido(), Timestamp.from(decision.evaluadoEn()));
    }

    @Override
    public List<DecisionAcceso> listarDenegaciones() {
        return jdbc.query("""
                SELECT usuario_id, recurso_id, motivo, razon, evaluado_en
                FROM identidad.decisiones_acceso WHERE NOT permitido ORDER BY decision_id
                """, (fila, indice) -> new DecisionAcceso(false, fila.getString(1), fila.getString(2),
                fila.getString(3), fila.getString(4), fila.getTimestamp(5).toInstant()));
    }
}
