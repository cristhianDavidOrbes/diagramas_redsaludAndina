package co.edu.ucc.redsalud.receta.configuracion;

import co.edu.ucc.redsalud.receta.servicio.casos.EmitirRecetaUseCase;
import co.edu.ucc.redsalud.receta.farmacia.DespachoFarmaciaPort;
import co.edu.ucc.redsalud.receta.firma.FirmadorKmsPort;
import co.edu.ucc.redsalud.receta.persistencia.RecetaRepository;
import co.edu.ucc.redsalud.receta.mensajeria.contrato.VerificarEpisodioPort;
import co.edu.ucc.redsalud.receta.servicio.EmitirRecetaService;
import co.edu.ucc.redsalud.receta.farmacia.sqs.SqsFarmaciaAdapter;
import co.edu.ucc.redsalud.receta.persistencia.jpa.RecetaJpaAdapter;
import co.edu.ucc.redsalud.receta.persistencia.jpa.RecetaJpaRepository;
import co.edu.ucc.redsalud.receta.persistencia.memoria.RecetaMemoriaAdapter;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;

@Configuration
public class RecetaConfig {

    @Bean
    @Profile("esqueleto")
    public RecetaMemoriaAdapter recetaMemoriaAdapter(@Value("${redsalud.aws.kms-key-id}") String kmsKeyId) {
        return new RecetaMemoriaAdapter(kmsKeyId);
    }

    @Bean
    @Profile("postgres")
    public RecetaRepository recetaJpaRepositoryAdapter(RecetaJpaRepository jpa) {
        return new RecetaJpaAdapter(jpa);
    }

    @Bean
    @Profile("postgres")
    public FirmadorKmsPort firmadorKmsPort(
            ObjectProvider<SqsAsyncClient> sqsProvider,
            @Value("${redsalud.aws.sqs-recetas-fifo}") String queueUrl,
            @Value("${redsalud.aws.kms-key-id}") String kmsKeyId) {
        SqsAsyncClient sqs = sqsProvider.getIfAvailable();
        return sqs != null ? new SqsFarmaciaAdapter(sqs, queueUrl, kmsKeyId) : new RecetaMemoriaAdapter(kmsKeyId);
    }

    @Bean
    @Profile("postgres")
    public DespachoFarmaciaPort despachoFarmaciaPort(
            ObjectProvider<SqsAsyncClient> sqsProvider,
            @Value("${redsalud.aws.sqs-recetas-fifo}") String queueUrl,
            @Value("${redsalud.aws.kms-key-id}") String kmsKeyId) {
        SqsAsyncClient sqs = sqsProvider.getIfAvailable();
        return sqs != null ? new SqsFarmaciaAdapter(sqs, queueUrl, kmsKeyId) : new RecetaMemoriaAdapter(kmsKeyId);
    }

    @Bean
    public EmitirRecetaUseCase emitirRecetaUseCase(
            RecetaRepository repo, FirmadorKmsPort firmador, DespachoFarmaciaPort farmacia,
            VerificarEpisodioPort episodios) {
        return new EmitirRecetaService(repo, firmador, farmacia, episodios);
    }
}
