package co.edu.ucc.redsalud.receta.persistencia;

import co.edu.ucc.redsalud.receta.prescripcion.RecetaMedica;
import java.util.Optional;

public interface RecetaRepository {

    Optional<RecetaMedica> buscarPorId(String recetaId);

    RecetaMedica crear(RecetaMedica receta);

    RecetaMedica guardar(RecetaMedica receta);
}
