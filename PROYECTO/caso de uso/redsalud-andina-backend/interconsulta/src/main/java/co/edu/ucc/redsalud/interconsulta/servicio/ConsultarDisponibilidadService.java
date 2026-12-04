package co.edu.ucc.redsalud.interconsulta.servicio;

import co.edu.ucc.redsalud.interconsulta.servicio.casos.ConsultarDisponibilidadUseCase;
import co.edu.ucc.redsalud.interconsulta.mensajeria.contrato.ConsultarAgendaPort;
import co.edu.ucc.redsalud.interconsulta.persistencia.InterconsultaRepository;
import co.edu.ucc.redsalud.interconsulta.derivacion.DisponibilidadCupo;
import java.util.Optional;
import java.util.UUID;

public final class ConsultarDisponibilidadService implements ConsultarDisponibilidadUseCase {

    private final InterconsultaRepository repositorio;
    private final ConsultarAgendaPort agenda;

    public ConsultarDisponibilidadService(InterconsultaRepository repositorio, ConsultarAgendaPort agenda) {
        this.repositorio = repositorio;
        this.agenda = agenda;
    }

    @Override
    public Optional<DisponibilidadCupo> consultar(String interconsultaId, String cupoId, UUID correlationId) {
        return repositorio.buscarPorId(interconsultaId).flatMap(ic -> agenda.consultar(cupoId, correlationId));
    }
}
