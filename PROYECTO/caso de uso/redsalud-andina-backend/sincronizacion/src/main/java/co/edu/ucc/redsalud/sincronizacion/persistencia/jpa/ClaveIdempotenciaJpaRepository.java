package co.edu.ucc.redsalud.sincronizacion.persistencia.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClaveIdempotenciaJpaRepository extends JpaRepository<ClaveIdempotenciaJpaEntity, String> {

    @Query(value = "SELECT 1 FROM pg_advisory_xact_lock(hashtextextended(:clave, 0))", nativeQuery = true)
    int bloquear(@Param("clave") String clave);
}
