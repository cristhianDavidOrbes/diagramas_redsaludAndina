package co.edu.ucc.redsalud.identidad.mensajeria.entrada;

import co.edu.ucc.redsalud.identidad.servicio.casos.EvaluarAccesoAbacUseCase;
import java.util.Map;
import org.springframework.context.annotation.Profile;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.stereotype.Component;

@Component
@Profile("postgres")
public class AccesoPacienteRespondedor {

    private final EvaluarAccesoAbacUseCase acceso;

    public AccesoPacienteRespondedor(EvaluarAccesoAbacUseCase acceso) {
        this.acceso = acceso;
    }

    @ServiceActivator(inputChannel = "identidadAutorizarPaciente")
    public boolean responder(Map<String, String> solicitud) {
        return acceso.evaluar(solicitud.get("usuarioId"), solicitud.get("pacienteId"), null,
                solicitud.get("recursoId"), "sincronización offline").permitido();
    }
}
