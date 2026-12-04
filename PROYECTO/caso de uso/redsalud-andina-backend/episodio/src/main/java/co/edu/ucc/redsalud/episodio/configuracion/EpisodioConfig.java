package co.edu.ucc.redsalud.episodio.configuracion;

import co.edu.ucc.redsalud.episodio.servicio.casos.RegistrarEpisodioUseCase;
import co.edu.ucc.redsalud.episodio.adjuntos.contrato.AdjuntoStoragePort;
import co.edu.ucc.redsalud.episodio.persistencia.EpisodioRepository;
import co.edu.ucc.redsalud.episodio.servicio.RegistrarEpisodioService;
import co.edu.ucc.redsalud.episodio.persistencia.jpa.EpisodioJpaAdapter;
import co.edu.ucc.redsalud.episodio.persistencia.jpa.EpisodioJpaRepository;
import co.edu.ucc.redsalud.episodio.persistencia.memoria.EpisodioMemoriaAdapter;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class EpisodioConfig {

    @Bean
    @Profile("esqueleto")
    public EpisodioMemoriaAdapter episodioMemoriaAdapter(
            @Value("${redsalud.aws.kms-key-id}") String kmsKeyId,
            @Value("${redsalud.region-permitida}") String region) {
        return new EpisodioMemoriaAdapter(kmsKeyId, region);
    }

    @Bean
    @Profile("postgres")
    public EpisodioRepository episodioJpaRepositoryAdapter(
            EpisodioJpaRepository jpa,
            @Value("${redsalud.aws.kms-key-id}") String kmsKeyId,
            @Value("${redsalud.region-permitida}") String region) {
        return new EpisodioJpaAdapter(jpa, kmsKeyId, region);
    }

    @Bean
    public RegistrarEpisodioUseCase registrarEpisodioUseCase(
            EpisodioRepository repo, AdjuntoStoragePort storage,
            ObjectProvider<PlatformTransactionManager> transacciones,
            @Value("${redsalud.region-permitida}") String region) {
        return transacciones.getIfAvailable() != null
                ? new RegistrarEpisodioTransaccional(repo, storage, region)
                : new RegistrarEpisodioService(repo, storage, region);
    }
}
