package co.edu.ucc.redsalud.auditoria.archivo;

import co.edu.ucc.redsalud.auditoria.trazas.TrazaAccesoClinico;

public interface ArchivoWormPort {

    void archivarCompliance(TrazaAccesoClinico traza);
}
