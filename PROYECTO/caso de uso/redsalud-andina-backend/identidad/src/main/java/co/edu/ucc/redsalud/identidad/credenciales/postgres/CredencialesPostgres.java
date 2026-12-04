package co.edu.ucc.redsalud.identidad.credenciales.postgres;

import co.edu.ucc.redsalud.identidad.credenciales.RegistrarCredencialPort;
import co.edu.ucc.redsalud.identidad.credenciales.VerificarCredencialesPort;
import co.edu.ucc.redsalud.identidad.politica.IdentidadException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class CredencialesPostgres implements VerificarCredencialesPort, RegistrarCredencialPort {

    private final JdbcOperations jdbc;
    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();

    public CredencialesPostgres(JdbcOperations jdbc, Map<String, String> clavesIniciales) {
        this.jdbc = jdbc;
        clavesIniciales.forEach(this::crearSiFalta);
    }

    @Override
    public boolean coinciden(String usuarioId, String contrasena) {
        if (usuarioId == null || !valida(contrasena)) {
            return false;
        }
        return jdbc.query("SELECT clave_bcrypt FROM identidad.credenciales_locales WHERE usuario_id = ?",
                        (rs, fila) -> rs.getString(1), usuarioId).stream().findFirst()
                .map(hash -> bcrypt.matches(contrasena, hash)).orElse(false);
    }

    @Override
    public void registrar(String usuarioId, String contrasena) {
        if (!valida(contrasena)) {
            throw new IdentidadException.DatosInvalidos("La contraseña debe tener entre 1 y 72 bytes UTF-8");
        }
        jdbc.update("""
                INSERT INTO identidad.credenciales_locales (usuario_id, clave_bcrypt)
                VALUES (?, ?)
                """, usuarioId, bcrypt.encode(contrasena));
    }

    private void crearSiFalta(String usuarioId, String contrasena) {
        if (contrasena.isEmpty()) {
            return;
        }
        if (!valida(contrasena)) {
            throw new IllegalArgumentException("Contraseña local inválida para la cuenta " + usuarioId);
        }
        jdbc.update("""
                INSERT INTO identidad.credenciales_locales (usuario_id, clave_bcrypt)
                SELECT usuario_id, ? FROM identidad.usuarios_clinicos WHERE usuario_id = ?
                ON CONFLICT (usuario_id) DO NOTHING
                """, bcrypt.encode(contrasena), usuarioId);
    }

    private boolean valida(String contrasena) {
        return contrasena != null && !contrasena.isBlank() && contrasena.length() <= 72
                && contrasena.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
