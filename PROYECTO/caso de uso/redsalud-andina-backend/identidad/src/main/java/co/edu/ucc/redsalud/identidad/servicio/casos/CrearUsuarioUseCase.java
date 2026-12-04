package co.edu.ucc.redsalud.identidad.servicio.casos;

import co.edu.ucc.redsalud.identidad.politica.PrincipalClinico;
import co.edu.ucc.redsalud.identidad.politica.RolUsuario;

public interface CrearUsuarioUseCase {

    UsuarioCreado crear(String solicitante, PrincipalClinico nuevo, String contrasena);

    record UsuarioCreado(String usuarioId, RolUsuario rol, String centroId) {}
}
