package co.edu.ucc.redsalud.receta.firma.local;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.AclEntry;
import java.nio.file.attribute.AclEntryPermission;
import java.nio.file.attribute.AclEntryType;
import java.nio.file.attribute.AclFileAttributeView;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.EnumSet;
import java.util.List;

final class ArchivoClavePrivado {

    private ArchivoClavePrivado() {}

    static void guardar(Path archivo, List<String> lineas) throws IOException {
        Path dir = archivo.getParent();
        Path temporal = Files.getFileStore(dir).supportsFileAttributeView("posix")
                ? Files.createTempFile(dir, ".receta-", ".key", PosixFilePermissions.asFileAttribute(
                        PosixFilePermissions.fromString("rw-------")))
                : Files.createTempFile(dir, ".receta-", ".key");
        try {
            restringirAcl(temporal);
            Files.write(temporal, lineas);
            Files.move(temporal, archivo, StandardCopyOption.ATOMIC_MOVE);
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    private static void restringirAcl(Path archivo) throws IOException {
        var acl = Files.getFileAttributeView(archivo, AclFileAttributeView.class);
        if (acl == null) return;
        var permiso = AclEntry.newBuilder().setType(AclEntryType.ALLOW).setPrincipal(acl.getOwner())
                .setPermissions(EnumSet.allOf(AclEntryPermission.class)).build();
        acl.setAcl(List.of(permiso));
    }
}
