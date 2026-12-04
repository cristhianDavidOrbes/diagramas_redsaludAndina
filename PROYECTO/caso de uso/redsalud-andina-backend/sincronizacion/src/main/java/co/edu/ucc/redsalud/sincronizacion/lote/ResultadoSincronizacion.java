package co.edu.ucc.redsalud.sincronizacion.lote;

public record ResultadoSincronizacion(
        String idempotencyKey,
        String agregadoId,
        String estado,
        int codigoHttp,
        String mensaje,
        boolean duplicado,
        boolean conflictoAuditado) {

    public ResultadoSincronizacion comoReintentoIdempotente() {
        return new ResultadoSincronizacion(idempotencyKey, agregadoId, estado, 200, mensaje, true, conflictoAuditado);
    }

    public static ResultadoSincronizacion deCambio(String clave, LoteSincronizacion lote,
                                                    int codigo, boolean duplicado, boolean conflicto) {
        boolean aceptado = codigo < 300;
        return new ResultadoSincronizacion(clave, lote.agregadoId(), aceptado ? "SINCRONIZADO" : "RECHAZADO",
                codigo, aceptado ? "Procesado según el sello del campo" : "El cambio no se aplicó", duplicado, conflicto);
    }
}
