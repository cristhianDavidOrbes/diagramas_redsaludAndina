package co.edu.ucc.redsalud.auditoria.servicio.casos;

import co.edu.ucc.redsalud.auditoria.trazas.ReporteAuditoria;
import co.edu.ucc.redsalud.auditoria.trazas.TrazaAccesoClinico;

public interface AuditarAccesoUseCase {

    TrazaAccesoClinico registrar(String usuarioId, String rol, String recursoId,
                                 String motivo, boolean permitido, String centroId);

    ReporteAuditoria generarReporte(String recursoId);

    boolean verificarIntegridadCadena();
}
