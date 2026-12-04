package co.edu.ucc.redsalud.episodio.persistencia;

import java.time.Instant;
import java.util.Optional;

public interface CambioClinicoRepository {

    enum Campo { NOTA_EVOLUCION, SIGNOS_VITALES }

    record CampoActual(String pacienteId, String valor, Instant sello) {}

    Optional<CampoActual> bloquearCampo(String episodioId, Campo campo);

    void actualizarCampo(String episodioId, Campo campo, String valor, Instant sello);
}
