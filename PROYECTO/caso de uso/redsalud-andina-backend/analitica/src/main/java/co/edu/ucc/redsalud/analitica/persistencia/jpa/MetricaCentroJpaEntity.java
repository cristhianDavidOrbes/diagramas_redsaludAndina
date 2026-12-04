package co.edu.ucc.redsalud.analitica.persistencia.jpa;

import co.edu.ucc.redsalud.analitica.indicadores.MetricaCentro;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "metricas_centro", schema = "analitica")
public class MetricaCentroJpaEntity {

    @Id
    @Column(name = "centro_id", length = 64)
    private String centroId;

    @Column(nullable = false)
    private long teleconsultas;

    @Column(name = "disponibilidad_pct", nullable = false)
    private double disponibilidadPct;

    @Column(name = "p95_sync_minutos", nullable = false)
    private double p95SyncMinutos;

    protected MetricaCentroJpaEntity() {}

    MetricaCentro aDominio() {
        return new MetricaCentro(centroId, teleconsultas, disponibilidadPct, p95SyncMinutos);
    }
}
