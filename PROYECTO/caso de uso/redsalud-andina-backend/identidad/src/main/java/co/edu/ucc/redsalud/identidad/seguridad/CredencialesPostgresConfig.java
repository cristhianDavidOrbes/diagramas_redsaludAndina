package co.edu.ucc.redsalud.identidad.seguridad;

import co.edu.ucc.redsalud.identidad.auditoria.RegistroDenegacionPort;
import co.edu.ucc.redsalud.identidad.credenciales.postgres.CredencialesPostgres;
import co.edu.ucc.redsalud.identidad.persistencia.jpa.RegistroAccesoPostgres;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcOperations;

@Configuration
@Profile("postgres")
class CredencialesPostgresConfig {

    @Bean
    RegistroDenegacionPort registroAccesoPostgres(JdbcOperations jdbc) {
        return new RegistroAccesoPostgres(jdbc);
    }

    @Bean
    @DependsOnDatabaseInitialization
    CredencialesPostgres credencialesPostgres(JdbcOperations jdbc,
            @Value("${REDSALUD_PASSWORD_MEDICO:${REDSALUD_LOCAL_PASSWORD:}}") String medico,
            @Value("${REDSALUD_PASSWORD_ESPECIALISTA:${REDSALUD_LOCAL_PASSWORD:}}") String especialista,
            @Value("${REDSALUD_PASSWORD_ADMIN:${REDSALUD_LOCAL_PASSWORD:}}") String admin,
            @Value("${REDSALUD_PASSWORD_ADMIN_RED:}") String adminRed) {
        return new CredencialesPostgres(jdbc, Map.of(
                "MED-RURAL-1", medico, "ESP-CARD-1", especialista,
                "ADMIN-1", admin, "ADMIN-RED-1", adminRed));
    }
}
