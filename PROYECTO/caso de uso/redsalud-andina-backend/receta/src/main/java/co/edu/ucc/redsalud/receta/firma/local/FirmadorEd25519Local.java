package co.edu.ucc.redsalud.receta.firma.local;

import co.edu.ucc.redsalud.receta.firma.FirmadorKmsPort;
import co.edu.ucc.redsalud.receta.prescripcion.FirmaKms;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.Signature;
import java.time.Instant;
import java.util.Base64;

public final class FirmadorEd25519Local implements FirmadorKmsPort {

    private static final String ALGORITMO = "Ed25519";
    private final KeyPair claves;
    private final String clavePublicaBase64;
    private final String keyId;

    public FirmadorEd25519Local(Path archivoClave) {
        this.claves = ClavesEd25519Archivo.cargarOCrear(archivoClave);
        byte[] publica = claves.getPublic().getEncoded();
        this.clavePublicaBase64 = Base64.getEncoder().encodeToString(publica);
        this.keyId = "local:ed25519:" + FirmaKms.huellaSha256(publica);
    }

    @Override
    public FirmaKms firmar(String contenido) {
        byte[] bytes = contenido.getBytes(StandardCharsets.UTF_8);
        try {
            Signature firma = Signature.getInstance(ALGORITMO);
            firma.initSign(claves.getPrivate());
            firma.update(bytes);
            return new FirmaKms(FirmaKms.huellaSha256(bytes), keyId, Instant.now(), ALGORITMO,
                    Base64.getEncoder().encodeToString(firma.sign()), clavePublicaBase64);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("No se pudo firmar la receta", ex);
        }
    }
}
