package co.edu.ucc.redsalud.identidad.persistencia;

import co.edu.ucc.redsalud.identidad.politica.PrincipalClinico;
import java.util.Optional;

public interface IdentidadRepository {

    Optional<PrincipalClinico> buscarPorId(String usuarioId);

    PrincipalClinico guardar(PrincipalClinico principal);
}
