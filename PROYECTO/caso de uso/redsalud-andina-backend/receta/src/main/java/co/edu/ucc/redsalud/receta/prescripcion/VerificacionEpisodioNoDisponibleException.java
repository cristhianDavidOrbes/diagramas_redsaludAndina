package co.edu.ucc.redsalud.receta.prescripcion;

public class VerificacionEpisodioNoDisponibleException extends RuntimeException {

    public VerificacionEpisodioNoDisponibleException() {
        this(null);
    }

    public VerificacionEpisodioNoDisponibleException(Throwable causa) {
        super("No se pudo verificar el episodio. Inténtalo de nuevo.", causa);
    }
}
