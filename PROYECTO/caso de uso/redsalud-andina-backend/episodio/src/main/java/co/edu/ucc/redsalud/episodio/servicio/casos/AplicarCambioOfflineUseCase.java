package co.edu.ucc.redsalud.episodio.servicio.casos;

import java.time.Instant;

public interface AplicarCambioOfflineUseCase {

    Respuesta aplicar(Solicitud solicitud);

    record Solicitud(String episodioId, String usuarioId, String tipo, String valor, Instant sello) {}

    record Respuesta(int codigo, boolean actualizado, boolean conflicto, String ganador, String desplazado) {
        public static Respuesta rechazada(int codigo) {
            return new Respuesta(codigo, false, false, null, null);
        }

        public static Respuesta aceptada(boolean actualizado, String ganador, String desplazado) {
            return new Respuesta(201, actualizado, desplazado != null, ganador, desplazado);
        }
    }
}
