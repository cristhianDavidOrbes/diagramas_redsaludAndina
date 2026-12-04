package co.edu.ucc.redsalud.analitica.mensajeria.entrada;

import io.micrometer.core.instrument.MeterRegistry;
import java.util.Map;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public final class SuscriptorCupoReservado {

    private final MeterRegistry registro;

    public SuscriptorCupoReservado(MeterRegistry registro) {
        this.registro = registro;
    }

    @ServiceActivator(inputChannel = "agendaCupoReservado")
    public void registrarReserva(@Payload Map<String, String> evento) {
        registro.counter("redsalud.cupos.reservados", "centro", evento.get("centroId")).increment();
    }
}
