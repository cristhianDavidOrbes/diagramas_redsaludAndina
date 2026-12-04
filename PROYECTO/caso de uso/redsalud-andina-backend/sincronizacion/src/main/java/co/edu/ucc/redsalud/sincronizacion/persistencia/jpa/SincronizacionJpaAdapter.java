package co.edu.ucc.redsalud.sincronizacion.persistencia.jpa;

import co.edu.ucc.redsalud.sincronizacion.persistencia.IdempotenciaRepository;
import co.edu.ucc.redsalud.sincronizacion.lote.ConflictoLww;
import co.edu.ucc.redsalud.sincronizacion.lote.ResultadoSincronizacion;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public class SincronizacionJpaAdapter implements IdempotenciaRepository {

    private final ClaveIdempotenciaJpaRepository claves;
    private final ConflictoLwwJpaRepository conflictos;

    public SincronizacionJpaAdapter(ClaveIdempotenciaJpaRepository claves, ConflictoLwwJpaRepository conflictos) {
        this.claves = claves;
        this.conflictos = conflictos;
    }

    @Override
    public void bloquearClave(String clave) {
        claves.bloquear(clave);
    }

    @Override
    public Optional<ResultadoSincronizacion> buscarPorClave(String key) {
        return claves.findById(key).map(e -> new ResultadoSincronizacion(
                e.getIdempotencyKey(), e.getAgregadoId(), e.getEstadoResultado(),
                e.getCodigoHttp(), e.getMensaje(), false, false));
    }

    @Override
    public void guardarResultado(ResultadoSincronizacion r) {
        claves.save(new ClaveIdempotenciaJpaEntity(
                r.idempotencyKey(), r.agregadoId(), r.estado(), r.codigoHttp(), r.mensaje(), Instant.now()));
    }

    @Override
    public void guardarConflicto(ConflictoLww c) {
        conflictos.save(new ConflictoLwwJpaEntity(
                c.conflictoId(), c.agregadoId(), c.campo(), c.valorGanador(), c.valorDesplazado(), c.registradoEn()));
    }

    @Override
    public List<ConflictoLww> listarConflictos(String agregadoId) {
        return conflictos.findByAgregadoId(agregadoId).stream().map(e -> new ConflictoLww(
                e.getConflictoId(), e.getAgregadoId(), e.getCampo(),
                e.getValorGanador(), e.getValorDesplazado(), e.getRegistradoEn())).toList();
    }
}
