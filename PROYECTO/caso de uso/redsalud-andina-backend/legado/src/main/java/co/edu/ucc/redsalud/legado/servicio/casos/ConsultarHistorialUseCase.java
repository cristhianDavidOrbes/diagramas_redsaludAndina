package co.edu.ucc.redsalud.legado.servicio.casos;

import co.edu.ucc.redsalud.legado.historial.HistorialCanonico;

public interface ConsultarHistorialUseCase {

    HistorialCanonico consultar(String pacienteId, String motivo);
}
