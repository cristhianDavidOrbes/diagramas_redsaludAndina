package co.edu.ucc.redsalud.sincronizacion.configuracion;

import co.edu.ucc.redsalud.sincronizacion.lote.LoteSincronizacion;
import co.edu.ucc.redsalud.sincronizacion.lote.ResultadoSincronizacion;
import co.edu.ucc.redsalud.sincronizacion.mensajeria.salida.CambioClinicoPorBus;
import co.edu.ucc.redsalud.sincronizacion.outbox.contrato.OutboxRepository;
import co.edu.ucc.redsalud.sincronizacion.persistencia.jpa.ColaSyncPostgres;
import co.edu.ucc.redsalud.sincronizacion.persistencia.jpa.SincronizacionJpaAdapter;
import co.edu.ucc.redsalud.sincronizacion.servicio.AplicarLotePersistenteService;
import co.edu.ucc.redsalud.sincronizacion.servicio.PublicarOutboxService;
import co.edu.ucc.redsalud.sincronizacion.servicio.casos.SincronizarEpisodiosUseCase;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.messaging.MessageChannel;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
@Profile("postgres")
@EnableScheduling
class SincronizacionPostgresConfig {

    @Bean
    SincronizarEpisodiosUseCase sincronizarEnPostgres(SincronizacionJpaAdapter repositorio, OutboxRepository outbox,
            @Qualifier("episodioAplicarCambioOffline") MessageChannel canal,
            PlatformTransactionManager administrador, JdbcOperations jdbc) {
        var aplicador = new AplicarLotePersistenteService(repositorio, outbox, new CambioClinicoPorBus(canal));
        var publicador = new PublicarOutboxService(outbox, new ColaSyncPostgres(jdbc));
        var transaccion = new TransactionTemplate(administrador);
        return new SincronizarEpisodiosUseCase() {
            @Override
            public ResultadoSincronizacion sincronizar(LoteSincronizacion lote) {
                return sincronizar(lote, null);
            }

            @Override
            public ResultadoSincronizacion sincronizar(LoteSincronizacion lote, String usuarioId) {
                return transaccion.execute(estado -> aplicador.sincronizar(lote, usuarioId));
            }

            @Override
            public int drenarOutboxPendiente() {
                return transaccion.execute(estado -> publicador.drenarOutboxPendiente());
            }
        };
    }
}
