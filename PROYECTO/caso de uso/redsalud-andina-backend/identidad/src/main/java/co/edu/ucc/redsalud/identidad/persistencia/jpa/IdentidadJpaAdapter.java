package co.edu.ucc.redsalud.identidad.persistencia.jpa;

import co.edu.ucc.redsalud.identidad.persistencia.IdentidadRepository;
import co.edu.ucc.redsalud.identidad.politica.IdentidadException;
import co.edu.ucc.redsalud.identidad.politica.PrincipalClinico;
import co.edu.ucc.redsalud.identidad.politica.RolUsuario;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

public class IdentidadJpaAdapter implements IdentidadRepository {

    private final IdentidadJpaRepository jpa;

    public IdentidadJpaAdapter(IdentidadJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<PrincipalClinico> buscarPorId(String id) {
        return jpa.findById(id).map(e -> new PrincipalClinico(
                e.getUsuarioId(), RolUsuario.valueOf(e.getRol()), e.getCentroId(),
                e.getEspecialidad(), e.getPacientesAsignados(), e.isActivo()));
    }

    @Override
    public boolean puedeCrearUsuarios(String usuarioId) {
        return jpa.puedeCrearUsuarios(usuarioId);
    }

    @Override
    @Transactional
    public PrincipalClinico crear(PrincipalClinico principal) {
        if (jpa.crearUsuario(principal.usuarioId(), principal.rol().name(), principal.centroId(),
                principal.especialidad(), principal.activo()) == 0) {
            throw new IdentidadException.UsuarioExistente();
        }
        return guardar(principal);
    }

    @Override
    @Transactional
    public PrincipalClinico guardar(PrincipalClinico p) {
        UsuarioClinicoJpaEntity usuario = jpa.findById(p.usuarioId())
                .orElseGet(() -> new UsuarioClinicoJpaEntity(p.usuarioId()));
        usuario.actualizar(p);
        jpa.save(usuario);
        return p;
    }
}
