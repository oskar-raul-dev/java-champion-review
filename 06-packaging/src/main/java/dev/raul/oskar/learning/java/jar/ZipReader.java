package dev.raul.oskar.learning.java.jar;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Un lector del formato ZIP en 80 líneas, sin {@code java.util.zip}: busca el <em>End of Central Directory</em> al
 * final del archivo y recorre el <em>central directory</em>, el índice que la JVM lee para encontrar una clase sin
 * leer todo el JAR. Todos los números del formato van en little-endian.
 */
public final class ZipReader {

    /** Una entrada del central directory. */
    public record Entry(String name, int method, long compressedSize, long size, long localHeaderOffset) {
        public boolean stored() {
            return method == 0;
        }

        public boolean deflated() {
            return method == 8;
        }
    }

    static final int EOCD_SIGNATURE = 0x06054b50;      // "PK\5\6"
    static final int CENTRAL_SIGNATURE = 0x02014b50;   // "PK\1\2"
    static final int LOCAL_SIGNATURE = 0x04034b50;     // "PK\3\4"

    private ZipReader() {
    }

    public static List<Entry> centralDirectory(Path zip) throws IOException {
        ByteBuffer buf = ByteBuffer.wrap(Files.readAllBytes(zip)).order(ByteOrder.LITTLE_ENDIAN);
        int eocd = findEndOfCentralDirectory(buf);
        int entries = Short.toUnsignedInt(buf.getShort(eocd + 10));
        int size = buf.getInt(eocd + 12);
        // El central directory está justo antes del EOCD. Si alguien pegó datos delante del ZIP (un script, un
        // instalador), los offsets guardados quedan corridos: la diferencia es el tamaño de lo que se pegó
        int offset = eocd - size;
        long prefix = offset - Integer.toUnsignedLong(buf.getInt(eocd + 16));
        List<Entry> result = new ArrayList<>(entries);
        for (int i = 0; i < entries; i++) {
            if (buf.getInt(offset) != CENTRAL_SIGNATURE) {
                throw new IOException("central directory corrupto en " + offset);
            }
            int method = Short.toUnsignedInt(buf.getShort(offset + 10));
            long compressed = Integer.toUnsignedLong(buf.getInt(offset + 20));
            long uncompressed = Integer.toUnsignedLong(buf.getInt(offset + 24));
            int nameLength = Short.toUnsignedInt(buf.getShort(offset + 28));
            int extraLength = Short.toUnsignedInt(buf.getShort(offset + 30));
            int commentLength = Short.toUnsignedInt(buf.getShort(offset + 32));
            long localHeader = Integer.toUnsignedLong(buf.getInt(offset + 42));
            byte[] name = new byte[nameLength];
            buf.get(offset + 46, name);
            result.add(new Entry(new String(name, StandardCharsets.UTF_8), method, compressed, uncompressed, localHeader + prefix));
            offset += 46 + nameLength + extraLength + commentLength;
        }
        return result;
    }

    /** ¿El archivo empieza con un local file header? (Un JAR con un script delante, no.) */
    public static boolean startsWithLocalHeader(Path zip) throws IOException {
        byte[] head = new byte[4];
        try (var in = Files.newInputStream(zip)) {
            return in.read(head) == 4 && ByteBuffer.wrap(head).order(ByteOrder.LITTLE_ENDIAN).getInt() == LOCAL_SIGNATURE;
        }
    }

    /** El EOCD mide 22 bytes más un comentario opcional: se busca su firma desde el final hacia atrás. */
    private static int findEndOfCentralDirectory(ByteBuffer buf) throws IOException {
        for (int i = buf.limit() - 22; i >= Math.max(0, buf.limit() - 22 - 65_535); i--) {
            if (buf.getInt(i) == EOCD_SIGNATURE) {
                return i;
            }
        }
        throw new IOException("no es un ZIP: falta el End of Central Directory");
    }
}
