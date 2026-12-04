package co.edu.ucc.redsalud.episodio.entrada;

import co.edu.ucc.redsalud.episodio.adjuntos.AdjuntoCifrado;
import co.edu.ucc.redsalud.episodio.clinica.EpisodioClinico;
import java.time.Instant;

public record EpisodioResponse(
        String episodioId,
        String pacienteId,
        String centroId,
        String notaEvolucion,
        String signosVitales,
        AdjuntoCifrado adjunto,
        Instant actualizadoEn,
        long version) {

    static EpisodioResponse desde(EpisodioClinico episodio) {
        return new EpisodioResponse(episodio.episodioId(), episodio.pacienteId(), episodio.centroId(),
                episodio.notaEvolucion(), episodio.signosVitales(), episodio.adjunto(), episodio.actualizadoEn(),
                episodio.version());
    }
}
