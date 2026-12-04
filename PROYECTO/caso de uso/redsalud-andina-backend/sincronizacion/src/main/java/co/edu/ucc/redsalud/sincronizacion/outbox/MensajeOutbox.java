package co.edu.ucc.redsalud.sincronizacion.outbox;

import java.time.Instant;

public record MensajeOutbox(
        String eventoId,
        String agregadoId,
        String tipoEvento,
        String payload,
        boolean publicado,
        Instant creadoEn) {
}
