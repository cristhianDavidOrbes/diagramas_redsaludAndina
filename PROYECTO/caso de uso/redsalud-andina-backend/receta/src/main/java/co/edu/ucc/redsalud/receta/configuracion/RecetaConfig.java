package co.edu.ucc.redsalud.receta.configuracion;

import co.edu.ucc.redsalud.receta.farmacia.DespachoFarmaciaPort;
import co.edu.ucc.redsalud.receta.firma.FirmadorKmsPort;
import co.edu.ucc.redsalud.receta.mensajeria.contrato.VerificarEpisodioPort;
import co.edu.ucc.redsalud.receta.persistencia.RecetaRepository;
import co.edu.ucc.redsalud.receta.persistencia.memoria.RecetaMemoriaAdapter;
import co.edu.ucc.redsalud.receta.servicio.EmitirRecetaService;
import co.edu.ucc.redsalud.receta.servicio.casos.EmitirRecetaUseCase;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
public class RecetaConfig {

    @Bean
    @Profile("esqueleto")
    public RecetaMemoriaAdapter recetaMemoriaAdapter(@Value("${redsalud.aws.kms-key-id}") String kmsKeyId) {
        return new RecetaMemoriaAdapter(kmsKeyId);
    }

    @Bean
    public EmitirRecetaUseCase emitirRecetaUseCase(
            RecetaRepository repo, FirmadorKmsPort firmador, DespachoFarmaciaPort farmacia,
            VerificarEpisodioPort episodios, ObjectProvider<PlatformTransactionManager> gestores) {
        EmitirRecetaService servicio = new EmitirRecetaService(repo, firmador, farmacia, episodios);
        PlatformTransactionManager gestor = gestores.getIfAvailable();
        if (gestor == null) return servicio;
        TransactionTemplate transaccion = new TransactionTemplate(gestor);
        return (receta, episodio, paciente, especialista, medicamentos) -> transaccion.execute(estado ->
                servicio.emitir(receta, episodio, paciente, especialista, medicamentos));
    }
}
