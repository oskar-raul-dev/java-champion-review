# Ejercicios: pools y `CompletableFuture`

<!-- toc -->
## Índice

- [Ejercicios: pools y `CompletableFuture`](#ejercicios-pools-y-completablefuture)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `executors` · **Guía:** [`docs/lessons/03-concurrency/04-executors.md`](../../../../../../../../../../docs/lessons/03-concurrency/04-executors.md) ·
> **Dónde se resuelven:** `executors/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../executors/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 03-concurrency/pom.xml test -Dtest='**/executors/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎯 = prioritario** (ruta corta) · **🎤** = pregunta
> típica de entrevista · **⚡** = miniproyecto que cierra la lección · `[9]` = versión de Java en que llegó ·
> `EJ-NN` = ítem de *Effective Java*. Cada ejercicio trae firma sugerida y los casos que su prueba debe cubrir como
> mínimo. Toda prueba lleva plazo y **cierra sus pools** (`try` con recursos o `@AfterEach`). La pasarela de pago y el
> catálogo son los de la [Tienda](../../../../../../../../../../docs/Casos.md#flujo-de-un-pedido). Los números 25 y
> 26 se agregaron después y van dentro de su nivel; el ⚡ es el 24.

**Prioritarios (🎯):** 01, 05, 09, 12, 16, 19. **Entrevista (🎤):** 01, 05, 09, 12, 16, 22.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎯 🎤 Core 5, max 10, cola acotada.** La pregunta de entrevista: con `PoolGrowth.trace` (o tu propia versión),
registra paso a paso qué pasa con un pool core 5, max 10 y cola de 20 al enviar 40 tareas bloqueadas, y responde en
un comentario: ¿cuándo se crea el hilo 6?, ¿cuándo se rechaza?, ¿qué cambia con una cola sin límite?
- Firma: `static List<Step> trace(int core, int max, int queue, int tasks)`
- Casos: el hilo 6 aparece con la tarea 26 (cola llena); la tarea 31 se rechaza; con cola sin límite, 5 hilos y 35
  en cola. Responde también la repregunta: "¿por qué no `newFixedThreadPool`?".

**02 🟢 Nombres de hilo.** Un `ThreadFactory` que nombra los hilos (`pagos-1`, `pagos-2`), los marca como daemon o no
según un parámetro y registra un `UncaughtExceptionHandler`.
- Firma: `static ThreadFactory named(String prefix, boolean daemon, Consumer<Throwable> onError)`
- Casos: los nombres en orden; una excepción en `execute` llega al handler; con `submit` no llega (explica por qué).

**03 🟢 `ExecutorService` como `AutoCloseable` `[19]`.** Reescribe un método que crea un pool y olvida apagarlo (el
programa no termina) con try con recursos.
- Firma: `static List<String> fetchAll(List<String> skus)`
- Casos: devuelve todo; al salir del `try` el pool está terminado (`isTerminated`); qué hace `close()` si una tarea
  no termina (espera: explícalo).

**04 🟢 `invokeAll` e `invokeAny`.** Consulta el precio de un SKU a tres proveedores: con `invokeAll` (todos) y con
`invokeAny` (el primero que responda, cancelando los demás).
- Firma: `static List<Long> allPrices(...)`, `static long fastestPrice(...)`
- Casos: `invokeAny` devuelve el del más rápido; si el más rápido falla, el siguiente; si todos fallan,
  `ExecutionException`.

**05 🟢 🎯 🎤 `submit` se traga la excepción.** Un job nocturno envía 100 tareas con `submit` y nunca llama a `get()`;
una falla y nadie se entera. Demuéstralo y arréglalo de tres formas (`get()`, `execute` con handler, envolver la tarea
para registrar).
- Firma: `static int failedTasks(List<Runnable> tasks)` en las tres versiones.
- Casos: la versión rota reporta 0 fallas; las arregladas, las correctas.

**06 🟢 Políticas de rechazo.** Las cuatro (`Abort`, `CallerRuns`, `Discard`, `DiscardOldest`) con un pool saturado,
y qué tarea se pierde con cada una.
- Firma: `static List<Integer> completed(RejectedExecutionHandler policy, int tasks)`
- Casos: con `Abort` lanza; con `CallerRuns` se completan todas (y alguna en el hilo que envía); con `Discard` se
  pierden las últimas; con `DiscardOldest`, las más viejas de la cola.

**07 🟢 Tarea programada que muere.** Un reporte de ventas cada 10 ms que falla en la tercera ejecución deja de
correr para siempre. Demuéstralo y arréglalo con un `try`/`catch` dentro de la tarea.
- Firma: `static int runsIn(Duration window, boolean protect)`
- Casos: sin protección, 3 ejecuciones; con protección, muchas más; `scheduleAtFixedRate` frente a
  `scheduleWithFixedDelay` con una tarea lenta (explica la diferencia en un comentario).

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Apagado ordenado.** Un `OrderProcessor` con un pool que, al apagarse, termina las tareas en curso hasta un
plazo, cancela las demás, y devuelve las que nunca empezaron para reencolarlas.
- Firma: `List<Order> shutdown(Duration grace)`
- Casos: todas terminan a tiempo (lista vacía); una tarea larga se interrumpe y responde a la interrupción; una que
  ignora la interrupción hace que `awaitTermination` vuelva `false` (explica qué harías en producción).

**09 🟡 🎯 🎤 Inanición por subtareas.** Un `ReportService` con un pool de 4 hilos donde cada reporte divide el trabajo
en 4 subtareas enviadas **al mismo pool** y espera sus resultados. Con 4 reportes a la vez, todo se cuelga.
Demuéstralo, muestra que `findDeadlockedThreads` no lo ve, y arréglalo de dos formas.
- Firma: `static Duration generate(int reports, boolean fixed)`
- Casos: la versión rota no termina (plazo); `findDeadlockedThreads` devuelve vacío; arreglos: pools separados para
  padres e hijas, o `ForkJoinPool` con `fork`/`join` (que roba trabajo en lugar de bloquear).

**10 🟡 `thenApply` frente a `thenApplyAsync`.** Registra en qué hilo corre cada etapa de una cadena de cuatro etapas
con las variantes síncronas y asíncronas, con la etapa previa completa y sin completar.
- Firma: `static List<String> threadsOf(boolean previousAlreadyComplete, boolean async)`
- Casos: síncrona con la etapa ya completa: el hilo que llama; síncrona sin completar: el hilo que la completa;
  asíncrona: el executor. Explica en un comentario por qué esto importa si una etapa bloquea.

**11 🟡 Fan-out y fan-in.** El detalle de un pedido junta cliente, líneas, envío y pago de cuatro servicios lentos en
paralelo, con `thenCombine` o `allOf`, y un pool propio.
- Firma: `static OrderView view(OrderId id, Services services, ExecutorService pool)`
- Casos: tarda el máximo de las cuatro, no la suma; si una falla, el resultado falla con su causa; si el envío falla,
  la vista sale sin envío (`exceptionally` solo en esa rama).

**12 🟡 🎯 🎤 Plazos `[9]`.** La pasarela de pago tarda entre 10 ms y 2 s. Con `orTimeout`, `completeOnTimeout` y
`exceptionally`, devuelve "aprobado", "pendiente" o "rechazado" según el caso, y cancela la llamada vencida.
- Firma: `static String charge(Duration gatewayDelay, Duration timeout)`
- Casos: a tiempo; vencida con valor por defecto; vencida con error; explica en un comentario por qué
  `orTimeout` **no** interrumpe la tarea que sigue corriendo y cómo lo harías.

**13 🟡 Excepciones en cadenas.** Una cadena de 4 etapas donde la segunda falla: muestra qué etapas corren y cuáles no,
la diferencia entre `exceptionally`, `handle` y `whenComplete`, y que `join()` lanza `CompletionException` con la causa.
- Firma: `Ex13CompletionExceptionsTest`.
- Casos: las etapas siguientes a la falla no corren (salvo `handle`/`whenComplete`); la causa original dentro de la
  `CompletionException`; `get()` frente a `join()`.

**14 🟡 `ForkJoinPool` y `RecursiveTask`.** El total de ventas de un año (1,000,000 de pedidos) con un `RecursiveTask`
que divide hasta un umbral, comparado con un `for` y con un parallel stream.
- Firma: `final class SalesSum extends RecursiveTask<Long>`
- Casos: los tres dan lo mismo; el efecto del umbral (demasiado chico: overhead; demasiado grande: poco paralelismo);
  `getStealCount()` después de correr.

**15 🟡 `newCachedThreadPool` sin límite.** Un servidor que crea un hilo por petición con un pool cacheado: con 10,000
peticiones lentas a la vez, cuántos hilos crea. Repite con un pool acotado y `CallerRunsPolicy`.
- Firma: `static int peakThreads(ExecutorService pool, int requests, Duration each)`
- Casos: el pool cacheado llega a miles de hilos (`ThreadMXBean.getPeakThreadCount`); el acotado, a su máximo.
  Explica en un comentario el `OutOfMemoryError: unable to create native thread` y por qué con hilos virtuales
  (lección `loom`) cambia la historia.

**25 🟡 `ExecutorCompletionService`.** Procesa los precios de 20 SKUs en el orden en que **terminan** (no en el que
se enviaron), para mostrar resultados parciales al usuario.
- Firma: `static List<String> inCompletionOrder(List<String> skus, ExecutorService pool)`
- Casos: con retardos distintos, el orden del resultado es el de los retardos; una tarea que falla no detiene a las
  demás; cancelar las pendientes cuando ya hay 10 resultados.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 🎯 🎤 Dimensionar pools.** Un servicio recibe 300 pedidos por segundo; cada uno hace 15 ms de CPU y espera 60 ms
a la base (que aguanta 40 conexiones) y 120 ms a la pasarela (que aguanta 100 llamadas). Calcula con la ley de
Little y la fórmula de E/S cuántos hilos y conexiones necesitas, y valídalo con una simulación.
- Firma: `static PoolPlan plan(Load load, Limits limits)` y una simulación con `Thread.sleep` que mide el
  rendimiento con el plan y con la mitad.
- Casos: el plan da un rendimiento cercano a 300/s; con la mitad de hilos, cae; con más conexiones que las que
  aguanta la base, se forma cola en la base. En un comentario, cómo afecta `-XX:ActiveProcessorCount` en un
  contenedor con 2 CPU.

**17 🟠 Pool con métricas.** Un `ThreadPoolExecutor` con `beforeExecute`/`afterExecute` que mide tiempo en cola,
tiempo de ejecución, rechazos y la ocupación, y expone un resumen.
- Firma: `final class MeteredPool extends ThreadPoolExecutor { Stats stats(); }`
- Casos: con carga baja, tiempo en cola ~0; con carga alta, crece; los rechazos se cuentan; `afterExecute` ve las
  excepciones de `execute` (y no las de `submit`: explícalo).

**18 🟠 Contrapresión con una cola acotada.** Un importador de catálogo que lee un archivo rápido y procesa lento: con
un pool con cola sin límite se come la memoria; con cola acotada y `CallerRunsPolicy` (o un `Semaphore`), el lector se
frena.
- Firma: `static long peakQueued(boolean bounded, int lines)`
- Casos: sin límite, la cola llega a casi todas las líneas; acotada, nunca pasa de su capacidad; ninguna línea se
  pierde en ninguno de los dos.

**19 🟠 🎯 Parallel streams frente a `CompletableFuture`.** Calcula el precio final de 200 pedidos (cada uno consulta
3 servicios de 50 ms) con un parallel stream y con `CompletableFuture` y un pool propio de E/S, y explica la
diferencia de tiempos con el tamaño del common pool.
- Firma: `static Duration withParallelStream(...)`, `static Duration withFutures(...)`
- Casos: con `CompletableFuture` y un pool de 100 hilos tarda mucho menos (`@Tag("slow")`). Responde en un
  comentario la pregunta de entrevista: "¿por qué parallel streams y no `CompletableFuture` en todos lados?".

**20 🟠 Flow API `[9]`.** Un `SubmissionPublisher` que publica eventos de pedidos a dos suscriptores, uno lento, con
demanda (`request(n)`) para no ahogarlo.
- Firma: `final class OrderEventSubscriber implements Flow.Subscriber<OrderEvent>`
- Casos: el suscriptor lento recibe todo sin desbordarse (la demanda manda); `offer` con plazo descarta cuando el
  búfer se llena; `onComplete` y `onError` llegan.

**21 🟠 Reintentos asíncronos.** Un `retryAsync(Supplier<CompletableFuture<T>>, int attempts, Duration backoff)` con
espera exponencial sin bloquear un hilo (con `CompletableFuture.delayedExecutor` `[9]`).
- Firma: `static <T> CompletableFuture<T> retryAsync(Supplier<CompletableFuture<T>> call, int attempts, Duration backoff)`
- Casos: éxito al tercer intento; intentos agotados (falla con la última causa y las anteriores suprimidas); ningún
  hilo dormido durante las esperas (cuenta los hilos ocupados).

**26 🟠 Contexto que no cruza hilos.** El id de pedido vive en un `ThreadLocal` para el logging (MDC); al pasar
una tarea a un pool, se pierde, y con pools reusados, el hilo arrastra el id de la tarea anterior. Demuéstralo y
escribe un envoltorio de `Executor` que copie el contexto y lo limpie al terminar.
- Firma: `static Executor contextAware(Executor delegate, ThreadLocal<String> context)`
- Casos: sin envoltorio, la tarea ve `null` o un id viejo; con él, el id correcto y el hilo queda limpio después;
  funciona también con `CompletableFuture.supplyAsync(…, executor)`.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**22 🔴 🎤 `ThreadPoolExecutor` que crece antes de encolar.** Un pool que crea hilos hasta `max` **antes** de usar la
cola (el comportamiento que mucha gente cree que tiene el normal), con una cola que rechaza el `offer` mientras haya
hilos por crear y un `RejectedExecutionHandler` que encola de verdad.
- Firma: `static ThreadPoolExecutor growFirst(int core, int max, int queueCapacity)`
- Casos: con core 2, max 4, cola 10 y 6 tareas bloqueadas, hay 4 hilos y 2 en cola; con 20 tareas, 4 hilos, 10 en
  cola y 6 rechazadas. Explica en un comentario por qué Tomcat hace algo parecido.

**23 🔴 Ejecutor con prioridades y equidad.** Un ejecutor para la tienda con dos clases de trabajo (pagos con
prioridad, reportes en segundo plano) que nunca deja sin turno a los reportes (envejecimiento o cuotas).
- Firma: `final class FairPriorityExecutor { void submit(Runnable task, Priority p); }`
- Casos: con pagos continuos, los reportes igual avanzan (al menos 1 de cada N); los pagos tienen menor latencia
  media; apagado ordenado.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**24 ⚡ Thread pool propio con work stealing.** Un ejecutor con una cola doble por hilo trabajador: cada hilo saca de
la cabeza de la suya (LIFO para lo que él mismo generó) y, si está vacía, roba de la cola de otro (FIFO).
- Firma: `final class StealingPool implements ExecutorService` (extiende `AbstractExecutorService`), con
  `StealingPool(int workers)` y un `Stats stats()` (tareas ejecutadas y robadas por trabajador).
- Requisitos: las tareas enviadas desde fuera se reparten entre trabajadores; las enviadas desde dentro de una tarea
  van a la cola del hilo que las envía; un hilo sin trabajo roba antes de dormirse (`LockSupport.park`, sin espera
  activa); `shutdown`, `shutdownNow` y `awaitTermination` según el contrato de `ExecutorService`.
- **Se verifica con:** las pruebas de contrato de `ExecutorService` (envío, `invokeAll`, apagado, rechazo después de
  `shutdown`); el ejercicio 9 (subtareas en el mismo pool) que **no** se cuelga gracias a que el hilo que espera
  ejecuta o roba trabajo; una carga desbalanceada (un trabajador recibe todo) donde `stats()` muestra robos; y una
  comparación de tiempos contra `ForkJoinPool` y `ThreadPoolExecutor` con `RecursiveTask` equivalentes, con la
  explicación en un comentario.

[↑ Volver al índice](#índice)
