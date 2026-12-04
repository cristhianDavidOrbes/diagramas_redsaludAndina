package co.edu.ucc.redsalud.sincronizacion.persistencia.jpa;

import co.edu.ucc.redsalud.sincronizacion.outbox.MensajeOutbox;
import co.edu.ucc.redsalud.sincronizacion.outbox.contrato.PublicadorOutboxPort;
import org.springframework.jdbc.core.JdbcOperations;

public class ColaSyncPostgres implements PublicadorOutboxPort {

    private final JdbcOperations jdbc;

    public ColaSyncPostgres(JdbcOperations jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void publicarOrdenado(MensajeOutbox evento) {
        jdbc.update("""
                INSERT INTO sincronizacion.cola_local (evento_id, agregado_id, tipo_evento, payload)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (evento_id) DO NOTHING
                """, evento.eventoId(), evento.agregadoId(), evento.tipoEvento(), evento.payload());
    }
}
