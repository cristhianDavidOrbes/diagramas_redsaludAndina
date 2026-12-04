package co.edu.ucc.redsalud.agenda.persistencia;

import co.edu.ucc.redsalud.agenda.cupos.CupoEspecialista;
import java.util.Optional;

public interface CupoRepository {

    Optional<CupoEspecialista> buscarPorId(String cupoId);

    CupoEspecialista guardar(CupoEspecialista cupo);
}
