package co.edu.ucc.redsalud.sincronizacion.persistencia.jpa;

import co.edu.ucc.redsalud.sincronizacion.outbox.MensajeOutbox;
import co.edu.ucc.redsalud.sincronizacion.outbox.contrato.OutboxRepository;
import java.util.List;

public class OutboxJpaAdapter implements OutboxRepository {

    private final OutboxEventoJpaRepository eventos;

    public OutboxJpaAdapter(OutboxEventoJpaRepository eventos) {
        this.eventos = eventos;
    }

    @Override
    public void guardar(MensajeOutbox mensaje) {
        eventos.save(new OutboxEventoJpaEntity(mensaje.eventoId(), mensaje.agregadoId(), mensaje.tipoEvento(),
                mensaje.payload(), mensaje.publicado(), mensaje.creadoEn()));
    }

    @Override
    public List<MensajeOutbox> buscarPendientes() {
        return eventos.findByPublicadoFalseOrderByCreadoEnAsc().stream().map(e -> new MensajeOutbox(
                e.getEventoId(), e.getAgregadoId(), e.getTipoEvento(),
                e.getPayload(), e.isPublicado(), e.getCreadoEn())).toList();
    }

    @Override
    public void marcarPublicado(String eventoId) {
        eventos.findById(eventoId).ifPresent(evento -> {
            evento.marcarPublicado();
            eventos.save(evento);
        });
    }
}
