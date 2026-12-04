package co.edu.ucc.redsalud.agenda.servicio.casos;

import co.edu.ucc.redsalud.agenda.cupos.CitaTelemedicina;
import co.edu.ucc.redsalud.agenda.cupos.CupoEspecialista;
import java.util.Optional;

public interface ReservarCupoUseCase {

    CupoEspecialista publicarCupo(CupoEspecialista cupo);

    Optional<CupoEspecialista> consultarCupo(String cupoId);

    CitaTelemedicina reservar(String cupoId, String pacienteId, String interconsultaId);
}
