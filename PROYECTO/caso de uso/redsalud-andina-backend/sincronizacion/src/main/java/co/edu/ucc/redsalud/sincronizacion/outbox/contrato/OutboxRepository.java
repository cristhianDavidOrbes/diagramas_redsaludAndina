package co.edu.ucc.redsalud.sincronizacion.outbox.contrato;

import co.edu.ucc.redsalud.sincronizacion.outbox.MensajeOutbox;
import java.util.List;

public interface OutboxRepository {

    void guardar(MensajeOutbox evento);

    List<MensajeOutbox> buscarPendientes();

    void marcarPublicado(String eventoId);
}
