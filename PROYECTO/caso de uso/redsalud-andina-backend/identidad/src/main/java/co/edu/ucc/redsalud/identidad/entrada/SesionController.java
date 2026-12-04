package co.edu.ucc.redsalud.identidad.entrada;

import co.edu.ucc.redsalud.identidad.politica.IdentidadException;
import co.edu.ucc.redsalud.identidad.servicio.casos.ConsultarPerfilUseCase;
import co.edu.ucc.redsalud.identidad.servicio.casos.ConsultarPerfilUseCase.Perfil;
import co.edu.ucc.redsalud.identidad.servicio.casos.EmitirTokenDemoUseCase;
import java.security.Principal;
import java.util.Map;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SesionController {
    private final EmitirTokenDemoUseCase emisor;
    private final ConsultarPerfilUseCase perfiles;

    public SesionController(EmitirTokenDemoUseCase emisor, ConsultarPerfilUseCase perfiles) {
        this.emisor = emisor;
        this.perfiles = perfiles;
    }

    @PostMapping({"/auth/token", "/api/v1/identidad/token"})
    public ResponseEntity<Map<String, String>> emitirToken(@RequestBody TokenRequest req) {
        try {
            String jwt = emisor.emitirToken(req.usuarioId(), req.contrasena());
            return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                    .body(Map.of("token", jwt, "tipo", "Bearer", "algoritmo", "RS256"));
        } catch (IdentidadException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).cacheControl(CacheControl.noStore())
                    .body(Map.of("error", "Credenciales incorrectas"));
        }
    }

    @GetMapping("/api/v1/identidad/perfil")
    public ResponseEntity<Perfil> perfil(Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).cacheControl(CacheControl.noStore()).build();
        }
        return perfiles.consultarPerfil(principal.getName())
                .map(perfil -> ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(perfil))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.FORBIDDEN).cacheControl(CacheControl.noStore()).build());
    }

    public record TokenRequest(String usuarioId, String contrasena) {}
}
