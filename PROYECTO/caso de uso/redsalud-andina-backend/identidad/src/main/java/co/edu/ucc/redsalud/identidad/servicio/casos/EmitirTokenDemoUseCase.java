package co.edu.ucc.redsalud.identidad.servicio.casos;

public interface EmitirTokenDemoUseCase {

    String emitirToken(String usuarioId, String contrasena);
}
