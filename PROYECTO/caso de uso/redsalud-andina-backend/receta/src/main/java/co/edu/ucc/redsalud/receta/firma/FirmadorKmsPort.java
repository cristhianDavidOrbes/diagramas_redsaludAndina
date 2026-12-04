package co.edu.ucc.redsalud.receta.firma;

import co.edu.ucc.redsalud.receta.prescripcion.FirmaKms;

public interface FirmadorKmsPort {

    FirmaKms firmar(String contenidoCanonicamenteSerializado);
}
