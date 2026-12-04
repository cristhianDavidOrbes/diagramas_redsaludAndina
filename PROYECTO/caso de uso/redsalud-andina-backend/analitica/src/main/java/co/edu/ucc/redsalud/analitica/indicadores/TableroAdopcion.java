package co.edu.ucc.redsalud.analitica.indicadores;

import java.util.List;

public record TableroAdopcion(
        List<MetricaCentro> centros,
        double disponibilidadPromedio,
        boolean cumpleSloGlobal) {
}
