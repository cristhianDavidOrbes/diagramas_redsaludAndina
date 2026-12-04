package co.edu.ucc.redsalud.identidad.politica;

public class IdentidadException extends RuntimeException {

    public IdentidadException(String mensaje) {
        super(mensaje);
    }

    public static final class UsuarioExistente extends IdentidadException {
        public UsuarioExistente() {
            super("Ya existe un usuario con ese identificador");
        }
    }

    public static final class DatosInvalidos extends IdentidadException {
        public DatosInvalidos(String mensaje) {
            super(mensaje);
        }
    }
}
