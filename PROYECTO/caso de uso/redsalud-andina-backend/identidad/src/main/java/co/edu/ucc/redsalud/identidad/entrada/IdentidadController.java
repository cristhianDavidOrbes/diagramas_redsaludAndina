package co.edu.ucc.redsalud.identidad.entrada;

import co.edu.ucc.redsalud.identidad.servicio.casos.EvaluarAccesoAbacUseCase;
import co.edu.ucc.redsalud.identidad.politica.DecisionAcceso;
import co.edu.ucc.redsalud.identidad.politica.IdentidadException;
import java.security.Principal;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class IdentidadController {
    private final EvaluarAccesoAbacUseCase useCase;

    public IdentidadController(EvaluarAccesoAbacUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping("/api/v1/identidad/evaluar")
    public ResponseEntity<DecisionAcceso> evaluar(@RequestBody EvaluacionRequest req, Principal principal) {
        String usuario = principal != null ? principal.getName() : req.usuarioId();
        String centro = principal == null ? req.centroRecurso() : null;
        return ResponseEntity.ok(useCase.exigirAccesoClinico(
                usuario, req.pacienteId(), centro, req.recursoId(), req.motivo()));
    }

    @GetMapping("/api/v1/identidad/protegido/{recursoId}")
    public ResponseEntity<Map<String, String>> recursoProtegido(@PathVariable String recursoId) {
        return ResponseEntity.ok(Map.of("recursoId", recursoId, "estado", "AUTORIZADO_ABAC"));
    }

    @ExceptionHandler(IdentidadException.class)
    public ResponseEntity<Map<String, String>> denegado(IdentidadException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", ex.getMessage()));
    }

    public record EvaluacionRequest(String usuarioId, String pacienteId, String centroRecurso,
                                    String recursoId, String motivo) {}
}
