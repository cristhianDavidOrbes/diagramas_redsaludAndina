package co.edu.ucc.redsalud.interconsulta.entrada;

import co.edu.ucc.redsalud.interconsulta.derivacion.EstadoDerivacion;
import co.edu.ucc.redsalud.interconsulta.derivacion.Interconsulta;
import java.time.Instant;

public record InterconsultaResponse(
        String interconsultaId,
        String pacienteId,
        String centroOrigenId,
        String especialidad,
        EstadoDerivacion estado,
        Instant creadaEn,
        long version) {

    static InterconsultaResponse desde(Interconsulta interconsulta) {
        return new InterconsultaResponse(interconsulta.interconsultaId(), interconsulta.pacienteId(),
                interconsulta.centroOrigenId(), interconsulta.especialidad(), interconsulta.estado(),
                interconsulta.creadaEn(), interconsulta.version());
    }
}
