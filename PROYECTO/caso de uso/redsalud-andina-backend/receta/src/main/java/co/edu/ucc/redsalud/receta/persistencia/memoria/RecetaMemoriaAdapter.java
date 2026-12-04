package co.edu.ucc.redsalud.receta.persistencia.memoria;

import co.edu.ucc.redsalud.receta.farmacia.DespachoFarmaciaPort;
import co.edu.ucc.redsalud.receta.firma.FirmadorKmsPort;
import co.edu.ucc.redsalud.receta.persistencia.RecetaRepository;
import co.edu.ucc.redsalud.receta.prescripcion.EstadoFarmacia;
import co.edu.ucc.redsalud.receta.prescripcion.FirmaKms;
import co.edu.ucc.redsalud.receta.prescripcion.RecetaException;
import co.edu.ucc.redsalud.receta.prescripcion.RecetaMedica;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class RecetaMemoriaAdapter implements RecetaRepository, FirmadorKmsPort, DespachoFarmaciaPort {

    private final Map<String, RecetaMedica> recetas = new ConcurrentHashMap<>();
    private final List<String> despachadas = new CopyOnWriteArrayList<>();
    private final String kmsKeyId;

    public RecetaMemoriaAdapter(String kmsKeyId) {
        this.kmsKeyId = kmsKeyId;
    }

    @Override
    public Optional<RecetaMedica> buscarPorId(String id) {
        return Optional.ofNullable(recetas.get(id));
    }

    @Override
    public RecetaMedica crear(RecetaMedica receta) {
        if (recetas.putIfAbsent(receta.recetaId(), receta) != null) {
            throw new RecetaException("Ya existe una receta con ese identificador");
        }
        return receta;
    }

    @Override
    public RecetaMedica guardar(RecetaMedica receta) {
        recetas.put(receta.recetaId(), receta);
        return receta;
    }

    @Override
    public FirmaKms firmar(String contenido) {
        return new FirmaKms(FirmaKms.huellaSha256(contenido), kmsKeyId, Instant.now());
    }

    @Override
    public EstadoFarmacia publicarEnColaFarmacia(RecetaMedica receta) {
        despachadas.add(receta.recetaId());
        return EstadoFarmacia.ENVIADA;
    }

    public List<String> despachadas() {
        return List.copyOf(despachadas);
    }
}
