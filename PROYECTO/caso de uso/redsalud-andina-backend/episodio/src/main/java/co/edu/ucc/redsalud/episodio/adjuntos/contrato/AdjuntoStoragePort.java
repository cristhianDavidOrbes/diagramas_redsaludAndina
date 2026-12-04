package co.edu.ucc.redsalud.episodio.adjuntos.contrato;

import co.edu.ucc.redsalud.episodio.adjuntos.AdjuntoCifrado;

public interface AdjuntoStoragePort {

    AdjuntoCifrado almacenarCifrado(String episodioId, String nombreArchivo, byte[] contenido);
}
