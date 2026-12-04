package co.edu.ucc.redsalud.identidad.seguridad;

import co.edu.ucc.redsalud.identidad.servicio.casos.EvaluarAccesoAbacUseCase;

public class AbacGuard {
    private final EvaluarAccesoAbacUseCase useCase;

    public AbacGuard(EvaluarAccesoAbacUseCase useCase) {
        this.useCase = useCase;
    }

    public boolean permitir(String usuarioId, String pacienteId, String centro, String recurso, String motivo) {
        return useCase.evaluar(usuarioId, pacienteId, centro, recurso, motivo).permitido();
    }
}
