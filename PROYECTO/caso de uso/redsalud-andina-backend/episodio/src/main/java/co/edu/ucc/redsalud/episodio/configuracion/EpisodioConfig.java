package co.edu.ucc.redsalud.episodio.configuracion;

import co.edu.ucc.redsalud.episodio.servicio.casos.RegistrarEpisodioUseCase;
import co.edu.ucc.redsalud.episodio.adjuntos.contrato.AdjuntoStoragePort;
import co.edu.ucc.redsalud.episodio.persistencia.EpisodioRepository;
import co.edu.ucc.redsalud.episodio.servicio.RegistrarEpisodioService;
import co.edu.ucc.redsalud.episodio.adjuntos.s3.S3AdjuntoKmsAdapter;
import co.edu.ucc.redsalud.episodio.persistencia.jpa.EpisodioJpaAdapter;
import co.edu.ucc.redsalud.episodio.persistencia.jpa.EpisodioJpaRepository;
import co.edu.ucc.redsalud.episodio.persistencia.memoria.EpisodioMemoriaAdapter;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import software.amazon.awssdk.services.s3.S3Client;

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
    @Profile("postgres")
    public AdjuntoStoragePort s3AdjuntoStoragePort(
            ObjectProvider<S3Client> s3Provider,
            @Value("${redsalud.aws.s3-adjuntos-bucket}") String bucket,
            @Value("${redsalud.aws.kms-key-id}") String kmsKeyId,
            @Value("${redsalud.region-permitida}") String region) {
        S3Client s3 = s3Provider.getIfAvailable();
        return s3 != null ? new S3AdjuntoKmsAdapter(s3, bucket, kmsKeyId, region)
                : new EpisodioMemoriaAdapter(kmsKeyId, region);
    }

    @Bean
    public RegistrarEpisodioUseCase registrarEpisodioUseCase(
            EpisodioRepository repo, AdjuntoStoragePort storage,
            @Value("${redsalud.region-permitida}") String region) {
        return new RegistrarEpisodioService(repo, storage, region);
    }
}
