package co.edu.ucc.redsalud.interconsulta.entrada;

import co.edu.ucc.redsalud.interconsulta.servicio.casos.ConsultarDisponibilidadUseCase;
import co.edu.ucc.redsalud.interconsulta.servicio.casos.GestionarInterconsultaUseCase;
import co.edu.ucc.redsalud.interconsulta.derivacion.DisponibilidadCupo;
import co.edu.ucc.redsalud.interconsulta.derivacion.EstadoDerivacion;
import co.edu.ucc.redsalud.interconsulta.derivacion.InterconsultaException;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/interconsultas")
public class InterconsultaController {

    private final GestionarInterconsultaUseCase useCase;
    private final ConsultarDisponibilidadUseCase disponibilidad;

    public InterconsultaController(GestionarInterconsultaUseCase useCase, ConsultarDisponibilidadUseCase disponibilidad) {
        this.useCase = useCase;
        this.disponibilidad = disponibilidad;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InterconsultaResponse solicitar(@RequestBody SolicitudRequest req) {
        return InterconsultaResponse.desde(useCase.solicitar(
                req.interconsultaId(), req.pacienteId(), req.centroOrigenId(), req.especialidad()));
    }

    @PatchMapping("/{id}/estado/{nuevoEstado}")
    public InterconsultaResponse avanzar(@PathVariable String id, @PathVariable EstadoDerivacion nuevoEstado) {
        return InterconsultaResponse.desde(useCase.avanzarEstado(id, nuevoEstado));
    }

    @GetMapping("/{id}/cupos/{cupoId}")
    public ResponseEntity<DisponibilidadResponse> consultarCupo(@PathVariable String id, @PathVariable String cupoId) {
        UUID correlationId = UUID.randomUUID();
        return ResponseEntity.of(disponibilidad.consultar(id, cupoId, correlationId)
                .map(cupo -> new DisponibilidadResponse(correlationId, cupo)));
    }

    @ExceptionHandler(InterconsultaException.class)
    public ResponseEntity<Map<String, String>> error(InterconsultaException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
    }

    public record DisponibilidadResponse(UUID correlationId, DisponibilidadCupo cupo) {}
    public record SolicitudRequest(String interconsultaId, String pacienteId, String centroOrigenId, String especialidad) {}
}
