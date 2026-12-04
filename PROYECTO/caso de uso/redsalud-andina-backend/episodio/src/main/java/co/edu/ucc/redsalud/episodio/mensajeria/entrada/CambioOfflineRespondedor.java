package co.edu.ucc.redsalud.episodio.mensajeria.entrada;

import co.edu.ucc.redsalud.episodio.servicio.casos.AplicarCambioOfflineUseCase;
import co.edu.ucc.redsalud.episodio.servicio.casos.AplicarCambioOfflineUseCase.Solicitud;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import org.springframework.context.annotation.Profile;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.stereotype.Component;

@Component
@Profile("postgres")
public class CambioOfflineRespondedor {

    private final AplicarCambioOfflineUseCase cambios;

    public CambioOfflineRespondedor(AplicarCambioOfflineUseCase cambios) {
        this.cambios = cambios;
    }

    @ServiceActivator(inputChannel = "episodioAplicarCambioOffline")
    public Map<String, Object> responder(Map<String, String> datos) {
        var respuesta = cambios.aplicar(new Solicitud(datos.get("episodioId"), datos.get("usuarioId"),
                datos.get("tipo"), datos.get("valor"), Instant.parse(datos.get("sello"))));
        Map<String, Object> salida = new HashMap<>();
        salida.put("codigo", respuesta.codigo());
        salida.put("actualizado", respuesta.actualizado());
        salida.put("conflicto", respuesta.conflicto());
        salida.put("ganador", respuesta.ganador());
        salida.put("desplazado", respuesta.desplazado());
        return salida;
    }
}
