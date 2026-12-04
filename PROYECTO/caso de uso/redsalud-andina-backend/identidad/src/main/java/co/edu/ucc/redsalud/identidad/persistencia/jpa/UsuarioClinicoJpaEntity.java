package co.edu.ucc.redsalud.identidad.persistencia.jpa;

import co.edu.ucc.redsalud.identidad.politica.PrincipalClinico;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "usuarios_clinicos", schema = "identidad")
public class UsuarioClinicoJpaEntity {

    @Id
    @Column(name = "usuario_id")
    private String usuarioId;

    @Column(nullable = false)
    private String rol;
    @Column(name = "centro_id", nullable = false)
    private String centroId;
    private String especialidad;
    @Column(nullable = false)
    private boolean activo;
    @Version
    private long version;

    @ElementCollection
    @CollectionTable(name = "pacientes_asignados", schema = "identidad",
            joinColumns = @JoinColumn(name = "usuario_id"))
    @Column(name = "paciente_id", length = 64, nullable = false)
    private Set<String> pacientesAsignados = new HashSet<>();

    protected UsuarioClinicoJpaEntity() {}
    UsuarioClinicoJpaEntity(String usuarioId) {
        this.usuarioId = usuarioId;
    }

    void actualizar(PrincipalClinico principal) {
        rol = principal.rol().name();
        centroId = principal.centroId();
        especialidad = principal.especialidad();
        activo = principal.activo();
        pacientesAsignados.retainAll(principal.pacientesAsignados());
        pacientesAsignados.addAll(principal.pacientesAsignados());
    }

    public Set<String> getPacientesAsignados() { return Set.copyOf(pacientesAsignados); }
    public String getUsuarioId() { return usuarioId; }
    public String getRol() { return rol; }
    public String getCentroId() { return centroId; }
    public String getEspecialidad() { return especialidad; }
    public boolean isActivo() { return activo; }
    public long getVersion() { return version; }
}
