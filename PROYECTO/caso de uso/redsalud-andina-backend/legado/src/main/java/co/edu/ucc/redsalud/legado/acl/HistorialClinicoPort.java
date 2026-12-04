package co.edu.ucc.redsalud.legado.acl;

import co.edu.ucc.redsalud.legado.historial.HistorialCanonico;
import java.util.Optional;

public interface HistorialClinicoPort {

    Optional<HistorialCanonico> consultarLegado(String pacienteId);
}
