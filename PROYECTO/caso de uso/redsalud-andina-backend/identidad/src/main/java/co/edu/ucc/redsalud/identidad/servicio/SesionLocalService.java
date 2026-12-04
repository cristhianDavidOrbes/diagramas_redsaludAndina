package co.edu.ucc.redsalud.identidad.servicio;

import co.edu.ucc.redsalud.identidad.servicio.casos.ConsultarPerfilUseCase;
import co.edu.ucc.redsalud.identidad.servicio.casos.EmitirTokenDemoUseCase;
import co.edu.ucc.redsalud.identidad.credenciales.EmisorTokenPort;
import co.edu.ucc.redsalud.identidad.persistencia.IdentidadRepository;
import co.edu.ucc.redsalud.identidad.credenciales.VerificarCredencialesPort;
import co.edu.ucc.redsalud.identidad.politica.IdentidadException;
import co.edu.ucc.redsalud.identidad.politica.PrincipalClinico;
import java.util.Optional;

public class SesionLocalService implements EmitirTokenDemoUseCase, ConsultarPerfilUseCase {

    private final IdentidadRepository repositorio;
    private final EmisorTokenPort emisor;
    private final VerificarCredencialesPort credenciales;

    public SesionLocalService(IdentidadRepository repositorio, EmisorTokenPort emisor,
                              VerificarCredencialesPort credenciales) {
        this.repositorio = repositorio;
        this.emisor = emisor;
        this.credenciales = credenciales;
    }

    @Override
    public String emitirToken(String usuarioId, String contrasena) {
        if (!credenciales.coinciden(usuarioId, contrasena)) {
            throw new IdentidadException("Credenciales incorrectas");
        }
        PrincipalClinico principal = buscarUsuarioActivo(usuarioId)
                .orElseThrow(() -> new IdentidadException("Credenciales incorrectas"));
        return emisor.firmarJwt(principal.usuarioId());
    }

    @Override
    public Optional<Perfil> consultarPerfil(String usuarioId) {
        return buscarUsuarioActivo(usuarioId)
                .map(principal -> new Perfil(principal.usuarioId(), principal.rol(), principal.centroId(),
                        repositorio.puedeCrearUsuarios(principal.usuarioId())));
    }

    private Optional<PrincipalClinico> buscarUsuarioActivo(String usuarioId) {
        return repositorio.buscarPorId(usuarioId).filter(PrincipalClinico::activo);
    }
}
