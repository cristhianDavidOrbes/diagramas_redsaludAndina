package co.edu.ucc.redsalud.receta.farmacia;

import co.edu.ucc.redsalud.receta.prescripcion.RecetaMedica;

public interface DespachoFarmaciaPort {

    void publicarEnColaFarmacia(RecetaMedica receta);
}
