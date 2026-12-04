package co.edu.ucc.redsalud.identidad.persistencia;

import co.edu.ucc.redsalud.identidad.politica.PrincipalClinico;
import java.util.Optional;

public interface IdentidadRepository {

    Optional<PrincipalClinico> buscarPorId(String usuarioId);

    boolean puedeCrearUsuarios(String usuarioId);

    PrincipalClinico crear(PrincipalClinico principal);

    PrincipalClinico guardar(PrincipalClinico principal);
}
