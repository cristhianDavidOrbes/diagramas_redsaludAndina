package co.edu.ucc.redsalud.episodio.configuracion;

import co.edu.ucc.redsalud.episodio.adjuntos.contrato.AdjuntoStoragePort;
import co.edu.ucc.redsalud.episodio.clinica.EpisodioClinico;
import co.edu.ucc.redsalud.episodio.persistencia.EpisodioRepository;
import co.edu.ucc.redsalud.episodio.servicio.RegistrarEpisodioService;
import org.springframework.transaction.annotation.Transactional;

public class RegistrarEpisodioTransaccional extends RegistrarEpisodioService {

    public RegistrarEpisodioTransaccional(EpisodioRepository repositorio, AdjuntoStoragePort storage,
                                         String region) {
        super(repositorio, storage, region);
    }

    @Override
    @Transactional
    public EpisodioClinico adjuntarExamen(String episodioId, String nombreArchivo, byte[] contenido) {
        return super.adjuntarExamen(episodioId, nombreArchivo, contenido);
    }
}
