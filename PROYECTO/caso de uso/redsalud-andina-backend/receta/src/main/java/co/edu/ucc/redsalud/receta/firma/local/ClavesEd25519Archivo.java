package co.edu.ucc.redsalud.receta.firma.local;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.List;

final class ClavesEd25519Archivo {

    private ClavesEd25519Archivo() {}

    static synchronized KeyPair cargarOCrear(Path configurada) {
        Path archivo = configurada.toAbsolutePath().normalize();
        try {
            Files.createDirectories(archivo.getParent());
            Path bloqueo = archivo.resolveSibling(archivo.getFileName() + ".lock");
            try (FileChannel canal = FileChannel.open(bloqueo, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                 var candado = canal.lock()) {
                if (Files.exists(archivo)) {
                    return leer(archivo);
                }
                KeyPair claves = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
                var encoder = Base64.getEncoder();
                ArchivoClavePrivado.guardar(archivo, List.of(
                        encoder.encodeToString(claves.getPublic().getEncoded()),
                        encoder.encodeToString(claves.getPrivate().getEncoded())));
                return claves;
            }
        } catch (IOException | GeneralSecurityException | IllegalArgumentException ex) {
            throw new IllegalStateException("No se pudo cargar la clave local de firma de recetas", ex);
        }
    }

    private static KeyPair leer(Path archivo) throws IOException, GeneralSecurityException {
        List<String> lineas = Files.readAllLines(archivo);
        if (lineas.size() != 2) throw new IOException("Formato de clave de firma inválido");
        var decoder = Base64.getDecoder();
        var fabrica = KeyFactory.getInstance("Ed25519");
        return new KeyPair(fabrica.generatePublic(new X509EncodedKeySpec(decoder.decode(lineas.get(0)))),
                fabrica.generatePrivate(new PKCS8EncodedKeySpec(decoder.decode(lineas.get(1)))));
    }
}
