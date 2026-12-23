package dev.raul.oskar.learning.java.language25;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.io.IOException;
import java.io.StringWriter;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.spi.ToolProvider;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class Language25Test {

    /** Los ejemplos que se corren con el source launcher, relativos al módulo. */
    private static final Path EXAMPLES = Path.of("examples");

    static String run(Path dir, String... command) throws IOException, InterruptedException {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        var cmd = new java.util.ArrayList<String>();
        cmd.add(java);
        cmd.addAll(List.of(command));
        Process p = new ProcessBuilder(cmd).directory(dir.toFile()).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertThat(p.waitFor(60, TimeUnit.SECONDS)).isTrue();
        return out;
    }

    static String compile(String className, String source, String... options) {
        JavaFileObject file = new SimpleJavaFileObject(URI.create("string:///" + className + ".java"), JavaFileObject.Kind.SOURCE) {
            @Override
            public CharSequence getCharContent(boolean ignoreEncodingErrors) {
                return source;
            }
        };
        var out = new StringWriter();
        var opts = new java.util.ArrayList<>(List.of(options));
        opts.addAll(List.of("-d", System.getProperty("java.io.tmpdir") + "/language25-test"));
        boolean ok = javax.tools.ToolProvider.getSystemJavaCompiler().getTask(out, null, null, opts, null, List.of(file)).call();
        return (ok ? "OK\n" : "ERROR\n") + out;
    }

    @Nested
    class UnnamedVariables {

        @Test
        void underscoreMarksWhatIsNotUsed() {
            assertThat(Unnamed.parseOrZero("12")).isEqualTo(12);
            assertThat(Unnamed.parseOrZero("doce")).isZero();
            assertThat(Unnamed.horizontalLength(new Unnamed.Line(new Unnamed.Point(1, 9), new Unnamed.Point(6, -3)))).isEqualTo(5);
            assertThat(Unnamed.keysByInitial(Map.of("CAF-1", 1, "CAF-2", 2, "TAZ-1", 3))).containsEntry('C', 2L).containsEntry('T', 1L);
            assertThat(Unnamed.countAll(List.of("a", "b", "c"))).isEqualTo(3);
        }

        @Test
        void anUnnamedVariableCannotBeRead() {
            assertThat(compile("Read", "class Read { int f() { int _ = 1; return _; } }")).startsWith("ERROR");
        }
    }

    @Nested
    class FlexibleConstructorBodies {

        @Test
        void validationRunsBeforeSuper() {
            assertThatIllegalArgumentException().isThrownBy(() -> new FlexibleConstructors.PricedProduct("cafe", "MXN"))
                    .withMessageContaining("SKU inválido");
        }

        @Test
        void aFieldAssignedBeforeSuperIsVisibleToTheParent() {
            assertThat(new FlexibleConstructors.PricedProduct("CAF-0001", "MXN").label()).isEqualTo("CAF-0001 (MXN)");
        }

        @Test
        void usingThisBeforeSuperIsStillForbidden() {
            String result = compile("Early", """
                    class Base { Base(int x) { } }
                    class Early extends Base {
                        int y = 1;
                        Early() { int z = this.y; super(z); }
                    }
                    """, "--release", "25");
            assertThat(result).startsWith("ERROR").contains("cannot reference this before supertype constructor has been called");
        }
    }

    @Nested
    class PrimitivePatternsInPreview {

        @Test
        void switchOnALongWithGuards() {
            assertThat(PrimitivePatterns.sizeClass(0)).isEqualTo("inválido");
            assertThat(PrimitivePatterns.sizeClass(500)).isEqualTo("sobre");
            assertThat(PrimitivePatterns.sizeClass(5_000)).isEqualTo("caja");
            assertThat(PrimitivePatterns.sizeClass(50_000)).isEqualTo("flete");
        }

        @Test
        void instanceofAsksWhetherAValueFits() {
            assertThat(PrimitivePatterns.fitsInByte(100)).isTrue();
            assertThat(PrimitivePatterns.fitsInByte(300)).isFalse();
            assertThat(PrimitivePatterns.flag(true)).isEqualTo("exprés");
        }

        @Test
        void withoutEnablePreviewItDoesNotCompile() {
            String result = compile("Prim", "class Prim { String f(long g) { return switch (g) { case long x -> \"x\"; }; } }",
                    "--release", "25");
            assertThat(result).startsWith("ERROR").contains("preview");
        }
    }

    @Nested
    class SourcesAndImports {

        @Test
        void aCompactSourceFileRunsWithoutClassOrStatic() throws Exception {
            assertThat(run(EXAMPLES, "Hello.java")).contains("Hola desde un archivo compacto: 24000");
        }

        @Test
        void theLauncherFindsOtherSourceFiles() throws Exception {
            assertThat(run(EXAMPLES.resolve("multifile"), "Shop.java")).contains("Precio de CAF-0001: 12000");
        }

        @Test
        void importModuleBringsEveryExportedPackage() {
            assertThat(ModuleImports.summary(List.of(java.time.LocalDate.of(2026, 12, 23)))).isEqualTo("WEDNESDAY");
        }

        @Test
        void twoModulesExportingTheSameNameMakeItAmbiguous() {
            String result = compile("Ambiguous", """
                    import module java.base;
                    import module java.desktop;
                    class Ambiguous { List names; }
                    """, "--release", "25");
            assertThat(result).startsWith("ERROR").contains("reference to List is ambiguous");
        }

        @Test
        void stringTemplatesWereRemoved() {
            String result = compile("Template", "class Template { String f(int n) { return STR.\"n = \\{n}\"; } }",
                    "--release", "25", "--enable-preview");
            assertThat(result).startsWith("ERROR"); // preview en 21 y 22, retirados en 23
        }

        @Test
        void markdownDocCommentsAreRenderedByJavadoc(@TempDir Path out) throws IOException {
            ToolProvider javadoc = ToolProvider.findFirst("javadoc").orElseThrow();
            int code = javadoc.run(System.out, System.err, "-quiet", "-d", out.toString(),
                    EXAMPLES.resolve("markdown/Cart.java").toString());
            assertThat(code).isZero();
            String html = Files.readString(out.resolve("Cart.html"));
            assertThat(html).contains("<strong>Markdown</strong>").contains("<code>totalCents()</code>");
        }
    }
}
