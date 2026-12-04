package co.edu.ucc.redsalud.receta.configuracion;

import co.edu.ucc.redsalud.receta.farmacia.DespachoFarmaciaPort;
import co.edu.ucc.redsalud.receta.firma.FirmadorKmsPort;
import co.edu.ucc.redsalud.receta.firma.local.FirmadorEd25519Local;
import co.edu.ucc.redsalud.receta.persistencia.RecetaRepository;
import co.edu.ucc.redsalud.receta.persistencia.jpa.ColaFarmaciaPostgresAdapter;
import co.edu.ucc.redsalud.receta.persistencia.jpa.RecetaJpaAdapter;
import co.edu.ucc.redsalud.receta.persistencia.jpa.RecetaJpaRepository;
import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration(proxyBeanMethods = false)
@Profile("postgres")
class RecetaPostgresConfig {

    @Bean
    RecetaRepository recetaJpaRepositoryAdapter(RecetaJpaRepository jpa) {
        return new RecetaJpaAdapter(jpa);
    }

    @Bean
    FirmadorKmsPort firmadorLocal(
            @Value("${redsalud.local.receta.clave:${user.home}/.redsalud/local/receta-ed25519.key}") String ruta) {
        return new FirmadorEd25519Local(Path.of(ruta));
    }

    @Bean
    DespachoFarmaciaPort colaFarmaciaLocal(JdbcTemplate jdbc) {
        return new ColaFarmaciaPostgresAdapter(jdbc);
    }
}
