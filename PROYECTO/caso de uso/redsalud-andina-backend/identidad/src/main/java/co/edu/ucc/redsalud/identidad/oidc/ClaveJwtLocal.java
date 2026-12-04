package co.edu.ucc.redsalud.identidad.oidc;

import co.edu.ucc.redsalud.identidad.politica.IdentidadException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;

final class ClaveJwtLocal {
    private ClaveJwtLocal() {}

    static KeyPair generar() {
        try {
            KeyPairGenerator generador = KeyPairGenerator.getInstance("RSA");
            generador.initialize(2048);
            return generador.generateKeyPair();
        } catch (NoSuchAlgorithmException ex) {
            throw new IdentidadException("RSA no disponible para emitir JWT");
        }
    }
}
