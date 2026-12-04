package co.edu.ucc.redsalud.identidad.entrada;

import co.edu.ucc.redsalud.identidad.politica.IdentidadException;
import co.edu.ucc.redsalud.identidad.politica.PrincipalClinico;
import co.edu.ucc.redsalud.identidad.politica.RolUsuario;
import co.edu.ucc.redsalud.identidad.servicio.casos.CrearUsuarioUseCase;
import co.edu.ucc.redsalud.identidad.servicio.casos.CrearUsuarioUseCase.UsuarioCreado;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.security.Principal;
import java.util.Map;
import java.util.Set;
import org.springframework.context.annotation.Profile;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("postgres")
public class GestionUsuariosController {

    private final CrearUsuarioUseCase usuarios;

    public GestionUsuariosController(CrearUsuarioUseCase usuarios) { this.usuarios = usuarios; }

    @PostMapping("/api/v1/identidad/usuarios")
    public ResponseEntity<UsuarioCreado> crear(@Valid @RequestBody AltaUsuario req, Principal principal) {
        var nuevo = new PrincipalClinico(req.usuarioId(), req.rol(), req.centroId(),
                req.especialidad(), req.pacientesAsignados(), true);
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore())
                .body(usuarios.crear(principal.getName(), nuevo, req.contrasena()));
    }

    @ExceptionHandler(IdentidadException.class)
    public ResponseEntity<Map<String, String>> error(IdentidadException ex) {
        HttpStatus estado = switch (ex) {
            case IdentidadException.UsuarioExistente ignorado -> HttpStatus.CONFLICT;
            case IdentidadException.DatosInvalidos ignorado -> HttpStatus.BAD_REQUEST;
            default -> HttpStatus.FORBIDDEN;
        };
        return ResponseEntity.status(estado).cacheControl(CacheControl.noStore())
                .body(Map.of("error", ex.getMessage()));
    }

    public record AltaUsuario(@NotBlank @Pattern(regexp = "\\S{1,64}") String usuarioId,
                              @NotBlank @Size(max = 72) String contrasena, @NotNull RolUsuario rol,
                              @NotBlank @Size(max = 64) String centroId, @Size(max = 64) String especialidad,
                              Set<@NotBlank @Size(max = 64) String> pacientesAsignados) {
        @Override
        public String toString() { return "AltaUsuario[usuarioId=" + usuarioId + "]"; }
    }
}
