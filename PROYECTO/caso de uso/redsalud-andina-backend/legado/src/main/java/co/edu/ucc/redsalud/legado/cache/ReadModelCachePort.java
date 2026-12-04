package co.edu.ucc.redsalud.legado.cache;

import co.edu.ucc.redsalud.legado.historial.HistorialCanonico;
import java.util.Optional;

public interface ReadModelCachePort {

    Optional<HistorialCanonico> buscar(String pacienteId);

    void guardar(HistorialCanonico historial);
}
