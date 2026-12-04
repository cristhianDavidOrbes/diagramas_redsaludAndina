package co.edu.ucc.redsalud.interconsulta.mensajeria.salida;

import co.edu.ucc.redsalud.interconsulta.mensajeria.contrato.ConsultarAgendaPort;
import co.edu.ucc.redsalud.interconsulta.derivacion.DisponibilidadCupo;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.integration.core.MessagingTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.support.MessageBuilder;

public final class ConsultarAgendaBusAdapter implements ConsultarAgendaPort {

    private static final String CORRELATION_ID = "correlationId";
    private static final long TIMEOUT_MILISEGUNDOS = 5_000;
    private final MessageChannel solicitudes;
    private final MessagingTemplate mensajeria;

    public ConsultarAgendaBusAdapter(MessageChannel solicitudes) {
        this.solicitudes = solicitudes;
        this.mensajeria = new MessagingTemplate();
        mensajeria.setSendTimeout(TIMEOUT_MILISEGUNDOS);
        mensajeria.setReceiveTimeout(TIMEOUT_MILISEGUNDOS);
    }

    @Override
    public Optional<DisponibilidadCupo> consultar(String cupoId, UUID correlationId) {
        Message<String> solicitud = MessageBuilder.withPayload(cupoId)
                .setHeader(CORRELATION_ID, correlationId)
                .build();
        Message<?> respuesta = mensajeria.sendAndReceive(solicitudes, solicitud);
        if (respuesta == null) {
            throw new IllegalStateException("Agenda no respondió a la consulta del cupo");
        }
        if (!correlationId.equals(respuesta.getHeaders().get(CORRELATION_ID))) {
            throw new IllegalStateException("La respuesta de Agenda tiene un identificador de correlación inesperado");
        }
        if (!(respuesta.getPayload() instanceof Map<?, ?> datos)
                || !(datos.get("encontrado") instanceof Boolean encontrado)) {
            throw new IllegalStateException("La respuesta de Agenda no indica si se encontró el cupo");
        }
        if (!encontrado) {
            return Optional.empty();
        }
        if (!cupoId.equals(datos.get("cupoId"))
                || !(datos.get("especialistaId") instanceof String especialistaId)
                || !(datos.get("centroId") instanceof String centroId)
                || !(datos.get("fechaHora") instanceof String fechaHora)
                || !(datos.get("disponible") instanceof Boolean disponible)) {
            throw new IllegalStateException("La respuesta de Agenda no contiene el detalle esperado del cupo");
        }
        return Optional.of(new DisponibilidadCupo(cupoId, especialistaId, centroId,
                Instant.parse(fechaHora), disponible));
    }
}
