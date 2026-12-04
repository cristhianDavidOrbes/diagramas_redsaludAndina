package co.edu.ucc.redsalud.receta.persistencia.jpa;

import co.edu.ucc.redsalud.receta.prescripcion.RecetaMedica;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "recetas_medicas", schema = "receta")
public class RecetaJpaEntity {

    @Id
    @Column(name = "receta_id")
    private String recetaId;

    @Column(name = "episodio_id", nullable = false)
    private String episodioId;

    @Column(name = "paciente_id", nullable = false)
    private String pacienteId;

    @Column(name = "especialista_id", nullable = false)
    private String especialistaId;

    @Column(nullable = false)
    private String medicamentos;

    @Embedded
    private FirmaRecetaJpa firma;

    @Embedded
    private EstadoFarmaciaJpa farmacia;

    @Version
    private Long version;

    protected RecetaJpaEntity() {}

    RecetaJpaEntity(RecetaMedica receta, Long version) {
        this.recetaId = receta.recetaId();
        this.episodioId = receta.episodioId();
        this.pacienteId = receta.pacienteId();
        this.especialistaId = receta.especialistaId();
        this.medicamentos = receta.medicamentos();
        this.firma = new FirmaRecetaJpa(receta.firma());
        this.farmacia = new EstadoFarmaciaJpa(receta.estadoFarmacia());
        this.version = version;
    }

    RecetaMedica aDominio() {
        return new RecetaMedica(recetaId, episodioId, pacienteId, especialistaId, medicamentos,
                firma.aDominio(), farmacia.aDominio(), version);
    }
}
