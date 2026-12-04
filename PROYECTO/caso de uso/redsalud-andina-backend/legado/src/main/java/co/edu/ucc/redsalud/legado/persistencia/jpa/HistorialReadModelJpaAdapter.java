package co.edu.ucc.redsalud.legado.persistencia.jpa;

import co.edu.ucc.redsalud.legado.cache.ReadModelCachePort;
import co.edu.ucc.redsalud.legado.historial.HistorialCanonico;
import co.edu.ucc.redsalud.legado.historial.MarcaFrescura;
import java.util.Optional;

public class HistorialReadModelJpaAdapter implements ReadModelCachePort {

    private final HistorialReadModelJpaRepository historiales;
    private final long ttlSegundos;
    private final boolean soapConfigurado;

    public HistorialReadModelJpaAdapter(HistorialReadModelJpaRepository historiales, long ttlSegundos,
                                       boolean soapConfigurado) {
        this.historiales = historiales;
        this.ttlSegundos = ttlSegundos;
        this.soapConfigurado = soapConfigurado;
    }

    @Override
    public Optional<HistorialCanonico> buscar(String pacienteId) {
        return historiales.findById(pacienteId)
                .filter(historial -> !soapConfigurado || !historial.esDatoDePrueba())
                .map(historial -> new HistorialCanonico(
                        historial.pacienteId(), historial.resumen(), historial.sincronizadoEn(),
                        MarcaFrescura.FRESH, false));
    }

    @Override
    public void guardar(HistorialCanonico historial) {
        historiales.actualizar(historial.pacienteId(), historial.resumenAntecedentes(),
                historial.fechaSincronizacion(), ttlSegundos);
    }
}
