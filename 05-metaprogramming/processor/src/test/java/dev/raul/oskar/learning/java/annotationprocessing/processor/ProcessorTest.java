package dev.raul.oskar.learning.java.annotationprocessing.processor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.FilerException;
import javax.annotation.processing.ProcessingEnvironment;
import javax.annotation.processing.RoundEnvironment;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.MirroredTypeException;
import javax.tools.Diagnostic;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ProcessorTest {

    private static final String IMPORT = "import " + GenerateBuilder.class.getPackageName() + ".*;\n";

    private static MemoryCompilation build(String className, String code, String... options) {
        return MemoryCompilation.compile(Map.of(className, IMPORT + code), List.of(new BuilderProcessor()), options);
    }

    private static MemoryCompilation provide(String code) {
        return MemoryCompilation.compile(Map.of("Shop", IMPORT + code), List.of(new ServiceProcessor()));
    }

    /** Un procesador que mira cualquier anotación y hace lo que le pasen en cada ronda. */
    private static final class Probe extends AbstractProcessor {
        private final BiConsumer<ProcessingEnvironment, RoundEnvironment> action;

        Probe(BiConsumer<ProcessingEnvironment, RoundEnvironment> action) {
            this.action = action;
        }

        @Override
        public Set<String> getSupportedAnnotationTypes() {
            return Set.of("*");
        }

        @Override
        public SourceVersion getSupportedSourceVersion() {
            return SourceVersion.latestSupported();
        }

        @Override
        public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment round) {
            action.accept(processingEnv, round);
            return false; // no reclama nada: los demás procesadores siguen viendo sus anotaciones
        }
    }

    private static void createSource(ProcessingEnvironment env, String name, String code) {
        try (Writer out = env.getFiler().createSourceFile(name).openWriter()) {
            out.write(code);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Nested
    class Builders {

        @Test
        void aRecordGetsABuilderThatCompilesWithIt() throws Exception {
            MemoryCompilation ok = MemoryCompilation.compile(
                    Map.of("shop.Product", "package shop;\n" + IMPORT + "@GenerateBuilder public record Product(String sku, long cents) {}"),
                    List.of(new BuilderProcessor()));
            assertThat(ok.success()).isTrue();
            assertThat(ok.outputs()).containsOnlyKeys("shop/Product.class", "shop/ProductBuilder.class", "shop/ProductBuilder.java");

            Class<?> type = ok.load("shop.ProductBuilder");
            Object builder = type.getConstructor().newInstance();
            type.getMethod("sku", String.class).invoke(builder, "CAF-0001");
            assertThatThrownBy(() -> type.getMethod("build").invoke(builder)).isInstanceOf(InvocationTargetException.class)
                    .cause().isInstanceOf(IllegalStateException.class).hasMessage("Faltan: [cents]"); // un long no es 0 en silencio
            type.getMethod("cents", long.class).invoke(builder, 12_000L);
            assertThat(type.getMethod("build").invoke(builder)).hasToString("Product[sku=CAF-0001, cents=12000]");
        }

        @Test
        void optionalAndListComponentsStartEmpty() {
            String code = build("Cart", "@GenerateBuilder record Cart(java.util.List<String> skus, java.util.Optional<String> coupon) {}")
                    .text("CartBuilder.java");
            assertThat(code).contains("skus = java.util.List.of();", "coupon = java.util.Optional.empty();")
                    .contains("LinkedHashSet<>(java.util.List.of())"); // nada obligatorio
        }

        @Test
        void optionsArriveWithDashA() {
            assertThat(build("Cart", "@GenerateBuilder record Cart(int items) {}", "-Ashop.builder.suffix=Maker").outputs())
                    .containsKey("CartMaker.class");
        }

        @Test
        void withoutTheProcessorTheBuilderDoesNotExist() {
            String code = "@GenerateBuilder record Cart(int items) { static Object b() { return new CartBuilder(); } }";
            assertThat(build("Cart", code).success()).isTrue(); // el fuente puede usar lo que todavía no existe
            assertThat(build("Cart", code, "-proc:none").errors()).anyMatch(e -> e.contains("CartBuilder"));
        }
    }

    @Nested
    class Errors {

        @Test
        void aClassIsRejectedOnItsOwnLine() {
            MemoryCompilation result = build("Cart", "\n@GenerateBuilder class Cart {}");
            assertThat(result.success()).isFalse();
            assertThat(result.diagnostics()).singleElement().satisfies(d -> {
                assertThat(d.getKind()).isEqualTo(Diagnostic.Kind.ERROR);
                assertThat(d.getLineNumber()).isEqualTo(3); // el elemento que recibió printMessage
                assertThat(d.getMessage(null)).isEqualTo("@GenerateBuilder solo se puede usar en un record");
            });
        }

        @Test
        void everyProblemIsReportedInOneCompilation() {
            assertThat(build("Shop", """
                    class Shop {
                        @GenerateBuilder private record Hidden(int a) {}
                        @GenerateBuilder record Box<T>(T value) {}
                        @GenerateBuilder enum Color { RED }
                    }
                    """).errors()).hasSize(3);
        }

        @Test
        void aProviderMustImplementItsServiceAndBeInstantiable() {
            assertThat(provide("@Provides(Runnable.class) public class Shop {}").errors())
                    .containsExactly("Shop no implementa java.lang.Runnable");
            assertThat(provide("@Provides(Runnable.class) public abstract class Shop implements Runnable {}").errors())
                    .singleElement().asString().contains("necesita ser concreta");
            assertThat(provide("@Provides(int.class) public class Shop {}").errors())
                    .containsExactly("@Provides necesita una interfaz o clase");
        }

        @Test
        void anExceptionInAProcessorBreaksTheCompiler() {
            Probe broken = new Probe((env, round) -> {
                throw new IllegalStateException("bug");
            });
            assertThatThrownBy(() -> MemoryCompilation.compile(Map.of("A", "class A {}"), List.of(broken)))
                    .isInstanceOf(RuntimeException.class).hasRootCauseMessage("bug"); // sin archivo ni línea: por eso Messager
        }
    }

    @Nested
    class Rounds {

        @Test
        void generatedSourcesGoThroughAnotherRound() {
            List<String> rounds = new ArrayList<>();
            Probe trace = new Probe((env, round) -> rounds.add(
                    round.getRootElements().stream().map(Element::toString).toList() + (round.processingOver() ? " fin" : "")));
            MemoryCompilation.compile(Map.of("Cart", IMPORT + "@GenerateBuilder record Cart(int items) {}"),
                    List.of(trace, new BuilderProcessor()));
            assertThat(rounds).containsExactly("[Cart]", "[CartBuilder]", "[] fin");
        }

        @Test
        void aSourceCreatedInTheLastRoundIsNotProcessed() {
            Probe late = new Probe((env, round) -> {
                if (round.processingOver()) {
                    createSource(env, "Late", "class Late {}");
                }
            });
            MemoryCompilation result = MemoryCompilation.compile(Map.of("A", "class A {}"), List.of(late));
            assertThat(result.outputs()).containsKey("Late.class"); // se compila, pero ningún procesador la ve
            assertThat(result.diagnostics()).singleElement().satisfies(d -> {
                assertThat(d.getKind()).isEqualTo(Diagnostic.Kind.WARNING);
                assertThat(d.getMessage(null)).contains("Late", "last round");
            });
        }

        @Test
        void theFilerOnlyCreatesNewTypes() {
            List<Throwable> failures = new ArrayList<>();
            Probe intruder = new Probe((env, round) -> {
                if (!round.processingOver()) {
                    for (String name : List.of("A", "B", "B")) { // A ya existe; B, la segunda vez
                        try {
                            createSource(env, name, "class " + name + " {}");
                        } catch (UncheckedIOException e) {
                            failures.add(e.getCause());
                        }
                    }
                }
            });
            MemoryCompilation.compile(Map.of("A", "class A {}"), List.of(intruder));
            // dos en la primera ronda; en la segunda (por B), las tres
            assertThat(failures).hasSizeGreaterThanOrEqualTo(2).allMatch(FilerException.class::isInstance);
        }
    }

    @Nested
    class Services {

        @Test
        void oneSortedFilePerServiceWithBinaryNames() {
            MemoryCompilation result = provide("""
                    public class Shop {
                        public interface Rule {}
                        @Provides(Rule.class) public static class Zeta implements Rule {}
                        @Provides(Rule.class) public static class Alfa implements Rule {}
                    }
                    """);
            assertThat(result.errors()).isEmpty();
            assertThat(result.text("META-INF/services/Shop$Rule")).isEqualTo("Shop$Alfa\nShop$Zeta\n");
        }

        @Test
        void aClassValueCannotBeReadAsAClass() {
            List<String> seen = new ArrayList<>();
            Probe naive = new Probe((env, round) -> {
                for (Element e : round.getElementsAnnotatedWith(Provides.class)) {
                    try {
                        e.getAnnotation(Provides.class).value();
                    } catch (MirroredTypeException ex) {
                        seen.add(ex.getTypeMirror().toString()); // el tipo, sin cargar la clase
                    }
                }
            });
            MemoryCompilation.compile(Map.of("Shop", IMPORT + "@Provides(Runnable.class) class Shop {}"), List.of(naive));
            assertThat(seen).containsExactly("java.lang.Runnable");
        }

        @Test
        void bothProcessorsAreRegisteredForJavacAndForGradle() throws IOException {
            List<String> javac = lines("META-INF/services/javax.annotation.processing.Processor");
            assertThat(javac).containsExactly(BuilderProcessor.class.getName(), ServiceProcessor.class.getName());
            assertThat(lines("META-INF/gradle/incremental.annotation.processors"))
                    .containsExactly(javac.get(0) + ",isolating", javac.get(1) + ",aggregating");
        }

        private List<String> lines(String resource) throws IOException {
            try (InputStream in = BuilderProcessor.class.getClassLoader().getResourceAsStream(resource)) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
            }
        }
    }
}
