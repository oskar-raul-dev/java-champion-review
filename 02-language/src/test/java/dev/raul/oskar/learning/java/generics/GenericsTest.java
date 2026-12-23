package dev.raul.oskar.learning.java.generics;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.StringWriter;
import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class GenericsTest {

    /** javac en memoria: "" si compila, los diagnósticos si no (con -Xlint:unchecked para ver los avisos). */
    static String compile(String className, String source) {
        JavaFileObject file = new SimpleJavaFileObject(URI.create("string:///" + className + ".java"), JavaFileObject.Kind.SOURCE) {
            @Override
            public CharSequence getCharContent(boolean ignoreEncodingErrors) {
                return source;
            }
        };
        StringWriter out = new StringWriter();
        boolean ok = ToolProvider.getSystemJavaCompiler().getTask(out, null, null,
                List.of("-Xlint:unchecked", "-d", System.getProperty("java.io.tmpdir") + "/generics-test"), null, List.of(file)).call();
        return (ok ? "OK\n" : "ERROR\n") + out;
    }

    @Nested
    class ErasureAndSignatures {

        @Test
        void theTypeArgumentsAreGoneAtRuntime() {
            assertThat(Erasure.sameRuntimeClass(new ArrayList<>(), new ArrayList<>())).isTrue();
        }

        @Test
        void butSignaturesSurviveForReflection() throws NoSuchFieldException {
            assertThat(Erasure.genericTypeOfField())
                    .isEqualTo("java.util.Map<java.lang.String, java.util.List<java.lang.Integer>>");
        }

        @Test
        void javacAddsABridgeMethod() {
            assertThat(Erasure.compareMethods()).containsExactly("compare(String)", "puente compare(Object)");
        }

        @Test
        void youCannotOverloadOnTypeArguments() {
            String result = compile("Overload", """
                    import java.util.List;
                    class Overload {
                        void f(List<String> a) {}
                        void f(List<Integer> b) {}
                    }
                    """);
            assertThat(result).startsWith("ERROR").contains("name clash").contains("same erasure");
        }
    }

    @Nested
    class VarianceAndPecs {

        @Test
        void arraysAreCovariantAndFailAtRuntime() {
            assertThatThrownBy(Variance::storeIntegerInStringArray).isInstanceOf(ArrayStoreException.class);
        }

        @Test
        void genericsAreInvariantAndFailAtCompileTime() {
            String result = compile("Invariant", """
                    import java.util.*;
                    class Invariant {
                        void f() { List<Object> objects = new ArrayList<String>(); }
                    }
                    """);
            assertThat(result).startsWith("ERROR").contains("incompatible types");
        }

        @Test
        void producerExtendsConsumerSuper() {
            assertThat(Variance.sum(List.of(1, 2.5, new BigDecimal("0.5")))).isEqualTo(4.0); // cualquier Number
            List<Number> numbers = new ArrayList<>();
            List<Object> objects = new ArrayList<>();
            Variance.addDefaults(numbers);  // List<Number> consume Integer
            Variance.addDefaults(objects);  // y List<Object> también
            assertThat(numbers).containsExactly(1, 10);
            Variance.<Integer>copy(objects, List.of(7)); // de un productor de Integer a un consumidor de Object
            assertThat(objects).containsExactly(1, 10, 7);
        }

        @Test
        void wildcardCaptureLetsAHelperWriteToAListOfUnknown() {
            List<String> skus = new ArrayList<>(List.of("A", "B", "C"));
            Variance.swap(skus, 0, 2);
            assertThat(skus).containsExactly("C", "B", "A");
            assertThat(Variance.readAll(skus)).hasSize(3);
            String result = compile("Capture", """
                    import java.util.List;
                    class Capture { void f(List<?> l) { l.set(0, l.get(1)); } }
                    """);
            assertThat(result).startsWith("ERROR").contains("CAP#1").contains("capture of ?"); // sin el método auxiliar no compila
        }
    }

    @Nested
    class PollutionAndTokens {

        @Test
        void heapPollutionExplodesFarFromTheCulprit() {
            List<String> polluted = HeapPollution.pollute(); // aquí no pasa nada...
            assertThat(polluted).hasSize(2);
            assertThatThrownBy(() -> {
                String sku = polluted.get(1); // ...y aquí explota, donde se lee como String
                assertThat(sku).isNotNull();
            }).isInstanceOf(ClassCastException.class);
        }

        @Test
        void anUnsafeVarargsMethodLeaksAnObjectArray() {
            assertThatThrownBy(HeapPollution::pairOfStrings)
                    .isInstanceOf(ClassCastException.class)
                    .hasMessageContaining("[Ljava.lang.Object;");
            assertThat(HeapPollution.listOf("A", "B")).containsExactly("A", "B"); // el seguro solo lee el arreglo
        }

        @Test
        void javacWarnsAboutPossibleHeapPollution() {
            String result = compile("Varargs", """
                    class Varargs { static <T> T[] f(T... a) { return a; } }
                    """);
            assertThat(result).startsWith("OK").contains("Possible heap pollution");
        }

        @Test
        void aTypedHeterogeneousContainer() {
            var settings = new TypeTokens.Settings();
            settings.put(Integer.class, 50_000);
            settings.put(String.class, "MXN");
            int freeShippingOver = settings.get(Integer.class); // sin cast en el código de usuario
            assertThat(freeShippingOver).isEqualTo(50_000);
            assertThat(settings.get(String.class)).isEqualTo("MXN");
            assertThat(settings.get(LocalDate.class)).isNull();
        }

        @Test
        void superTypeTokensRememberTheFullType() {
            var ref = new TypeTokens.TypeRef<Map<String, List<Long>>>() { };
            assertThat(ref.type().getTypeName()).isEqualTo("java.util.Map<java.lang.String, java.util.List<java.lang.Long>>");
            assertThatIllegalStateException().isThrownBy(() -> new RawRef());
        }

        @Test
        void aTokenCreatesTheArrayThatNewTCannot() {
            String[] array = TypeTokens.newArray(String.class, 3);
            assertThat(array).hasSize(3);
            assertThat(array.getClass()).isEqualTo(String[].class);
        }
    }

    /** Una "referencia" sin tipo: el constructor la rechaza. */
    @SuppressWarnings("rawtypes")
    static final class RawRef extends TypeTokens.TypeRef {
    }

    @Nested
    class BoundsAndInference {

        @Test
        void superBoundAcceptsTypesComparableToASupertype() {
            List<LocalDate> dates = List.of(LocalDate.of(2026, 12, 23), LocalDate.of(2027, 1, 6), LocalDate.of(2026, 1, 1));
            assertThat(Bounds.max(dates)).isEqualTo(LocalDate.of(2027, 1, 6));
            String naive = compile("Naive", """
                    import java.util.*; import java.time.LocalDate;
                    class Naive {
                        static <T extends Comparable<T>> T max(Collection<T> c) { return c.iterator().next(); }
                        LocalDate f(List<LocalDate> d) { return max(d); }
                    }
                    """);
            assertThat(naive).startsWith("ERROR"); // LocalDate es Comparable<ChronoLocalDate>, no Comparable<LocalDate>
        }

        @Test
        void aRecursiveBoundKeepsTheConcreteBuilderType() {
            String email = new Bounds.EmailBuilder().to("ana@example.com").text("hola").subject("Pedido").build();
            assertThat(email).isEqualTo("Para: ana@example.com | Pedido | hola"); // subject() tras text(): sin cast
        }

        @Test
        void diamondWithAnonymousClassesSinceNine() {
            java.util.Comparator<String> byLength = new java.util.Comparator<>() { // diamante con anónima [9]
                @Override
                public int compare(String a, String b) {
                    return Integer.compare(a.length(), b.length());
                }
            };
            var skus = new ArrayList<>(List.of("TAZ-0001-XL", "CAF-1")); // var [10] infiere ArrayList<String>
            skus.sort(byLength);
            assertThat(skus).containsExactly("CAF-1", "TAZ-0001-XL");
        }
    }
}
