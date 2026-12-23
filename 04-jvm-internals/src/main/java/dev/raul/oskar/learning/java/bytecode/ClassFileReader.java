package dev.raul.oskar.learning.java.bytecode;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Un lector del formato {@code .class} a mano, con {@link DataInputStream}: número mágico, versión, constant pool,
 * clase, superclase, campos, métodos y atributos. Lo mismo que muestra {@code javap -v}, en unas 100 líneas.
 */
public final class ClassFileReader {

    /** Lo que se extrae de un {@code .class}. */
    public record ClassInfo(int magic, int major, int minor, int constantPoolCount, Map<String, Integer> constantsByKind,
                            String thisClass, String superClass, List<String> fields, List<String> methods,
                            List<String> attributes) {
    }

    private ClassFileReader() {
    }

    public static ClassInfo read(byte[] bytes) throws IOException {
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(bytes));
        int magic = in.readInt();                // 0xCAFEBABE
        int minor = in.readUnsignedShort();
        int major = in.readUnsignedShort();      // 65 = Java 21
        int count = in.readUnsignedShort();      // el constant pool va de 1 a count - 1
        Object[] pool = new Object[count];
        Map<String, Integer> kinds = new TreeMap<>();
        for (int i = 1; i < count; i++) {
            int tag = in.readUnsignedByte();
            String kind;
            switch (tag) {
                case 1 -> { kind = "Utf8"; pool[i] = in.readUTF(); }
                case 3 -> { kind = "Integer"; in.readInt(); }
                case 4 -> { kind = "Float"; in.readFloat(); }
                case 5 -> { kind = "Long"; in.readLong(); i++; }      // long y double ocupan dos lugares
                case 6 -> { kind = "Double"; in.readDouble(); i++; }
                case 7 -> { kind = "Class"; pool[i] = in.readUnsignedShort(); }
                case 8 -> { kind = "String"; in.readUnsignedShort(); }
                case 9, 10, 11 -> {
                    kind = tag == 9 ? "Fieldref" : tag == 10 ? "Methodref" : "InterfaceMethodref";
                    in.readUnsignedShort();
                    in.readUnsignedShort();
                }
                case 12 -> { kind = "NameAndType"; in.readUnsignedShort(); in.readUnsignedShort(); }
                case 15 -> { kind = "MethodHandle"; in.readUnsignedByte(); in.readUnsignedShort(); }
                case 16 -> { kind = "MethodType"; in.readUnsignedShort(); }
                case 17 -> { kind = "Dynamic"; in.readUnsignedShort(); in.readUnsignedShort(); }
                case 18 -> { kind = "InvokeDynamic"; in.readUnsignedShort(); in.readUnsignedShort(); }
                case 19 -> { kind = "Module"; in.readUnsignedShort(); }
                case 20 -> { kind = "Package"; in.readUnsignedShort(); }
                default -> throw new IOException("tag desconocido " + tag + " en la entrada " + i);
            }
            kinds.merge(kind, 1, Integer::sum);
        }
        in.readUnsignedShort();                  // access flags
        String thisClass = className(pool, in.readUnsignedShort());
        int superIndex = in.readUnsignedShort();
        String superClass = superIndex == 0 ? null : className(pool, superIndex);
        int interfaces = in.readUnsignedShort();
        for (int i = 0; i < interfaces; i++) {
            in.readUnsignedShort();
        }
        List<String> fields = members(in, pool);
        List<String> methods = members(in, pool);
        List<String> attributes = attributes(in, pool);
        return new ClassInfo(magic, major, minor, count, kinds, thisClass, superClass, fields, methods, attributes);
    }

    private static String className(Object[] pool, int index) {
        return (String) pool[(Integer) pool[index]];
    }

    /** Campos o métodos: nombre + descriptor, saltando sus atributos. */
    private static List<String> members(DataInputStream in, Object[] pool) throws IOException {
        int count = in.readUnsignedShort();
        List<String> result = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            in.readUnsignedShort(); // access flags
            String name = (String) pool[in.readUnsignedShort()];
            String descriptor = (String) pool[in.readUnsignedShort()];
            result.add(name + descriptor);
            attributes(in, pool);
        }
        return result;
    }

    private static List<String> attributes(DataInputStream in, Object[] pool) throws IOException {
        int count = in.readUnsignedShort();
        List<String> names = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            names.add((String) pool[in.readUnsignedShort()]);
            in.skipNBytes(in.readInt());
        }
        return names;
    }
}
