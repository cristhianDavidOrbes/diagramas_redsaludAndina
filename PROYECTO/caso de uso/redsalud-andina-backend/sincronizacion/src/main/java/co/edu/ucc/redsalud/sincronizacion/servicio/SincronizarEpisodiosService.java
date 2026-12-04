package co.edu.ucc.redsalud.sincronizacion.servicio;

import co.edu.ucc.redsalud.sincronizacion.servicio.casos.SincronizarEpisodiosUseCase;
import co.edu.ucc.redsalud.sincronizacion.persistencia.IdempotenciaRepository;
import co.edu.ucc.redsalud.sincronizacion.outbox.contrato.OutboxRepository;
import co.edu.ucc.redsalud.sincronizacion.outbox.contrato.PublicadorOutboxPort;
import co.edu.ucc.redsalud.sincronizacion.lote.LoteSincronizacion;
import co.edu.ucc.redsalud.sincronizacion.outbox.MensajeOutbox;
import co.edu.ucc.redsalud.sincronizacion.lote.ResolutorConflictos;
import co.edu.ucc.redsalud.sincronizacion.lote.ResultadoSincronizacion;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class SincronizarEpisodiosService implements SincronizarEpisodiosUseCase {

    private final IdempotenciaRepository idempotencia;
    private final OutboxRepository outbox;
    private final PublicadorOutboxPort publicador;
    private final ResolutorConflictos resolutor = new ResolutorConflictos();

    public SincronizarEpisodiosService(IdempotenciaRepository idempotencia, OutboxRepository outbox,
                                       PublicadorOutboxPort publicador) {
        this.idempotencia = idempotencia;
        this.outbox = outbox;
        this.publicador = publicador;
    }

    @Override
    public ResultadoSincronizacion sincronizar(LoteSincronizacion lote) {
        Optional<ResultadoSincronizacion> previo = idempotencia.buscarPorClave(lote.clave().valor());
        if (previo.isPresent()) {
            return previo.get().comoReintentoIdempotente();
        }
        ResolutorConflictos.Evaluacion ev = resolutor.evaluar(lote);
        ResultadoSincronizacion resultado;
        if (ev.rechazado()) {
            resultado = new ResultadoSincronizacion(lote.clave().valor(), lote.agregadoId(),
                    "RECHAZADO_BORDE", 409, "Requiere consistencia fuerte en servidor: " + lote.tipo(), false, false);
        } else {
            ev.conflicto().ifPresent(idempotencia::guardarConflicto);
            resultado = new ResultadoSincronizacion(lote.clave().valor(), lote.agregadoId(),
                    "SINCRONIZADO", 201, "Aplicado: " + ev.valorAplicado(), false, ev.conflicto().isPresent());
            outbox.guardar(new MensajeOutbox(UUID.randomUUID().toString(), lote.agregadoId(),
                    "EpisodioSincronizado", lote.campo() + "=" + ev.valorAplicado(), false, Instant.now()));
        }
        idempotencia.guardarResultado(resultado);
        return resultado;
    }

    @Override
    public int drenarOutboxPendiente() {
        List<MensajeOutbox> pendientes = outbox.buscarPendientes();
        for (MensajeOutbox evento : pendientes) {
            publicador.publicarOrdenado(evento);
            outbox.marcarPublicado(evento.eventoId());
        }
        return pendientes.size();
    }
}
