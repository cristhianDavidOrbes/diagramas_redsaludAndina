package co.edu.ucc.redsalud.episodio.mensajeria.salida;

import co.edu.ucc.redsalud.episodio.mensajeria.contrato.AccesoPacientePort;
import java.util.Map;
import org.springframework.integration.core.MessagingTemplate;
import org.springframework.messaging.MessageChannel;

public class AccesoPacientePorBus implements AccesoPacientePort {

    private final MessagingTemplate mensajes;

    public AccesoPacientePorBus(MessageChannel canal) {
        mensajes = new MessagingTemplate(canal);
        mensajes.setReceiveTimeout(3_000);
    }

    @Override
    public boolean autorizado(String usuarioId, String pacienteId, String recursoId) {
        return Boolean.TRUE.equals(mensajes.convertSendAndReceive(Map.of(
                "usuarioId", usuarioId, "pacienteId", pacienteId, "recursoId", recursoId), Boolean.class));
    }
}
