package co.edu.ucc.redsalud.identidad.seguridad;

import co.edu.ucc.redsalud.identidad.servicio.casos.EmitirTokenDemoUseCase;
import co.edu.ucc.redsalud.identidad.servicio.casos.EvaluarAccesoAbacUseCase;
import co.edu.ucc.redsalud.identidad.credenciales.EmisorTokenPort;
import co.edu.ucc.redsalud.identidad.persistencia.IdentidadRepository;
import co.edu.ucc.redsalud.identidad.auditoria.RegistroDenegacionPort;
import co.edu.ucc.redsalud.identidad.credenciales.VerificarCredencialesPort;
import co.edu.ucc.redsalud.identidad.servicio.EmitirTokenDemoService;
import co.edu.ucc.redsalud.identidad.servicio.EvaluarAccesoAbacService;
import co.edu.ucc.redsalud.identidad.politica.DecisionAcceso;
import co.edu.ucc.redsalud.identidad.credenciales.local.CredencialesLocalesAdapter;
import co.edu.ucc.redsalud.identidad.persistencia.jpa.IdentidadJpaAdapter;
import co.edu.ucc.redsalud.identidad.persistencia.jpa.IdentidadJpaRepository;
import co.edu.ucc.redsalud.identidad.persistencia.memoria.IdentidadMemoriaAdapter;
import co.edu.ucc.redsalud.identidad.oidc.JwtLocalDemoAdapter;
import co.edu.ucc.redsalud.identidad.oidc.TraductorJwtOidc;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;

@Configuration
@EnableMethodSecurity
public class IdentidadConfig {

    @Bean
    @Profile("esqueleto")
    public IdentidadMemoriaAdapter identidadMemoriaAdapter() { return new IdentidadMemoriaAdapter(); }

    @Bean
    @Profile("postgres")
    public IdentidadJpaAdapter identidadJpaAdapter(IdentidadJpaRepository jpa) { return new IdentidadJpaAdapter(jpa); }

    @Bean
    public TraductorJwtOidc traductorJwtOidc() { return new TraductorJwtOidc(); }

    @Bean
    public JwtLocalDemoAdapter jwtLocalDemoAdapter() { return new JwtLocalDemoAdapter(); }

    @Bean
    public VerificarCredencialesPort verificarCredencialesPort(
            Environment entorno, @Value("${REDSALUD_LOCAL_PASSWORD:}") String contrasena) {
        String configurada = contrasena.isEmpty() && entorno.matchesProfiles("esqueleto", "local")
                ? "RedSaludLocal2026!" : contrasena;
        return new CredencialesLocalesAdapter(configurada);
    }

    @Bean
    public EmitirTokenDemoUseCase emitirTokenDemoUseCase(IdentidadRepository repo,
            EmisorTokenPort emisor, VerificarCredencialesPort credenciales) {
        return new EmitirTokenDemoService(repo, emisor, credenciales);
    }

    @Bean
    public EvaluarAccesoAbacUseCase evaluarAccesoAbacUseCase(IdentidadRepository repo, RegistroDenegacionPort reg) {
        return new EvaluarAccesoAbacService(repo, reg);
    }

    @Bean("abacGuard")
    public AbacGuard abacGuard(EvaluarAccesoAbacUseCase useCase) { return new AbacGuard(useCase); }

    @Bean
    public PoliticaAbacGate politicaAbacGate(EvaluarAccesoAbacUseCase useCase) { return new PoliticaAbacGate(useCase); }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http, EvaluarAccesoAbacUseCase useCase,
            JwtLocalDemoAdapter jwtAdapter, TraductorJwtOidc traductor, Environment entorno) throws Exception {
        if (entorno.matchesProfiles("local")) {
            AuthorizationManager<RequestAuthorizationContext> abacLocal = (auth, ctx) ->
                    evaluarPeticionLocal(ctx.getRequest(), useCase, auth.get());
            return http.csrf(AbstractHttpConfigurer::disable)
                    .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                    .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.decoder(jwtAdapter.decoder())))
                    .authorizeHttpRequests(a -> a
                            .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                            .requestMatchers(HttpMethod.GET, "/", "/index.html", "/app.js", "/style.css",
                                    "/styles.css", "/favicon.ico", "/assets/**", "/actuator/health").permitAll()
                            .requestMatchers("/auth/token", "/api/v1/identidad/token").permitAll()
                            .requestMatchers("/api/v1/identidad/protegido/**", "/historial/**").access(abacLocal)
                            .anyRequest().authenticated())
                    .build();
        }

        AuthorizationManager<RequestAuthorizationContext> abacProtegido = (auth, ctx) -> evaluarPeticion(
                ctx.getRequest(), useCase, jwtAdapter, traductor, false);
        AuthorizationManager<RequestAuthorizationContext> abacHistorial = (auth, ctx) -> evaluarPeticion(
                ctx.getRequest(), useCase, jwtAdapter, traductor, true);
        return http.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/api/v1/identidad/protegido/**").access(abacProtegido)
                        .requestMatchers("/historial/**").access(abacHistorial)
                        .anyRequest().permitAll())
                .build();
    }

    private AuthorizationDecision evaluarPeticionLocal(
            HttpServletRequest req, EvaluarAccesoAbacUseCase useCase, Authentication auth) {
        if (!(auth instanceof JwtAuthenticationToken jwt) || !jwt.isAuthenticated()) {
            return new AuthorizationDecision(false);
        }
        String uri = req.getRequestURI();
        String identificador = uri.substring(uri.lastIndexOf('/') + 1);
        String pacienteId = uri.startsWith("/api/v1/identidad/protegido/") && identificador.startsWith("HIST-")
                ? identificador.substring("HIST-".length()) : identificador;
        String motivo = req.getParameter("motivo");
        if (motivo == null) {
            motivo = req.getHeader("X-Motivo");
        }
        if (motivo == null) {
            motivo = "teleconsulta";
        }
        // En el perfil local se usa el paciente del recurso y la asignación del repositorio.
        // El centro del recurso necesitaría una fuente propia y no viene de cabeceras del cliente.
        DecisionAcceso decision = useCase.evaluar(jwt.getName(), pacienteId, null, uri, motivo);
        return new AuthorizationDecision(decision.permitido());
    }

    private AuthorizationDecision evaluarPeticion(
            HttpServletRequest req, EvaluarAccesoAbacUseCase useCase,
            JwtLocalDemoAdapter jwtAdapter, TraductorJwtOidc traductor, boolean permitirSinHeader) {
        String authHeader = req.getHeader("Authorization");
        if (permitirSinHeader && (authHeader == null || authHeader.isBlank())) {
            return new AuthorizationDecision(true);
        }
        String usuarioId = resolverUsuario(req, jwtAdapter, traductor);
        if (usuarioId == null) {
            return new AuthorizationDecision(false);
        }
        String uri = req.getRequestURI();
        String pacienteId = req.getHeader("X-Paciente-Id") != null
                ? req.getHeader("X-Paciente-Id") : uri.substring(uri.lastIndexOf('/') + 1);
        String centroId = req.getHeader("X-Centro-Id") != null ? req.getHeader("X-Centro-Id") : "CENTRO-01";
        String motivo = req.getHeader("X-Motivo") != null ? req.getHeader("X-Motivo")
                : (req.getParameter("motivo") != null ? req.getParameter("motivo") : "teleconsulta");
        DecisionAcceso d = useCase.evaluar(usuarioId, pacienteId, centroId, uri, motivo);
        return new AuthorizationDecision(d.permitido());
    }

    private String resolverUsuario(HttpServletRequest req, JwtLocalDemoAdapter jwtAdapter, TraductorJwtOidc traductor) {
        String authHeader = req.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return jwtAdapter.verificar(authHeader.substring(7))
                    .map(jwt -> traductor.desdeJwt(jwt).usuarioId())
                    .orElse(null);
        }
        return req.getHeader("X-Usuario-Id");
    }

    public static class AbacGuard {
        private final EvaluarAccesoAbacUseCase useCase;
        public AbacGuard(EvaluarAccesoAbacUseCase useCase) { this.useCase = useCase; }
        public boolean permitir(String usuarioId, String pacienteId, String centro, String recurso, String motivo) {
            return useCase.evaluar(usuarioId, pacienteId, centro, recurso, motivo).permitido();
        }
    }
}
