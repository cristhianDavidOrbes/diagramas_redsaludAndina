package co.edu.ucc.redsalud.identidad.seguridad;

import co.edu.ucc.redsalud.identidad.oidc.JwtLocalDemoAdapter;
import co.edu.ucc.redsalud.identidad.oidc.TraductorJwtOidc;
import co.edu.ucc.redsalud.identidad.servicio.casos.EvaluarAccesoAbacUseCase;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@Profile("esqueleto & !local & !postgres")
class SeguridadEsqueletoConfig {

    @Bean
    SecurityFilterChain seguridadEsqueleto(HttpSecurity http, EvaluarAccesoAbacUseCase acceso,
                                           JwtLocalDemoAdapter jwt) throws Exception {
        return http.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/api/v1/identidad/protegido/**")
                        .access((auth, ctx) -> evaluar(ctx.getRequest(), acceso, jwt, false))
                        .requestMatchers("/historial/**")
                        .access((auth, ctx) -> evaluar(ctx.getRequest(), acceso, jwt, true))
                        .anyRequest().permitAll())
                .build();
    }

    private AuthorizationDecision evaluar(HttpServletRequest req, EvaluarAccesoAbacUseCase acceso,
                                          JwtLocalDemoAdapter jwt, boolean permitirSinToken) {
        String auth = req.getHeader("Authorization");
        if (permitirSinToken && (auth == null || auth.isBlank())) {
            return new AuthorizationDecision(true);
        }
        String usuario = auth != null && auth.startsWith("Bearer ")
                ? new TraductorJwtOidc().usuarioId(jwt.decoder(), auth.substring(7))
                : req.getHeader("X-Usuario-Id");
        if (usuario == null) {
            return new AuthorizationDecision(false);
        }
        String uri = req.getRequestURI();
        String paciente = cabecera(req, "X-Paciente-Id", uri.substring(uri.lastIndexOf('/') + 1));
        String centro = cabecera(req, "X-Centro-Id", "CENTRO-01");
        String motivo = req.getParameter("motivo");
        motivo = cabecera(req, "X-Motivo", motivo == null ? "teleconsulta" : motivo);
        return new AuthorizationDecision(acceso.evaluar(usuario, paciente, centro, uri, motivo).permitido());
    }

    private String cabecera(HttpServletRequest req, String nombre, String defecto) {
        String valor = req.getHeader(nombre);
        return valor != null ? valor : defecto;
    }
}
