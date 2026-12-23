package dev.raul.oskar.learning.java.serialization;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;

/**
 * Serializar y deserializar en memoria, y "forjar" un flujo: cambiar bytes como haría un atacante. El formato de
 * serialización es público y fácil de manipular; por eso deserializar bytes que no controlas es peligroso.
 */
public final class Streams {

    private Streams() {
    }

    public static byte[] serialize(Object o) {
        var bytes = new ByteArrayOutputStream();
        try (var out = new ObjectOutputStream(bytes)) {
            out.writeObject(o);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return bytes.toByteArray();
    }

    public static Object deserialize(byte[] bytes) throws IOException, ClassNotFoundException {
        try (var in = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return in.readObject();
        }
    }

    /** Con un filtro (JEP 290 [9]): cada clase del flujo se acepta o se rechaza antes de crear el objeto. */
    public static Object deserialize(byte[] bytes, ObjectInputFilter filter) throws IOException, ClassNotFoundException {
        try (var in = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            in.setObjectInputFilter(filter);
            return in.readObject();
        }
    }

    /** Reemplaza la última aparición de un {@code int} (4 bytes, big endian) por otro: un campo cambiado a mano. */
    public static byte[] forgeInt(byte[] stream, int oldValue, int newValue) {
        byte[] old = ByteBuffer.allocate(4).putInt(oldValue).array();
        byte[] replacement = ByteBuffer.allocate(4).putInt(newValue).array();
        return replace(stream, old, replacement);
    }

    /** Reemplaza la última aparición de un {@code long}: sirve para cambiar un {@code serialVersionUID}. */
    public static byte[] forgeLong(byte[] stream, long oldValue, long newValue) {
        byte[] old = ByteBuffer.allocate(8).putLong(oldValue).array();
        byte[] replacement = ByteBuffer.allocate(8).putLong(newValue).array();
        return replace(stream, old, replacement);
    }

    private static byte[] replace(byte[] stream, byte[] old, byte[] replacement) {
        byte[] copy = stream.clone();
        for (int i = copy.length - old.length; i >= 0; i--) {
            boolean match = true;
            for (int j = 0; j < old.length && match; j++) {
                match = copy[i + j] == old[j];
            }
            if (match) {
                System.arraycopy(replacement, 0, copy, i, replacement.length);
                return copy;
            }
        }
        throw new IllegalArgumentException("el valor no aparece en el flujo");
    }
}
