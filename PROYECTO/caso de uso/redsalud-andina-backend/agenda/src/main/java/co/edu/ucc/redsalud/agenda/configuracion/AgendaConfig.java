package co.edu.ucc.redsalud.agenda.configuracion;

import co.edu.ucc.redsalud.agenda.servicio.casos.ReservarCupoUseCase;
import co.edu.ucc.redsalud.agenda.persistencia.CupoRepository;
import co.edu.ucc.redsalud.agenda.servicio.ReservarCupoService;
import co.edu.ucc.redsalud.agenda.persistencia.jpa.CupoJpaAdapter;
import co.edu.ucc.redsalud.agenda.persistencia.jpa.CupoJpaRepository;
import co.edu.ucc.redsalud.agenda.persistencia.memoria.CupoMemoriaAdapter;
import co.edu.ucc.redsalud.agenda.mensajeria.salida.PublicadorReservaBusAdapter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.messaging.MessageChannel;

@Configuration
public class AgendaConfig {

    @Bean
    @Profile("esqueleto")
    public CupoRepository cupoMemoriaRepository() {
        return new CupoMemoriaAdapter();
    }

    @Bean
    @Profile("postgres")
    public CupoRepository cupoJpaRepositoryAdapter(CupoJpaRepository jpa) {
        return new CupoJpaAdapter(jpa);
    }

    @Bean
    public ReservarCupoUseCase reservarCupoUseCase(
            CupoRepository repositorio, @Qualifier("agendaCupoReservado") MessageChannel reservas) {
        return new ReservarCupoService(repositorio, new PublicadorReservaBusAdapter(reservas));
    }
}
