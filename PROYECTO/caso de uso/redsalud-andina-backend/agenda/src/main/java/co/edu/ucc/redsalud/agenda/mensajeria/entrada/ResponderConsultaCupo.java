package co.edu.ucc.redsalud.agenda.mensajeria.entrada;

import co.edu.ucc.redsalud.agenda.servicio.casos.ReservarCupoUseCase;
import java.util.Map;
import java.util.UUID;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@Component
public final class ResponderConsultaCupo {

    private final ReservarCupoUseCase agenda;

    public ResponderConsultaCupo(ReservarCupoUseCase agenda) {
        this.agenda = agenda;
    }

    @ServiceActivator(inputChannel = "agendaConsultarCupo")
    public Message<Map<String, Object>> responder(String cupoId, @Header("correlationId") UUID correlationId) {
        Map<String, Object> resultado = agenda.consultarCupo(cupoId)
                .map(cupo -> Map.<String, Object>of(
                        "encontrado", true,
                        "cupoId", cupo.cupoId(),
                        "especialistaId", cupo.especialistaId(),
                        "centroId", cupo.centroId(),
                        "fechaHora", cupo.fechaHora().toString(),
                        "disponible", !cupo.reservado()))
                .orElseGet(() -> Map.of("encontrado", false));
        return MessageBuilder.withPayload(resultado).setHeader("correlationId", correlationId).build();
    }
}
