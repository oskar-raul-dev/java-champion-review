package dev.raul.oskar.learning.java.codegen;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.raul.oskar.learning.java.codegen.RecordSpec.Field;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.tools.ToolProvider;
import jdk.jshell.JShell;
import jdk.jshell.Snippet;
import org.apache.velocity.exception.VelocityException;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class CodegenTest {

    private static final RecordSpec PRODUCT =
            new RecordSpec("shop", "Product", List.of(new Field("String", "sku"), new Field("long", "cents")));

    /** Generar texto: cuatro formas de llegar al mismo record. */
    @Nested
    class Sources {

        static Stream<Named<Function<RecordSpec, String>>> generators() {
            return Stream.of(Named.of("text block", SourceGenerators::textBlock),
                    Named.of("JavaPoet", SourceGenerators::javaPoet),
                    Named.of("FreeMarker", SourceGenerators::freeMarker),
                    Named.of("Velocity", spec -> SourceGenerators.velocity(spec, true)));
        }

        @ParameterizedTest
        @MethodSource("generators")
        void everyGeneratorCompilesToTheSameRecord(Function<RecordSpec, String> generator) throws Exception {
            Class<?> type = RuntimeCompiler.compile("shop.Product", generator.apply(PRODUCT));
            assertThat(type.isRecord()).isTrue();
            assertThat(type.getConstructor(String.class, long.class).newInstance("CAF-0001", 12_000L))
                    .hasToString("Product[sku=CAF-0001, cents=12000]");
        }

        @Test
        void javaPoetEscapesLiterals() throws Exception {
            assertThat(SourceGenerators.javaPoet(PRODUCT)).contains("\" \\\"→\\\" \"");
            Class<?> type = RuntimeCompiler.compile("shop.Product", SourceGenerators.javaPoet(PRODUCT));
            Object product = type.getConstructor(String.class, long.class).newInstance("CAF-0001", 1L);
            assertThat(type.getMethod("describe").invoke(product)).isEqualTo("Product \"→\" Product[sku=CAF-0001, cents=1]");
        }

        @Test
        void aMissingVariableIsAnErrorInFreeMarkerAndSilentInVelocity() {
            Map<String, Object> incomplete = Map.of("packageName", "shop", "fields", List.of());
            assertThatThrownBy(() -> SourceGenerators.freeMarker("record.ftl", incomplete)).hasMessageContaining("name");
            assertThat(SourceGenerators.velocity("codegen/record.vm", incomplete, false)).contains("public record ${name}(");
            assertThatThrownBy(() -> SourceGenerators.velocity("codegen/record.vm", incomplete, true))
                    .isInstanceOf(VelocityException.class);
        }

        @Test
        void namesFromOutsideAreValidatedBeforeTheyBecomeCode() {
            assertThatThrownBy(() -> new Field("String", "x) { static { System.exit(1); } } //"))
                    .hasMessageStartingWith("Nombre inválido");
            assertThatThrownBy(() -> new Field("long", "class")).hasMessage("Nombre inválido: class");
            assertThatThrownBy(() -> new Field("Runtime", "x")).hasMessage("Tipo no admitido: Runtime");
        }
    }

    /** Compilar en runtime: con la API de javac, con JShell y con un plugin enganchado. */
    @Nested
    class Compiling {

        @Test
        void errorsComeWithTheirLine() {
            assertThatThrownBy(() -> RuntimeCompiler.compile("Bad", "class Bad {\n    int x = \"uno\";\n}"))
                    .isInstanceOf(IllegalArgumentException.class).hasMessageStartingWith("línea 2: ");
        }

        @Test
        void eachCompilationIsADifferentClass() {
            String source = "public class A {}";
            assertThat(RuntimeCompiler.compile("A", source)).isNotEqualTo(RuntimeCompiler.compile("A", source));
        }

        @Test
        void jshellEvaluatesSnippets() {
            try (JShell shell = JShell.builder().executionEngine("local").build()) { // en esta JVM, sin otro proceso
                shell.eval("record Line(int quantity, long cents) { long total() { return quantity * cents; } }");
                assertThat(shell.eval("new Line(3, 12_000).total()").get(0).value()).isEqualTo("36000");
                assertThat(shell.eval("int x = \"uno\";").get(0).status()).isEqualTo(Snippet.Status.REJECTED);
            }
        }

        @Test
        void aJavacPluginSeesInsideTheMethods(@TempDir Path dir) throws Exception {
            // el plugin se registra como servicio en su processorpath
            Path services = Files.createDirectories(dir.resolve("plugin/META-INF/services"));
            Files.writeString(services.resolve("com.sun.source.util.Plugin"), MoneyPlugin.class.getName());
            Path source = Files.writeString(dir.resolve("Prices.java"), """
                    import java.math.BigDecimal;
                    class Prices {
                        BigDecimal ok = new BigDecimal("0.1");
                        BigDecimal wrong() { return new BigDecimal(0.1); }
                    }
                    """);
            String classes = Path.of(MoneyPlugin.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
            StringWriter out = new StringWriter();
            boolean ok = ToolProvider.getSystemJavaCompiler().getTask(out, null, null, List.of("-Xplugin:Money",
                    "-processorpath", dir.resolve("plugin") + java.io.File.pathSeparator + classes, "-d", dir.toString()), null,
                    ToolProvider.getSystemJavaCompiler().getStandardFileManager(null, null, null).getJavaFileObjects(source)).call();
            assertThat(ok).isFalse();
            assertThat(out.toString()).contains("Prices.java:4: ", "pierde centavos").doesNotContain("Prices.java:3");
        }
    }

    /** Emitir bytecode sin pasar por un fuente. */
    @Nested
    class Bytecode {

        @Test
        void byteBuddyImplementsAnInterface() {
            PriceRule rule = BytecodeRules.fixed(9_900);
            assertThat(rule.apply(12_000)).isEqualTo(9_900);
            assertThat(rule.getClass().getName()).contains("ByteBuddy");
            assertThat(BytecodeRules.fixed(1).getClass()).isNotEqualTo(rule.getClass()); // una clase por llamada: cachear
        }

        @Test
        void aSubclassCanInterceptAClassNotOnlyAnInterface() {
            List<String> calls = new ArrayList<>();
            Cart cart = BytecodeRules.recording(Cart.class, calls);
            cart.add(2);
            cart.add(3);
            assertThat(cart.total()).isEqualTo(5); // el método original sigue corriendo
            assertThat(cart.frozen()).isEqualTo("final");
            assertThat(calls).containsExactly("add", "add", "total"); // frozen() es final: no se puede redefinir
        }

        @Test
        void aFinalClassCannotBeSubclassed() {
            assertThatThrownBy(() -> BytecodeRules.recording(String.class, new ArrayList<>()))
                    .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("final");
        }
    }

    public static class Cart {
        private int items;

        public void add(int quantity) {
            items += quantity;
        }

        public int total() {
            return items;
        }

        public final String frozen() {
            return "final";
        }
    }
}
