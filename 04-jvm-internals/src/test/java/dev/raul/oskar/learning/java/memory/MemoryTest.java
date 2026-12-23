package dev.raul.oskar.learning.java.memory;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/**
 * Tamaños, áreas, referencias y fugas de la lección {@code memory}, con pruebas. Los tamaños suponen una JVM de 64
 * bits con compressed oops y compressed class pointers (lo normal con menos de 32 GB de heap).
 */
@Timeout(120)
class MemoryTest {

    @Nested
    class Sizes {

        @Test
        void headerIsTwelveBytesAndObjectsAreAlignedToEight() {
            assertThat(ObjectSizes.shallowSize(ObjectSizes.Empty.class)).isEqualTo(16);
            assertThat(ObjectSizes.shallowSize(ObjectSizes.OneByte.class)).isEqualTo(16); // el byte cabe en el hueco
        }

        @Test
        void fieldsAreLaidOutWithoutWaste() {
            // 12 de encabezado + 4 de la referencia (en el hueco) + 8 del long = 24
            assertThat(ObjectSizes.shallowSize(ObjectSizes.Price.class)).isEqualTo(24);
            assertThat(ObjectSizes.layout(new ObjectSizes.Price())).contains("(object header: mark)", "long", "java.lang.String");
        }

        @Test
        void boxedNumbersCostFourTimesTheirValue() {
            assertThat(ObjectSizes.shallowSize(Integer.class)).isEqualTo(16); // 4 bytes de dato, 16 de objeto
            assertThat(ObjectSizes.shallowSize(Long.class)).isEqualTo(24);
            long[] sizes = ObjectSizes.boxedListVersusPrimitiveArray(1_000);
            assertThat(sizes[1]).isEqualTo(16 + 4_000);              // int[1000]: encabezado de arreglo + datos
            assertThat(sizes[0]).isGreaterThan(sizes[1] * 4);        // ArrayList<Integer>: arreglo de refs + 1 000 Integer
        }

        @Test
        void aRecordIsAnObjectLikeAnyOther() {
            record Money(long cents, String currency) { }
            assertThat(ObjectSizes.shallowSize(Money.class)).isEqualTo(24);
        }
    }

    @Nested
    class Areas {

        @Test
        void metaspaceAndSegmentedCodeCacheAreNotHeap() {
            List<MemoryAreas.Pool> pools = MemoryAreas.pools();
            assertThat(pools).contains(new MemoryAreas.Pool("Metaspace", false));
            assertThat(pools).anyMatch(p -> p.name().startsWith("CodeHeap ") && !p.heap()); // segmentada [9]
            assertThat(pools).anyMatch(MemoryAreas.Pool::heap);
            assertThat(MemoryAreas.poolNames()).noneMatch(n -> n.contains("Perm")); // PermGen se fue en 8
        }

        @Test
        void maxHeapAndCollectorsAreKnown() {
            assertThat(MemoryAreas.maxHeapBytes()).isPositive();
            assertThat(MemoryAreas.garbageCollectors()).isNotEmpty();
        }

        @Test
        void inFlightMemoryFollowsLittlesLaw() {
            // 500 peticiones/s × 0.2 s × 2 MB = 100 en vuelo × 2 MB = 200 MB: carga, no fuga
            assertThat(MemoryAreas.inFlightBytes(500, 0.2, 2 * 1024 * 1024)).isEqualTo(200L * 1024 * 1024);
        }

        @Test
        void heapOutOfMemoryInAChildJvmNamesTheArea() throws IOException, InterruptedException {
            String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
            Process process = new ProcessBuilder(java, "-Xmx32m", "-cp", System.getProperty("java.class.path"),
                    HeapHog.class.getName()).redirectErrorStream(true).start();
            assertThat(process.waitFor(60, TimeUnit.SECONDS)).isTrue();
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            assertThat(output).contains("OOM tras").contains("Java heap space");
        }
    }

    @Nested
    class ReferenceKinds {

        @Test
        void weakReferencesAreClearedWhenNothingElseHoldsTheObject() throws InterruptedException {
            assertThat(References.weakIsClearedWhenUnreachable()).isTrue();
            assertThat(References.weakSurvivesWhileStronglyReachable()).isTrue();
        }

        @Test
        void phantomReferencesOnlyTellYouTheObjectIsGone() throws InterruptedException {
            assertThat(References.phantomIsEnqueued()).isTrue();
        }

        @Test
        void cleanerReleasesOnCloseExactlyOnce() {
            AtomicBoolean released = new AtomicBoolean();
            try (var handle = new References.TempFileHandle(released)) {
                assertThat(handle).isNotNull();
                assertThat(released).isFalse();
            }
            assertThat(released).isTrue();
        }

        @Test
        void cleanerIsASafetyNetWhenSomeoneForgetsToClose() throws InterruptedException {
            AtomicBoolean released = new AtomicBoolean();
            new References.TempFileHandle(released); // nadie lo cierra
            for (int i = 0; i < 50 && !released.get(); i++) {
                System.gc();
                Thread.sleep(20);
            }
            assertThat(released).isTrue();
        }
    }

    @Nested
    class LeakCatalog {

        @AfterEach
        void clearStaticCache() {
            Leaks.StaticCache.clear();
        }

        @Test
        void aStaticMapNeverForgets() {
            for (int i = 0; i < 10_000; i++) {
                Leaks.StaticCache.remember("ORD-" + i);
            }
            System.gc();
            assertThat(Leaks.StaticCache.size()).isEqualTo(10_000); // ~10 MB retenidos por una raíz estática
        }

        @Test
        void aListenerThatIsNeverRemovedKeepsItsScreenAlive() throws InterruptedException {
            var bus = new Leaks.EventBus();
            WeakReference<Leaks.OrderScreen> leaked = new WeakReference<>(new Leaks.OrderScreen(bus));
            assertThat(References.clearedAfterGc(leaked, 10)).isFalse(); // el bus la retiene

            var screen = new Leaks.OrderScreen(bus);
            WeakReference<Leaks.OrderScreen> closed = new WeakReference<>(screen);
            screen.close(bus);
            screen = null;
            assertThat(References.clearedAfterGc(closed, 50)).isTrue();
            assertThat(bus.listenerCount()).isEqualTo(1); // la que nadie cerró
        }

        @Test
        void aRingBufferBoundsAnInfiniteStream() {
            var recent = new Leaks.RecentEvents(100);
            for (int i = 0; i < 1_000_000; i++) {
                recent.add("evento " + i);
            }
            assertThat(recent.size()).isEqualTo(100);
        }
    }
}
