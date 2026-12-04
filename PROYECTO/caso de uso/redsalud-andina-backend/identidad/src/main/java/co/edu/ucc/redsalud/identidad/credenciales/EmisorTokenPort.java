package co.edu.ucc.redsalud.identidad.credenciales;

public interface EmisorTokenPort {

    String firmarJwt(String usuarioId);
}
