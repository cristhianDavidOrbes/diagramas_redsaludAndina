package co.edu.ucc.redsalud.receta.persistencia.jpa;

import co.edu.ucc.redsalud.receta.prescripcion.FirmaKms;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.time.Instant;

@Embeddable
public class FirmaRecetaJpa {

    @Column(name = "firma_kms_hash", nullable = false, length = 128)
    private String hashSha256;

    @Column(name = "kms_key_id", nullable = false, length = 128)
    private String kmsKeyId;

    @Column(name = "firmada_en", nullable = false)
    private Instant firmadaEn;

    @Column(name = "firma_algoritmo", length = 32)
    private String algoritmo;

    @Column(name = "firma_base64", columnDefinition = "text")
    private String firmaBase64;

    @Column(name = "firma_clave_publica", columnDefinition = "text")
    private String clavePublicaBase64;

    protected FirmaRecetaJpa() {}

    FirmaRecetaJpa(FirmaKms firma) {
        this.hashSha256 = firma.hashSha256();
        this.kmsKeyId = firma.kmsKeyId();
        this.firmadaEn = firma.firmadaEn();
        this.algoritmo = firma.algoritmo();
        this.firmaBase64 = firma.firmaBase64();
        this.clavePublicaBase64 = firma.clavePublicaBase64();
    }

    FirmaKms aDominio() {
        return new FirmaKms(hashSha256, kmsKeyId, firmadaEn, algoritmo, firmaBase64, clavePublicaBase64);
    }
}
