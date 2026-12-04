package co.edu.ucc.redsalud.identidad.seguridad;

import co.edu.ucc.redsalud.identidad.auditoria.RegistroDenegacionPort;
import co.edu.ucc.redsalud.identidad.credenciales.EmisorTokenPort;
import co.edu.ucc.redsalud.identidad.credenciales.VerificarCredencialesPort;
import co.edu.ucc.redsalud.identidad.credenciales.local.CredencialesLocalesAdapter;
import co.edu.ucc.redsalud.identidad.persistencia.IdentidadRepository;
import co.edu.ucc.redsalud.identidad.persistencia.jpa.IdentidadJpaAdapter;
import co.edu.ucc.redsalud.identidad.persistencia.jpa.IdentidadJpaRepository;
import co.edu.ucc.redsalud.identidad.persistencia.memoria.IdentidadMemoriaAdapter;
import co.edu.ucc.redsalud.identidad.servicio.EvaluarAccesoAbacService;
import co.edu.ucc.redsalud.identidad.servicio.SesionLocalService;
import co.edu.ucc.redsalud.identidad.servicio.casos.EvaluarAccesoAbacUseCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@Configuration
@EnableMethodSecurity
public class IdentidadConfig {

    @Bean
    @Profile("esqueleto")
    public IdentidadMemoriaAdapter identidadMemoriaAdapter() {
        return new IdentidadMemoriaAdapter();
    }

    @Bean
    @Profile("postgres")
    public IdentidadJpaAdapter identidadJpaAdapter(IdentidadJpaRepository jpa) {
        return new IdentidadJpaAdapter(jpa);
    }

    @Bean
    @Profile("esqueleto")
    VerificarCredencialesPort credencialesDemo(@Value("${REDSALUD_LOCAL_PASSWORD:}") String contrasena) {
        return new CredencialesLocalesAdapter(contrasena.isEmpty() ? "RedSaludLocal2026!" : contrasena);
    }

    @Bean
    SesionLocalService sesionLocalService(IdentidadRepository repo,
                                        EmisorTokenPort emisor, VerificarCredencialesPort credenciales) {
        return new SesionLocalService(repo, emisor, credenciales);
    }

    @Bean
    EvaluarAccesoAbacUseCase evaluarAccesoAbacUseCase(IdentidadRepository repo, RegistroDenegacionPort reg) {
        return new EvaluarAccesoAbacService(repo, reg);
    }

    @Bean("abacGuard")
    AbacGuard abacGuard(EvaluarAccesoAbacUseCase useCase) { return new AbacGuard(useCase); }

    @Bean
    PoliticaAbacGate politicaAbacGate(EvaluarAccesoAbacUseCase useCase) { return new PoliticaAbacGate(useCase); }
}
