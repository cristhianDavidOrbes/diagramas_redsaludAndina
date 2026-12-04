package co.edu.ucc.redsalud.interconsulta.derivacion;

import java.time.Instant;

public record DisponibilidadCupo(
        String cupoId, String especialistaId, String centroId, Instant fechaHora, boolean disponible) {}
