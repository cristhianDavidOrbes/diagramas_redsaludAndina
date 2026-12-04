package co.edu.ucc.redsalud.sincronizacion.servicio;

import co.edu.ucc.redsalud.sincronizacion.lote.ConflictoLww;
import co.edu.ucc.redsalud.sincronizacion.lote.LoteSincronizacion;
import co.edu.ucc.redsalud.sincronizacion.lote.ResultadoSincronizacion;
import co.edu.ucc.redsalud.sincronizacion.mensajeria.contrato.AplicarCambioClinicoPort;
import co.edu.ucc.redsalud.sincronizacion.outbox.MensajeOutbox;
import co.edu.ucc.redsalud.sincronizacion.outbox.contrato.OutboxRepository;
import co.edu.ucc.redsalud.sincronizacion.persistencia.IdempotenciaRepository;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

public class AplicarLotePersistenteService {

    private final IdempotenciaRepository idempotencia;
    private final OutboxRepository outbox;
    private final AplicarCambioClinicoPort cambios;

    public AplicarLotePersistenteService(IdempotenciaRepository idempotencia, OutboxRepository outbox,
                                        AplicarCambioClinicoPort cambios) {
        this.idempotencia = idempotencia;
        this.outbox = outbox;
        this.cambios = cambios;
    }

    public ResultadoSincronizacion sincronizar(LoteSincronizacion lote, String usuario) {
        String clave = lote.clave().valor();
        if (usuario == null) {
            return ResultadoSincronizacion.deCambio(clave, lote, 401, false, false);
        }
        String alcance = usuario + "\n" + clave;
        String indice = UUID.nameUUIDFromBytes(alcance.getBytes(StandardCharsets.UTF_8)).toString();
        idempotencia.bloquearClave(indice);
        var previo = idempotencia.buscarPorClave(indice).orElse(null);
        if (previo != null) {
            int codigo = previo.agregadoId().equals(lote.agregadoId()) ? 200 : 409;
            return ResultadoSincronizacion.deCambio(clave, lote, codigo, codigo == 200, previo.conflictoAuditado());
        }
        var cambio = cambios.aplicar(lote, usuario);
        if (cambio.codigo() == 201) {
            Instant ahora = Instant.now();
            if (cambio.conflicto()) {
                idempotencia.guardarConflicto(new ConflictoLww(UUID.randomUUID().toString(),
                        lote.agregadoId(), lote.tipo().name(), cambio.ganador(), cambio.desplazado(), ahora));
            }
            if (cambio.actualizado()) {
                outbox.guardar(new MensajeOutbox(UUID.randomUUID().toString(), lote.agregadoId(),
                        "EpisodioSincronizado", lote.tipo().name(), false, ahora));
            }
            idempotencia.guardarResultado(ResultadoSincronizacion.deCambio(indice, lote, 201, false, cambio.conflicto()));
        }
        return ResultadoSincronizacion.deCambio(clave, lote, cambio.codigo(), false, cambio.conflicto());
    }
}
