package co.edu.ucc.redsalud.auditoria.configuracion;

import co.edu.ucc.redsalud.auditoria.servicio.casos.AuditarAccesoUseCase;
import co.edu.ucc.redsalud.auditoria.archivo.ArchivoWormPort;
import co.edu.ucc.redsalud.auditoria.persistencia.TrazaAuditoriaRepository;
import co.edu.ucc.redsalud.auditoria.servicio.AuditarAccesoService;
import co.edu.ucc.redsalud.auditoria.archivo.s3.S3ObjectLockWormAdapter;
import co.edu.ucc.redsalud.auditoria.archivo.postgres.ArchivoAuditoriaPostgres;
import co.edu.ucc.redsalud.auditoria.persistencia.jpa.AuditoriaJpaAdapter;
import co.edu.ucc.redsalud.auditoria.persistencia.jpa.TrazaAuditoriaJpaRepository;
import co.edu.ucc.redsalud.auditoria.persistencia.memoria.AuditoriaMemoriaAdapter;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.transaction.PlatformTransactionManager;
import software.amazon.awssdk.services.s3.S3Client;

@Configuration
public class AuditoriaConfig {

    @Bean
    @Profile("esqueleto")
    public AuditoriaMemoriaAdapter auditoriaMemoriaAdapter() { return new AuditoriaMemoriaAdapter(); }

    @Bean
    @Profile("postgres")
    public TrazaAuditoriaRepository auditoriaJpaRepositoryAdapter(TrazaAuditoriaJpaRepository jpa) {
        return new AuditoriaJpaAdapter(jpa);
    }

    @Bean
    @Profile("postgres")
    public ArchivoWormPort archivoAuditoria(JdbcOperations jdbc, ObjectProvider<S3Client> s3Provider,
                                           @Value("${redsalud.aws.s3-auditoria-bucket}") String bucket) {
        S3Client s3 = s3Provider.getIfAvailable();
        return s3 != null ? new S3ObjectLockWormAdapter(s3, bucket) : new ArchivoAuditoriaPostgres(jdbc);
    }

    @Bean
    public AuditarAccesoUseCase auditarAccesoUseCase(
            TrazaAuditoriaRepository repo, ArchivoWormPort worm, ObjectProvider<PlatformTransactionManager> tmProvider) {
        AuditarAccesoService servicio = new AuditarAccesoService(repo, worm);
        PlatformTransactionManager tm = tmProvider.getIfAvailable();
        return tm == null ? servicio : new AuditoriaTransaccional(servicio, tm);
    }
}
