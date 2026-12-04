package co.edu.ucc.redsalud.legado.configuracion;

import co.edu.ucc.redsalud.legado.servicio.casos.ConsultarHistorialUseCase;
import co.edu.ucc.redsalud.legado.acl.HistorialClinicoPort;
import co.edu.ucc.redsalud.legado.cache.ReadModelCachePort;
import co.edu.ucc.redsalud.legado.servicio.ConsultarHistorialService;
import co.edu.ucc.redsalud.legado.acl.memoria.LegadoMemoriaAdapter;
import co.edu.ucc.redsalud.legado.acl.soap.AdaptadorSoapResiliente;
import co.edu.ucc.redsalud.legado.acl.soap.TraductorLegadoSoap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import java.time.Duration;
import java.util.Optional;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.transport.http.HttpUrlConnectionMessageSender;

@Configuration
public class LegadoConfig {

    @Bean
    public TraductorLegadoSoap traductorLegadoSoap() {
        return new TraductorLegadoSoap();
    }

    @Bean
    @Profile("esqueleto")
    public LegadoMemoriaAdapter legadoMemoriaAdapter() {
        return new LegadoMemoriaAdapter();
    }

    @Bean
    @Profile("postgres")
    public HistorialClinicoPort adaptadorSoapResiliente(
            TraductorLegadoSoap traductor,
            @Value("${redsalud.legado.soap-uri:}") String soapUri) {
        if (soapUri.isBlank()) {
            return pacienteId -> Optional.empty();
        }
        HttpUrlConnectionMessageSender sender = new HttpUrlConnectionMessageSender();
        sender.setConnectionTimeout(Duration.ofSeconds(3));
        sender.setReadTimeout(Duration.ofSeconds(5));
        WebServiceTemplate ws = new WebServiceTemplate();
        ws.setMessageSender(sender);
        return new AdaptadorSoapResiliente(ws, traductor, soapUri);
    }

    @Bean
    public ConsultarHistorialUseCase consultarHistorialUseCase(
            ReadModelCachePort cache, HistorialClinicoPort legadoPort,
            @Value("${redsalud.legado.cache-ttl-segundos}") long ttlSegundos) {
        return new ConsultarHistorialService(cache, legadoPort, ttlSegundos);
    }
}
