package co.edu.ucc.redsalud.analitica.configuracion;

import co.edu.ucc.redsalud.analitica.servicio.casos.ConsultarIndicadoresUseCase;
import co.edu.ucc.redsalud.analitica.persistencia.MetricaUsoRepository;
import co.edu.ucc.redsalud.analitica.servicio.ConsultarIndicadoresService;
import co.edu.ucc.redsalud.analitica.metricas.MicrometerAnaliticaAdapter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AnaliticaConfig {

    @Bean
    public MetricaUsoRepository metricaUsoRepository(MeterRegistry registry) {
        return new MicrometerAnaliticaAdapter(registry);
    }

    @Bean
    public ConsultarIndicadoresUseCase consultarIndicadoresUseCase(MetricaUsoRepository repo) {
        return new ConsultarIndicadoresService(repo);
    }
}
