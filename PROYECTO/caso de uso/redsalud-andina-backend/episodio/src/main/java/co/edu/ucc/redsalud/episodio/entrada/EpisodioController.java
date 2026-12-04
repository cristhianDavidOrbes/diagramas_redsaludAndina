package co.edu.ucc.redsalud.episodio.entrada;

import co.edu.ucc.redsalud.episodio.servicio.casos.RegistrarEpisodioUseCase;
import co.edu.ucc.redsalud.episodio.clinica.EpisodioClinico;
import co.edu.ucc.redsalud.episodio.error.EpisodioException;
import co.edu.ucc.redsalud.episodio.adjuntos.AdjuntoCifrado;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/episodios")
public class EpisodioController {

    private final RegistrarEpisodioUseCase useCase;

    public EpisodioController(RegistrarEpisodioUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    public ResponseEntity<EpisodioResponse> registrar(@Valid @RequestBody NuevoEpisodioRequest req) {
        EpisodioClinico episodio = useCase.registrar(
                req.episodioId(), req.pacienteId(), req.centroId(), req.notaEvolucion(), req.signosVitales());
        return ResponseEntity.status(HttpStatus.CREATED).body(EpisodioResponse.desde(episodio));
    }

    @PostMapping("/{episodioId}/adjuntos")
    public ResponseEntity<EpisodioResponse> adjuntar(@PathVariable String episodioId,
                                                     @Valid @RequestBody AdjuntoRequest req) {
        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(req.contenidoBase64());
        } catch (IllegalArgumentException ex) {
            throw new EpisodioException("El adjunto debe enviarse en Base64 válido");
        }
        return ResponseEntity.ok(EpisodioResponse.desde(useCase.adjuntarExamen(episodioId, req.nombreArchivo(), bytes)));
    }

    @ExceptionHandler(EpisodioException.class)
    public ResponseEntity<Map<String, String>> error(EpisodioException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", ex.getMessage()));
    }

    public record NuevoEpisodioRequest(@NotBlank String episodioId, @NotBlank String pacienteId,
                                       @NotBlank String centroId, @NotNull String notaEvolucion,
                                       @NotNull String signosVitales) {}

    public record AdjuntoRequest(@NotBlank String nombreArchivo, @NotBlank String contenidoBase64) {}

    public record EpisodioResponse(String episodioId, String pacienteId, String centroId, String notaEvolucion,
                                   String signosVitales, AdjuntoCifrado adjunto, Instant actualizadoEn, long version) {
        static EpisodioResponse desde(EpisodioClinico episodio) {
            return new EpisodioResponse(episodio.episodioId(), episodio.pacienteId(), episodio.centroId(),
                    episodio.notaEvolucion(), episodio.signosVitales(), episodio.adjunto(), episodio.actualizadoEn(),
                    episodio.version());
        }
    }
}
