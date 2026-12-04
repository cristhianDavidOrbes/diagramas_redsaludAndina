package co.edu.ucc.redsalud.sincronizacion.configuracion;

import co.edu.ucc.redsalud.sincronizacion.persistencia.jpa.ClaveIdempotenciaJpaRepository;
import co.edu.ucc.redsalud.sincronizacion.persistencia.jpa.ConflictoLwwJpaRepository;
import co.edu.ucc.redsalud.sincronizacion.persistencia.jpa.OutboxEventoJpaRepository;
import co.edu.ucc.redsalud.sincronizacion.persistencia.jpa.OutboxJpaAdapter;
import co.edu.ucc.redsalud.sincronizacion.persistencia.jpa.SincronizacionJpaAdapter;
import co.edu.ucc.redsalud.sincronizacion.persistencia.memoria.SincronizacionMemoriaAdapter;
import co.edu.ucc.redsalud.sincronizacion.servicio.SincronizarEpisodiosService;
import co.edu.ucc.redsalud.sincronizacion.servicio.casos.SincronizarEpisodiosUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
public class SincronizacionConfig {

    @Bean
    @Profile("esqueleto")
    public SincronizarEpisodiosUseCase sincronizacionDemostracion() {
        var memoria = new SincronizacionMemoriaAdapter();
        return new SincronizarEpisodiosService(memoria, memoria, memoria);
    }

    @Bean
    @Profile("postgres")
    public SincronizacionJpaAdapter sincronizacionJpaAdapter(
            ClaveIdempotenciaJpaRepository claves, ConflictoLwwJpaRepository conflictos) {
        return new SincronizacionJpaAdapter(claves, conflictos);
    }

    @Bean
    @Profile("postgres")
    OutboxJpaAdapter outboxPostgres(OutboxEventoJpaRepository eventos) {
        return new OutboxJpaAdapter(eventos);
    }
}
