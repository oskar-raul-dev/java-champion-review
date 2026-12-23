package dev.raul.oskar.learning.java.apis25;

import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.MethodModel;
import java.lang.constant.ClassDesc;
import java.lang.constant.ConstantDescs;
import java.lang.constant.MethodTypeDesc;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.AccessFlag;
import java.util.List;

/**
 * ClassFile API [24] (JEP 484): leer, generar y transformar {@code .class} con el JDK, sin ASM. ASM tiene que salir una
 * versión nueva cada vez que cambia el formato; esta API viene con cada JDK y siempre entiende su propio bytecode. La
 * lección {@code bytecode} hace lo mismo con ASM en 21.
 */
public final class ClassFiles {

    private ClassFiles() {
    }

    /** Genera una clase {@code PriceTable} con un método estático {@code price(String)} que devuelve una constante. */
    public static byte[] generatePriceTable(long cents) {
        ClassDesc self = ClassDesc.of("dev.raul.oskar.learning.java.apis25.PriceTable");
        return ClassFile.of().build(self, cb -> cb
                .withFlags(AccessFlag.PUBLIC, AccessFlag.FINAL)
                .withMethodBody("price", MethodTypeDesc.of(ConstantDescs.CD_long, ConstantDescs.CD_String),
                        ClassFile.ACC_PUBLIC | ClassFile.ACC_STATIC,
                        code -> code.ldc(cents).lreturn()));
    }

    /**
     * Define la clase generada como clase <em>oculta</em> [15] en este mismo paquete y llama a su método. Una clase
     * oculta no tiene nombre visible para otros loaders y se puede definir varias veces; con {@code defineClass}, la
     * segunda definición del mismo nombre fallaría con {@code LinkageError}.
     */
    public static long callGenerated(long cents) throws Exception {
        Class<?> generated = MethodHandles.lookup().defineHiddenClass(generatePriceTable(cents), true).lookupClass();
        return (long) generated.getMethod("price", String.class).invoke(null, "CAF-0001");
    }

    /** Lee un {@code .class} y devuelve "nombre descriptor" de cada método. */
    public static List<String> methodsOf(byte[] classBytes) {
        ClassModel model = ClassFile.of().parse(classBytes);
        return model.methods().stream()
                .map(MethodModel.class::cast)
                .map(m -> m.methodName().stringValue() + " " + m.methodType().stringValue())
                .toList();
    }
}
