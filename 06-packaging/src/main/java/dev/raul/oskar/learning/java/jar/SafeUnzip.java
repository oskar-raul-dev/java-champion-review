package dev.raul.oskar.learning.java.jar;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Extraer un ZIP sin caer en el <em>zip slip</em>: un nombre de entrada como {@code ../../.bashrc} escribiría fuera
 * del directorio destino. Hay que normalizar la ruta y comprobar que sigue adentro; y limitar el total para no caer
 * en una zip bomb.
 */
public final class SafeUnzip {

    private SafeUnzip() {
    }

    public static long extract(InputStream zip, Path target, long maxBytes) throws IOException {
        Path root = target.toAbsolutePath().normalize();
        long total = 0;
        try (ZipInputStream in = new ZipInputStream(zip)) {
            for (ZipEntry entry = in.getNextEntry(); entry != null; entry = in.getNextEntry()) {
                Path out = root.resolve(entry.getName()).normalize();
                if (!out.startsWith(root)) {
                    throw new IOException("zip slip: " + entry.getName());
                }
                if (entry.isDirectory()) {
                    Files.createDirectories(out);
                    continue;
                }
                Files.createDirectories(out.getParent());
                byte[] buffer = new byte[8192];
                try (var os = Files.newOutputStream(out)) {
                    for (int n = in.read(buffer); n > 0; n = in.read(buffer)) {
                        total += n;
                        if (total > maxBytes) {
                            throw new IOException("demasiado grande al descomprimir: ¿una zip bomb?");
                        }
                        os.write(buffer, 0, n);
                    }
                }
            }
        }
        return total;
    }
}
