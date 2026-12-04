package co.edu.ucc.redsalud.analitica.persistencia.jpa;

import co.edu.ucc.redsalud.analitica.indicadores.MetricaCentro;
import co.edu.ucc.redsalud.analitica.persistencia.MetricaUsoRepository;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.List;
import org.springframework.data.domain.Sort;

public class MetricaCentroJpaAdapter implements MetricaUsoRepository {

    private final MetricaCentroJpaRepository jpa;
    private final MeterRegistry registry;

    public MetricaCentroJpaAdapter(MetricaCentroJpaRepository jpa, MeterRegistry registry) {
        this.jpa = jpa;
        this.registry = registry;
    }

    @Override
    public MetricaCentro guardar(MetricaCentro metrica) {
        jpa.guardarMetrica(metrica.centroId(), metrica.teleconsultas(),
                metrica.disponibilidadPct(), metrica.p95SyncMinutos());
        registry.counter("redsalud.teleconsultas.total", "centro", metrica.centroId())
                .increment(metrica.teleconsultas());
        return metrica;
    }

    @Override
    public List<MetricaCentro> listarTodas() {
        return jpa.findAll(Sort.by("centroId")).stream()
                .map(MetricaCentroJpaEntity::aDominio)
                .toList();
    }
}
