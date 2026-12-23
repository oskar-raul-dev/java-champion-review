package dev.raul.oskar.learning.java.jar;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.Map;
import java.util.TreeMap;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;

/**
 * Crear JARs por API ({@code JarOutputStream} y {@code Manifest}), con lo que hace falta para que sean
 * <em>reproducibles</em>: entradas en orden fijo y la misma fecha en todas (lo que hace Maven con
 * {@code project.build.outputTimestamp}).
 */
public final class Jars {

    private Jars() {
    }

    /** Un manifiesto con la versión y los atributos dados ({@code Manifest-Version} es obligatorio). */
    public static Manifest manifest(Map<String, String> attributes) {
        Manifest manifest = new Manifest();
        manifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
        attributes.forEach((k, v) -> manifest.getMainAttributes().putValue(k, v));
        return manifest;
    }

    /**
     * Escribe un JAR con el manifiesto y las entradas dadas. Con {@code time} no nulo, todas las entradas llevan esa
     * fecha y van ordenadas por nombre: dos builds con el mismo contenido dan los mismos bytes.
     */
    public static Path write(Path jar, Manifest manifest, Map<String, byte[]> entries, FileTime time, boolean stored)
            throws IOException {
        try (OutputStream file = Files.newOutputStream(jar); JarOutputStream out = new JarOutputStream(file)) {
            JarEntry meta = new JarEntry("META-INF/MANIFEST.MF");
            stamp(meta, time);
            out.putNextEntry(meta);
            manifest.write(out);
            out.closeEntry();
            for (Map.Entry<String, byte[]> e : new TreeMap<>(entries).entrySet()) {
                JarEntry entry = new JarEntry(e.getKey());
                stamp(entry, time);
                if (stored) {
                    entry.setMethod(ZipEntry.STORED); // sin comprimir: hay que dar tamaño y CRC antes de escribir
                    entry.setSize(e.getValue().length);
                    java.util.zip.CRC32 crc = new java.util.zip.CRC32();
                    crc.update(e.getValue());
                    entry.setCrc(crc.getValue());
                }
                out.putNextEntry(entry);
                out.write(e.getValue());
                out.closeEntry();
            }
        }
        return jar;
    }

    private static void stamp(ZipEntry entry, FileTime time) {
        if (time != null) {
            entry.setLastModifiedTime(time);
        }
    }
}
