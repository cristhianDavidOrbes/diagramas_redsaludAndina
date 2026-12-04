package co.edu.ucc.redsalud.episodio.mensajeria.entrada;

import co.edu.ucc.redsalud.episodio.servicio.casos.RegistrarEpisodioUseCase;
import java.util.Map;
import java.util.UUID;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@Component
public class EpisodioRespondedor {

    private final RegistrarEpisodioUseCase episodios;

    public EpisodioRespondedor(RegistrarEpisodioUseCase episodios) {
        this.episodios = episodios;
    }

    @ServiceActivator(inputChannel = "episodioVerificarPaciente")
    public Message<Boolean> responder(@Payload Map<String, String> solicitud,
                                     @Header("correlationId") UUID correlacion) {
        boolean verificado = episodios.correspondeAlPaciente(solicitud.get("episodioId"), solicitud.get("pacienteId"));
        return MessageBuilder.withPayload(verificado).setHeader("correlationId", correlacion).build();
    }
}
