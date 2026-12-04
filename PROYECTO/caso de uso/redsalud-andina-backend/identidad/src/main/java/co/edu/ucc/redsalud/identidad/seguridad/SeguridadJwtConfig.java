package co.edu.ucc.redsalud.identidad.seguridad;

import co.edu.ucc.redsalud.identidad.oidc.JwtLocalDemoAdapter;
import co.edu.ucc.redsalud.identidad.servicio.casos.EvaluarAccesoAbacUseCase;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@Profile({"local", "postgres"})
class SeguridadJwtConfig {

    @Bean
    SecurityFilterChain seguridadJwt(HttpSecurity http, EvaluarAccesoAbacUseCase acceso,
                                     JwtLocalDemoAdapter jwt) throws Exception {
        return http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .oauth2ResourceServer(oauth -> oauth.jwt(config -> config.decoder(jwt.decoder())))
                .authorizeHttpRequests(a -> a
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/", "/index.html", "/*.js",
                                "/*.css", "/favicon.ico", "/assets/**", "/actuator/health").permitAll()
                        .requestMatchers("/auth/token", "/api/v1/identidad/token").permitAll()
                        .requestMatchers("/api/v1/identidad/protegido/**", "/historial/**")
                        .access((auth, contexto) -> evaluar(contexto.getRequest(), acceso, auth.get()))
                        .anyRequest().authenticated())
                .build();
    }

    private AuthorizationDecision evaluar(HttpServletRequest req, EvaluarAccesoAbacUseCase acceso,
                                          Authentication auth) {
        if (!(auth instanceof JwtAuthenticationToken jwt) || !jwt.isAuthenticated()) {
            return new AuthorizationDecision(false);
        }
        String uri = req.getRequestURI();
        String id = uri.substring(uri.lastIndexOf('/') + 1);
        String paciente = uri.startsWith("/api/v1/identidad/protegido/") && id.startsWith("HIST-")
                ? id.substring("HIST-".length()) : id;
        String motivo = req.getParameter("motivo");
        if (motivo == null) {
            motivo = req.getHeader("X-Motivo");
        }
        return new AuthorizationDecision(acceso.evaluar(jwt.getName(), paciente, null,
                uri, motivo == null ? "teleconsulta" : motivo).permitido());
    }
}
