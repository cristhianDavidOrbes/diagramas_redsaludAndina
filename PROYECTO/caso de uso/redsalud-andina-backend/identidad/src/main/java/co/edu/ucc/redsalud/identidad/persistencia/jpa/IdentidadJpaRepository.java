package co.edu.ucc.redsalud.identidad.persistencia.jpa;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IdentidadJpaRepository extends JpaRepository<UsuarioClinicoJpaEntity, String> {

    @Override
    @EntityGraph(attributePaths = "pacientesAsignados")
    Optional<UsuarioClinicoJpaEntity> findById(String id);

    @Query(value = """
            SELECT EXISTS (
                SELECT 1
                FROM identidad.administradores_red a
                JOIN identidad.usuarios_clinicos u ON u.usuario_id = a.usuario_id
                WHERE a.usuario_id = :usuarioId AND u.activo AND u.rol = 'ADMIN'
            )
            """, nativeQuery = true)
    boolean puedeCrearUsuarios(@Param("usuarioId") String usuarioId);

    @Modifying
    @Query(value = """
            INSERT INTO identidad.usuarios_clinicos (usuario_id, rol, centro_id, especialidad, activo)
            VALUES (:usuarioId, :rol, :centroId, :especialidad, :activo)
            ON CONFLICT (usuario_id) DO NOTHING
            """, nativeQuery = true)
    int crearUsuario(@Param("usuarioId") String usuarioId, @Param("rol") String rol,
                     @Param("centroId") String centroId, @Param("especialidad") String especialidad,
                     @Param("activo") boolean activo);
}
