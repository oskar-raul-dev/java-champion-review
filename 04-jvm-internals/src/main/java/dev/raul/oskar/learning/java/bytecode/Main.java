package dev.raul.oskar.learning.java.bytecode;

import java.io.InputStream;

/** Recorrido de la lección {@code bytecode}: el .class de {@link Samples} leído a mano. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        byte[] bytes;
        try (InputStream in = Samples.class.getResourceAsStream("Samples.class")) {
            bytes = in.readAllBytes();
        }
        ClassFileReader.ClassInfo info = ClassFileReader.read(bytes);
        System.out.printf("magic %X, versión %d.%d, %d entradas en el constant pool%n", info.magic(), info.major(),
                info.minor(), info.constantPoolCount() - 1);
        System.out.println("Métodos: " + info.methods());
        System.out.println("Míralo completo: javap -c -v -p -cp 04-jvm-internals/target/classes " + Samples.class.getName());
    }
}
