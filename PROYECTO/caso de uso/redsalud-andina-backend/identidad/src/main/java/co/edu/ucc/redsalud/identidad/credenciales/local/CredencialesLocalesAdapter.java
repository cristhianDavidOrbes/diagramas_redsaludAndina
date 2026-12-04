package co.edu.ucc.redsalud.identidad.credenciales.local;

import co.edu.ucc.redsalud.identidad.credenciales.VerificarCredencialesPort;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class CredencialesLocalesAdapter implements VerificarCredencialesPort {

    private static final Set<String> USUARIOS_DEMO = Set.of("MED-RURAL-1", "ESP-CARD-1", "ADMIN-1");
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final String hash;

    public CredencialesLocalesAdapter(String contrasenaDemo) {
        if (!contrasenaDemo.isEmpty() && !contrasenaValida(contrasenaDemo)) {
            throw new IllegalArgumentException("REDSALUD_LOCAL_PASSWORD debe tener entre 1 y 72 bytes UTF-8 y no estar en blanco");
        }
        this.hash = contrasenaDemo.isEmpty() ? null : encoder.encode(contrasenaDemo);
    }

    @Override
    public boolean coinciden(String usuarioId, String contrasena) {
        if (hash == null || !contrasenaValida(contrasena)) {
            return false;
        }
        boolean coincide = encoder.matches(contrasena, hash);
        return coincide && usuarioId != null && USUARIOS_DEMO.contains(usuarioId);
    }

    private static boolean contrasenaValida(String contrasena) {
        return contrasena != null && contrasena.length() <= 72 && !contrasena.isBlank()
                && contrasena.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
