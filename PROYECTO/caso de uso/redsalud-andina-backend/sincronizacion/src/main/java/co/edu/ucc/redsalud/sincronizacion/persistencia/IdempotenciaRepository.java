package co.edu.ucc.redsalud.sincronizacion.persistencia;

import co.edu.ucc.redsalud.sincronizacion.lote.ConflictoLww;
import co.edu.ucc.redsalud.sincronizacion.lote.ResultadoSincronizacion;
import java.util.List;
import java.util.Optional;

public interface IdempotenciaRepository {

    default void bloquearClave(String clave) {}

    Optional<ResultadoSincronizacion> buscarPorClave(String idempotencyKey);

    void guardarResultado(ResultadoSincronizacion resultado);

    void guardarConflicto(ConflictoLww conflicto);

    List<ConflictoLww> listarConflictos(String agregadoId);
}
