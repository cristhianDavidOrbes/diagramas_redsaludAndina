package co.edu.ucc.redsalud.sincronizacion.servicio.casos;

import co.edu.ucc.redsalud.sincronizacion.lote.LoteSincronizacion;
import co.edu.ucc.redsalud.sincronizacion.lote.ResultadoSincronizacion;

public interface SincronizarEpisodiosUseCase {

    ResultadoSincronizacion sincronizar(LoteSincronizacion lote);

    default ResultadoSincronizacion sincronizar(LoteSincronizacion lote, String usuarioId) {
        return sincronizar(lote);
    }


    int drenarOutboxPendiente();
}
