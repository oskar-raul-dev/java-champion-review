package dev.raul.oskar.learning.java.annotations;

import static org.assertj.core.api.Assertions.assertThat;

import dev.raul.oskar.learning.java.annotations.Markers.Audited;
import dev.raul.oskar.learning.java.annotations.Markers.ClassOnly;
import dev.raul.oskar.learning.java.annotations.Markers.Column;
import dev.raul.oskar.learning.java.annotations.Markers.Component;
import dev.raul.oskar.learning.java.annotations.Markers.NonEmpty;
import dev.raul.oskar.learning.java.annotations.Markers.Role;
import dev.raul.oskar.learning.java.annotations.Markers.Roles;
import dev.raul.oskar.learning.java.annotations.Markers.Service;
import dev.raul.oskar.learning.java.annotations.Markers.SourceOnly;
import dev.raul.oskar.learning.java.annotations.Validation.NotBlank;
import dev.raul.oskar.learning.java.annotations.Validation.Range;
import java.io.InputStream;
import java.lang.annotation.Annotation;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.AnnotatedParameterizedType;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class AnnotationsTest {

    @SourceOnly
    @ClassOnly
    @Audited("compras")
    static class Supplier {
        @Column(name = "razon_social", length = 120, nullable = false)
        String name;
        @Column(name = "rfc")
        String taxId;
    }

    static class LocalSupplier extends Supplier {
    }

    @Audited
    interface Auditable {
    }

    static class ImplementsAuditable implements Auditable {
    }

    @Role("admin")
    @Role("ventas")
    static class Backoffice {
    }

    @Role("solo")
    static class SingleRole {
    }

    @Service
    static class Checkout {
    }

    static class Types {
        List<@NonEmpty String> skus;
    }

    /** Una anotación compuesta para JUnit: {@code @Test} y {@code @Tag} en una sola. */
    @Test
    @Tag("rapida")
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    @interface QuickTest {
    }

    @Nested
    class RetentionAndElements {

        @Test
        void onlyRuntimeRetentionIsVisibleByReflection() throws Exception {
            assertThat(Supplier.class.getAnnotation(SourceOnly.class)).isNull(); // el compilador la tiró
            assertThat(Supplier.class.getAnnotation(ClassOnly.class)).isNull();  // está en el .class, pero invisible
            assertThat(Supplier.class.getAnnotation(Audited.class)).isNotNull();
            String bytes;
            try (InputStream in = Supplier.class.getResourceAsStream("AnnotationsTest$Supplier.class")) {
                bytes = new String(in.readAllBytes(), StandardCharsets.ISO_8859_1);
            }
            assertThat(bytes).contains("RuntimeInvisibleAnnotations", "ClassOnly")      // CLASS: en el bytecode
                    .contains("RuntimeVisibleAnnotations")
                    .doesNotContain("SourceOnly");                                        // SOURCE: ni rastro
        }

        @Test
        void elementsDefaultsAndAnnotationInstances() throws Exception {
            Column name = Supplier.class.getDeclaredField("name").getAnnotation(Column.class);
            Column taxId = Supplier.class.getDeclaredField("taxId").getAnnotation(Column.class);
            assertThat(name.name()).isEqualTo("razon_social");
            assertThat(name.length()).isEqualTo(120);
            assertThat(taxId.length()).isEqualTo(255);  // valor por defecto
            assertThat(taxId.nullable()).isTrue();
            assertThat(name.annotationType()).isEqualTo(Column.class);
            assertThat(Proxy.isProxyClass(name.getClass())).isTrue(); // la JVM implementa la interfaz con un proxy
            assertThat(name.toString()).contains("name=\"razon_social\"", "length=120");
        }
    }

    @Nested
    class InheritedAndRepeatable {

        @Test
        void inheritedWorksForSubclassesButNotForInterfaces() {
            assertThat(LocalSupplier.class.getAnnotation(Audited.class).value()).isEqualTo("compras");
            assertThat(LocalSupplier.class.getDeclaredAnnotation(Audited.class)).isNull(); // heredada, no declarada
            assertThat(ImplementsAuditable.class.getAnnotation(Audited.class)).isNull();   // de una interfaz: no
        }

        @Test
        void repeatedAnnotationsLiveInTheirContainer() {
            assertThat(Backoffice.class.getAnnotation(Role.class)).isNull(); // ¡con dos, no hay un @Role directo!
            assertThat(Backoffice.class.getAnnotation(Roles.class).value()).hasSize(2);
            assertThat(Arrays.stream(Backoffice.class.getAnnotationsByType(Role.class)).map(Role::value))
                    .containsExactly("admin", "ventas");                       // getAnnotationsByType mira en el contenedor
            assertThat(SingleRole.class.getAnnotation(Role.class).value()).isEqualTo("solo");
            assertThat(SingleRole.class.getAnnotationsByType(Role.class)).hasSize(1);
        }
    }

    @Nested
    class TypeAnnotationsAndRecords {

        @Test
        void typeAnnotationsAreReadFromAnnotatedTypes() throws Exception {
            Field skus = Types.class.getDeclaredField("skus");
            assertThat(skus.getAnnotations()).isEmpty(); // no anota el campo…
            var type = (AnnotatedParameterizedType) skus.getAnnotatedType();
            assertThat(type.getAnnotatedActualTypeArguments()[0].isAnnotationPresent(NonEmpty.class)).isTrue(); // …sino el String
        }

        @Test
        void recordComponentAnnotationsPropagateByTarget() throws Exception {
            record Row(@Column(name = "sku") String sku) {
            }
            // @Target incluye FIELD y RECORD_COMPONENT: el compilador la copia al componente y al campo, no al accesor
            assertThat(Row.class.getRecordComponents()[0].getAnnotation(Column.class)).isNotNull();
            assertThat(Row.class.getDeclaredField("sku").getAnnotation(Column.class)).isNotNull();
            assertThat(Row.class.getDeclaredMethod("sku").getAnnotation(Column.class)).isNull();
        }
    }

    @Nested
    class Frameworks {

        record Line(@NotBlank String sku, @Range(min = 1, max = 99) int quantity, @NotBlank(message = "sin cliente") String customer) {
        }

        @Test
        void aValidatorReadsTheConstraints() throws Exception {
            assertThat(Validation.validate(new Line("CAF-0001", 2, "ana"))).isEmpty();
            assertThat(Validation.validate(new Line(" ", 120, ""))).containsExactly(
                    "sku: no puede estar vacío", "quantity: fuera de [1, 99]", "customer: sin cliente");
        }

        @Test
        void metaAnnotationsComposeLikeSpringStereotypes() {
            assertThat(Checkout.class.getAnnotation(Component.class)).isNull(); // no está directo…
            boolean component = Arrays.stream(Checkout.class.getAnnotations())
                    .map(Annotation::annotationType)
                    .anyMatch(t -> t.isAnnotationPresent(Component.class));      // …sino en @Service
            assertThat(component).isTrue();
        }

        @QuickTest
        void aComposedAnnotationRunsAsATestWithItsTag() {
            assertThat(QuickTest.class.getAnnotation(Tag.class).value()).isEqualTo("rapida");
        }

        @Test
        void aWrongTargetIsACompileError() {
            String source = "import dev.raul.oskar.learning.java.annotations.Markers.Column;\n"
                    + "@Column(name = \"x\") class OnAClass {}";
            JavaFileObject file = new SimpleJavaFileObject(URI.create("string:///OnAClass.java"), JavaFileObject.Kind.SOURCE) {
                @Override
                public CharSequence getCharContent(boolean ignore) {
                    return source;
                }
            };
            DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
            var compiler = ToolProvider.getSystemJavaCompiler();
            List<String> options = new ArrayList<>(List.of("-proc:none", "-cp", System.getProperty("java.class.path"), "-d",
                    System.getProperty("java.io.tmpdir")));
            boolean ok = compiler.getTask(null, null, diagnostics, options, null, List.of(file)).call();
            assertThat(ok).isFalse();
            assertThat(diagnostics.getDiagnostics()).extracting(d -> d.getMessage(null))
                    .anyMatch(m -> m.contains("not applicable to this kind of declaration"));
        }
    }
}
