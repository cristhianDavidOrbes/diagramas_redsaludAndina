package co.edu.ucc.redsalud.receta.mensajeria.salida;

import co.edu.ucc.redsalud.receta.mensajeria.contrato.VerificarEpisodioPort;
import co.edu.ucc.redsalud.receta.prescripcion.VerificacionEpisodioNoDisponibleException;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.integration.core.MessagingTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@Component
public class VerificarEpisodioAdapter implements VerificarEpisodioPort {

    private static final String CORRELATION_ID = "correlationId";
    private static final long ESPERA_MAXIMA_MS = 2000;
    private final MessageChannel canal;
    private final MessagingTemplate mensajeria;

    public VerificarEpisodioAdapter(@Qualifier("episodioVerificarPaciente") MessageChannel canal) {
        this.canal = canal;
        this.mensajeria = new MessagingTemplate();
        mensajeria.setSendTimeout(ESPERA_MAXIMA_MS);
        mensajeria.setReceiveTimeout(ESPERA_MAXIMA_MS);
    }

    @Override
    public boolean correspondeAlPaciente(String episodioId, String pacienteId) {
        UUID correlacion = UUID.randomUUID();
        var solicitud = MessageBuilder.withPayload(Map.of("episodioId", episodioId, "pacienteId", pacienteId))
                .setHeader(CORRELATION_ID, correlacion)
                .build();

        Message<?> respuesta;
        try {
            respuesta = mensajeria.sendAndReceive(canal, solicitud);
        } catch (MessagingException error) {
            throw new VerificacionEpisodioNoDisponibleException(error);
        }
        if (respuesta == null || !correlacion.equals(respuesta.getHeaders().get(CORRELATION_ID))
                || !(respuesta.getPayload() instanceof Boolean verificado)) {
            throw new VerificacionEpisodioNoDisponibleException();
        }
        return verificado;
    }
}
