package co.edu.ucc.redsalud.identidad.credenciales;

import co.edu.ucc.redsalud.identidad.politica.PrincipalClinico;

public interface EmisorTokenPort {

    String firmarJwt(PrincipalClinico principal);
}
