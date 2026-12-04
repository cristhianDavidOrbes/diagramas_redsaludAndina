package co.edu.ucc.redsalud.receta.prescripcion;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Objects;

public record FirmaKms(String hashSha256, String kmsKeyId, Instant firmadaEn,
                       String algoritmo, String firmaBase64, String clavePublicaBase64) {

    public FirmaKms(String hashSha256, String kmsKeyId, Instant firmadaEn) {
        this(hashSha256, kmsKeyId, firmadaEn, null, null, null);
    }

    public FirmaKms {
        if (hashSha256 == null || hashSha256.isBlank()) {
            throw new RecetaException("Firma obligatoria para emitir receta");
        }
        Objects.requireNonNull(kmsKeyId, "kmsKeyId obligatorio");
        Objects.requireNonNull(firmadaEn, "firmadaEn obligatorio");
    }

    public static String huellaSha256(String contenido) {
        return huellaSha256(contenido.getBytes(StandardCharsets.UTF_8));
    }

    public static String huellaSha256(byte[] contenido) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(contenido);
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 no está disponible", ex);
        }
    }
}
