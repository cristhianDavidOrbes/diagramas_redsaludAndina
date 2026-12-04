package co.edu.ucc.redsalud.identidad.servicio.casos;

import co.edu.ucc.redsalud.identidad.politica.RolUsuario;
import java.util.Optional;

public interface ConsultarPerfilUseCase {

    Optional<Perfil> consultarPerfil(String usuarioId);

    record Perfil(String usuarioId, RolUsuario rol, String centroId, boolean puedeCrearUsuarios) {}
}
