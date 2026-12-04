package co.edu.ucc.redsalud.episodio.persistencia;

import co.edu.ucc.redsalud.episodio.clinica.EpisodioClinico;
import java.util.Optional;

public interface EpisodioRepository {

    Optional<EpisodioClinico> buscarPorId(String episodioId);

    EpisodioClinico guardar(EpisodioClinico episodio);
}
