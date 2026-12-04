package co.edu.ucc.redsalud.interconsulta.servicio.casos;

import co.edu.ucc.redsalud.interconsulta.derivacion.EstadoDerivacion;
import co.edu.ucc.redsalud.interconsulta.derivacion.Interconsulta;

public interface GestionarInterconsultaUseCase {

    Interconsulta solicitar(String interconsultaId, String pacienteId, String centroOrigenId, String especialidad);

    Interconsulta avanzarEstado(String interconsultaId, EstadoDerivacion nuevoEstado);

    void confirmarReserva(String interconsultaId, String pacienteId);
}
