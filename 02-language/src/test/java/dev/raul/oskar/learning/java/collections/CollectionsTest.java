package dev.raul.oskar.learning.java.collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Cada trampa de la lección {@code collections}, demostrada con una prueba.
 */
class CollectionsTest {

    @Nested
    class HashMapMath {

        @Test
        void spreadMixesHighBitsIntoLowBits() {
            int h = "hola".hashCode();
            assertThat(HashMapInternals.spread("hola")).isEqualTo(h ^ (h >>> 16));
            assertThat(HashMapInternals.spread(null)).isZero(); // la llave null va al cubo 0
        }

        @Test
        void bucketIndexIsAMaskBecauseTheTableIsAPowerOfTwo() {
            int spread = HashMapInternals.spread("hola");
            assertThat(HashMapInternals.bucketIndex("hola", 16)).isEqualTo(Math.floorMod(spread, 16)).isEqualTo(12);
            assertThatThrownBy(() -> HashMapInternals.bucketIndex("hola", 10)).isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void tableSizeIsTheNextPowerOfTwo() {
            assertThat(HashMapInternals.tableSizeFor(1)).isEqualTo(1);
            assertThat(HashMapInternals.tableSizeFor(16)).isEqualTo(16);
            assertThat(HashMapInternals.tableSizeFor(17)).isEqualTo(32);
        }

        @Test
        void newHashMapWithExpectedSizeFallsShortBecauseOfTheLoadFactor() {
            // new HashMap<>(100) crea 128 cubos con umbral 96: el elemento 97 provoca un resize.
            assertThat(HashMapInternals.resizeThreshold(HashMapInternals.tableSizeFor(100))).isEqualTo(96);
            assertThat(HashMapInternals.tableSizeForExpected(100)).isEqualTo(256);
            assertThat(HashMapInternals.presized(100)).isEmpty();
        }

        @Test
        void collidingStringsShareOneHashCode() {
            List<String> keys = HashMapInternals.collidingStrings(10);
            assertThat(keys).hasSize(1024).doesNotHaveDuplicates();
            assertThat(keys.stream().map(String::hashCode).distinct()).hasSize(1);
        }

        @Test
        void treeifiedBucketsKeepComparableCollisionsFast() {
            // 20 000 llaves en el MISMO cubo: con listas sería O(n²); con el árbol de Java 8, O(n log n).
            assertTimeoutPreemptively(Duration.ofSeconds(2), () -> {
                Map<HashMapInternals.BadKey, Integer> map = new HashMap<>();
                for (int i = 0; i < 20_000; i++) {
                    map.put(new HashMapInternals.BadKey(i), i);
                }
                for (int i = 0; i < 20_000; i++) {
                    assertThat(map.get(new HashMapInternals.BadKey(i))).isEqualTo(i);
                }
            });
        }
    }

    @Nested
    class OtherMaps {

        @Test
        void lruEvictsTheLeastRecentlyUsed() {
            LruCache<String, Integer> lru = new LruCache<>(2);
            lru.put("a", 1);
            lru.put("b", 2);
            lru.get("a");           // a pasa al final
            lru.put("c", 3);        // sale b, el menos usado
            assertThat(lru.keySet()).containsExactly("a", "c");
        }

        @Test
        void lruNeedsAPositiveCapacity() {
            assertThatThrownBy(() -> new LruCache<String, Integer>(0)).isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void treeMapNavigatesPriceBands() {
            assertThat(ShopQueries.band(0)).isEqualTo("económico");
            assertThat(ShopQueries.band(49_999)).isEqualTo("económico");
            assertThat(ShopQueries.band(50_000)).isEqualTo("medio");
            assertThat(ShopQueries.band(5_000_000)).isEqualTo("lujo");
            assertThat(ShopQueries.PRICE_BANDS.headMap(200_000L)).containsOnlyKeys(0L, 50_000L);
            assertThat(ShopQueries.PRICE_BANDS.ceilingKey(50_001L)).isEqualTo(200_000L);
        }

        @Test
        void identityHashMapComparesWithDoubleEquals() {
            Map<String, Integer> identity = new IdentityHashMap<>();
            identity.put(new String("a"), 1);
            identity.put(new String("a"), 2);
            assertThat(identity).hasSize(2);
        }
    }

    @Nested
    class Queries {

        private final List<ShopQueries.Sale> sales = List.of(
                new ShopQueries.Sale("ELE-0001", "ELE", 5),
                new ShopQueries.Sale("HOG-0002", "HOG", 9),
                new ShopQueries.Sale("ELE-0001", "ELE", 7),
                new ShopQueries.Sale("ELE-0003", "ELE", 1),
                new ShopQueries.Sale("JUG-0004", "JUG", 9));

        @Test
        void mergeCountsInOneLookup() {
            assertThat(ShopQueries.unitsBySku(sales)).containsExactly(
                    Map.entry("ELE-0001", 12), Map.entry("ELE-0003", 1), Map.entry("HOG-0002", 9), Map.entry("JUG-0004", 9));
        }

        @Test
        void computeIfAbsentGroups() {
            assertThat(ShopQueries.skusByCategory(sales)).containsEntry("ELE", List.of("ELE-0001", "ELE-0003"))
                    .containsOnlyKeys("ELE", "HOG", "JUG");
        }

        @Test
        void topKWithAMinHeap() {
            var units = ShopQueries.unitsBySku(sales);
            assertThat(ShopQueries.topK(units, 3)).containsExactly("ELE-0001", "HOG-0002", "JUG-0004"); // empate por SKU
            assertThat(ShopQueries.topK(units, 10)).hasSize(4);
            assertThat(ShopQueries.topK(Map.of(), 3)).isEmpty();
        }
    }

    @Nested
    class Comparing {

        @Test
        void subtractionComparatorOverflows() {
            assertThat(Ordering.BY_SUBTRACTION.compare(Integer.MIN_VALUE, 1)).isPositive(); // ¡MIN_VALUE "mayor" que 1!
            assertThat(Ordering.BY_COMPARE.compare(Integer.MIN_VALUE, 1)).isNegative();
        }

        @Test
        void combinatorsBuildATotalOrder() {
            var a = new Ordering.Product("B-1", "ELE", 100);
            var b = new Ordering.Product("A-1", "ELE", 100);
            var c = new Ordering.Product("C-1", "ELE", 900);
            var d = new Ordering.Product("D-1", "AUD", 50);
            List<Ordering.Product> sorted = new ArrayList<>(List.of(a, b, c, d));
            sorted.sort(Ordering.CATALOG_ORDER);
            assertThat(sorted).containsExactly(d, c, b, a);
        }

        @Test
        void timSortIsStable() {
            var first = new Ordering.Product("Z-1", "ELE", 1);
            var second = new Ordering.Product("A-1", "ELE", 2);
            var other = new Ordering.Product("M-1", "AUD", 3);
            assertThat(Ordering.sortByCategoryOnly(List.of(first, second, other))).containsExactly(other, first, second);
        }

        @Test
        void arraysCompareAndMismatch() {
            int[] x = {1, 2, 3, 4};
            int[] y = {1, 2, 9};
            assertThat(Arrays.mismatch(x, y)).isEqualTo(2); // [9]
            assertThat(Arrays.compare(x, y)).isNegative();
        }
    }

    @Nested
    class Iteration {

        @Test
        void removingInsideForEachThrows() {
            assertThatThrownBy(() -> FailFast.removeInsideForEach(List.of("a", "b", "c"), "a"))
                    .isInstanceOf(ConcurrentModificationException.class);
        }

        @Test
        void butRemovingThePenultimateElementSlipsThrough() {
            // hasNext() compara cursor con size: tras quitar "b", size baja a 2 y el bucle termina sin next().
            assertThat(FailFast.removeInsideForEach(List.of("a", "b", "c"), "b")).containsExactly("a", "c");
        }

        @Test
        void iteratorRemoveAndRemoveIfAreSafe() {
            assertThat(FailFast.removeWithIterator(List.of("a", "bb", "c"), s -> s.length() > 1)).containsExactly("a", "c");
            assertThat(FailFast.removeIf(List.of("a", "bb", "c"), s -> s.length() > 1)).containsExactly("a", "c");
        }

        @Test
        void removeByIndexOrByValue() {
            List<Integer> list = new ArrayList<>(List.of(10, 20, 30));
            list.remove(1);                       // posición
            list.remove(Integer.valueOf(30));     // valor
            assertThat(list).containsExactly(10);
        }
    }

    @Nested
    class SequencedAndDeques {

        @Test
        void sequencedCollectionsSinceJava21() {
            assertThat(List.of(1, 2, 3).getLast()).isEqualTo(3);
            assertThat(List.of(1, 2, 3).reversed()).containsExactly(3, 2, 1);
            assertThat(new LinkedHashSet<>(List.of("x", "y")).getFirst()).isEqualTo("x");
            var map = new LinkedHashMap<String, Integer>();
            map.put("x", 1);
            map.put("y", 2);
            assertThat(map.firstEntry()).isEqualTo(Map.entry("x", 1));
            assertThat(map.reversed().keySet()).containsExactly("y", "x");
        }

        @Test
        void arrayDequeAsAStackInsteadOfStack() {
            Deque<String> stack = new ArrayDeque<>();
            stack.push("a");
            stack.push("b");
            assertThat(stack.pop()).isEqualTo("b");
            assertThatThrownBy(() -> stack.push(null)).isInstanceOf(NullPointerException.class); // no admite null
        }

        @Test
        void hashSetDoesNotKeepInsertionOrderButLinkedHashSetDoes() {
            List<Integer> values = IntStream.rangeClosed(1, 20).map(i -> 21 - i).boxed().toList();
            Set<Integer> linked = new LinkedHashSet<>(values);
            assertThat(linked).containsExactlyElementsOf(values);
            assertThat(new HashSet<>(values)).containsExactlyInAnyOrderElementsOf(values);
        }
    }
}
