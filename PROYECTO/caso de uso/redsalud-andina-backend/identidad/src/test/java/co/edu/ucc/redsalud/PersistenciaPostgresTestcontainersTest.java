package co.edu.ucc.redsalud;

import co.edu.ucc.redsalud.identidad.persistencia.jpa.IdentidadJpaAdapter;
import co.edu.ucc.redsalud.identidad.persistencia.jpa.RegistroAccesoPostgres;
import co.edu.ucc.redsalud.identidad.persistencia.jpa.IdentidadJpaRepository;
import co.edu.ucc.redsalud.identidad.politica.PrincipalClinico;
import co.edu.ucc.redsalud.identidad.politica.RolUsuario;
import co.edu.ucc.redsalud.identidad.servicio.EvaluarAccesoAbacService;
import co.edu.ucc.redsalud.sincronizacion.servicio.SincronizarEpisodiosService;
import co.edu.ucc.redsalud.sincronizacion.lote.ClaveIdempotencia;
import co.edu.ucc.redsalud.sincronizacion.lote.LoteSincronizacion;
import co.edu.ucc.redsalud.sincronizacion.lote.TipoOperacionOffline;
import co.edu.ucc.redsalud.sincronizacion.persistencia.jpa.ClaveIdempotenciaJpaRepository;
import co.edu.ucc.redsalud.sincronizacion.persistencia.jpa.ConflictoLwwJpaRepository;
import co.edu.ucc.redsalud.sincronizacion.persistencia.jpa.OutboxEventoJpaRepository;
import co.edu.ucc.redsalud.sincronizacion.persistencia.jpa.OutboxJpaAdapter;
import co.edu.ucc.redsalud.sincronizacion.persistencia.jpa.SincronizacionJpaAdapter;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test-postgres")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers(disabledWithoutDocker = true)
@Import({IdentidadJpaAdapter.class, RegistroAccesoPostgres.class})
class PersistenciaPostgresTestcontainersTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("redsalud")
            .withUsername("redsalud")
            .withPassword("redsalud_test");

    @DynamicPropertySource
    static void propiedadesPostgres(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.flyway.enabled", () -> "true");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
    }

    @Autowired
    private ClaveIdempotenciaJpaRepository clavesRepo;

    @Autowired
    private OutboxEventoJpaRepository outboxRepo;

    @Autowired
    private ConflictoLwwJpaRepository conflictosRepo;

    @Autowired
    private IdentidadJpaAdapter identidad;

    @Autowired
    private RegistroAccesoPostgres registroAcceso;

    @Autowired
    private IdentidadJpaRepository usuariosRepo;

    @Autowired
    private TestEntityManager entidades;

    @Test
    void flywayCreaEsquemasYPersisteIdempotenciaYOutboxEnPostgreSQLReal() {
        SincronizacionJpaAdapter jpaAdapter = new SincronizacionJpaAdapter(clavesRepo, conflictosRepo);
        List<String> enviados = new ArrayList<>();
        SincronizarEpisodiosService service = new SincronizarEpisodiosService(
                jpaAdapter, new OutboxJpaAdapter(outboxRepo), evento -> enviados.add(evento.agregadoId()));

        LoteSincronizacion lote = new LoteSincronizacion(
                new ClaveIdempotencia("ULID-PG-001"), "EP-PG-1", TipoOperacionOffline.NOTA_EVOLUCION,
                "notaEvolucion", "Control rural persistido", Instant.now(), null, null);

        assertThat(service.sincronizar(lote).codigoHttp()).isEqualTo(201);
        assertThat(service.sincronizar(lote).codigoHttp()).isEqualTo(200);
        assertThat(clavesRepo.count()).isEqualTo(1L);
        assertThat(service.drenarOutboxPendiente()).isEqualTo(1);
        assertThat(enviados).containsExactly("EP-PG-1");
    }

    @Test
    void persisteAsignacionesYLaAutorizacionAplicaSusCambios() {
        assertThat(identidad.buscarPorId("MED-RURAL-1").orElseThrow().pacientesAsignados())
                .containsExactly("PAC-001");
        assertThat(identidad.buscarPorId("ESP-CARD-1").orElseThrow().pacientesAsignados())
                .containsExactly("PAC-001");
        assertThat(identidad.buscarPorId("ADMIN-1").orElseThrow().pacientesAsignados()).isEmpty();

        String usuario = "MED-PG-1";
        identidad.guardar(new PrincipalClinico(
                usuario, RolUsuario.MEDICO_RURAL, "CENTRO-01", "GENERAL", Set.of("PAC-PG-1"), true));
        entidades.flush();
        entidades.clear();

        EvaluarAccesoAbacService acceso = new EvaluarAccesoAbacService(identidad, registroAcceso);
        assertThat(acceso.evaluar(usuario, "PAC-PG-1", null, "HIST-PAC-PG-1", "teleconsulta").permitido())
                .isTrue();
        long version = usuariosRepo.findById(usuario).orElseThrow().getVersion();

        identidad.guardar(new PrincipalClinico(
                usuario, RolUsuario.MEDICO_RURAL, "CENTRO-01", "GENERAL", Set.of("PAC-PG-2"), true));
        entidades.flush();
        entidades.clear();

        assertThat(identidad.buscarPorId(usuario).orElseThrow().pacientesAsignados()).containsExactly("PAC-PG-2");
        assertThat(usuariosRepo.findById(usuario).orElseThrow().getVersion()).isGreaterThan(version);
        assertThat(acceso.evaluar(usuario, "PAC-PG-1", null, "HIST-PAC-PG-1", "teleconsulta").permitido())
                .isFalse();
        assertThat(acceso.evaluar(usuario, "PAC-PG-2", null, "HIST-PAC-PG-2", "teleconsulta").permitido())
                .isTrue();
    }
}
