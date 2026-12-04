package co.edu.ucc.redsalud.episodio.configuracion;

import co.edu.ucc.redsalud.episodio.adjuntos.contrato.AdjuntoStoragePort;
import co.edu.ucc.redsalud.episodio.adjuntos.postgres.AdjuntosPostgresAdapter;
import co.edu.ucc.redsalud.episodio.adjuntos.s3.S3AdjuntoKmsAdapter;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcOperations;
import software.amazon.awssdk.services.s3.S3Client;

@Configuration(proxyBeanMethods = false)
@Profile("postgres")
public class AdjuntosConfig {

    @Bean
    AdjuntoStoragePort adjuntoStoragePort(ObjectProvider<S3Client> s3Provider, JdbcOperations jdbc,
            @Value("${REDSALUD_ADJUNTOS_KEY:}") String claveLocal,
            @Value("${redsalud.aws.s3-adjuntos-bucket}") String bucket,
            @Value("${redsalud.aws.kms-key-id}") String kmsKeyId,
            @Value("${redsalud.region-permitida}") String region) {
        S3Client s3 = s3Provider.getIfAvailable();
        return s3 != null ? new S3AdjuntoKmsAdapter(s3, bucket, kmsKeyId, region)
                : new AdjuntosPostgresAdapter(jdbc, claveLocal, region);
    }
}
