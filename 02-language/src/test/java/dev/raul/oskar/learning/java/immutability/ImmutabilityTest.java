package dev.raul.oskar.learning.java.immutability;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ImmutabilityTest {

    @Nested
    class FinalIsNotImmutable {

        @Test
        void theFakeChangesWhenTheCallerChangesItsList() {
            List<String> skus = new ArrayList<>(List.of("CAF-0001"));
            var fake = new FakeImmutable("ana", skus, new Date(0));
            skus.add("TAZ-0001");                          // el llamador sigue teniendo la lista
            assertThat(fake.skus()).containsExactly("CAF-0001", "TAZ-0001");
            fake.skus().clear();                           // y quien recibe el getter también
            assertThat(fake.skus()).isEmpty();
            fake.placedAt().setTime(86_400_000);           // Date es mutable
            assertThat(fake.placedAt().getTime()).isEqualTo(86_400_000);
        }

        @Test
        void theRealOrderCopiesOnTheWayIn() {
            List<String> skus = new ArrayList<>(List.of("CAF-0001"));
            var order = new Order("ana", skus, Instant.EPOCH);
            skus.add("TAZ-0001");
            assertThat(order.skus()).containsExactly("CAF-0001");
            assertThatThrownBy(() -> order.skus().add("X")).isInstanceOf(UnsupportedOperationException.class);
        }

        @Test
        void changesReturnANewOrder() {
            var order = new Order("ana", List.of("CAF-0001"), Instant.EPOCH);
            var bigger = order.withSku("TAZ-0001");
            assertThat(order.skus()).containsExactly("CAF-0001");
            assertThat(bigger.skus()).containsExactly("CAF-0001", "TAZ-0001");
        }

        @Test
        void theRecordValidatesWhatItAccepts() {
            assertThatIllegalArgumentException().isThrownBy(() -> new Order("ana", List.of(), Instant.EPOCH));
            assertThatNullPointerException().isThrownBy(() -> new Order("ana", Arrays.asList("A", null), Instant.EPOCH));
            assertThatNullPointerException().isThrownBy(() -> new Order(null, List.of("A"), Instant.EPOCH));
        }

        @Test
        void copyOfAnImmutableListDoesNotCopy() {
            List<String> immutable = List.of("CAF-0001");
            assertThat(List.copyOf(immutable)).isSameAs(immutable);       // ya es inmutable: misma instancia
            List<String> mutable = new ArrayList<>(immutable);
            assertThat(List.copyOf(mutable)).isNotSameAs(mutable);        // de una mutable sí copia
        }
    }

    @Nested
    class ViewsAndCopies {

        @Test
        void anUnmodifiableViewReflectsTheBackingList() {
            List<List<String>> pair = Views.viewAndBacking();
            List<String> view = pair.get(0);
            List<String> backing = pair.get(1);
            assertThatThrownBy(() -> view.add("X")).isInstanceOf(UnsupportedOperationException.class);
            backing.add("TAZ-0001");
            assertThat(view).containsExactly("CAF-0001", "TAZ-0001"); // "no modificable" no es "inmutable"
        }

        @Test
        void listOfAndCopyOfRejectNulls() {
            assertThatNullPointerException().isThrownBy(() -> List.of("A", null));
            assertThatNullPointerException().isThrownBy(() -> List.copyOf(Arrays.asList("A", null)));
            assertThatNullPointerException().isThrownBy(() -> List.of("A").contains(null)); // hasta contains(null)
        }

        @Test
        void streamToListAcceptsNullsButTheCollectorDoesNot() {
            List<String> withNull = Views.streamToList(Stream.of("A", null));
            assertThat(withNull).containsExactly("A", null);
            assertThatThrownBy(() -> withNull.add("B")).isInstanceOf(UnsupportedOperationException.class);
            assertThatNullPointerException().isThrownBy(() -> Views.collectUnmodifiable(Stream.of("A", null)));
        }
    }

    @Nested
    class ThisEscapeAndValueBased {

        @Test
        void leakingThisShowsAFinalFieldAsNull() {
            var bus = new ThisEscape.Bus();
            var leaked = new ThisEscape(bus, "ana");
            assertThat(leaked.customer()).isEqualTo("ana");                      // después, ya tiene valor...
            assertThat(bus.log()).containsExactly("registrada pantalla de null"); // ...pero el bus lo vio en null
            ThisEscape.createAndRegister(bus, "beto");
            assertThat(bus.log()).last().isEqualTo("registrada pantalla de beto");
        }

        @Test
        void identityOfValueBasedClassesIsAnAccident() {
            assertThat(ValueBased.sameLock(127, 127)).isTrue();   // el caché de Integer: el mismo objeto
            assertThat(ValueBased.sameLock(128, 128)).isFalse();  // fuera del caché: otro objeto
            assertThat(LocalDate.of(2026, 12, 23)).isEqualTo(LocalDate.parse("2026-12-23")); // compara con equals
            assertThat(Optional.empty()).isSameAs(Optional.empty()); // hoy compartido; no hay que contar con ello
        }

        @Test
        void theJvmFlagsSynchronizationOnValueBasedClasses(@TempDir Path dir) throws IOException, InterruptedException {
            Path source = dir.resolve("SyncOnInteger.java");
            Files.writeString(source, """
                    public class SyncOnInteger {
                        public static void main(String[] args) {
                            Integer lock = 42;
                            synchronized (lock) { System.out.println("dentro"); }
                        }
                    }
                    """);
            String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
            Process p = new ProcessBuilder(java, "-XX:+UnlockDiagnosticVMOptions", "-XX:DiagnoseSyncOnValueBasedClasses=2",
                    source.toString())
                    .redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            assertThat(p.waitFor(60, TimeUnit.SECONDS)).isTrue();
            // javac, al compilar: la categoría es [synchronization] con JDK 21 y [identity] con JDK 25
            assertThat(out).contains("attempt to synchronize on an instance of a value-based class");
            assertThat(out).contains("Synchronizing on object").contains("klass java.lang.Integer"); // la JVM, al correr
            assertThat(ValueBased.lockedIncrement(42, new int[1])).isEqualTo(1);
        }
    }
}
