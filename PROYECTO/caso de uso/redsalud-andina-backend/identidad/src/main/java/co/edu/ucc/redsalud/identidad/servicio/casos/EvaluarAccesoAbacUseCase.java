package co.edu.ucc.redsalud.identidad.servicio.casos;

import co.edu.ucc.redsalud.identidad.politica.DecisionAcceso;

public interface EvaluarAccesoAbacUseCase {

    DecisionAcceso evaluar(String usuarioId, String pacienteId, String centroRecurso, String recursoId, String motivo);

    DecisionAcceso exigirAccesoClinico(String usuarioId, String pacienteId, String centroRecurso,
                                       String recursoId, String motivo);
}
