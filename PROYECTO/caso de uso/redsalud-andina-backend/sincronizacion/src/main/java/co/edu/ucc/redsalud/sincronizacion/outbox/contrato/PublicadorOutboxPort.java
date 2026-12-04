package co.edu.ucc.redsalud.sincronizacion.outbox.contrato;

import co.edu.ucc.redsalud.sincronizacion.outbox.MensajeOutbox;

public interface PublicadorOutboxPort {

    void publicarOrdenado(MensajeOutbox evento);
}
