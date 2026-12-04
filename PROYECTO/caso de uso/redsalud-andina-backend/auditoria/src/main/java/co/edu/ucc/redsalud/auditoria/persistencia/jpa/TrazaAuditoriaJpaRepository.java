package co.edu.ucc.redsalud.auditoria.persistencia.jpa;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TrazaAuditoriaJpaRepository extends JpaRepository<TrazaAuditoriaJpaEntity, String> {

    List<TrazaAuditoriaJpaEntity> findByRecursoIdOrderByOcurridoEnAsc(String recursoId);

    List<TrazaAuditoriaJpaEntity> findAllByOrderByOcurridoEnAsc();

    Optional<TrazaAuditoriaJpaEntity> findFirstByOrderByOcurridoEnDesc();

    @Query(value = "SELECT 1 FROM pg_advisory_xact_lock(20358, 1)", nativeQuery = true)
    int bloquearCadena();
}
