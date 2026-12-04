package co.edu.ucc.redsalud.sincronizacion.mensajeria.contrato;

import co.edu.ucc.redsalud.sincronizacion.lote.LoteSincronizacion;

public interface AplicarCambioClinicoPort {

    Respuesta aplicar(LoteSincronizacion lote, String usuarioId);

    record Respuesta(int codigo, boolean actualizado, boolean conflicto, String ganador, String desplazado) {}
}
