package co.edu.ucc.redsalud.legado.persistencia.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "historial_read_model", schema = "legado")
public class HistorialReadModelJpaEntity {

    @Id
    @Column(name = "paciente_id", length = 64)
    private String pacienteId;

    @Column(name = "resumen_antecedentes", nullable = false, columnDefinition = "text")
    private String resumen;

    @Column(name = "sincronizado_en", nullable = false)
    private Instant sincronizadoEn;

    @Column(name = "ttl_segundos", nullable = false)
    private long ttlSegundos;

    @Column(nullable = false, length = 32)
    private String origen;

    protected HistorialReadModelJpaEntity() {}

    String pacienteId() { return pacienteId; }
    String resumen() { return resumen; }
    Instant sincronizadoEn() { return sincronizadoEn; }
    boolean esDatoDePrueba() { return "DATOS_PRUEBA_LOCALES".equals(origen); }
}
