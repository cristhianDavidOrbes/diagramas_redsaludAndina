package co.edu.ucc.redsalud.interconsulta.servicio;

import co.edu.ucc.redsalud.interconsulta.servicio.casos.GestionarInterconsultaUseCase;
import co.edu.ucc.redsalud.interconsulta.persistencia.InterconsultaRepository;
import co.edu.ucc.redsalud.interconsulta.derivacion.EstadoDerivacion;
import co.edu.ucc.redsalud.interconsulta.derivacion.Interconsulta;
import co.edu.ucc.redsalud.interconsulta.derivacion.InterconsultaException;
import java.time.Instant;

public class GestionarInterconsultaService implements GestionarInterconsultaUseCase {

    private final InterconsultaRepository repositorio;

    public GestionarInterconsultaService(InterconsultaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Interconsulta solicitar(String id, String pacienteId, String centroOrigenId, String especialidad) {
        Interconsulta nueva = new Interconsulta(
                id, pacienteId, centroOrigenId, especialidad, EstadoDerivacion.SOLICITADA, Instant.now(), 0L);
        return repositorio.guardar(nueva);
    }

    @Override
    public Interconsulta avanzarEstado(String interconsultaId, EstadoDerivacion nuevoEstado) {
        Interconsulta actual = repositorio.buscarPorId(interconsultaId)
                .orElseThrow(() -> new InterconsultaException("Interconsulta no encontrada: " + interconsultaId));
        actual.avanzarA(nuevoEstado);
        return repositorio.guardar(actual);
    }

    @Override
    public void confirmarReserva(String interconsultaId, String pacienteId) {
        repositorio.buscarPorId(interconsultaId)
                .filter(interconsulta -> interconsulta.confirmarReservaPara(pacienteId))
                .ifPresent(repositorio::guardar);
    }
}
