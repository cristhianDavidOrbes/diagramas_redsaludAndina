package co.edu.ucc.redsalud.interconsulta.persistencia;

import co.edu.ucc.redsalud.interconsulta.derivacion.Interconsulta;
import java.util.Optional;

public interface InterconsultaRepository {

    Optional<Interconsulta> buscarPorId(String interconsultaId);

    Interconsulta guardar(Interconsulta interconsulta);
}
