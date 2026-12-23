package dev.raul.oskar.learning.java.agents;

import java.lang.instrument.ClassFileTransformer;
import java.security.ProtectionDomain;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * El {@code ClassFileTransformer} del agente: la JVM le pasa los bytes de cada clase que carga (o que se retransforma)
 * y él devuelve los bytes que se usarán. Aquí, para las clases de un paquete, inserta {@code Calls.hit(...)} al
 * principio de cada método. Devolver {@code null} significa "no la toco".
 */
public final class CountingTransformer implements ClassFileTransformer {

    private final String packagePrefix;

    public CountingTransformer(String packageName) {
        this.packagePrefix = packageName.replace('.', '/') + "/";
    }

    @Override
    public byte[] transform(ClassLoader loader, String className, Class<?> redefined, ProtectionDomain domain,
                            byte[] bytes) {
        if (className == null || !className.startsWith(packagePrefix)) {
            return null;
        }
        ClassReader reader = new ClassReader(bytes);
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        String simple = className.substring(className.lastIndexOf('/') + 1);
        reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
                MethodVisitor mv = super.visitMethod(access, name, desc, signature, exceptions);
                if (name.startsWith("<")) {
                    return mv;
                }
                return new MethodVisitor(Opcodes.ASM9, mv) {
                    @Override
                    public void visitCode() {
                        super.visitCode();
                        visitLdcInsn(simple + "." + name);
                        visitMethodInsn(Opcodes.INVOKESTATIC, "dev/raul/oskar/learning/java/agents/Calls", "hit",
                                "(Ljava/lang/String;)V", false);
                    }
                };
            }
        }, 0);
        return writer.toByteArray();
    }
}
