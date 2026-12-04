package co.edu.ucc.redsalud.agenda.mensajeria.contrato;

import co.edu.ucc.redsalud.agenda.cupos.CupoEspecialista;

@FunctionalInterface
public interface PublicarReservaPort {

    void publicar(CupoEspecialista cupo);
}
