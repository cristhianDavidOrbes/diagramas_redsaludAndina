package co.edu.ucc.redsalud.identidad.credenciales;

public interface VerificarCredencialesPort {

    boolean coinciden(String usuarioId, String contrasena);
}
