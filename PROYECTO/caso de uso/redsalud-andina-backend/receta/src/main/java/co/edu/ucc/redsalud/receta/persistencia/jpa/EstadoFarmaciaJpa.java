package co.edu.ucc.redsalud.receta.persistencia.jpa;

import co.edu.ucc.redsalud.receta.prescripcion.EstadoFarmacia;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class EstadoFarmaciaJpa {

    @Column(name = "enviada_farmacia", nullable = false)
    private boolean enviada;

    @Column(name = "encolada_farmacia", nullable = false)
    private boolean encolada;

    protected EstadoFarmaciaJpa() {}

    EstadoFarmaciaJpa(EstadoFarmacia estado) {
        this.enviada = estado == EstadoFarmacia.ENVIADA;
        this.encolada = estado == EstadoFarmacia.ENCOLADA_LOCAL;
    }

    EstadoFarmacia aDominio() {
        if (encolada) {
            return EstadoFarmacia.ENCOLADA_LOCAL;
        }
        return enviada ? EstadoFarmacia.ENVIADA : EstadoFarmacia.PENDIENTE;
    }
}
