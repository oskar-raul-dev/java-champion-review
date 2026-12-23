# Ejercicios: hilos virtuales

<!-- toc -->
## Índice

- [Ejercicios: hilos virtuales](#ejercicios-hilos-virtuales)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `loom` · **Guía:** [`docs/lessons/03-concurrency/05-loom.md`](../../../../../../../../../../docs/lessons/03-concurrency/05-loom.md) ·
> **Dónde se resuelven:** `loom/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../loom/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 03-concurrency/pom.xml test -Dtest='**/loom/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎯 = prioritario** (ruta corta) · **🎤** = pregunta
> típica de entrevista · **⚡** = miniproyecto que cierra la lección · `[21]` = versión de Java en que llegó ·
> `[pv N]` = preview. Cada ejercicio trae firma sugerida y los casos que su prueba debe cubrir como mínimo. Las
> mediciones comparan órdenes de magnitud con márgenes amplios y se marcan `@Tag("slow")`. Lo posterior a 21 (el
> arreglo del pinning, Scoped Values, Structured Concurrency) va en `26-java25` · `concurrency25`. Los números 25 y
> 26 se agregaron después y van dentro de su nivel; el ⚡ es el 24.

**Prioritarios (🎯):** 01, 04, 08, 11, 15, 19. **Entrevista (🎤):** 01, 08, 11, 15, 19, 23.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎯 🎤 Plataforma frente a virtual.** Explica con una prueba qué es un hilo virtual: créalo de las tres formas
(`Thread.ofVirtual()`, `Thread.startVirtualThread`, `Executors.newVirtualThreadPerTaskExecutor()`), muestra su
`toString` con el carrier y compara cuánto cuesta crear 100,000 de cada tipo.
- Firma: `static Duration create(int n, boolean virtual)`
- Casos: 100,000 virtuales se crean y terminan en poco tiempo; 100,000 de plataforma tardan mucho más (o fallan por
  límite del sistema: `@Tag("slow")`, prueba con 10,000). En un comentario: qué es un carrier y dónde vive la pila.

**02 🟢 Nombres y fábricas.** Un `ThreadFactory` de hilos virtuales con nombre (`Thread.ofVirtual().name("pago-", 0)`)
y un executor que lo usa.
- Firma: `static ExecutorService namedVirtualExecutor(String prefix)`
- Casos: los nombres `pago-0`, `pago-1`…; todos `isVirtual()`; los hilos virtuales son siempre daemon.

**03 🟢 No se reusan.** Demuestra que un executor de hilos virtuales crea un hilo nuevo por tarea (no hay pool) y que
por eso un `ThreadLocal` no se comparte entre tareas.
- Firma: `static Set<Long> threadIds(int tasks)`
- Casos: tantos ids distintos como tareas; un `ThreadLocal` puesto en una tarea no aparece en otra.

**04 🟢 🎯 Fan-out de E/S.** Consulta 50 servicios simulados de 100 ms con un hilo virtual por consulta y junta los
resultados.
- Firma: `static List<String> fanOut(List<String> services, Duration latency)`
- Casos: tarda poco más de 100 ms; si una consulta falla, el resto termina y el error se reporta; el resultado
  conserva el orden de entrada.

**05 🟢 Cuándo no sirven.** Mide una tarea de CPU pura (calcular primos hasta 200,000) con 64 hilos virtuales y con un
pool fijo del tamaño de los núcleos.
- Firma: `static Duration cpuBound(ExecutorService executor, int tasks)`
- Casos: tardan lo mismo (±50 %): los hilos virtuales no agregan núcleos. Explica en un comentario por qué.

**06 🟢 `Thread.sleep` y `Duration` `[19]`.** Reescribe esperas con `Thread.sleep(long)` usando `Thread.sleep(Duration)`
y `Thread.join(Duration)`, y explica en un comentario qué devuelve `join(Duration)`.
- Firma: `static boolean finishedWithin(Thread t, Duration d)`
- Casos: un hilo que termina a tiempo (`true`); uno que no (`false`).

**25 🟢 Hilos virtuales y `synchronized` sin bloqueo.** Demuestra que un `synchronized` **sin** E/S ni esperas
dentro (un contador corto) no causa problemas con hilos virtuales: el pinning solo importa si el hilo bloquea mientras
tiene el monitor.
- Firma: `static Duration shortCriticalSections(int threads, int increments)`
- Casos: 10,000 hilos virtuales incrementan un contador `synchronized` y el total es exacto y el tiempo razonable;
  en un comentario, la diferencia con el ejercicio 7.

[↑ Volver al índice](#índice)

## 🟡 Medios

**07 🟡 Pinning con `synchronized`.** Mide 500 tareas que duermen 20 ms dentro de un `synchronized` frente a dentro de
un `ReentrantLock`, y corre la versión con `synchronized` con `-Djdk.tracePinnedThreads=full` (en una JVM hija) para
capturar la traza.
- Firma: `static Duration pinned(int tasks)`, `static String pinnedTrace()`
- Casos: la versión con `synchronized` tarda unas `tareas × 20 ms / núcleos`; la traza contiene `<== monitors:1`;
  la versión con `ReentrantLock` no deja traza.

**08 🟡 🎯 🎤 El límite lo pone un semáforo.** Mil pedidos se cobran con hilos virtuales contra una pasarela que acepta
20 llamadas a la vez (rechaza la 21 con `429`). Sin límite, la mayoría falla; con un `Semaphore(20)`, ninguno.
- Firma: `static Map<String, Integer> chargeAll(int orders, boolean limit)`
- Casos: sin límite, muchos `429`; con semáforo, todos aprobados y la pasarela nunca ve más de 20. Explica en un
  comentario por qué con un pool de 20 hilos de plataforma el límite era "gratis" y con hilos virtuales no.

**09 🟡 El pool de conexiones es el cuello de botella.** 5,000 hilos virtuales hacen una consulta a una "base" con un
pool de 10 conexiones simulado; mide el tiempo y el tiempo de espera por conexión.
- Firma: `static Stats queryAll(int requests, int poolSize, Duration queryTime)`
- Casos: el tiempo total es `requests × queryTime / poolSize`; más hilos no ayudan; el tiempo de espera domina.

**10 🟡 `ThreadLocal` con 200,000 hilos.** Cada hilo virtual guarda un búfer de 1 KB en un `ThreadLocal`; mide el heap
con 200,000 hilos vivos frente a pasar el búfer como parámetro.
- Firma: `static long heapWithThreadLocals(int threads, int bufferBytes)`
- Casos: cientos de MB con `ThreadLocal` (`@Tag("slow")`, con `-Xmx` acotado en una JVM hija); en un comentario, por
  qué los cachés en `ThreadLocal` (como el de `SimpleDateFormat`) dejan de tener sentido y qué son los Scoped Values
  (`concurrency25`).

**11 🟡 🎯 🎤 Volcado de hilos virtuales.** Con 10,000 hilos virtuales bloqueados, toma un volcado con
`jcmd <pid> Thread.print` y con `jcmd <pid> Thread.dump_to_file -format=json archivo.json`, y compara qué aparece en
cada uno.
- Firma: `static int virtualThreadsInJsonDump(Path dump)` que cuenta los hilos virtuales del JSON.
- Casos: `Thread.print` no los lista; el JSON tiene los 10,000 (o cerca); en `NOTAS.md`, el fragmento del JSON de
  un hilo virtual y cómo encontrarías uno colgado.

**12 🟡 Interrupción y cancelación.** Cancelar un fan-out de 100 consultas cuando la primera falla, interrumpiendo los
hilos virtuales que siguen esperando.
- Firma: `static String firstFailureCancelsAll(List<Callable<String>> calls)`
- Casos: tras la falla, los demás hilos reciben la interrupción y terminan rápido; ningún hilo queda vivo al salir.
  Explica en un comentario cómo lo simplificará Structured Concurrency `[pv 21–25]`.

**13 🟡 Migrar un servidor.** Un servidor de sockets que atiende con un pool de 50 hilos de plataforma; migra a un hilo
virtual por conexión y mide 2,000 clientes que mantienen la conexión abierta 1 s.
- Firma: `final class EchoServer { EchoServer(int port, ExecutorService executor); }`
- Casos: con el pool de 50, los clientes 51 en adelante esperan; con hilos virtuales, todos se atienden a la vez.

**14 🟡 Hilos virtuales en `CompletableFuture`.** El fan-out de precios de `executors` con
`CompletableFuture.supplyAsync(…, Executors.newVirtualThreadPerTaskExecutor())` frente a un pool fijo de 20.
- Firma: `static Duration prices(int skus, ExecutorService executor)`
- Casos: con 500 SKUs de 100 ms, los virtuales tardan ~100 ms y el pool de 20, ~2.5 s.

**26 🟡 Plazos por petición.** Cada pedido tiene 300 ms para cobrarse; con hilos virtuales, un `Future.get(plazo)`
por pedido y cancelación de los vencidos, sin pools ni temporizadores compartidos.
- Firma: `static Map<String, String> chargeWithDeadlines(List<Order> orders, Duration deadline)`
- Casos: los rápidos salen "aprobado"; los lentos, "vencido" y su hilo se interrumpe; ningún hilo sigue vivo al
  terminar.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**15 🟠 🎯 🎤 Defender una decisión.** "Hoy usaría hilos virtuales para el fan-out de E/S y un pool fijo para CPU":
escribe las dos mitades (un fan-out con virtuales y un cálculo con un `ForkJoinPool` del tamaño de los núcleos), mide
las cuatro combinaciones y defiende la decisión en un comentario de 10–15 líneas.
- Firma: `static Map<String, Duration> fourCombinations()`
- Casos: virtuales ganan en E/S; en CPU empatan o pierden; el pool fijo en E/S es el peor.

**16 🟠 Detector de pinning con JFR.** Graba con JFR (`jdk.jfr.Recording` desde la prueba) una carga que hace pinning y
cuenta los eventos `jdk.VirtualThreadPinned`, con su duración y la pila.
- Firma: `static List<RecordedEvent> pinningEvents(Runnable workload)`
- Casos: la carga con `synchronized` + `sleep` genera eventos; la de `ReentrantLock`, ninguno; el evento trae la pila
  que señala el `synchronized`.

**17 🟠 Límite global con varias réplicas.** El semáforo del ejercicio 8 es local: con 5 réplicas del servicio, la
pasarela recibe 5 × 20. Simula 5 réplicas (5 semáforos) contra una pasarela con límite global de 20 y propone dos
arreglos (repartir el cupo entre réplicas, o un limitador compartido simulado).
- Firma: `static int maxInFlight(int replicas, int perReplica, LimiterKind kind)`
- Casos: con semáforos locales, 100 a la vez; repartiendo (4 por réplica), 20; con el limitador compartido, 20. Este
  problema sigue en `concurrencyproblems`.

**18 🟠 `synchronized` frente a `ReentrantLock` en 21.** Un caché con `synchronized` usado desde 10,000 hilos virtuales
que hacen E/S dentro de la sección crítica: mide, cambia a `ReentrantLock` y explica por qué en Java 21 es la
recomendación (y por qué deja de serlo en 24).
- Firma: `static Duration cacheLoad(boolean reentrant, int threads)`
- Casos: la versión con `synchronized` se frena por pinning; la otra no; en un comentario, JEP 491.

**19 🟠 🎯 🎤 Tomcat con 200 hilos frente a hilos virtuales.** Simula un servidor HTTP con un pool de 200 hilos y otro
con un hilo virtual por petición; carga de 2,000 peticiones concurrentes donde cada una espera 200 ms a un servicio.
- Firma: `static Stats serve(int concurrentRequests, ExecutorService executor)` (latencia media y p99)
- Casos: con 200 hilos, la p99 sube a varios segundos; con virtuales, cerca de 200 ms. Explica en un comentario qué
  hace `spring.threads.virtual.enabled` en Spring Boot y qué pasa con `@Async`.

**20 🟠 Contrapresión sin pool.** Un consumidor de una cola de pedidos que crea un hilo virtual por mensaje: sin
control, si los mensajes llegan más rápido de lo que se procesan, la memoria crece sin límite. Agrega contrapresión
con un semáforo que frena al lector.
- Firma: `static long peakInFlight(int messages, boolean backpressure)`
- Casos: sin contrapresión, los mensajes en vuelo crecen con la entrada; con ella, nunca pasan del límite.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 Un scheduler de continuations casero.** Con un generador cooperativo (un `Iterator` que "cede" con un hilo
virtual y una `SynchronousQueue`), implementa corrutinas que alternan entre sí, y explica en qué se parece y en qué no
a cómo la JVM monta y desmonta hilos virtuales.
- Firma: `static <T> Iterator<T> generator(Consumer<Consumer<T>> body)`
- Casos: un generador de Fibonacci infinito con `limit`; dos generadores intercalados; un generador abandonado no deja
  hilos vivos (usa interrupción o un cierre explícito).

**22 🔴 Medir el costo de montar y desmontar.** Con JMH o con mediciones cuidadosas, el costo de un
`Thread.sleep(0)`/`Thread.yield()` en un hilo virtual frente a uno de plataforma, y el tamaño de la pila en el heap
(con un heap dump: `jdk.internal.vm.StackChunk`).
- Firma: `static Map<String, Double> costs()`
- Casos: los números en un comentario, con la máquina y la JDK; los `StackChunk` en un heap dump con 10,000 hilos
  virtuales dormidos.

**23 🔴 🎤 Revisión: migrar a hilos virtuales.** Te piden activar hilos virtuales en un servicio que usa
`synchronized` alrededor de llamadas JDBC, un `ThreadLocal<SimpleDateFormat>`, un pool de Hikari de 10 y un
`newFixedThreadPool(50)` para llamar a un tercero. Escribe el análisis (qué se rompe o empeora y qué cambias en cada
punto) y demuestra con pruebas dos de los problemas.
- Firma: `NOTAS.md` y `Ex23MigrationTest`.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**24 ⚡ Servidor de chat: hilos de plataforma frente a hilos virtuales bajo carga.** Un servidor de chat por sockets
(una sala, mensajes de texto por línea, difusión a todos) con dos modos: un hilo de plataforma por conexión (con un
pool acotado) y un hilo virtual por conexión.
- Firma: `final class ChatServer implements AutoCloseable { ChatServer(int port, Mode mode); }` y un generador de carga
  `ChatLoad` que abre N clientes, cada uno envía un mensaje por segundo y mide la latencia de difusión.
- Requisitos: la difusión no bloquea al que envía (cola por cliente); un cliente lento no frena a los demás (descarta
  o desconecta con un límite); apagado limpio que cierra todas las conexiones; nada de `synchronized` alrededor de E/S
  (pinning en 21).
- **Se verifica con:** pruebas funcionales (dos clientes se ven, un cliente que se va no rompe la sala, un cliente
  lento no frena a otro); y una carga con 100, 1,000 y 10,000 clientes en cada modo, con la latencia p50/p99, la
  memoria y los hilos del sistema (`ThreadMXBean` y `ps -M` o equivalente), en una tabla en `NOTAS.md` con la
  conclusión. El modo de plataforma con pool acotado no atiende a más clientes que su tamaño (o los encola): debe
  verse en la tabla.

[↑ Volver al índice](#índice)
