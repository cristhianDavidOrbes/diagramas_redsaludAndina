package co.edu.ucc.redsalud.episodio.configuracion;

import co.edu.ucc.redsalud.episodio.mensajeria.salida.AccesoPacientePorBus;
import co.edu.ucc.redsalud.episodio.persistencia.jpa.CambioClinicoPostgresAdapter;
import co.edu.ucc.redsalud.episodio.servicio.AplicarCambioOfflineService;
import co.edu.ucc.redsalud.episodio.servicio.casos.AplicarCambioOfflineUseCase;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.messaging.MessageChannel;

@Configuration
@Profile("postgres")
class CambioClinicoConfig {

    @Bean
    AplicarCambioOfflineUseCase aplicarCambioOffline(JdbcOperations jdbc,
            @Qualifier("identidadAutorizarPaciente") MessageChannel autorizacion) {
        return new AplicarCambioOfflineService(
                new CambioClinicoPostgresAdapter(jdbc), new AccesoPacientePorBus(autorizacion));
    }
}
