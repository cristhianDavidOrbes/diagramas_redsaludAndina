package co.edu.ucc.redsalud.identidad.servicio;

import co.edu.ucc.redsalud.identidad.servicio.casos.EmitirTokenDemoUseCase;
import co.edu.ucc.redsalud.identidad.credenciales.EmisorTokenPort;
import co.edu.ucc.redsalud.identidad.persistencia.IdentidadRepository;
import co.edu.ucc.redsalud.identidad.credenciales.VerificarCredencialesPort;
import co.edu.ucc.redsalud.identidad.politica.IdentidadException;
import co.edu.ucc.redsalud.identidad.politica.PrincipalClinico;

public class EmitirTokenDemoService implements EmitirTokenDemoUseCase {

    private final IdentidadRepository repositorio;
    private final EmisorTokenPort emisor;
    private final VerificarCredencialesPort credenciales;

    public EmitirTokenDemoService(IdentidadRepository repositorio, EmisorTokenPort emisor,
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
        PrincipalClinico principal = repositorio.buscarPorId(usuarioId)
                .filter(PrincipalClinico::activo)
                .orElseThrow(() -> new IdentidadException("Credenciales incorrectas"));
        return emisor.firmarJwt(principal);
    }
}
