package co.edu.ucc.redsalud.sincronizacion.servicio.casos;

import co.edu.ucc.redsalud.sincronizacion.lote.LoteSincronizacion;
import co.edu.ucc.redsalud.sincronizacion.lote.ResultadoSincronizacion;

public interface SincronizarEpisodiosUseCase {

    ResultadoSincronizacion sincronizar(LoteSincronizacion lote);

    int drenarOutboxPendiente();
}
