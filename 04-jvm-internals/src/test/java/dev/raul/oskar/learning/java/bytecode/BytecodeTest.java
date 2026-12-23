package dev.raul.oskar.learning.java.bytecode;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.InputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.spi.ToolProvider;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class BytecodeTest {

    static byte[] bytesOf(Class<?> type) throws Exception {
        String resource = type.getName().substring(type.getPackageName().length() + 1) + ".class";
        try (InputStream in = type.getResourceAsStream(resource)) {
            return in.readAllBytes();
        }
    }

    /** javap en el mismo proceso: lo que se vería con {@code javap -c -v -p}. */
    static String javap(Class<?> type) {
        StringWriter out = new StringWriter();
        int status = ToolProvider.findFirst("javap").orElseThrow().run(new PrintWriter(out), new PrintWriter(out),
                "-c", "-v", "-p", "-cp", System.getProperty("java.class.path"), type.getName());
        assertThat(status).isZero();
        return out.toString();
    }

    /** Las líneas de código de un método en la salida de javap. */
    static String method(String javap, String signature) {
        int start = javap.indexOf(signature);
        int end = javap.indexOf("\n\n", start);
        return javap.substring(start, end < 0 ? javap.length() : end);
    }

    /** Un classloader de un solo uso para definir bytes generados. */
    static final class OneShot extends ClassLoader {
        OneShot() {
            super(BytecodeTest.class.getClassLoader());
        }

        Class<?> define(String name, byte[] bytes) {
            return defineClass(name, bytes, 0, bytes.length);
        }
    }

    @Nested
    class TheClassFile {

        @Test
        void aHandWrittenReaderFollowsTheFormat() throws Exception {
            ClassFileReader.ClassInfo info = ClassFileReader.read(bytesOf(Samples.class));
            assertThat(info.magic()).isEqualTo(0xCAFEBABE);
            assertThat(info.major()).isEqualTo(65);                   // release 21
            assertThat(info.thisClass()).isEqualTo("dev/raul/oskar/learning/java/bytecode/Samples");
            assertThat(info.superClass()).isEqualTo("java/lang/Object");
            assertThat(info.fields()).containsExactly("stockI");      // nombre + descriptor
            assertThat(info.methods()).contains("add(II)I", "lambda$lazy$0(Ljava/lang/String;)Ljava/lang/String;");
            assertThat(info.attributes()).contains("NestMembers", "BootstrapMethods", "InnerClasses");
        }

        @Test
        void theConstantPoolMatchesJavap() throws Exception {
            ClassFileReader.ClassInfo info = ClassFileReader.read(bytesOf(Samples.class));
            String javap = javap(Samples.class);
            assertThat(javap).contains("major version: 65");
            int last = info.constantPoolCount() - 1;
            assertThat(javap).containsPattern("#" + last + " = ");    // la última entrada que leímos existe en javap
            assertThat(info.constantsByKind()).containsKeys("Utf8", "Methodref", "InvokeDynamic", "MethodHandle");
        }
    }

    @Nested
    class WhatJavacEmits {

        private final String javap = javap(Samples.class);

        @Test
        void aStackMachine() {
            assertThat(method(javap, "public static int add(int, int);"))
                    .contains("iload_0", "iload_1", "iadd", "ireturn")
                    .contains("stack=2, locals=2");
        }

        @Test
        void theFourClassicInvokes() {
            assertThat(method(javap, "public int calls(java.util.List<java.lang.String>);"))
                    .contains("invokestatic", "invokevirtual", "invokeinterface", "invokespecial");
        }

        @Test
        void stringConcatenationAndLambdasUseInvokedynamic() {
            assertThat(method(javap, "public static java.lang.String label(java.lang.String, int);"))
                    .contains("invokedynamic").contains("makeConcatWithConstants"); // nada de StringBuilder desde Java 9
            assertThat(method(javap, "public static java.util.function.Supplier<java.lang.String> lazy(java.lang.String);"))
                    .contains("invokedynamic").contains("get:");
            assertThat(javap).contains("java/lang/invoke/LambdaMetafactory.metafactory")
                    .contains("java/lang/invoke/StringConcatFactory.makeConcatWithConstants");
        }

        @Test
        void branchesNeedAStackMapTable() {
            assertThat(method(javap, "public static java.lang.String kind(int);")).contains("StackMapTable");
            assertThat(method(javap, "public static int add(int, int);")).doesNotContain("StackMapTable");
        }

        @Test
        void nestmatesRemovedTheSyntheticAccessors() throws Exception {
            assertThat(Arrays.stream(Samples.class.getDeclaredMethods()).map(Method::getName))
                    .noneMatch(n -> n.startsWith("access$"));                    // antes de Java 11 había access$000
            assertThat(Samples.Inner.class.getNestHost()).isEqualTo(Samples.class);
            assertThat(javap(Samples.Inner.class)).contains("NestHost: class dev/raul/oskar/learning/java/bytecode/Samples")
                    .contains("getfield      #").contains("Field dev/raul/oskar/learning/java/bytecode/Samples.stock:I");
        }
    }

    @Nested
    class Asm {

        @Test
        void aClassWrittenInstructionByInstruction() throws Exception {
            Class<?> calculator = new OneShot().define("tienda.Calculator", Generated.calculator(true));
            assertThat(calculator.getMethod("add", int.class, int.class).invoke(null, 40, 2)).isEqualTo(42);
        }

        @Test
        void theVerifierRejectsBadBytecode() {
            byte[] broken = Generated.broken();
            assertThatThrownBy(() -> new OneShot().define("tienda.Broken", broken).getMethod("bad", int.class).invoke(null, 1))
                    .isInstanceOf(VerifyError.class).hasMessageContaining("Operand stack underflow");
        }

        @Test
        void aTransformationInsertsCodeIntoExistingMethods() throws Exception {
            byte[] transformed = Generated.countCalls(bytesOf(Samples.class));
            // una clase oculta para no chocar con la Samples ya cargada
            Class<?> copy = MethodHandles.lookup().defineHiddenClass(transformed, true).lookupClass();
            Counter.HITS.clear();
            copy.getMethod("add", int.class, int.class).invoke(null, 1, 2);
            copy.getMethod("kind", int.class).invoke(null, 20);
            copy.getMethod("kind", int.class).invoke(null, 1);
            assertThat(Counter.HITS).containsEntry("add", 1).containsEntry("kind", 2);
            assertThat(List.copyOf(Counter.HITS.keySet())).doesNotContain("<init>");
        }
    }
}
