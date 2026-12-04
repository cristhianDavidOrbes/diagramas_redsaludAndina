package co.edu.ucc.redsalud.auditoria.persistencia;

import co.edu.ucc.redsalud.auditoria.trazas.TrazaAccesoClinico;
import java.util.List;
import java.util.Optional;

public interface TrazaAuditoriaRepository {

    TrazaAccesoClinico guardarAppendOnly(TrazaAccesoClinico traza);

    Optional<String> ultimoHash();

    List<TrazaAccesoClinico> buscarPorRecurso(String recursoId);

    List<TrazaAccesoClinico> listarTodas();
}
