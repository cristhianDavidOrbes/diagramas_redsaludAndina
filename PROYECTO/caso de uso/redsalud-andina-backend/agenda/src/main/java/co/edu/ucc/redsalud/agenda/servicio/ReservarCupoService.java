package co.edu.ucc.redsalud.agenda.servicio;

import co.edu.ucc.redsalud.agenda.servicio.casos.ReservarCupoUseCase;
import co.edu.ucc.redsalud.agenda.persistencia.CupoRepository;
import co.edu.ucc.redsalud.agenda.mensajeria.contrato.PublicarReservaPort;
import co.edu.ucc.redsalud.agenda.cupos.AgendaException;
import co.edu.ucc.redsalud.agenda.cupos.CitaTelemedicina;
import co.edu.ucc.redsalud.agenda.cupos.CupoEspecialista;
import java.util.Optional;

public class ReservarCupoService implements ReservarCupoUseCase {

    private final CupoRepository repositorio;
    private final PublicarReservaPort publicadorReserva;

    public ReservarCupoService(CupoRepository repositorio) {
        this(repositorio, cupo -> {});
    }

    public ReservarCupoService(CupoRepository repositorio, PublicarReservaPort publicadorReserva) {
        this.repositorio = repositorio;
        this.publicadorReserva = publicadorReserva;
    }

    @Override
    public CupoEspecialista publicarCupo(CupoEspecialista cupo) {
        return repositorio.guardar(cupo);
    }

    @Override
    public Optional<CupoEspecialista> consultarCupo(String cupoId) {
        return repositorio.buscarPorId(cupoId);
    }

    @Override
    public CitaTelemedicina reservar(String cupoId, String pacienteId, String interconsultaId) {
        CupoEspecialista cupo = repositorio.buscarPorId(cupoId)
                .orElseThrow(() -> new AgendaException("Cupo no encontrado: " + cupoId));
        CitaTelemedicina cita = cupo.reservar(pacienteId, interconsultaId);
        CupoEspecialista guardado = repositorio.guardar(cupo);
        publicadorReserva.publicar(guardado);
        return cita;
    }
}
