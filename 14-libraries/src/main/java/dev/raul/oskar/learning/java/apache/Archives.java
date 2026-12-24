package dev.raul.oskar.learning.java.apache;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream;
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream;
import org.apache.commons.compress.compressors.gzip.GzipCompressorOutputStream;

/** {@code .tar.gz} con commons-compress: el JDK trae ZIP y GZIP, pero no TAR ni 7z. */
public final class Archives {

    private Archives() {
    }

    public static void tarGz(Path target, Map<String, String> files) throws IOException {
        try (var tar = new TarArchiveOutputStream(
                new GzipCompressorOutputStream(new BufferedOutputStream(Files.newOutputStream(target))))) {
            for (var file : files.entrySet()) {
                byte[] bytes = file.getValue().getBytes(StandardCharsets.UTF_8);
                TarArchiveEntry entry = new TarArchiveEntry(file.getKey(), true); // true: conserva una "/" inicial
                entry.setSize(bytes.length); // el encabezado va antes que los datos: el tamaño se declara
                tar.putArchiveEntry(entry);
                tar.write(bytes);
                tar.closeArchiveEntry();
            }
        }
    }

    /** Extrae solo archivos y directorios, sin salir de {@code directory} y sin pasar de {@code maxBytes} en total. */
    public static void extract(Path archive, Path directory, long maxBytes) throws IOException {
        long left = maxBytes;
        try (var tar = new TarArchiveInputStream(
                new GzipCompressorInputStream(new BufferedInputStream(Files.newInputStream(archive))))) {
            for (TarArchiveEntry entry = tar.getNextEntry(); entry != null; entry = tar.getNextEntry()) {
                Path target = entry.resolveIn(directory); // IOException si "../" o una ruta absoluta se salen
                if (entry.isDirectory()) {
                    Files.createDirectories(target);
                    continue;
                }
                if (!entry.isFile()) {
                    throw new IOException("Enlace o dispositivo no admitido: " + entry.getName());
                }
                left -= entry.getSize();
                if (left < 0) {
                    throw new IOException("El archivo se expande a más de " + maxBytes + " bytes");
                }
                Files.createDirectories(target.getParent());
                Files.copy(tar, target); // el stream termina donde termina la entrada
            }
        }
    }
}
