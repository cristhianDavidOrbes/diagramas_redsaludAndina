package co.edu.ucc.redsalud.receta.prescripcion;

import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class ContenidoCanonicoReceta {

    private ContenidoCanonicoReceta() {}

    static String serializar(String recetaId, String episodioId, String pacienteId,
                              String especialistaId, String medicamentos) {
        return Stream.of(recetaId, episodioId, pacienteId, especialistaId, medicamentos)
                .map(ContenidoCanonicoReceta::campo)
                .collect(Collectors.joining("", "redsalud-receta-v1|", ""));
    }

    private static String campo(String valor) {
        return valor.getBytes(StandardCharsets.UTF_8).length + ":" + valor;
    }
}
