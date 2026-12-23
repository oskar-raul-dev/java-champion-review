# Ejercicios: colecciones por dentro

<!-- toc -->
## Índice

- [Ejercicios: colecciones por dentro](#ejercicios-colecciones-por-dentro)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `collections` · **Guía:** [`docs/lessons/02-language/08-collections.md`](../../../../../../../../../../docs/lessons/02-language/08-collections.md) ·
> **Dónde se resuelven:** `collections/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../collections/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 02-language/pom.xml test -Dtest='**/collections/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎯 = prioritario** (ruta corta) · **🎤** = pregunta
> típica de entrevista · **⚡** = miniproyecto que cierra la lección · `[21]` = versión de Java en que llegó ·
> `EJ-NN` = ítem de *Effective Java*. Cada ejercicio trae firma sugerida y los casos que su prueba debe cubrir como
> mínimo. Los datos son los de la [Tienda](../../../../../../../../../../docs/Casos.md).

**Prioritarios (🎯):** 01, 08, 12, 15, 19, 22. **Entrevista (🎤):** 01, 08, 12, 15, 19, 25.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎯 🎤 Frecuencias.** Las palabras más frecuentes de las reseñas de un producto con `Map.merge`, y la misma
cuenta con `getOrDefault` + `put` y con `computeIfAbsent` + un contador mutable.
- Firma: `static Map<String, Integer> frequencies(List<String> words)`
- Casos: palabras repetidas; lista vacía; mayúsculas (normaliza con `Locale.ROOT`); las tres versiones dan lo mismo.
  Explica en un comentario cuántas búsquedas hace cada una.

**02 🟢 Agrupar.** SKUs por categoría con `computeIfAbsent`, sin duplicados y en orden de llegada.
- Firma: `static Map<String, Set<String>> byCategory(List<Sale> sales)`
- Casos: varias categorías; un SKU repetido; el orden de las categorías es el de la primera aparición
  (`LinkedHashMap`).

**03 🟢 `ArrayDeque` como pila.** Validar que los paréntesis, corchetes y llaves de una expresión están balanceados.
- Firma: `static boolean balanced(String expression)`
- Casos: `"([]{})"`, `"([)]"`, `"(("`, `""`, `"]"`. Explica en un comentario por qué no `Stack` ni `Vector`.

**04 🟢 Colecciones vacías, no `null`.** Un método de búsqueda de pedidos que devuelve `null` cuando no hay
resultados; reescríbelo para devolver `List.of()` y muestra qué se simplifica en el llamador. EJ-54.
- Firma: `static List<Order> findByCustomer(CustomerId id)`
- Casos: con y sin resultados; la lista devuelta no se puede modificar.

**05 🟢 Inmutables de verdad.** `List.of`, `List.copyOf`, `Collections.unmodifiableList` y `Arrays.asList`: qué
permite cada una (`set`, `add`, `null`) y cuál refleja los cambios de la original.
- Firma: `Ex05UnmodifiableTest`.
- Casos: una prueba por operación y colección; la vista de `unmodifiableList` cambia si cambia la original.

**06 🟢 `TreeMap` navegable.** El historial de precios de un producto (`TreeMap<LocalDate, Long>`): el precio vigente
en una fecha, el anterior y el siguiente cambio, y los cambios de un mes.
- Firma: `static long priceAt(NavigableMap<LocalDate, Long> history, LocalDate date)` y similares.
- Casos: fecha exacta; entre dos cambios (`floorEntry`); antes del primero (lanza); `subMap` de un mes.

**07 🟢 Sequenced `[21]`.** El primer y el último pedido de un cliente, y los últimos tres en orden inverso, con
`getFirst`, `getLast` y `reversed` sobre `List`, `LinkedHashSet` y `LinkedHashMap`.
- Firma: `static List<Order> lastThree(SequencedCollection<Order> orders)`
- Casos: menos de tres; vacía (`getFirst` lanza `NoSuchElementException`); `reversed()` es una vista.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 🎯 🎤 LRU.** Una caché LRU de productos con `LinkedHashMap` en modo de acceso, con estadísticas de aciertos y
fallos y un cargador para los fallos.
- Firma: `final class ProductCache { ProductCache(int capacity, Function<String, Product> loader); Product get(String sku); }`
- Casos: aciertos y fallos contados; la entrada menos usada sale; leer refresca; capacidad 1. Explica en un
  comentario por qué no es segura entre hilos y qué usarías en su lugar.

**09 🟡 Top-k.** Los 10 productos más vendidos de 50,000 ventas con un `PriorityQueue` de tamaño 10, frente a
ordenar todo.
- Firma: `static List<String> topK(Map<String, Integer> units, int k)`
- Casos: empates resueltos por SKU; `k` mayor que el número de productos; `k = 0`; el resultado coincide con el de
  ordenar todo.

**10 🟡 Comparador con resta.** Encuentra el bug de un `compareTo` escrito como `return this.stock - other.stock;` en
un `Product` y demuéstralo con un `TreeSet` que pierde elementos o los ordena mal. EJ-14.
- Firma: `record Product(String sku, int stock) implements Comparable<Product>`
- Casos: con valores cercanos funciona; con `Integer.MIN_VALUE` y valores positivos falla; la versión con
  `Integer.compare` funciona siempre.

**11 🟡 Combinadores de `Comparator`.** El orden del catálogo: categoría, luego en oferta primero, luego precio
ascendente, luego nombre sin importar mayúsculas, y los productos sin precio al final.
- Firma: `static final Comparator<Product> CATALOG`
- Casos: 8 productos con todos los empates; `nullsLast`; `String.CASE_INSENSITIVE_ORDER`; el comparador se crea una
  vez (explica en un comentario el costo de crearlo dentro de un bucle).

**12 🟡 🎯 🎤 `ConcurrentModificationException`.** Quita los pedidos cancelados de una lista de cinco formas (for-each
con `remove`, `for` con índice hacia adelante, `for` hacia atrás, `Iterator.remove`, `removeIf`) y demuestra cuáles
fallan y cómo.
- Firma: `static List<Order> removeCancelled(List<Order> orders)` en cinco versiones.
- Casos: el for-each lanza CME; el índice hacia adelante se salta elementos consecutivos; el caso del penúltimo
  elemento que no lanza (explícalo en un comentario).

**13 🟡 `ArrayList` frente a `LinkedList`.** Mide insertar al inicio, insertar al final, leer por índice e iterar con
100,000 elementos en las dos.
- Firma: `static Map<String, Duration> benchmark(Supplier<List<Integer>> factory, int n)`
- Casos: `LinkedList` gana solo en insertar al inicio; `get(i)` en `LinkedList` es O(n) (`@Tag("slow")`). Explica en
  un comentario la localidad de caché y por qué `ArrayDeque` gana a las dos como cola.

**14 🟡 Hash perturbado.** Con la clase `HashMapInternals`, demuestra para qué sirve `h ^ (h >>> 16)`: llaves cuyos
`hashCode` solo difieren en los bits altos (por ejemplo, `i << 16`) caen todas en el mismo cubo sin perturbar.
- Firma: `static Map<Integer, Integer> bucketHistogram(List<Integer> hashes, int tableSize, boolean spread)`
- Casos: 1,000 llaves `i << 16` en una tabla de 1,024: sin perturbar, un solo cubo; perturbado, muchos.

**15 🟡 🎯 🎤 Dimensionar un `HashMap`.** Demuestra que `new HashMap<>(1000)` se redimensiona al cargar 1,000
elementos y `HashMap.newHashMap(1000)` `[19]` no. Como `resize` es privado del JDK, simula las duplicaciones con las
cuentas de `HashMapInternals` (tamaño de tabla, umbral = tabla × 0.75) y contrástalo con una medición de tiempo.
- Firma: `static int resizesWhileLoading(int initialCapacity, int elements)`
- Casos: `(16, 12) → 0`, `(16, 13) → 1`, `(1000, 1000) → 1` (tabla de 1,024 con umbral 768), `(1334, 1000) → 0`
  (lo que calcula `newHashMap`). Explica en un comentario por qué el argumento del constructor es una capacidad y no
  un número de elementos.

**16 🟡 `IdentityHashMap` y `WeakHashMap`.** Un registro de objetos visitados al recorrer un grafo de pedidos con
ciclos (`IdentityHashMap`) y una caché de metadatos por `Class` que no impide descargarlas (`WeakHashMap`).
- Firma: `static int countDistinctNodes(Node root)`, `final class MetadataCache`
- Casos: un grafo con ciclos y nodos `equals` pero distintos; la entrada del `WeakHashMap` desaparece tras soltar la
  llave y forzar GC (espera acotada, `@Tag("slow")`).

**17 🟡 Estabilidad.** Ordena 1,000 pedidos por estado con `List.sort` y comprueba que dentro de cada estado se
conserva el orden por fecha; luego ordena un `int[]` con `Arrays.sort` y explica por qué ahí la estabilidad no
importa (dual-pivot quicksort).
- Firma: `static List<Order> sortByStatus(List<Order> byDate)`
- Casos: el orden relativo se conserva; un comparador inconsistente hace que TimSort lance `IllegalArgumentException:
  Comparison method violates its general contract!` (provócalo).

**18 🟡 `EnumMap` y `EnumSet`.** Pedidos por estado con `groupingBy` a un `EnumMap`, y los estados "activos" como
`EnumSet.range`. EJ-37.
- Firma: `static Map<OrderStatus, List<Order>> byStatus(List<Order> orders)`
- Casos: los estados vacíos no aparecen (o aparecen con lista vacía si así lo decides: justifícalo); el orden es el
  de declaración.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**19 🟠 🎯 🎤 Ataque de colisiones.** Con `HashMapInternals.collidingStrings`, mete 2^16 llaves que colisionan en un
`HashMap<String, …>` y mide el tiempo frente a llaves normales. Luego haz lo mismo con una llave **no** `Comparable`
que siempre devuelve el mismo `hashCode`.
- Firma: `static Duration loadTime(List<?> keys)`
- Casos: con `String` (que es `Comparable`) el árbol del cubo mantiene el tiempo razonable; con la llave no
  comparable se degrada mucho más (`@Tag("slow")`). Explica en un comentario qué hace el treeify, por qué necesita
  `Comparable` (o desempata con `System.identityHashCode`) y por qué Java 8 lo agregó (JEP 180).

**20 🟠 `HashMap` compartido entre hilos.** Ocho hilos insertan 100,000 llaves distintas cada uno en el mismo
`HashMap`. Demuestra que el tamaño final es menor que 800,000 (o que algo peor pasa), y repite con
`ConcurrentHashMap`.
- Firma: `static int concurrentInserts(Map<Integer, Integer> map, int threads, int perThread)`
- Casos: con `HashMap` se pierden inserciones (`@Tag("slow")`; la prueba lo verifica en al menos una de varias
  corridas); con `ConcurrentHashMap`, exacto. Explica en un comentario el ciclo infinito de Java 7 al hacer resize y
  por qué en 8 ya no pasa pero sigue estando mal.

**21 🟠 Intervalos con `TreeMap`.** Reservas de horarios de entrega que no se pueden traslapar: insertar una reserva
solo si no choca con ninguna, en O(log n).
- Firma: `final class DeliverySchedule { boolean book(LocalTime start, LocalTime end); }`
- Casos: reservas contiguas (sí), traslapadas por un minuto (no), una dentro de otra (no), la primera del día.

**22 🟠 🎯 Mediana en flujo.** La mediana del monto de los pedidos a medida que llegan, con dos `PriorityQueue` (un
max-heap y un min-heap).
- Firma: `final class RunningMedian { void add(long cents); double median(); }`
- Casos: un elemento; cantidad par e impar; montos iguales; 100,000 elementos aleatorios comparados con ordenar
  (semilla fija).

**23 🟠 `equals` y `hashCode` en llaves compuestas.** Un `Map<StockKey, Integer>` con `StockKey(sku, warehouse)`:
compara un record, una clase con `Objects.hash` y una con un `hashCode` mal hecho (solo el SKU) midiendo la
distribución en cubos.
- Firma: `record StockKey(String sku, String warehouse)`
- Casos: el record y `Objects.hash` reparten bien; el mal `hashCode` concentra todas las llaves de un SKU en un cubo.
  Explica en un comentario el costo escondido de `Objects.hash` (varargs y boxing).

**24 🟠 Vista y copia.** `subList`, `keySet`, `values`, `entrySet`, `headMap` y `reversed` son vistas: escribe una
prueba por cada una que muestre que modificar la vista cambia la original (o lanza), y la trampa de `subList` cuando
la lista original cambia de tamaño.
- Firma: `Ex24ViewsTest`.
- Casos: `list.subList(0, 2).clear()` borra de la original; agregar a la original invalida la `subList` (CME);
  `map.values().remove(x)` quita la entrada.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**25 🔴 🎤 Árbol rojinegro.** Un `TreeMap` mínimo (rojinegro o AVL) con `put`, `get`, `remove`, `floorKey` y recorrido
en orden, con pruebas que verifican sus invariantes después de cada operación.
- Firma: `final class RedBlackMap<K extends Comparable<K>, V>`
- Casos: 10,000 operaciones aleatorias comparadas contra `java.util.TreeMap`; la altura nunca pasa de `2 log2(n+1)`;
  las invariantes de color se verifican tras cada inserción y borrado.

**26 🔴 Bloom filter.** Un filtro de Bloom para saber si un SKU "quizá existe" antes de ir a la base, con `BitSet` y
`k` funciones de hash derivadas de dos (técnica de Kirsch-Mitzenmacher).
- Firma: `final class BloomFilter { BloomFilter(int expected, double falsePositiveRate); void add(String s); boolean mightContain(String s); }`
- Casos: sin falsos negativos con 100,000 elementos; la tasa de falsos positivos medida queda cerca de la pedida
  (±50 %); los tamaños de bits y `k` según las fórmulas.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**27 ⚡ `HashMap` propio con treeify.** Un mapa hash con tabla de potencia de dos, hash perturbado, resize con
redistribución en dos listas (sin recalcular el hash), y conversión de un cubo a árbol al pasar de 8 nodos (si la
tabla tiene al menos 64 cubos) y de vuelta a lista al bajar de 6.
- Firma: `final class TreeifyingHashMap<K, V> implements Map<K, V>` (extiende `AbstractMap` si quieres) con un método
  de diagnóstico `Map<String, Integer> bucketStats()` (cubos vacíos, listas, árboles, longitud máxima).
- Requisitos: llave `null` permitida; iteradores fail-fast con `modCount`; el árbol del cubo ordena por hash, luego
  por `Comparable` si las llaves lo son, y si no por `System.identityHashCode`.
- **Se verifica con:** una batería que compara 100,000 operaciones aleatorias (`put`, `get`, `remove`,
  `containsKey`, iteración) contra `java.util.HashMap` con semilla fija; pruebas del resize (las llaves quedan en
  `i` o en `i + oldCap`); una prueba de colisiones con `HashMapInternals.collidingStrings(16)` que muestra que
  `bucketStats` tiene árboles y que el tiempo sigue siendo razonable; y una comparación de tiempos contra el del JDK
  con su explicación en un comentario.

[↑ Volver al índice](#índice)
