package co.edu.ucc.redsalud.episodio.servicio.casos;

import co.edu.ucc.redsalud.episodio.clinica.EpisodioClinico;

public interface RegistrarEpisodioUseCase {

    EpisodioClinico registrar(String episodioId, String pacienteId, String centroId,
                              String notaEvolucion, String signosVitales);

    boolean correspondeAlPaciente(String episodioId, String pacienteId);

    EpisodioClinico adjuntarExamen(String episodioId, String nombreArchivo, byte[] contenido);
}
