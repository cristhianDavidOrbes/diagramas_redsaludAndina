package co.edu.ucc.redsalud.receta.farmacia;

import co.edu.ucc.redsalud.receta.prescripcion.EstadoFarmacia;
import co.edu.ucc.redsalud.receta.prescripcion.RecetaMedica;

public interface DespachoFarmaciaPort {

    EstadoFarmacia publicarEnColaFarmacia(RecetaMedica receta);
}
