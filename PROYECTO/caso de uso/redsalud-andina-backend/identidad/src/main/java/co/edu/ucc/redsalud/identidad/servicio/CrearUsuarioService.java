package co.edu.ucc.redsalud.identidad.servicio;

import co.edu.ucc.redsalud.identidad.credenciales.RegistrarCredencialPort;
import co.edu.ucc.redsalud.identidad.persistencia.IdentidadRepository;
import co.edu.ucc.redsalud.identidad.politica.IdentidadException;
import co.edu.ucc.redsalud.identidad.politica.PrincipalClinico;
import co.edu.ucc.redsalud.identidad.servicio.casos.CrearUsuarioUseCase;

public class CrearUsuarioService implements CrearUsuarioUseCase {

    private final IdentidadRepository usuarios;
    private final RegistrarCredencialPort credenciales;

    public CrearUsuarioService(IdentidadRepository usuarios, RegistrarCredencialPort credenciales) {
        this.usuarios = usuarios;
        this.credenciales = credenciales;
    }

    @Override
    public UsuarioCreado crear(String solicitante, PrincipalClinico nuevo, String contrasena) {
        if (!usuarios.puedeCrearUsuarios(solicitante)) {
            throw new IdentidadException("Solo Administración de Red puede crear usuarios");
        }
        if (!nuevo.rol().esClinico() && !nuevo.pacientesAsignados().isEmpty()) {
            throw new IdentidadException.DatosInvalidos("Solo los roles clínicos pueden tener pacientes asignados");
        }
        PrincipalClinico creado = usuarios.crear(nuevo);
        credenciales.registrar(creado.usuarioId(), contrasena);
        return new UsuarioCreado(creado.usuarioId(), creado.rol(), creado.centroId());
    }
}
