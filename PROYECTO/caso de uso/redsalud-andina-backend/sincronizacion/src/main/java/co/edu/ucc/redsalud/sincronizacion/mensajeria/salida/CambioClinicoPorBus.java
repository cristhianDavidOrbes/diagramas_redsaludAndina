package co.edu.ucc.redsalud.sincronizacion.mensajeria.salida;

import co.edu.ucc.redsalud.sincronizacion.lote.LoteSincronizacion;
import co.edu.ucc.redsalud.sincronizacion.mensajeria.contrato.AplicarCambioClinicoPort;
import java.util.Map;
import org.springframework.integration.core.MessagingTemplate;
import org.springframework.messaging.MessageChannel;

public class CambioClinicoPorBus implements AplicarCambioClinicoPort {

    private final MessagingTemplate mensajes;

    public CambioClinicoPorBus(MessageChannel canal) {
        mensajes = new MessagingTemplate(canal);
        mensajes.setReceiveTimeout(3_000);
    }

    @Override
    public Respuesta aplicar(LoteSincronizacion lote, String usuarioId) {
        Map<?, ?> respuesta = mensajes.convertSendAndReceive(Map.of("episodioId", lote.agregadoId(),
                "usuarioId", usuarioId, "tipo", lote.tipo().name(), "valor", lote.valorEntrante(),
                "sello", lote.selloTiempoCentro().toString()), Map.class);
        if (respuesta == null) {
            throw new IllegalStateException("Episodio no respondió a la sincronización");
        }
        return new Respuesta((Integer) respuesta.get("codigo"), (Boolean) respuesta.get("actualizado"),
                (Boolean) respuesta.get("conflicto"), (String) respuesta.get("ganador"),
                (String) respuesta.get("desplazado"));
    }
}
