package co.edu.ucc.redsalud.analitica.persistencia.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface MetricaCentroJpaRepository extends JpaRepository<MetricaCentroJpaEntity, String> {

    @Modifying
    @Transactional
    @Query(value = """
            INSERT INTO analitica.metricas_centro (centro_id, teleconsultas, disponibilidad_pct, p95_sync_minutos)
            VALUES (:centroId, :teleconsultas, :disponibilidadPct, :p95SyncMinutos)
            ON CONFLICT (centro_id) DO UPDATE SET
                teleconsultas = EXCLUDED.teleconsultas,
                disponibilidad_pct = EXCLUDED.disponibilidad_pct,
                p95_sync_minutos = EXCLUDED.p95_sync_minutos
            """, nativeQuery = true)
    void guardarMetrica(@Param("centroId") String centroId, @Param("teleconsultas") long teleconsultas,
                        @Param("disponibilidadPct") double disponibilidadPct,
                        @Param("p95SyncMinutos") double p95SyncMinutos);
}
