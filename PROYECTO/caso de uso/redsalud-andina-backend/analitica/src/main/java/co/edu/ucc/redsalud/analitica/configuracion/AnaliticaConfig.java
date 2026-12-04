package co.edu.ucc.redsalud.analitica.configuracion;

import co.edu.ucc.redsalud.analitica.metricas.MicrometerAnaliticaAdapter;
import co.edu.ucc.redsalud.analitica.persistencia.MetricaUsoRepository;
import co.edu.ucc.redsalud.analitica.persistencia.jpa.MetricaCentroJpaAdapter;
import co.edu.ucc.redsalud.analitica.persistencia.jpa.MetricaCentroJpaRepository;
import co.edu.ucc.redsalud.analitica.servicio.ConsultarIndicadoresService;
import co.edu.ucc.redsalud.analitica.servicio.casos.ConsultarIndicadoresUseCase;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
public class AnaliticaConfig {

    @Bean
    @Profile("!postgres")
    public MetricaUsoRepository metricaUsoRepository(MeterRegistry registry) {
        return new MicrometerAnaliticaAdapter(registry);
    }

    @Bean
    @Profile("postgres")
    public MetricaUsoRepository metricaUsoPostgres(MetricaCentroJpaRepository jpa, MeterRegistry registry) {
        return new MetricaCentroJpaAdapter(jpa, registry);
    }

    @Bean
    public ConsultarIndicadoresUseCase consultarIndicadoresUseCase(MetricaUsoRepository repo) {
        return new ConsultarIndicadoresService(repo);
    }
}
