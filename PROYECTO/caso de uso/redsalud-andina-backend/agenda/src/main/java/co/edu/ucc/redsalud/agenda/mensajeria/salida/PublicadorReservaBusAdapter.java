package co.edu.ucc.redsalud.agenda.mensajeria.salida;

import co.edu.ucc.redsalud.agenda.mensajeria.contrato.PublicarReservaPort;
import co.edu.ucc.redsalud.agenda.cupos.CupoEspecialista;
import java.util.Map;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public final class PublicadorReservaBusAdapter implements PublicarReservaPort {

    private static final System.Logger LOG = System.getLogger(PublicadorReservaBusAdapter.class.getName());
    private final MessageChannel reservas;

    public PublicadorReservaBusAdapter(MessageChannel reservas) {
        this.reservas = reservas;
    }

    @Override
    public void publicar(CupoEspecialista cupo) {
        Message<Map<String, String>> mensaje = MessageBuilder.withPayload(Map.of(
                "cupoId", cupo.cupoId(),
                "centroId", cupo.centroId(),
                "pacienteId", cupo.pacienteId(),
                "interconsultaId", cupo.interconsultaId())).build();
        if (TransactionSynchronizationManager.isActualTransactionActive()
                && TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    enviar(mensaje);
                }
            });
            return;
        }
        enviar(mensaje);
    }

    private void enviar(Message<?> mensaje) {
        try {
            if (!reservas.send(mensaje)) {
                LOG.log(System.Logger.Level.WARNING, "El canal rechazó el evento CupoReservado");
            }
        } catch (RuntimeException error) {
            LOG.log(System.Logger.Level.WARNING,
                    "No se pudo publicar el evento CupoReservado ({0})", error.getClass().getSimpleName());
        }
    }
}
