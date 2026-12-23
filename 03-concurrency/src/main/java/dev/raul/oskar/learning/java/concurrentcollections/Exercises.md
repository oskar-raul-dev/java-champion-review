# Ejercicios: colecciones concurrentes

<!-- toc -->
## Índice

- [Ejercicios: colecciones concurrentes](#ejercicios-colecciones-concurrentes)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `concurrentcollections` · **Guía:** [`docs/lessons/03-concurrency/03-concurrentcollections.md`](../../../../../../../../../../docs/lessons/03-concurrency/03-concurrentcollections.md) ·
> **Dónde se resuelven:** `concurrentcollections/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../concurrentcollections/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 03-concurrency/pom.xml test -Dtest='**/concurrentcollections/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[7]`/`[8]`/`[9]` = versión de Java. Esta lección no es de la ruta corta: no
> tiene 🎯. Las pruebas de carreras usan `ConcurrencyHarness` (lección `jmm`) y se repiten hasta 20 veces; las que
> demuestran un error afirman que **apareció al menos una vez**, y las que demuestran el arreglo, que **nunca**
> aparece.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 `HashMap` entre hilos.** Demuestra qué le pasa a un `HashMap` compartido por 8 hilos que escriben: entradas
perdidas y tamaño incorrecto.
- Firma: `static int lostEntries(int threads, int perThread)`
- Casos: con `HashMap` se pierden entradas (al menos una vez en 20 corridas); con `ConcurrentHashMap`, nunca. En un
  comentario: el ciclo infinito del `HashMap` de Java 7 al redimensionar.

**02 🟢 `synchronizedMap` y la iteración.** Itera un `Collections.synchronizedMap` mientras otro hilo escribe, con y
sin `synchronized (map)`.
- Casos: sin el bloque aparece `ConcurrentModificationException`; con él, nunca. En un comentario: qué dice el
  Javadoc de `synchronizedMap` sobre iterar.

**03 🟢 `putIfAbsent` frente a `if (!containsKey)`.** Registrar el primer pedido de cada cliente desde varios hilos.
- Firma: `static boolean registerFirst(Map<String, String> firstOrder, String customer, String orderId)`
- Casos: con `containsKey` + `put` dos hilos se registran como "primeros"; con `putIfAbsent`, exactamente uno.

**04 🟢 Sin `null`.** Muestra qué pasa al poner `null` como clave o valor en `ConcurrentHashMap`,
`ConcurrentSkipListMap` y `Hashtable`, y por qué.
- Casos: los tres lanzan. En un comentario: la ambigüedad de `get` devolviendo `null` en un mapa concurrente.

**05 🟢 🎤 ¿`merge`, `compute` o `computeIfAbsent`?** Para tres problemas (contar ventas, acumular el total por
cliente, crear una lista de pedidos por cliente) elige la operación y justifícala.
- Casos: los tres correctos con 8 hilos; en un comentario por problema, por qué no las otras.

**06 🟢 Cola acotada.** Un productor que encola pedidos en una `ArrayBlockingQueue(10)` más rápido de lo que el
consumidor los procesa: con `offer` (descarta), con `offer` con plazo y con `put` (espera).
- Casos: cuántos se descartan en cada versión; ninguno con `put`, pero el productor tarda más.

**07 🟢 `CopyOnWriteArrayList`.** Una lista de listeners que se recorre en cada evento y casi nunca cambia.
- Casos: un listener que se desuscribe durante la notificación no causa `ConcurrentModificationException`; mide el
  costo de agregar 10,000 elementos (cada `add` copia el arreglo).

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Caché con `computeIfAbsent`.** Una caché de precios que llama a un servicio lento solo una vez por SKU, aunque
100 hilos la pidan a la vez.
- Firma: `final class PriceCache { long price(String sku); }`
- Casos: 100 hilos con el mismo SKU llaman al servicio una vez; con SKUs distintos no se bloquean entre sí. En un
  comentario: por qué la función de `computeIfAbsent` no debe ser lenta (bloquea el bin) y la alternativa con
  `CompletableFuture` como valor.

**09 🟡 🎤 `ConcurrentHashMap` en 7 y en 8.** Explica con un diagrama en `NOTAS.md` la diferencia entre segmentos (7)
y CAS + `synchronized` por bin (8+), y demuestra que en 21 dos claves de bins distintos no se bloquean.
- Casos: dos hilos escribiendo claves de bins distintos dentro de un `compute` lento terminan en paralelo; dos con la
  misma clave, en serie.

**10 🟡 `LongAdder` frente a `AtomicLong`.** Mide un contador incrementado por 1, 4, 16 y 64 hilos con cada uno.
- Casos: con muchos hilos `LongAdder` es varias veces más rápido (márgenes amplios, `@Tag("slow")`). En un
  comentario: por qué `sum()` no es una foto atómica.

**11 🟡 Productor-consumidor con `poison pill`.** Tres productores y dos consumidores sobre una
`LinkedBlockingQueue` acotada, que terminan limpio con una "píldora" por consumidor.
- Casos: se procesa cada pedido exactamente una vez; todos los hilos terminan; ninguno queda bloqueado.

**12 🟡 Reintentos con `DelayQueue`.** Un procesador de pagos fallidos que los reintenta con espera exponencial
(100 ms, 200 ms, 400 ms) usando una `DelayQueue`.
- Firma: `final class RetryScheduler { void fail(String paymentId, int attempt); Optional<String> nextDue(); }`
- Casos: un pago no sale antes de su espera; tres reintentos y luego se abandona.

**13 🟡 🎤 Recursión en `computeIfAbsent`.** Reproduce el `IllegalStateException("Recursive update")` con un memo de
caminos en un grafo de categorías y arréglalo de dos formas.
- Casos: el error con `ConcurrentHashMap` y el `ConcurrentModificationException` con `HashMap`; los dos arreglos
  (calcular afuera, o un memo por llamada). En un comentario: qué pasaba en Java 8.

**14 🟡 `ConcurrentSkipListMap` como libro de órdenes.** Pedidos programados por hora de entrega, consultados por rango
mientras otros hilos agregan.
- Firma: `final class Schedule { void add(Instant at, String orderId); List<String> between(Instant from, Instant to); }`
- Casos: `between` devuelve en orden; agregar desde 8 hilos no pierde nada; `pollFirstEntry` saca el más próximo.

**15 🟡 Iteradores débilmente consistentes.** Itera un `ConcurrentHashMap` mientras otro hilo agrega y borra, y
describe qué garantiza el iterador.
- Casos: nunca lanza; cada elemento presente durante toda la iteración aparece exactamente una vez; los agregados a
  la mitad pueden aparecer o no.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Agregación paralela.** Ventas por categoría de un millón de pedidos con 8 hilos, de tres formas: un
`ConcurrentHashMap` compartido con `merge`, mapas locales por hilo y unión al final, y `parallelStream` con
`groupingByConcurrent`.
- Casos: los tres resultados iguales; los tiempos en un comentario.

**17 🟠 🎤 "¿Es atómico esto?"** Para diez fragmentos sobre colecciones concurrentes (por ejemplo,
`if (map.size() < 100) map.put(…)`, `list.addAll(…)`, `map.keySet().removeIf(…)`), decide si son atómicos y
demuéstralo con una prueba de carrera.
- Casos: una prueba por fragmento; los no atómicos fallan al menos una vez en 20 corridas.

**18 🟠 `SynchronousQueue` en un pool.** Explica por qué `Executors.newCachedThreadPool` usa una `SynchronousQueue` y
qué pasa con 10,000 tareas lentas.
- Casos: el número de hilos crece hasta 10,000 (con un límite seguro en la prueba); con una cola acotada y un pool
  acotado, no.

**19 🟠 `LinkedTransferQueue`.** Un "despachador" donde el productor espera a que un repartidor tome el pedido
(`transfer`) y, si no hay ninguno libre en 100 ms, lo encola.
- Casos: con un consumidor esperando, `tryTransfer` entrega directo; sin consumidor, encola.

**20 🟠 Mapa concurrente con expiración.** Una caché de sesiones con expiración por tiempo, sobre un
`ConcurrentHashMap` y una `DelayQueue` que limpia en segundo plano.
- Firma: `final class SessionCache implements AutoCloseable { void put(String id, Session s, Duration ttl); Optional<Session> get(String id); }`
- Casos: una sesión no se devuelve después de vencer; la limpieza no borra una sesión renovada; `close()` detiene el
  hilo de limpieza.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Diseña un contador de rate limiting.** Contadores por cliente con ventana de un minuto, para 100,000
clientes y 50,000 peticiones por segundo, en un solo proceso.
- Firma: `final class RateCounters { boolean tryAcquire(String client); }`
- Casos: el límite se respeta exactamente bajo 64 hilos; la memoria no crece con clientes inactivos. En `NOTAS.md`:
  la respuesta de entrevista con las estructuras elegidas.

**22 🔴 Un mapa concurrente propio.** Un `StripedMap` con N locks (como `ConcurrentHashMap` de Java 7) y su
comparación con `ConcurrentHashMap` y `synchronizedMap`.
- Casos: correcto con 8 hilos; los tiempos con 1, 8 y 64 hilos en un comentario.

**23 🔴 Cola sin locks.** Una cola de Michael-Scott con `AtomicReference` (la idea de `ConcurrentLinkedQueue`).
- Firma: `final class LockFreeQueue<E> { void offer(E e); E poll(); }`
- Casos: 4 productores y 4 consumidores con un millón de elementos: ninguno se pierde ni se duplica.

**24 🔴 `ConcurrentHashMap` por dentro.** Lee el código de `ConcurrentHashMap.putVal` en el JDK 21 y explica en
`NOTAS.md`: CAS en un bin vacío, `synchronized` sobre el primer nodo, `TreeBin`, el redimensionado cooperativo
(`ForwardingNode`).
- Casos: una prueba que fuerza la conversión a árbol con claves que chocan (`hashCode` constante) y mide que `get` no
  se degrada a lineal.

**25 🔴 Benchmark de colas.** Productor-consumidor con `ArrayBlockingQueue`, `LinkedBlockingQueue`,
`ConcurrentLinkedQueue` (con espera activa) y `LinkedTransferQueue`, con 1 y 4 productores.
- Casos: los números en `NOTAS.md` con la máquina (JMH si ya lo tienes); la conclusión sobre cuál usar por defecto.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Inventario concurrente de la Tienda.** Reservas y liberaciones de stock con `ConcurrentHashMap.compute`, sin
sobreventa bajo 64 hilos, comparado con `synchronizedMap` y con una versión rota de check-then-act que la prueba
atrapa.
- Firma: `interface Inventory { boolean reserve(String sku, int qty); void release(String sku, int qty); int available(String sku); }`
  con tres implementaciones: `BrokenInventory` (get + put), `SynchronizedInventory` (`synchronizedMap` con bloques
  donde hace falta) y `ConcurrentInventory` (`compute`).
- Requisitos: la invariante 3 de la Tienda (el disponible nunca es negativo) bajo 64 hilos que reservan y liberan al
  azar; reservar varios SKUs de un pedido "todo o nada" sin deadlock (orden fijo de claves o reintento).
- **Se verifica con:** una prueba parametrizada por implementación: `BrokenInventory` sobrevende al menos una vez en
  20 corridas y las otras dos nunca; al final, disponible + reservado = stock inicial en cada SKU; y un benchmark
  simple con los tiempos de las dos correctas en `NOTAS.md`.

[↑ Volver al índice](#índice)
