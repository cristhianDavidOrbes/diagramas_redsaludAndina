package co.edu.ucc.redsalud.receta.entrada;

import co.edu.ucc.redsalud.receta.servicio.casos.EmitirRecetaUseCase;
import co.edu.ucc.redsalud.receta.prescripcion.EstadoFarmacia;
import co.edu.ucc.redsalud.receta.prescripcion.FirmaKms;
import co.edu.ucc.redsalud.receta.prescripcion.RecetaException;
import co.edu.ucc.redsalud.receta.prescripcion.RecetaMedica;
import co.edu.ucc.redsalud.receta.prescripcion.VerificacionEpisodioNoDisponibleException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/recetas")
public class RecetaController {

    private final EmitirRecetaUseCase useCase;

    public RecetaController(EmitirRecetaUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    public ResponseEntity<RecetaResponse> emitir(@Valid @RequestBody EmitirRecetaRequest req) {
        RecetaMedica receta = useCase.emitir(
                req.recetaId(), req.episodioId(), req.pacienteId(), req.especialistaId(), req.medicamentos());
        return ResponseEntity.status(HttpStatus.CREATED).body(RecetaResponse.desde(receta));
    }

    @ExceptionHandler(RecetaException.class)
    public ResponseEntity<Map<String, String>> error(RecetaException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(VerificacionEpisodioNoDisponibleException.class)
    public ResponseEntity<Map<String, String>> verificacionNoDisponible(VerificacionEpisodioNoDisponibleException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("error", ex.getMessage()));
    }

    public record EmitirRecetaRequest(@NotBlank String recetaId, @NotBlank String episodioId,
                                      @NotBlank String pacienteId, @NotBlank String especialistaId,
                                      @NotBlank String medicamentos) {}

    public record RecetaResponse(String recetaId, String episodioId, String pacienteId, String especialistaId,
                                 String medicamentos, FirmaKms firma, boolean enviadaFarmacia, long version,
                                 EstadoFarmacia estadoFarmacia) {
        static RecetaResponse desde(RecetaMedica receta) {
            return new RecetaResponse(receta.recetaId(), receta.episodioId(), receta.pacienteId(),
                    receta.especialistaId(), receta.medicamentos(), receta.firma(), receta.enviadaFarmacia(),
                    receta.version(), receta.estadoFarmacia());
        }
    }
}
