package co.edu.ucc.redsalud.interconsulta.mensajeria.entrada;

import co.edu.ucc.redsalud.interconsulta.servicio.casos.GestionarInterconsultaUseCase;
import java.util.Map;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

@Component
public final class AgendarInterconsultaAlReservar {

    private final GestionarInterconsultaUseCase interconsultas;
    private final TransactionTemplate transaccion;

    public AgendarInterconsultaAlReservar(GestionarInterconsultaUseCase interconsultas,
                                          ObjectProvider<PlatformTransactionManager> transactionManagers) {
        this.interconsultas = interconsultas;
        PlatformTransactionManager transactionManager = transactionManagers.getIfAvailable();
        if (transactionManager == null) {
            this.transaccion = null;
        } else {
            this.transaccion = new TransactionTemplate(transactionManager);
            this.transaccion.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        }
    }

    @ServiceActivator(inputChannel = "agendaCupoReservado")
    public void confirmarReserva(@Payload Map<String, String> evento) {
        String interconsultaId = evento.get("interconsultaId");
        String pacienteId = evento.get("pacienteId");
        if (transaccion == null) {
            interconsultas.confirmarReserva(interconsultaId, pacienteId);
        } else {
            transaccion.executeWithoutResult(s -> interconsultas.confirmarReserva(interconsultaId, pacienteId));
        }
    }
}
