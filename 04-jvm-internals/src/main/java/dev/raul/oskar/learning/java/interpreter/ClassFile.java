package dev.raul.oskar.learning.java.interpreter;

import java.util.List;

/**
 * Un {@code .class} ya leído, con los índices del constant pool resueltos. Los nombres de clase son internos: {@code java/lang/String}.
 *
 * <p>🐉 Hito 1: escribe {@link #parse}. Los records son el contrato con las pruebas; por dentro, organízalo como quieras.
 */
public record ClassFile(int major, int access, String name, String superName, List<String> interfaces,
                        List<Field> fields, List<Method> methods, List<Object> constants, List<Bootstrap> bootstraps) {

    public record Field(int access, String name, String descriptor) {
    }

    /** {@code code} es {@code null} en los métodos abstractos y nativos. */
    public record Method(int access, String name, String descriptor, Code code) {
    }

    public record Code(int maxStack, int maxLocals, byte[] bytes, List<Handler> handlers) {
    }

    /** Protege {@code [start, end)}. {@code type} es {@code null} cuando atrapa todo, como un {@code finally}. */
    public record Handler(int start, int end, int target, String type) {
    }

    // Lo que hay en `constants`, en el índice que usa el bytecode: Integer, Long, Float, Double y String como tales, y estos
    // cuatro. Los lugares que no usa ninguna instrucción (Utf8, NameAndType, el 0 y el hueco tras long y double) quedan en null.

    public record ClassRef(String name) {
    }

    /** Un campo o un método de otra clase (Fieldref, Methodref e InterfaceMethodref). */
    public record MemberRef(String owner, String name, String descriptor) {
    }

    /** {@code bootstrap} es el índice en {@link ClassFile#bootstraps()}. */
    public record DynamicRef(int bootstrap, String name, String descriptor) {
    }

    /** {@code kind} es el {@code reference_kind} de la especificación (JVMS, tabla 5.4.3.5-A): 6 es {@code invokestatic}. */
    public record HandleRef(int kind, MemberRef member) {
    }

    /** El método que arma un {@code invokedynamic}, con sus argumentos ya resueltos (un MethodType llega como String). */
    public record Bootstrap(HandleRef method, List<Object> arguments) {
    }

    public static ClassFile parse(byte[] bytes) {
        throw new UnsupportedOperationException("hito 1");
    }
}
