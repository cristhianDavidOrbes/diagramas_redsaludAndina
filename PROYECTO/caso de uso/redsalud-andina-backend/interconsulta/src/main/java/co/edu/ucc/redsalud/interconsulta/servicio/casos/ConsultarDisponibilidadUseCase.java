package co.edu.ucc.redsalud.interconsulta.servicio.casos;

import co.edu.ucc.redsalud.interconsulta.derivacion.DisponibilidadCupo;
import java.util.Optional;
import java.util.UUID;

public interface ConsultarDisponibilidadUseCase {

    Optional<DisponibilidadCupo> consultar(String interconsultaId, String cupoId, UUID correlationId);
}
