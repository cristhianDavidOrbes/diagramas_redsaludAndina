package co.edu.ucc.redsalud.sincronizacion.servicio;

import co.edu.ucc.redsalud.sincronizacion.outbox.MensajeOutbox;
import co.edu.ucc.redsalud.sincronizacion.outbox.contrato.OutboxRepository;
import co.edu.ucc.redsalud.sincronizacion.outbox.contrato.PublicadorOutboxPort;
import java.util.List;

public class PublicarOutboxService {

    private final OutboxRepository outbox;
    private final PublicadorOutboxPort publicador;

    public PublicarOutboxService(OutboxRepository outbox, PublicadorOutboxPort publicador) {
        this.outbox = outbox;
        this.publicador = publicador;
    }

    public int drenarOutboxPendiente() {
        List<MensajeOutbox> pendientes = outbox.buscarPendientes();
        for (MensajeOutbox evento : pendientes) {
            publicador.publicarOrdenado(evento);
            outbox.marcarPublicado(evento.eventoId());
        }
        return pendientes.size();
    }
}
