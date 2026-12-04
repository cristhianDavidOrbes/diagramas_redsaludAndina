package co.edu.ucc.redsalud.episodio.adjuntos;

import co.edu.ucc.redsalud.episodio.error.EpisodioException;
import java.util.Objects;

public record AdjuntoCifrado(
        String s3Key,
        String kmsKeyId,
        String regionAws,
        boolean replicacionExterna) {

    public static final String PREFIJO_POSTGRES = "postgres:";
    public static final String ID_CLAVE_LOCAL = "local-aes-gcm-v1";

    public AdjuntoCifrado {
        Objects.requireNonNull(s3Key, "s3Key obligatorio");
        if (kmsKeyId == null || kmsKeyId.isBlank()) {
            throw new EpisodioException("Todo adjunto clínico exige un identificador de clave de cifrado");
        }
        if (replicacionExterna) {
            throw new EpisodioException("Prohibida replicación cross-region en adjuntos clínicos (ASR-6)");
        }
    }

    public void validarResidencia(String regionPermitida) {
        if (!Objects.equals(regionPermitida, regionAws)) {
            throw new EpisodioException("Residencia violada: región " + regionAws + " != " + regionPermitida);
        }
    }
}
