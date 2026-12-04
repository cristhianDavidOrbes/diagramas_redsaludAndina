package co.edu.ucc.redsalud.episodio.adjuntos.postgres;

import co.edu.ucc.redsalud.episodio.adjuntos.AdjuntoCifrado;
import co.edu.ucc.redsalud.episodio.adjuntos.contrato.AdjuntoStoragePort;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcOperations;

public class AdjuntosPostgresAdapter implements AdjuntoStoragePort {
    private final JdbcOperations jdbc;
    private final CifradoAdjuntoLocal cifrado;
    private final String region;

    public AdjuntosPostgresAdapter(JdbcOperations jdbc, String claveBase64, String region) {
        this.jdbc = jdbc;
        this.cifrado = new CifradoAdjuntoLocal(claveBase64);
        this.region = region;
    }

    @Override
    public AdjuntoCifrado almacenarCifrado(String episodioId, String nombreArchivo, byte[] contenido) {
        UUID id = UUID.randomUUID();
        byte[] nonce = cifrado.generarNonce();
        byte[] protegido = cifrado.cifrar(contenido, nonce, metadatos(id, episodioId, nombreArchivo));
        jdbc.update("""
                INSERT INTO episodio.adjuntos_locales
                    (adjunto_id, episodio_id, nombre_archivo, nonce, contenido_cifrado)
                VALUES (?, ?, ?, ?, ?)
                """, id, episodioId, nombreArchivo, nonce, protegido);
        return new AdjuntoCifrado(AdjuntoCifrado.PREFIJO_POSTGRES + id, AdjuntoCifrado.ID_CLAVE_LOCAL, region, false);
    }

    public Optional<byte[]> leerDescifrado(String episodioId, String referencia) {
        if (!referencia.startsWith(AdjuntoCifrado.PREFIJO_POSTGRES)) {
            return Optional.empty();
        }
        UUID id = UUID.fromString(referencia.substring(AdjuntoCifrado.PREFIJO_POSTGRES.length()));
        return jdbc.query("""
                SELECT nombre_archivo, nonce, contenido_cifrado FROM episodio.adjuntos_locales
                WHERE adjunto_id = ? AND episodio_id = ?
                """, (fila, indice) -> cifrado.descifrar(fila.getBytes("contenido_cifrado"), fila.getBytes("nonce"),
                metadatos(id, episodioId, fila.getString("nombre_archivo"))), id, episodioId).stream().findFirst();
    }

    private byte[] metadatos(UUID id, String episodioId, String nombreArchivo) {
        return (id + ":" + episodioId.length() + ":" + episodioId + ":" + nombreArchivo)
                .getBytes(StandardCharsets.UTF_8);
    }
}
