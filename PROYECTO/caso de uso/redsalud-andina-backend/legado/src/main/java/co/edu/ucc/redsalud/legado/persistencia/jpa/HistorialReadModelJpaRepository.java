package co.edu.ucc.redsalud.legado.persistencia.jpa;

import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface HistorialReadModelJpaRepository extends JpaRepository<HistorialReadModelJpaEntity, String> {

    @Modifying
    @Transactional
    @Query(value = """
            INSERT INTO legado.historial_read_model
                (paciente_id, resumen_antecedentes, sincronizado_en, ttl_segundos, origen)
            VALUES (:pacienteId, :resumen, :sincronizadoEn, :ttlSegundos, 'SOAP')
            ON CONFLICT (paciente_id) DO UPDATE SET
                resumen_antecedentes = EXCLUDED.resumen_antecedentes,
                sincronizado_en = EXCLUDED.sincronizado_en,
                ttl_segundos = EXCLUDED.ttl_segundos,
                origen = EXCLUDED.origen
            WHERE historial_read_model.origen = 'DATOS_PRUEBA_LOCALES'
                OR historial_read_model.sincronizado_en <= EXCLUDED.sincronizado_en
            """, nativeQuery = true)
    void actualizar(@Param("pacienteId") String pacienteId, @Param("resumen") String resumen,
                    @Param("sincronizadoEn") Instant sincronizadoEn, @Param("ttlSegundos") long ttlSegundos);
}
