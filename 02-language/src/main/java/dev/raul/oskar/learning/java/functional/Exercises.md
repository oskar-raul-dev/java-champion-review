# Ejercicios: lambdas y streams

<!-- toc -->
## Índice

- [Ejercicios: lambdas y streams](#ejercicios-lambdas-y-streams)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `functional` · **Guía:** [`docs/lessons/02-language/09-functional.md`](../../../../../../../../../../docs/lessons/02-language/09-functional.md) ·
> **Dónde se resuelven:** `functional/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../functional/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 02-language/pom.xml test -Dtest='**/functional/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎯 = prioritario** (ruta corta) · **🎤** = pregunta
> típica de entrevista · **⚡** = miniproyecto que cierra la lección · `[16]` = versión de Java en que llegó ·
> `EJ-NN` = ítem de *Effective Java*. Cada ejercicio trae firma sugerida y los casos que su prueba debe cubrir como
> mínimo. Los datos son los pedidos de la [Tienda](../../../../../../../../../../docs/Casos.md).

**Prioritarios (🎯):** 03, 08, 12, 15, 18, 21. **Entrevista (🎤):** 03, 08, 12, 18, 21, 24.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 Interfaces funcionales del JDK.** Reescribe cinco interfaces propias (`PriceCalculator`, `OrderFilter`,
`SkuGenerator`, `Notifier`, `Combiner`) con las del JDK (`Function`, `Predicate`, `Supplier`, `Consumer`,
`BinaryOperator`) y sus especializaciones primitivas. EJ-44.
- Firma: `Ex01StandardInterfacesTest`.
- Casos: cada una en uso; `ToLongFunction<Order>` en lugar de `Function<Order, Long>` (explica el boxing en un
  comentario).

**02 🟢 Method references.** Convierte diez lambdas en method references (o explica por qué no se puede: una que
reordena argumentos, una que usa una constante). EJ-43.
- Firma: `Ex02MethodReferencesTest`.
- Casos: las cuatro formas (estática, ligada, no ligada, constructor); `this::metodo`; `super::metodo`.

**03 🟢 🎯 🎤 Efectivamente final.** Explica con pruebas por qué no compila una lambda que modifica una variable local,
y tres formas de lograr el efecto (un acumulador en el stream, un `AtomicInteger`, un arreglo de un elemento), cuál es
la buena y por qué.
- Firma: `Ex03EffectivelyFinalTest`.
- Casos: los tres dan el mismo conteo; en un comentario, el error de compilación copiado y por qué Java copia el
  valor en vez de compartir la variable.

**04 🟢 Composición de funciones.** Arma el precio final de una línea componiendo `Function`s: precio base →
descuento → IVA → redondeo, con `andThen` y `compose`, y filtros con `Predicate.and`, `or`, `negate` y `not` `[11]`.
- Firma: `static Function<Long, Long> pricing(int discountPct, int taxPct)`
- Casos: sin descuento; con descuento; el orden de `andThen` frente a `compose` cambia el resultado.

**05 🟢 `Optional` bien usado.** Encuentra los cinco malos usos de un servicio (campo `Optional`, parámetro `Optional`,
`opt.get()` sin comprobar, `Optional<List<…>>`, `isPresent()` + `get()`) y reescríbelo. EJ-55.
- Firma: `static String customerCity(Map<String, Customer> db, String email)`
- Casos: cliente con ciudad, sin ciudad, inexistente; ni un `get()` en tu versión.

**06 🟢 Pipeline básico.** De una lista de pedidos: los SKUs distintos de pedidos pagados de más de $1,000, ordenados.
- Firma: `static List<String> paidSkusOver(List<Order> orders, long minCents)`
- Casos: lista vacía; sin coincidencias; SKUs repetidos; el resultado es inmutable (`toList()` `[16]`).

**07 🟢 Colectores.** Total por categoría, conteo por cliente, promedio por mes y la lista de ids por estado, cada uno
con un solo `collect`.
- Firma: cuatro métodos en `Ex07Collectors`.
- Casos: `groupingBy` con `TreeMap::new` para el orden; `summarizingLong` para mínimo, máximo y promedio a la vez.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 🎯 🎤 Lambdas en bytecode.** Con `javap -c -p` (vía `ToolProvider`), demuestra qué genera javac para una lambda
que no captura, una que captura una local, una que usa `this` y una method reference: el método `lambda$…`, el
`invokedynamic` y su bootstrap `LambdaMetafactory.metafactory`.
- Firma: `static String disassemble(Class<?> type)`
- Casos: aparece `invokedynamic` por cada lambda; la que captura tiene un parámetro más en su `lambda$…`; la method
  reference no genera `lambda$…`. Explica en un comentario qué es una clase oculta `[15]` y por qué
  `getClass().getName()` incluye `$$Lambda`.

**09 🟡 Pereza.** Escribe una tubería con `peek` que registre cada paso y demuestra: el recorrido vertical, el
cortocircuito de `anyMatch` y `limit`, que `sorted` consume todo, y que sin operación terminal no pasa nada.
- Firma: `static List<String> trace(List<String> input, Function<Stream<String>, Object> terminal)`
- Casos: `findFirst`, `anyMatch`, `limit(2)`, `sorted().findFirst()`, sin terminal.

**10 🟡 `orElse` frente a `orElseGet`.** Un `findOrCreateCart` que crea un carrito nuevo (y lo guarda en la "base")
si no existe; demuestra que con `orElse` se crea y guarda un carrito aunque ya exista uno.
- Firma: `static Cart findOrCreate(Map<CustomerId, Cart> carts, CustomerId id)`
- Casos: cliente con carrito (no se crea otro: cuenta las creaciones); sin carrito; la versión con `orElse` crea uno
  de más.

**11 🟡 `toMap` y duplicados.** Indexa productos por SKU, por nombre (con duplicados) y por categoría (con varios
valores), eligiendo en cada caso entre `toMap` con función de mezcla, `groupingBy` y `toUnmodifiableMap` `[10]`.
- Firma: tres métodos en `Ex11ToMap`.
- Casos: el mensaje de `IllegalStateException` con una llave duplicada; valores `null` (`toMap` lanza NPE: explícalo).

**12 🟡 🎯 🎤 Parallel streams y el common pool.** Mide un parallel stream que hace E/S simulada (`Thread.sleep(10)`
por elemento, 200 elementos) mientras otro parallel stream de puro cálculo corre a la vez, y demuestra que el
segundo se frena. Luego aísla el primero en su propio `ForkJoinPool`. EJ-48.
- Firma: `static Duration computeWhileBlocking(boolean isolate)`
- Casos: sin aislar, el cálculo tarda bastante más que solo (`@Tag("slow")`); aislado, casi igual. Explica en un
  comentario por qué con hilos virtuales `[21]` (lección `loom`) este problema se resuelve distinto.

**13 🟡 Cuándo un parallel stream empeora.** Compara secuencial y paralelo para: sumar 10 millones de `int`
(`IntStream`), sumar 10 millones de `Integer` en una `LinkedList`, `Stream.iterate` con `limit`, y `findFirst` frente
a `findAny`.
- Firma: `static Map<String, Duration[]> compare()`
- Casos: `IntStream.range` acelera; `LinkedList` e `iterate` no (no se parten bien); `findAny` puede devolver otro
  elemento en paralelo. Explica el papel del `Spliterator` en un comentario.

**14 🟡 Efectos secundarios.** Un stream paralelo que agrega a un `ArrayList` desde `forEach` pierde elementos o
lanza; reescríbelo con `collect`. EJ-46.
- Firma: `static List<Integer> collectUnsafely(int n)`, `static List<Integer> collectSafely(int n)`
- Casos: la versión insegura pierde elementos o lanza `ArrayIndexOutOfBoundsException` en alguna de varias corridas;
  la segura siempre tiene `n`.

**15 🟡 🎯 `teeing` y colectores compuestos.** En una sola pasada: el ticket promedio, el porcentaje de pedidos con
envío gratis y el cliente con más gasto, con `teeing` `[12]` anidado o un colector propio con `Collector.of`.
- Firma: `static Summary summarize(List<Order> orders)` con `record Summary(double avgCents, double freeShippingPct, String topCustomer)`
- Casos: lista vacía (decide los valores y justifícalo); empate en el cliente; precisión del promedio.

**16 🟡 `takeWhile`, `dropWhile`, `iterate` `[9]`.** Sobre los pedidos de un día ordenados por hora: los de antes del
corte de las 14:00 (`takeWhile`), los de después (`dropWhile`), y una secuencia de fechas de entrega cada 3 días hábiles
con `iterate` con predicado.
- Firma: tres métodos en `Ex16Slicing`.
- Casos: lista desordenada (explica por qué `takeWhile` da un resultado "incorrecto"), vacía, todos antes del corte.

**17 🟡 `mapMulti` `[16]`.** Expande pedidos en líneas, y líneas con cantidad > 1 en unidades, con `flatMap` y con
`mapMulti`; mide cuál crea menos objetos intermedios.
- Firma: `static List<Unit> explode(List<Order> orders)`
- Casos: un pedido sin líneas; cantidades 0 (se omiten); los dos métodos dan lo mismo.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**18 🟠 🎯 🎤 Revisión: el stream infinito.** Un PR procesa un log de pedidos con `Stream.generate(reader::readLine)` y
`.filter(...).sorted().limit(10)`; nunca termina y llena la memoria. Encuentra con pruebas el problema (`sorted` sobre
un stream infinito) y reescríbelo con `takeWhile(Objects::nonNull)` y un top-k con heap (lección `collections`).
- Firma: `static List<String> top10(BufferedReader reader)`
- Casos: un log de 100,000 líneas; un log vacío; la versión mala, con un límite de tiempo, no termina
  (`assertTimeoutPreemptively`).

**19 🟠 `Spliterator` propio.** Un `Spliterator<List<Order>>` que agrupa un stream de pedidos en lotes de `n`, con sus
características correctas y `trySplit` para que funcione en paralelo.
- Firma: `static <T> Stream<List<T>> batches(Stream<T> source, int size)`
- Casos: tamaño exacto; el último lote incompleto; `size` 1; el resultado en paralelo tiene los mismos lotes (cuando
  la fuente es `SIZED`).

**20 🟠 Colector propio.** `Collector<Order, ?, Map<String, LongSummaryStatistics>>` escrito con `Collector.of` y
probado con un stream paralelo (el `combiner` tiene que funcionar).
- Firma: `static Collector<Order, ?, Map<String, LongSummaryStatistics>> statsByCategory()`
- Casos: secuencial y paralelo dan lo mismo; características (`UNORDERED`, `IDENTITY_FINISH`) justificadas en un
  comentario.

**21 🟠 🎯 🎤 Parallel streams frente a `CompletableFuture`.** Consulta el precio de 50 SKUs a un proveedor lento
(100 ms cada uno) con un parallel stream, con `CompletableFuture` y un pool propio de 50 hilos, y con hilos
virtuales. Compara los tiempos.
- Firma: `static Duration pricesWith(String strategy, List<String> skus)`
- Casos: el parallel stream tarda unos `50 / núcleos × 100 ms`; los otros dos, cerca de 100 ms (`@Tag("slow")`).
  Explica en un comentario cuándo usarías cada uno (y que el tamaño del pool para E/S no es el número de núcleos).

**22 🟠 Memoización.** Un `memoize(Function<K, V>)` seguro entre hilos con `ConcurrentHashMap.computeIfAbsent`, y la
trampa de usarlo con una función recursiva (Fibonacci) que modifica el mapa dentro de `computeIfAbsent`.
- Firma: `static <K, V> Function<K, V> memoize(Function<K, V> f)`
- Casos: la función se llama una vez por llave; 16 hilos a la vez; la recursiva viola el contrato de
  `computeIfAbsent` (la función no debe modificar el mapa) y puede lanzar `IllegalStateException: Recursive update`
  según en qué cubos caigan las llaves: provócalo con un tamaño que lo dispare de forma reproducible y arréglalo.

**23 🟠 Currying y funciones de orden superior.** Un motor de reglas de descuento como funciones componibles:
`Rule = Function<Order, Optional<Discount>>`, con `firstMatching`, `best` y `all` como combinadores.
- Firma: `static Rule firstMatching(Rule... rules)` y similares.
- Casos: ninguna regla aplica; varias aplican (cada combinador decide distinto); reglas en orden.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**24 🔴 🎤 `LambdaMetafactory` a mano.** Crea una implementación de `Function<String, Integer>` para `String::length`
llamando directamente a `LambdaMetafactory.metafactory` con un `MethodHandles.Lookup`, y compárala en velocidad con
reflexión (`Method.invoke`) y con la lambda normal.
- Firma: `static Function<String, Integer> viaMetafactory() throws Throwable`
- Casos: funciona igual que la lambda; la clase generada es oculta; la medición (con calentamiento) en un comentario.

**25 🔴 Streams perezosos propios.** Una mini librería de streams perezosos (`LazySeq<T>` con `map`, `filter`,
`limit`, `takeWhile`, `toList`) sobre iteradores, que procese en vertical y corte como la del JDK.
- Firma: `final class LazySeq<T> implements Iterable<T>`
- Casos: el mismo registro de pasos que la del JDK para cinco tuberías; secuencias infinitas con `limit`; ninguna
  operación hace trabajo antes de la terminal.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Librería de operaciones intermedias propias.** Ventanas, deduplicación y límite de ritmo como operaciones
intermedias reutilizables. En Java 21 no existe la API de Gatherers (llegó en 24, ➡️ `26-java25` · `apis25`), así que
se implementan como envoltorios de `Spliterator` que devuelven un `Stream`; si tienes la JDK 25, porta la librería a
`Gatherer` como segunda parte.
- Firma: `final class StreamOps` con `static <T> Stream<List<T>> windowFixed(Stream<T> s, int size)`,
  `windowSliding(Stream<T> s, int size)`, `static <T, K> Stream<T> dedupeBy(Stream<T> s, Function<T, K> key)` (el
  primero de cada llave, en orden), `static <T> Stream<T> dedupeConsecutive(Stream<T> s)` y
  `static <T> Stream<T> rateLimit(Stream<T> s, int perSecond, Clock clock, Sleeper sleeper)`.
- Requisitos: perezosas y con cortocircuito (`limit` después de una ventana no consume toda la fuente);
  características correctas; `windowFixed` funciona en paralelo con fuentes `SIZED`; `rateLimit` probado con un
  `Clock` y un `Sleeper` falsos, sin dormir de verdad.
- **Se verifica con:** pruebas por operación con fuentes vacías, de un elemento, exactas, infinitas con `limit`, y
  en paralelo; una prueba que registra con `peek` cuántos elementos de la fuente se consumieron; y, si haces la
  segunda parte, las mismas pruebas contra la versión con `Gatherer` en `26-java25`, comparadas con
  `Gatherers.windowFixed` y `windowSliding` del JDK.

[↑ Volver al índice](#índice)
