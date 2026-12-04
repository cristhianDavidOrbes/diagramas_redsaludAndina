package co.edu.ucc.redsalud.interconsulta.mensajeria.contrato;

import co.edu.ucc.redsalud.interconsulta.derivacion.DisponibilidadCupo;
import java.util.Optional;
import java.util.UUID;

public interface ConsultarAgendaPort {

    Optional<DisponibilidadCupo> consultar(String cupoId, UUID correlationId);
}
