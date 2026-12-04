package co.edu.ucc.redsalud.receta.persistencia.jpa;

import co.edu.ucc.redsalud.receta.persistencia.RecetaRepository;
import co.edu.ucc.redsalud.receta.prescripcion.RecetaException;
import co.edu.ucc.redsalud.receta.prescripcion.RecetaMedica;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;

public class RecetaJpaAdapter implements RecetaRepository {

    private final RecetaJpaRepository jpa;

    public RecetaJpaAdapter(RecetaJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<RecetaMedica> buscarPorId(String id) {
        return jpa.findById(id).map(RecetaJpaEntity::aDominio);
    }

    @Override
    public RecetaMedica crear(RecetaMedica receta) {
        try {
            return jpa.saveAndFlush(new RecetaJpaEntity(receta, null)).aDominio();
        } catch (DataIntegrityViolationException ex) {
            throw new RecetaException("No se pudo registrar la receta con ese identificador");
        }
    }

    @Override
    public RecetaMedica guardar(RecetaMedica receta) {
        return jpa.saveAndFlush(new RecetaJpaEntity(receta, receta.version())).aDominio();
    }
}
