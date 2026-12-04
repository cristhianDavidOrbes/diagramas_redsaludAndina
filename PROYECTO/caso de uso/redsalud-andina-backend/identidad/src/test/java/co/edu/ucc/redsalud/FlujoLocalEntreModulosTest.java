package co.edu.ucc.redsalud;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.actuate.observability.AutoConfigureObservability;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItems;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK,
        properties = "REDSALUD_LOCAL_PASSWORD=RedSaludLocal2026!")
@AutoConfigureMockMvc
@AutoConfigureObservability(metrics = true, tracing = false)
@ActiveProfiles("local")
class FlujoLocalEntreModulosTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Test
    void agendaRespondeYNotificaLasReservasUnaSolaVez() throws Exception {
        String cupo = "CUPO-FLUJO";
        String interconsulta = "INT-FLUJO";
        String centro = "CENTRO-FLUJO";
        String token = token("MED-RURAL-1");

        mvc.perform(conToken(post("/api/v1/interconsultas"), token).content("""
                {"interconsultaId":"%s","pacienteId":"PAC-001","centroOrigenId":"%s","especialidad":"CARDIOLOGIA"}
                """.formatted(interconsulta, centro)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.estado").value("SOLICITADA"));

        mvc.perform(conToken(post("/api/v1/agenda/cupos"), token).content("""
                {"cupoId":"%s","especialistaId":"ESP-CARD-1","centroId":"%s","fechaHora":"%s"}
                """.formatted(cupo, centro, Instant.now().plusSeconds(3600))))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.cupoId").value(cupo));

        String disponibilidad = "/api/v1/interconsultas/" + interconsulta + "/cupos/" + cupo;
        String respuesta = mvc.perform(conToken(get(disponibilidad), token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cupo.disponible").value(true))
                .andReturn().getResponse().getContentAsString();
        String correlacion = json.readTree(respuesta).path("correlationId").asText();
        assertThatCode(() -> UUID.fromString(correlacion)).doesNotThrowAnyException();
        mvc.perform(conToken(get(disponibilidad + "-inexistente"), token)).andExpect(status().isNotFound());

        String reserva = """
                {"pacienteId":"PAC-001","interconsultaId":"%s"}
                """.formatted(interconsulta);
        String reservar = "/api/v1/agenda/cupos/" + cupo + "/reservar";
        mvc.perform(conToken(post(reservar), token).content(reserva)).andExpect(status().isOk());
        mvc.perform(conToken(post(reservar), token).content(reserva)).andExpect(status().isConflict());

        mvc.perform(conToken(get(disponibilidad), token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.cupo.disponible").value(false));
        mvc.perform(conToken(patch("/api/v1/interconsultas/{id}/estado/ATENDIDA", interconsulta), token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("ATENDIDA"));
        mvc.perform(conToken(get("/actuator/metrics/redsalud.cupos.reservados")
                        .param("tag", "centro:" + centro), token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.measurements[0].value").value(1.0));
    }

    @Test
    void recetaConsultaEpisodioAntesDeEmitir() throws Exception {
        String token = token("ESP-CARD-1");
        String receta = """
                {"recetaId":"REC-FLUJO","episodioId":"EP-FLUJO","pacienteId":"PAC-001",
                 "especialistaId":"ESP-CARD-1","medicamentos":"Receta ficticia de prueba"}
                """;

        mvc.perform(conToken(post("/api/v1/recetas"), token).content(receta))
                .andExpect(status().isConflict());
        mvc.perform(conToken(post("/api/v1/episodios"), token).content("""
                {"episodioId":"EP-FLUJO","pacienteId":"PAC-001","centroId":"CENTRO-01",
                 "notaEvolucion":"Nota ficticia","signosVitales":"Sin datos reales"}
                """)).andExpect(status().isCreated()).andExpect(jsonPath("$.episodioId").value("EP-FLUJO"));
        mvc.perform(conToken(post("/api/v1/episodios/EP-FLUJO/adjuntos"), token).content("""
                {"nombreArchivo":"demo.txt","contenidoBase64":"invalid!"}
                """)).andExpect(status().isBadRequest());
        mvc.perform(conToken(post("/api/v1/episodios/EP-FLUJO/adjuntos"), token).content("""
                {"nombreArchivo":"demo.txt","contenidoBase64":"RGVtbw=="}
                """)).andExpect(status().isOk()).andExpect(jsonPath("$.adjunto.s3Key").isNotEmpty());
        mvc.perform(conToken(post("/api/v1/recetas"), token).content(receta))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.firma.hashSha256").isNotEmpty());
    }

    @Test
    void localExigeJwtYNoAceptaSuplantarElRolConCabeceras() throws Exception {
        mvc.perform(post("/auth/token").contentType(APPLICATION_JSON).content("""
                {"usuarioId":"MED-RURAL-1","contrasena":"incorrecta"}
                """)).andExpect(status().isUnauthorized());
        mvc.perform(get("/historial/PAC-001").header("X-Usuario-Id", "MED-RURAL-1"))
                .andExpect(status().isUnauthorized());
        mvc.perform(conToken(get("/historial/PAC-001"), token("ADMIN-1"))
                        .header("X-Usuario-Id", "MED-RURAL-1"))
                .andExpect(status().isForbidden());
        String tokenMedico = token("MED-RURAL-1");
        mvc.perform(conToken(get("/historial/PAC-001"), tokenMedico))
                .andExpect(status().isOk()).andExpect(jsonPath("$.pacienteId").value("PAC-001"));
        mvc.perform(conToken(get("/historial/PAC-999"), tokenMedico))
                .andExpect(status().isForbidden());
    }

    @Test
    void identidadEvaluaYAutorizaAlUsuarioDelToken() throws Exception {
        String token = emitirToken("/api/v1/identidad/token", "MED-RURAL-1");
        mvc.perform(get("/api/v1/identidad/perfil"))
                .andExpect(status().isUnauthorized());
        mvc.perform(conToken(get("/api/v1/identidad/perfil"), token)
                        .header("X-Usuario-Id", "ADMIN-1"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(content().json("""
                        {"usuarioId":"MED-RURAL-1","rol":"MEDICO_RURAL","centroId":"CENTRO-01","puedeCrearUsuarios":false}
                        """, org.springframework.test.json.JsonCompareMode.STRICT));
        mvc.perform(conToken(post("/api/v1/identidad/evaluar"), token).content("""
                {"usuarioId":"ADMIN-1","pacienteId":"PAC-001","centroRecurso":"CENTRO-01",
                 "recursoId":"HIST-PAC-001","motivo":"teleconsulta"}
                """)).andExpect(status().isOk())
                .andExpect(jsonPath("$.permitido").value(true))
                .andExpect(jsonPath("$.usuarioId").value("MED-RURAL-1"));
        mvc.perform(conToken(post("/api/v1/identidad/evaluar"), token).content("""
                {"pacienteId":"PAC-999","centroRecurso":"CENTRO-01",
                 "recursoId":"HIST-PAC-999","motivo":"teleconsulta"}
                """)).andExpect(status().isForbidden());
        mvc.perform(conToken(get("/api/v1/identidad/protegido/HIST-PAC-001"), token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("AUTORIZADO_ABAC"));
    }

    @Test
    void analiticaRegistraYConsultaElMismoTableroDesdeLosAlias() throws Exception {
        String token = token("ADMIN-1");
        String metrica = """
                {"centroId":"%s","teleconsultas":3,"disponibilidadPct":99.8,"p95SyncMinutos":5.2}
                """;
        mvc.perform(conToken(post("/tablero"), token).content(metrica.formatted("CENTRO-TABLERO")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.centroId").value("CENTRO-TABLERO"));
        mvc.perform(conToken(post("/api/v1/analitica/metricas"), token)
                        .content(metrica.formatted("CENTRO-METRICAS")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.centroId").value("CENTRO-METRICAS"));
        for (String ruta : new String[]{"/tablero", "/api/v1/analitica/tablero"}) {
            mvc.perform(conToken(get(ruta), token)).andExpect(status().isOk())
                    .andExpect(jsonPath("$.centros[*].centroId", hasItems("CENTRO-TABLERO", "CENTRO-METRICAS")));
        }
    }

    @Test
    void auditoriaRegistraTrazasYVerificaLaCadenaDesdeLosAlias() throws Exception {
        String token = token("ADMIN-1");
        String recurso = "AUD-FLUJO";
        String traza = """
                {"usuarioId":"MED-RURAL-1","rol":"MEDICO_RURAL","recursoId":"%s",
                 "motivo":"teleconsulta","permitido":%s,"centroId":"CENTRO-01"}
                """;
        mvc.perform(conToken(post("/auditoria"), token).content(traza.formatted(recurso, true)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.permitido").value(true));
        mvc.perform(conToken(post("/api/v1/auditoria/trazas"), token).content(traza.formatted(recurso, false)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.permitido").value(false));
        for (String ruta : new String[]{"/auditoria/{recursoId}", "/api/v1/auditoria/reporte/{recursoId}"}) {
            mvc.perform(conToken(get(ruta, recurso), token)).andExpect(status().isOk())
                    .andExpect(jsonPath("$.cadenaIntegra").value(true))
                    .andExpect(jsonPath("$.accesosPermitidos").value(1))
                    .andExpect(jsonPath("$.accesosDenegados").value(1));
        }
    }

    @Test
    void sincronizacionProcesaUnLoteAutenticadoYReconoceElReintento() throws Exception {
        String token = token("MED-RURAL-1");
        String lote = """
                {"agregadoId":"EP-SYNC-FLUJO","tipo":"NOTA_EVOLUCION","campo":"notaEvolucion",
                 "valorEntrante":"Nota de prueba","selloTiempoCentro":"2026-11-24T12:00:00Z"}
                """;
        mvc.perform(conToken(post("/sync/episodios"), token)
                        .header("Idempotency-Key", "ULID-SYNC-FLUJO").content(lote))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.duplicado").value(false));
        mvc.perform(conToken(post("/sync/episodios"), token)
                        .header("Idempotency-Key", "ULID-SYNC-FLUJO").content(lote))
                .andExpect(status().isOk()).andExpect(jsonPath("$.duplicado").value(true));
    }

    @Test
    void consolaLocalSirveElCatalogoYActuatorExponeDiagnostico() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
        mvc.perform(get("/index.html")).andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"login-form\"")));
        mvc.perform(get("/app.js")).andExpect(status().isOk())
                .andExpect(content().string(containsString("/api/v1/interconsultas")));
        mvc.perform(get("/styles.css")).andExpect(status().isOk());
        mvc.perform(get("/actuator/health")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        String token = token("ADMIN-1");
        mvc.perform(conToken(get("/actuator"), token)).andExpect(status().isOk())
                .andExpect(jsonPath("$._links.metrics.href").isNotEmpty());
        mvc.perform(conToken(get("/actuator/info"), token)).andExpect(status().isOk())
                .andExpect(jsonPath("$").isMap());
        mvc.perform(conToken(get("/actuator/metrics"), token)).andExpect(status().isOk())
                .andExpect(jsonPath("$.names").isNotEmpty());
        mvc.perform(conToken(get("/actuator/prometheus"), token)).andExpect(status().isOk())
                .andExpect(content().string(containsString("# HELP")));
    }

    private String token(String usuarioId) throws Exception {
        return emitirToken("/auth/token", usuarioId);
    }

    private String emitirToken(String ruta, String usuarioId) throws Exception {
        String respuesta = mvc.perform(post(ruta).contentType(APPLICATION_JSON).content("""
                {"usuarioId":"%s","contrasena":"RedSaludLocal2026!"}
                """.formatted(usuarioId))).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return json.readTree(respuesta).required("token").asText();
    }

    private static MockHttpServletRequestBuilder conToken(MockHttpServletRequestBuilder request, String token) {
        return request.header("Authorization", "Bearer " + token).contentType(APPLICATION_JSON);
    }
}
