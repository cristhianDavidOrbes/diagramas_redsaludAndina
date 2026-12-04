package co.edu.ucc.redsalud.receta.servicio.casos;

import co.edu.ucc.redsalud.receta.prescripcion.RecetaMedica;

public interface EmitirRecetaUseCase {

    RecetaMedica emitir(String recetaId, String episodioId, String pacienteId,
                        String especialistaId, String medicamentos);
}
