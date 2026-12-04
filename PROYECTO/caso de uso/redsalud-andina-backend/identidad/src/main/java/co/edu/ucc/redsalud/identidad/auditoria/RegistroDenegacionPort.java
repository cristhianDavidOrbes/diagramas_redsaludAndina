package co.edu.ucc.redsalud.identidad.auditoria;

import co.edu.ucc.redsalud.identidad.politica.DecisionAcceso;
import java.util.List;

public interface RegistroDenegacionPort {

    void registrarDecision(DecisionAcceso decision);

    List<DecisionAcceso> listarDenegaciones();
}
