package co.edu.ucc.redsalud.analitica.persistencia;

import co.edu.ucc.redsalud.analitica.indicadores.MetricaCentro;
import java.util.List;

public interface MetricaUsoRepository {

    MetricaCentro guardar(MetricaCentro metrica);

    List<MetricaCentro> listarTodas();
}
