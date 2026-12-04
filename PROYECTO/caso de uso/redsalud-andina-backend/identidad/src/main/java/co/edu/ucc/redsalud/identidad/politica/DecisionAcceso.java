package co.edu.ucc.redsalud.identidad.politica;

import java.time.Instant;

public record DecisionAcceso(
        boolean permitido,
        String usuarioId,
        String recursoId,
        String motivo,
        String razon,
        Instant evaluadoEn) {
}
