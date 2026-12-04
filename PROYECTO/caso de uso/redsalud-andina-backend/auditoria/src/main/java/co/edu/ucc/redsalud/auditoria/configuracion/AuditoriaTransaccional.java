package co.edu.ucc.redsalud.auditoria.configuracion;

import co.edu.ucc.redsalud.auditoria.servicio.casos.AuditarAccesoUseCase;
import co.edu.ucc.redsalud.auditoria.trazas.ReporteAuditoria;
import co.edu.ucc.redsalud.auditoria.trazas.TrazaAccesoClinico;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

final class AuditoriaTransaccional implements AuditarAccesoUseCase {

    private final AuditarAccesoUseCase servicio;
    private final TransactionTemplate transaccion;

    AuditoriaTransaccional(AuditarAccesoUseCase servicio, PlatformTransactionManager gestor) {
        this.servicio = servicio;
        transaccion = new TransactionTemplate(gestor);
        transaccion.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @Override
    public TrazaAccesoClinico registrar(String usuarioId, String rol, String recursoId,
                                       String motivo, boolean permitido, String centroId) {
        return transaccion.execute(estado -> servicio.registrar(usuarioId, rol, recursoId, motivo, permitido, centroId));
    }

    @Override
    public ReporteAuditoria generarReporte(String recursoId) {
        return servicio.generarReporte(recursoId);
    }

    @Override
    public boolean verificarIntegridadCadena() {
        return servicio.verificarIntegridadCadena();
    }
}
