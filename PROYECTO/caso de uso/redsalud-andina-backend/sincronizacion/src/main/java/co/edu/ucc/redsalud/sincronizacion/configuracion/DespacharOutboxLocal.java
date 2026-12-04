package co.edu.ucc.redsalud.sincronizacion.configuracion;

import co.edu.ucc.redsalud.sincronizacion.servicio.casos.SincronizarEpisodiosUseCase;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Profile("postgres")
class DespacharOutboxLocal {

    private final SincronizarEpisodiosUseCase sincronizacion;

    DespacharOutboxLocal(SincronizarEpisodiosUseCase sincronizacion) {
        this.sincronizacion = sincronizacion;
    }

    @Scheduled(fixedDelay = 1000)
    void publicarPendientes() {
        sincronizacion.drenarOutboxPendiente();
    }
}
