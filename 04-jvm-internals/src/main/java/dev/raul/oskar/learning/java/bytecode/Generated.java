package dev.raul.oskar.learning.java.bytecode;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * Generar y transformar clases con ASM: el bytecode escrito instrucción por instrucción, y un {@code ClassVisitor} que
 * inserta código al principio de cada método. Es lo que hacen JaCoCo, Mockito (con ByteBuddy, que usa ASM) y los
 * agentes. La ClassFile API de Java 24 lo reemplaza (lección {@code apis25}).
 */
public final class Generated {

    private Generated() {
    }

    /** Los bytes de {@code tienda.Calculator} con {@code public static int add(int, int)}, sin código fuente. */
    public static byte[] calculator(boolean computeFrames) {
        ClassWriter cw = new ClassWriter(computeFrames ? ClassWriter.COMPUTE_FRAMES : 0);
        cw.visit(Opcodes.V21, Opcodes.ACC_PUBLIC | Opcodes.ACC_FINAL, "tienda/Calculator", null, "java/lang/Object", null);
        MethodVisitor add = cw.visitMethod(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "add", "(II)I", null, null);
        add.visitCode();
        add.visitVarInsn(Opcodes.ILOAD, 0);
        add.visitVarInsn(Opcodes.ILOAD, 1);
        add.visitInsn(Opcodes.IADD);
        add.visitInsn(Opcodes.IRETURN);
        add.visitMaxs(computeFrames ? 0 : 2, computeFrames ? 0 : 2); // con COMPUTE_FRAMES, ASM calcula pila y locales
        add.visitEnd();
        cw.visitEnd();
        return cw.toByteArray();
    }

    /** Una clase inválida: {@code iadd} con un solo entero en la pila. El verificador la rechaza al cargarla. */
    public static byte[] broken() {
        ClassWriter cw = new ClassWriter(0);
        cw.visit(Opcodes.V21, Opcodes.ACC_PUBLIC, "tienda/Broken", null, "java/lang/Object", null);
        MethodVisitor m = cw.visitMethod(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "bad", "(I)I", null, null);
        m.visitCode();
        m.visitVarInsn(Opcodes.ILOAD, 0);
        m.visitInsn(Opcodes.IADD); // falta el segundo operando
        m.visitInsn(Opcodes.IRETURN);
        m.visitMaxs(2, 1);
        m.visitEnd();
        cw.visitEnd();
        return cw.toByteArray();
    }

    /**
     * Transforma una clase existente: al principio de cada método (salvo constructores) inserta una llamada a
     * {@code Counter.hit(nombre)}. Lo mismo que hace un perfilador o una herramienta de cobertura.
     */
    public static byte[] countCalls(byte[] original) {
        ClassReader reader = new ClassReader(original);
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);
                if (name.startsWith("<")) {
                    return mv;
                }
                return new MethodVisitor(Opcodes.ASM9, mv) {
                    @Override
                    public void visitCode() {
                        super.visitCode();
                        visitLdcInsn(name);
                        visitMethodInsn(Opcodes.INVOKESTATIC, "dev/raul/oskar/learning/java/bytecode/Counter", "hit",
                                "(Ljava/lang/String;)V", false);
                    }
                };
            }
        }, 0);
        return writer.toByteArray();
    }
}
