package co.edu.ucc.redsalud.episodio.adjuntos.postgres;

import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

final class CifradoAdjuntoLocal {
    private static final SecureRandom ALEATORIO = new SecureRandom();
    private final String claveBase64;

    CifradoAdjuntoLocal(String claveBase64) {
        this.claveBase64 = claveBase64;
    }

    byte[] generarNonce() {
        byte[] nonce = new byte[12];
        ALEATORIO.nextBytes(nonce);
        return nonce;
    }

    byte[] cifrar(byte[] contenido, byte[] nonce, byte[] metadatos) {
        return transformar(Cipher.ENCRYPT_MODE, contenido, nonce, metadatos);
    }

    byte[] descifrar(byte[] contenido, byte[] nonce, byte[] metadatos) {
        return transformar(Cipher.DECRYPT_MODE, contenido, nonce, metadatos);
    }

    private byte[] transformar(int modo, byte[] contenido, byte[] nonce, byte[] metadatos) {
        SecretKeySpec clave = leerClave();
        try {
            Cipher cifrador = Cipher.getInstance("AES/GCM/NoPadding");
            cifrador.init(modo, clave, new GCMParameterSpec(128, nonce));
            cifrador.updateAAD(metadatos);
            return cifrador.doFinal(contenido);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("No se pudo cifrar o autenticar el adjunto", ex);
        }
    }

    private SecretKeySpec leerClave() {
        String mensaje = "REDSALUD_ADJUNTOS_KEY debe contener una clave de 32 bytes codificada en Base64";
        byte[] clave;
        try {
            clave = Base64.getDecoder().decode(claveBase64);
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException(mensaje);
        }
        if (clave.length != 32) {
            throw new IllegalStateException(mensaje);
        }
        return new SecretKeySpec(clave, "AES");
    }
}
