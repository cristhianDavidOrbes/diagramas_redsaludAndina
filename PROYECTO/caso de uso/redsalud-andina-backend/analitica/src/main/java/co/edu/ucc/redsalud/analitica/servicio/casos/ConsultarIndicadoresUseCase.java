package co.edu.ucc.redsalud.analitica.servicio.casos;

import co.edu.ucc.redsalud.analitica.indicadores.MetricaCentro;
import co.edu.ucc.redsalud.analitica.indicadores.TableroAdopcion;

public interface ConsultarIndicadoresUseCase {

    MetricaCentro registrar(MetricaCentro metrica);

    TableroAdopcion obtenerTablero();
}
