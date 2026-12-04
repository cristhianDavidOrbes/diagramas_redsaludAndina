package co.edu.ucc.redsalud.interconsulta.configuracion;

import co.edu.ucc.redsalud.interconsulta.servicio.casos.ConsultarDisponibilidadUseCase;
import co.edu.ucc.redsalud.interconsulta.servicio.casos.GestionarInterconsultaUseCase;
import co.edu.ucc.redsalud.interconsulta.persistencia.InterconsultaRepository;
import co.edu.ucc.redsalud.interconsulta.servicio.ConsultarDisponibilidadService;
import co.edu.ucc.redsalud.interconsulta.servicio.GestionarInterconsultaService;
import co.edu.ucc.redsalud.interconsulta.persistencia.jpa.InterconsultaJpaAdapter;
import co.edu.ucc.redsalud.interconsulta.persistencia.jpa.InterconsultaJpaRepository;
import co.edu.ucc.redsalud.interconsulta.persistencia.memoria.InterconsultaMemoriaAdapter;
import co.edu.ucc.redsalud.interconsulta.mensajeria.salida.ConsultarAgendaBusAdapter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.messaging.MessageChannel;

@Configuration
public class InterconsultaConfig {

    @Bean
    @Profile("esqueleto")
    public InterconsultaRepository interconsultaMemoriaRepository() {
        return new InterconsultaMemoriaAdapter();
    }

    @Bean
    @Profile("postgres")
    public InterconsultaRepository interconsultaJpaRepositoryAdapter(InterconsultaJpaRepository jpa) {
        return new InterconsultaJpaAdapter(jpa);
    }

    @Bean
    public ConsultarDisponibilidadUseCase consultarDisponibilidadUseCase(
            InterconsultaRepository repo, @Qualifier("agendaConsultarCupo") MessageChannel solicitudes) {
        return new ConsultarDisponibilidadService(repo, new ConsultarAgendaBusAdapter(solicitudes));
    }

    @Bean
    public GestionarInterconsultaUseCase gestionarInterconsultaUseCase(InterconsultaRepository repo) {
        return new GestionarInterconsultaService(repo);
    }
}
