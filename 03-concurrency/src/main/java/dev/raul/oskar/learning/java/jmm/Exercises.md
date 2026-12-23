# Ejercicios: el Java Memory Model

<!-- toc -->
## Índice

- [Ejercicios: el Java Memory Model](#ejercicios-el-java-memory-model)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `jmm` · **Guía:** [`docs/lessons/03-concurrency/01-jmm.md`](../../../../../../../../../../docs/lessons/03-concurrency/01-jmm.md) ·
> **Dónde se resuelven:** `jmm/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../jmm/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 03-concurrency/pom.xml test -Dtest='**/jmm/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎯 = prioritario** (ruta corta) · **🎤** = pregunta
> típica de entrevista · **⚡** = miniproyecto que cierra la lección (compartido con `locks`) · `[9]` = versión de Java
> en que llegó · `EJ-NN` = ítem de *Effective Java*. Cada ejercicio trae firma sugerida y los casos que su prueba debe
> cubrir como mínimo. **Toda prueba concurrente lleva plazo** (`@Timeout` o `assertTimeoutPreemptively`) y usa el
> pistoletazo de salida de `ConcurrencyHarness`; las que dependen de un entrelazado repiten hasta verlo, con tope.
> Los números 20 a 25 se agregaron después y van dentro de su nivel.

**Prioritarios (🎯):** 01, 04, 08, 11, 15, 18. **Entrevista (🎤):** 01, 04, 08, 15, 19, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎯 🎤 El contador que sigue mal.** La pregunta de entrevista completa: un contador de visitas compartido, lo
cambiaron a `volatile` y sigue perdiendo cuentas. Demuéstralo, arréglalo de tres formas y valida cada arreglo.
- Firma: `interface VisitCounter { void hit(); long total(); }` con cuatro implementaciones.
- Casos: la `volatile` pierde cuentas (repite hasta verlo); `synchronized`, `AtomicLong` y `LongAdder` dan
  exactamente `hilos × hits`. Responde en un comentario las repreguntas: "¿para qué sirve entonces `volatile`?" y
  "¿por qué `LongAdder` es más rápido?".

**02 🟢 Los tres problemas.** Para cada uno de atomicidad, visibilidad y ordenación, un ejemplo de la tienda y qué
primitiva lo resuelve (`synchronized`, `volatile`, atomics, `final`).
- Firma: `Ex02ThreeProblemsTest` con una prueba por problema y la explicación en comentarios.

**03 🟢 `start` y `join`.** Un hilo calcula el total de un pedido en un objeto sin `volatile`; demuestra que el hilo
principal lo ve después de `join()` y explica qué regla lo garantiza.
- Firma: `static long totalInWorker(List<Long> lines) throws InterruptedException`
- Casos: lista vacía, una línea, mil líneas; en un comentario, por qué sin `join` no hay garantía.

**04 🟢 🎯 🎤 Bandera de parada.** Un worker que procesa pedidos hasta que otro hilo le pide parar con una bandera.
Escribe la versión sin `volatile` y explica por qué puede no parar nunca (la JIT saca la lectura del bucle); luego
la correcta con `volatile` y otra con `Thread.interrupt()`.
- Firma: `final class OrderWorker implements Runnable { void stop(); }`
- Casos: la versión con `volatile` y la de `interrupt` paran en menos de 1 s. La versión sin `volatile` se demuestra
  aparte (ejercicio 14): aquí solo se explica.

**05 🟢 Campos `final`.** Un `record Price(String sku, long cents)` compartido entre hilos sin sincronización:
explica por qué es seguro (semántica de campos `final`, JLS §17.5) y qué lo rompería.
- Firma: `Ex05FinalFieldsTest`.
- Casos: un hilo publica `Price` en un campo no `volatile` y otro lo lee: sus campos nunca se ven a medias. En un
  comentario, por qué esto no vale si `this` escapa del constructor.

**06 🟢 `long` y `double` sin `volatile`.** Explica el *word tearing* de JLS §17.7 (lecturas de 64 bits partidas en
dos en una JVM de 32 bits) y por qué en una JVM de 64 bits no se ve, pero la especificación no lo prohíbe.
- Firma: `Ex06WordTearingTest` con un intento de verlo (dos hilos escriben `0L` y `-1L`, otro lee) que en 64 bits no
  lo verá, y la explicación.

**07 🟢 Inicialización perezosa.** Tres versiones de un `ExchangeRates` perezoso: `synchronized` en el getter,
double-checked locking con `volatile` y holder idiom. EJ-83.
- Firma: `static ExchangeRates instance()` en tres clases.
- Casos: 16 hilos piden la instancia a la vez y la fábrica corre una sola vez en las tres.

**20 🟢 `synchronized` también es visibilidad.** Un `Inventory` con `synchronized void set(int units)` y un
`int get()` **sin** `synchronized`: explica por qué el lector puede ver un valor viejo aunque el escritor use un lock,
y arréglalo.
- Firma: `final class Inventory { synchronized void set(int units); int get(); }`
- Casos: la versión arreglada (getter `synchronized` o campo `volatile`); en un comentario, la regla del monitor
  (soltar un lock *happens-before* tomar el mismo lock) y por qué no aplica si el lector no toma el lock.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 🎯 🎤 Double-checked locking roto.** Escribe el DCL **sin** `volatile` y explica con el JMM por qué otro hilo
puede ver la referencia antes que los campos del objeto (reordenamiento de la escritura de los campos y de la
referencia). Arréglalo y explica por qué `volatile` basta desde Java 5.
- Firma: `final class BrokenLazy`, `final class FixedLazy`
- Casos: las dos crean una sola instancia en una prueba normal (el fallo del DCL roto casi no se ve sin jcstress: dilo
  en un comentario y enlaza el ⚡ de `locks`).

**09 🟡 Publicación segura.** Las cuatro formas de publicar un objeto de forma segura (inicializador estático,
campo `volatile` o `AtomicReference`, campo `final` de un objeto bien construido, campo protegido por un lock), cada
una con un productor y un consumidor.
- Firma: cuatro clases en `Ex09SafePublication`.
- Casos: el consumidor nunca ve el objeto a medias en 10,000 repeticiones; la versión insegura en un comentario.

**10 🟡 Fuga de `this`.** Un `PriceWatcher` que en su constructor arranca un hilo y se registra en un bus de eventos;
demuestra qué ve el hilo y el bus, y arréglalo con una fábrica estática que construye y luego publica.
- Firma: `static PriceWatcher create(EventBus bus)`
- Casos: la versión rota deja ver campos sin asignar (determinista con un registro síncrono como el de la lección);
  la arreglada nunca.

**11 🟡 🎯 `AtomicLong` frente a `LongAdder`.** Mide los dos con 1, 4, 16 y 64 hilos incrementando, y la lectura con
escrituras en curso.
- Firma: `static Duration measure(Supplier<Counters.Counter> counter, int threads, int increments)`
- Casos: con un hilo son parecidos; con muchos, `LongAdder` gana (`@Tag("slow")`). Explica en un comentario las
  celdas de `LongAdder`, el *false sharing* que evita con `@Contended` y por qué `sum()` no es una foto atómica.

**12 🟡 `VarHandle` `[9]`.** Un contador de reservas con `VarHandle` sobre un campo `long` (no un `AtomicLong`), con
`compareAndSet` en un bucle y con `getAndAdd`, y una bandera publicada con `setRelease`/`getAcquire`.
- Firma: `final class Reservations { boolean reserve(int units, int max); }` que nunca pasa de `max`.
- Casos: 16 hilos reservan y el total nunca supera `max`; los rechazados se cuentan bien.

**13 🟡 Probar concurrencia sin mentirse.** Escribe tu propio `runConcurrently` (pistoletazo con `CountDownLatch`,
plazo, recolección de excepciones) y úsalo para mostrar que sin el pistoletazo los hilos casi no se solapan y la
carrera rara vez aparece.
- Firma: `static int lostUpdates(boolean startGate, int threads, int increments)`
- Casos: con el pistoletazo se pierden muchas más sumas que sin él (promedio de 20 corridas); una excepción en un hilo
  hace fallar la prueba en lugar de perderse.

**21 🟡 🎤 Happens-before en `java.util.concurrent`.** Publica un objeto **mutable** (un `Cart` sin `volatile` ni
locks) a otro hilo a través de un `ConcurrentHashMap`, una `BlockingQueue` y un `CompletableFuture`, y explica con la
sección *Memory Consistency Properties* del paquete por qué el consumidor ve el estado completo.
- Firma: tres métodos en `Ex21ConcurrentHandoff`.
- Casos: el consumidor ve todas las líneas del carrito en 10,000 repeticiones con cada mecanismo; en un comentario,
  qué pasaría si el productor siguiera modificando el carrito después de publicarlo.

**22 🟡 El *racy single-check* de `String.hashCode`.** Lee el código de `String.hashCode` en el JDK 21: calcula el hash
sin sincronizar y lo guarda en un campo no `volatile`. Explica por qué es seguro (idempotente, `int` sin tearing,
campo `hashIsZero`) y escribe un `Sku` con la misma técnica.
- Firma: `final class Sku { int hashCode(); }` con hash cacheado sin sincronización.
- Casos: 16 hilos piden el hash a la vez y todos ven el mismo valor; en un comentario, por qué esto **no** funciona
  con un objeto o un `long` en 32 bits.

**23 🟡 Espera activa frente a bloqueo.** Un hilo espera a que llegue un pago: con un bucle sobre una `volatile`
(con y sin `Thread.onSpinWait()` `[9]`), con `LockSupport.park`/`unpark` y con un `CountDownLatch`. Mide la CPU
consumida (`ThreadMXBean.getThreadCpuTime`) durante 1 s de espera.
- Firma: `static Duration cpuWhileWaiting(String strategy)`
- Casos: la espera activa consume casi 1 s de CPU; `park` y el latch, casi nada. Explica en un comentario cuándo
  conviene girar (esperas de microsegundos).

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**14 🟠 La bandera que nunca se ve.** Demuestra en una JVM hija (con `ProcessBuilder`) que un bucle `while (!stop) {}`
con `stop` no `volatile` no termina cuando la JIT lo compila, y que con `-Xint` (solo intérprete) sí.
- Firma: `static boolean stopsWithin(Duration timeout, String... jvmFlags)`
- Casos: sin flags, el bucle sigue vivo al cabo de 2 s (la prueba destruye el proceso); con `-Xint`, para; con
  `volatile`, para siempre. Explica en un comentario qué es el *loop hoisting* y por qué `-Xint` "arregla" el bug.

**15 🟠 🎯 🎤 Reordenamiento con `-Xint`, `taskset` y repeticiones.** El ejemplo de Dekker: dos hilos escriben `x = 1`
y `y = 1` y luego leen el otro; el resultado `r1 == 0 && r2 == 0` "imposible" aparece en hardware real. Repite un
millón de veces y cuenta los resultados.
- Firma: `static Map<String, Integer> dekker(int iterations)`
- Casos: `(0, 0)` aparece al menos una vez sin `volatile` (`@Tag("slow")`; si tu máquina no lo muestra, explica
  por qué); con `volatile`, nunca. Explica en un comentario el *store buffer* de x86.

**16 🟠 Watchdog de deadlocks.** Una regla de JUnit (extensión) que, al vencer el plazo de una prueba, imprime un
thread dump con los hilos en deadlock (`ThreadMXBean.findDeadlockedThreads`) antes de fallar.
- Firma: `final class DeadlockWatchdog implements BeforeEachCallback, AfterEachCallback`
- Casos: una prueba que provoca un deadlock falla con el nombre de los dos hilos y sus locks en el mensaje; una
  prueba normal no imprime nada.

**17 🟠 `final` con reflexión.** Demuestra que un campo `final` de instancia se puede cambiar con
`Field.setAccessible(true)` y que otro hilo puede no verlo, y que en un record o un campo `static final` no se puede.
- Firma: `Ex17FinalReflectionTest`.
- Casos: cambiar un `final` normal funciona (con aviso); en un record lanza `IllegalAccessException`; en un `static
  final`, también. Explica en un comentario por qué la JIT puede tratar los `static final` como constantes.

**24 🟠 Modo *opaque* `[9]`.** Repite el ejercicio 14 con la bandera leída por un `VarHandle` en modo
`getOpaque`/`setOpaque`: demuestra que el bucle sí termina (opaque garantiza progreso) aunque no ordena otros
accesos, y compara con acquire/release.
- Firma: `static boolean stopsWithin(Duration timeout, String mode)`
- Casos: plano no termina con la JIT; opaque, acquire y volatile sí. Explica en un comentario la escalera de modos
  (plain < opaque < release/acquire < volatile) y qué garantiza cada peldaño.

**25 🟠 Contador por hilo.** Un contador de eventos con `ThreadLocal<long[]>` que cada hilo incrementa sin
contención y un `sum()` que recorre los de todos los hilos registrados; compáralo con `LongAdder` y explica qué
visibilidad tiene `sum()`.
- Firma: `final class PerThreadCounter { void increment(); long sum(); }`
- Casos: 16 hilos que terminan antes de `sum()` (con `join`: total exacto); `sum()` con hilos aún escribiendo da un
  valor menor o igual; en un comentario, la fuga de los `ThreadLocal` con pools de hilos.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**18 🔴 🎯 Caché con publicación segura.** Una caché de precios que se reemplaza entera cada minuto (copy-on-write
con una `volatile` referencia a un `Map` inmutable), leída por cientos de hilos sin locks, con una prueba que
demuestra que ningún lector ve un mapa a medias.
- Firma: `final class PriceCache { long price(String sku); void refresh(Map<String, Long> prices); }`
- Casos: 32 lectores y un escritor durante 5 s; cada lectura devuelve un precio de una versión completa (los precios
  de una versión son coherentes entre sí: valida con una suma de control por versión).

**19 🔴 🎤 El JMM explicado con un ejemplo.** Escribe una "respuesta de pizarrón" de 20 líneas, con código, para: qué
es happens-before, por qué no es lo mismo que "pasa antes en el tiempo", y cómo `volatile`, `synchronized`, `final`,
`Thread.start`/`join` y las clases de `java.util.concurrent` crean esas relaciones. Acompáñala con una prueba por
regla.
- Firma: `Ex19HappensBeforeTest`.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**⚡ ➡️ Compartido con `locks`.** El miniproyecto de esta lección (pruebas jcstress que demuestran reordenamientos
reales) cierra también la lección `locks`, y su enunciado está en el
[`Exercises.md` de `locks`](../locks/Exercises.md#-saiyajin).

[↑ Volver al índice](#índice)
