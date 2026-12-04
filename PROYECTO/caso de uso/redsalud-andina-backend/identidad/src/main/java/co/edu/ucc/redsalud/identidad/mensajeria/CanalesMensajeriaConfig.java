package co.edu.ucc.redsalud.identidad.mensajeria;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.channel.PublishSubscribeChannel;
import org.springframework.integration.config.EnableIntegration;

@Configuration(proxyBeanMethods = false)
@EnableIntegration
public class CanalesMensajeriaConfig {

    @Bean
    DirectChannel agendaConsultarCupo() {
        return new DirectChannel();
    }

    @Bean
    DirectChannel episodioVerificarPaciente() {
        return new DirectChannel();
    }

    @Bean
    DirectChannel episodioAplicarCambioOffline() {
        return new DirectChannel();
    }

    @Bean
    DirectChannel identidadAutorizarPaciente() {
        return new DirectChannel();
    }

    @Bean
    PublishSubscribeChannel agendaCupoReservado() {
        var canal = new PublishSubscribeChannel();
        canal.setIgnoreFailures(true);
        return canal;
    }
}
