# Ejercicios: problemas clásicos y patrones de concurrencia

<!-- toc -->
## Índice

- [Ejercicios: problemas clásicos y patrones de concurrencia](#ejercicios-problemas-clásicos-y-patrones-de-concurrencia)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `concurrencyproblems` · **Guía:** [`docs/lessons/03-concurrency/06-concurrencyproblems.md`](../../../../../../../../../../docs/lessons/03-concurrency/06-concurrencyproblems.md) ·
> **Dónde se resuelven:** `concurrencyproblems/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../concurrencyproblems/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 03-concurrency/pom.xml test -Dtest='**/concurrencyproblems/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎯 = prioritario** (ruta corta) · **🎤** = pregunta
> típica de entrevista · **⚡** = miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y los casos
> que su prueba debe cubrir como mínimo. **Regla de la lección: cada problema lleva una prueba que fuerza la
> carrera** (pistoletazo de `ConcurrencyHarness`, ventana agrandada con una espera, repeticiones con tope) **y otra
> que demuestra el arreglo**; todo con plazo. El dominio es el de la [Tienda](../../../../../../../../../../docs/Casos.md).
> Los números 25 y 26 se agregaron después y van dentro de su nivel; el ⚡ es el 24.

**Prioritarios (🎯):** 03, 07, 11, 14, 18, 22. **Entrevista (🎤):** 07, 11, 14, 18, 22, 24.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 Productor-consumidor con `ArrayBlockingQueue`.** Pedidos que entran por una API (3 productores) y se despachan
(2 consumidores), con *poison pill* para apagar: una por consumidor.
- Firma: `static List<String> dispatchAll(List<String> orders, int producers, int consumers)`
- Casos: todos los pedidos se despachan una vez; el apagado no deja consumidores colgados; con una sola pill y dos
  consumidores, uno se cuelga (con plazo: explica por qué).

**02 🟢 Estacionamiento.** Un estacionamiento de la bodega con 10 lugares para camiones de reparto, con `Semaphore`:
`enter` bloquea si está lleno, `tryEnter(plazo)` se rinde.
- Firma: `final class Parking { void enter() throws InterruptedException; boolean tryEnter(Duration d); void leave(); }`
- Casos: nunca más de 10 dentro con 50 camiones; `tryEnter` vence con el lugar lleno; `leave` sin `enter` (el bug del
  semáforo sin dueño: protégelo).

**03 🟢 🎯 Check-then-act en el carrito.** "Si el producto no está en el carrito, agregarlo con cantidad 1; si está,
sumar 1", desde dos pestañas del mismo cliente a la vez. Demuestra la carrera con `get` + `put` y arréglalo con
`merge`.
- Firma: `static void addToCart(Map<String, Integer> cart, String sku)`
- Casos: con `get` + `put` y 8 hilos agregando 1,000 veces, el total queda por debajo de 8,000 (repite hasta verlo);
  con `merge` sobre un `ConcurrentHashMap`, exacto.

**04 🟢 Arranque coordinado.** El servicio arranca cinco módulos en paralelo y solo abre el puerto cuando todos
están listos (`CountDownLatch`); si uno falla, aborta el arranque.
- Firma: `static boolean boot(List<Callable<Void>> modules, Duration timeout)`
- Casos: todos bien; uno falla (los demás no quedan colgados); uno se tarda más que el plazo.

**05 🟢 Contador de alto tráfico.** Visitas por producto con `synchronized`, `AtomicLong`, `LongAdder` y *striping*
(un arreglo de N contadores elegidos por hash del hilo); mide con 32 hilos.
- Firma: `interface HitCounter { void hit(String sku); long hits(String sku); }` con cuatro versiones.
- Casos: todas exactas; el orden de tiempos esperado en un comentario (`@Tag("slow")`).

**06 🟢 Balking.** Un `ReportJob` que, si ya está corriendo, ignora la nueva petición en lugar de esperar
(*balking*), con `AtomicBoolean.compareAndSet`.
- Firma: `final class ReportJob { boolean tryRun(Runnable work); }`
- Casos: 10 hilos lo piden a la vez y solo uno lo corre; al terminar, se puede volver a correr.

**25 🟢 Thread-per-message frente a worker thread.** Atender pedidos creando un hilo por mensaje
(*thread-per-message*) frente a un grupo fijo de trabajadores que toman de una cola (*worker thread*), con hilos de
plataforma y con hilos virtuales.
- Firma: `static Duration handle(int messages, Strategy strategy)`
- Casos: con hilos de plataforma, thread-per-message se degrada con 10,000 mensajes; con hilos virtuales, no; el worker
  thread acota la concurrencia. En un comentario, cuándo elegir cada patrón hoy.

[↑ Volver al índice](#índice)

## 🟡 Medios

**07 🟡 🎯 🎤 Filósofos comensales.** Cinco filósofos con las tres soluciones: orden global, `Semaphore(N-1)` y
`tryLock` con espera aleatoria. Provoca el deadlock de la versión ingenua y el livelock del `tryLock` sin espera
aleatoria.
- Firma: `final class Table { Table(int n, Strategy s); void eat(int philosopher); }`
- Casos: la ingenua se interbloquea (detectado con `ThreadMXBean` y plazo); las tres soluciones completan 10,000
  comidas cada filósofo; nadie se queda sin comer (cuenta las comidas por filósofo y reporta la menor).

**08 🟡 Lectores-escritores con copy-on-write.** El catálogo de precios leído por cientos de hilos y actualizado una
vez por minuto, con un `AtomicReference<Map<…>>` que se reemplaza entero, frente a `ReadWriteLock` y `StampedLock`.
- Firma: `final class PriceCatalog { long price(String sku); void replaceAll(Map<String, Long> prices); }`
- Casos: ningún lector ve un catálogo a medias (los precios de una versión son coherentes: valida con una suma de
  control); mide las tres versiones con 64 lectores y un escritor.

**09 🟡 Guarded suspension.** Un `PickupLocker` (casillero de recogida) donde el cliente espera hasta que el paquete
llega o vence un plazo, con `wait`/`notifyAll` y luego con `Condition`.
- Firma: `final class PickupLocker { Parcel await(String code, Duration timeout); void deliver(String code, Parcel p); }`
- Casos: el paquete llega antes; vence el plazo; dos clientes con códigos distintos no se despiertan entre sí sin
  necesidad (con `Condition` por código, o un mapa de futuros).

**10 🟡 Two-phase termination.** Un worker que procesa una cola y se apaga en dos fases: deja de aceptar, termina lo
que tiene en curso, vacía la cola o la devuelve, y libera recursos.
- Firma: `final class DispatchWorker { void submit(Order o); List<Order> shutdown(Duration grace); }`
- Casos: lo que estaba en curso termina; lo encolado se devuelve si no da tiempo; después de `shutdown`, `submit`
  lanza; el hilo termina (no queda vivo).

**11 🟡 🎯 🎤 Single-flight con plazo y errores.** Extiende `SingleFlightCache` con expiración (TTL con `Clock`
inyectado), plazo de espera para los que aguardan, y que un error no se cachee pero sí se comparta con los que
estaban esperando.
- Firma: `final class ExpiringSingleFlight<K, V> { V get(K key, Duration waitTimeout); }`
- Casos: mil peticiones simultáneas, una sola carga; al vencer el TTL se recarga una vez; si la carga falla, todos los
  que esperaban reciben el error y la siguiente petición reintenta; un esperador con plazo corto se rinde sin cancelar
  la carga.

**12 🟡 Leaky bucket frente a token bucket.** Implementa un *leaky bucket* (cola que se vacía a tasa fija) y compáralo
con el `TokenBucket` de la lección ante ráfagas: cuál deja pasar ráfagas y cuál suaviza.
- Firma: `final class LeakyBucket { boolean offer(Request r); }` (con `Clock` inyectado)
- Casos: una ráfaga de 20 con capacidad 5 y tasa 10/s en cada uno; las salidas en el tiempo en una tabla.

**13 🟡 Fases con `Phaser`.** El cierre de inventario de varias bodegas en tres fases (contar, conciliar, publicar),
donde una bodega puede retirarse a mitad.
- Firma: `static Report closeInventory(List<Warehouse> warehouses)`
- Casos: ninguna bodega empieza la fase 2 antes de que las demás terminen la 1; una bodega que se retira no bloquea a
  las demás; el número de fase final.

**14 🟡 🎯 🎤 Outbox completo.** Sobre el `Outbox` de la lección: un relevo en un hilo aparte que publica cada 50 ms,
marca lo publicado, y sobrevive a una caída entre publicar y marcar; y un consumidor idempotente.
- Firma: `final class OutboxRelay implements AutoCloseable { OutboxRelay(FakeDatabase db, Consumer<OrderPlaced> broker, Duration every); }`
- Casos: un commit fallido no publica nada; 100 pedidos se publican todos; una caída simulada publica dos veces y el
  consumidor deduplica; responde en un comentario la pregunta de entrevista ("¿cómo puede ocurrir un error de base de
  datos después de publicar?") con tus palabras.

**15 🟡 Optimistic locking por versión.** El stock de un SKU en una "tabla" con columna `version`: `UPDATE stock SET
units = ?, version = version + 1 WHERE sku = ? AND version = ?` simulado con `ConcurrentHashMap.replace(clave, viejo,
nuevo)`; reintenta si falla.
- Firma: `boolean reserve(String sku, int units, int maxRetries)`
- Casos: 32 hilos reservan sin sobreventa; los conflictos se cuentan; con `maxRetries = 0`, algunos fallan.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 `SELECT … FOR UPDATE SKIP LOCKED` en memoria.** Una cola de trabajos en una "tabla" donde varias réplicas toman
el siguiente trabajo libre saltándose los que ya tiene otra (bloqueo por fila con `tryLock`), con liberación si la
réplica muere a mitad (lease con plazo).
- Firma: `final class JobTable { Optional<Job> claimNext(String replica, Duration lease); void complete(Job j); }`
- Casos: 5 réplicas procesan 1,000 trabajos y cada uno se procesa una vez; una réplica que "muere" deja trabajos que
  vuelven a estar libres al vencer el lease; ningún trabajo se pierde.

**17 🟠 Límite con varias réplicas.** Un tercero acepta 50 llamadas por segundo en total; el servicio corre con 4
réplicas. Compara: un `TokenBucket` local de 50 por réplica (se pasa ×4), uno de 12 por réplica (se queda corto si
una réplica no tiene tráfico) y un limitador compartido simulado (un solo `TokenBucket` detrás de una "red" con
latencia).
- Firma: `static Map<String, Integer> callsPerSecond(LimiterKind kind, int replicas)`
- Casos: los números de cada estrategia con tráfico parejo y con tráfico concentrado en una réplica.

**18 🟠 🎯 🎤 Worker de fan-out con réplicas.** Un worker con 5 réplicas que consume mensajes "notificar pedido" (al
menos una vez) y llama a un tercero con un límite total de C llamadas simultáneas; con duplicados en la entrada y
hilos virtuales. Asegura: cada notificación se envía una vez, nunca más de C a la vez en total, y nada se pierde si
una réplica cae.
- Firma: `static Report run(List<Message> input, int replicas, int globalLimit)`
- Casos: 10,000 mensajes con 10 % de duplicados; el tercero ve exactamente un envío por pedido y nunca más de C en
  vuelo; una réplica que cae a mitad (sus mensajes reclamados y no terminados se reintentan al vencer el lease).

**19 🟠 Scheduler justo por tenant.** Varios vendedores del marketplace comparten un pool de 8 hilos para generar
reportes; uno manda 1,000 a la vez y los demás 10. Un scheduler con una cola por tenant y *round robin* evita que el
grande acapare.
- Firma: `final class FairScheduler { void submit(String tenant, Runnable job); }`
- Casos: con FIFO simple, los pequeños esperan a que termine el grande; con round robin, la latencia de los pequeños
  es baja; ningún trabajo se pierde.

**20 🟠 Active object.** El servicio de inventario como *active object*: un solo hilo dueño del estado que recibe
órdenes por una cola y devuelve `CompletableFuture`; los clientes nunca tocan el estado.
- Firma: `final class InventoryActor { CompletableFuture<Boolean> reserve(String sku, int units); }`
- Casos: sin locks en el estado y sin sobreventa con 64 clientes; el orden de las órdenes de un mismo cliente se
  respeta; el apagado completa o cancela los futuros pendientes.

**21 🟠 Leader/followers.** Un pool de hilos donde uno es líder y espera eventos; al recibir uno, promueve a otro
seguidor como líder y procesa el evento (patrón *leader/followers* de POSA 2), comparado con un pool clásico.
- Firma: `final class LeaderFollowers { LeaderFollowers(int threads, BlockingQueue<Event> source, Consumer<Event> handler); }`
- Casos: todos los eventos se procesan una vez; siempre hay como mucho un líder; mide la latencia frente a un
  `ThreadPoolExecutor`.

**26 🟠 Half-sync/half-async.** Una capa asíncrona recibe eventos de pago de un socket simulado (un hilo que solo
lee y encola, sin bloquear) y una capa síncrona los procesa con código bloqueante normal, separadas por una cola
acotada.
- Firma: `final class PaymentIngest { PaymentIngest(Source source, Consumer<PaymentEvent> handler, int queueCapacity); }`
- Casos: ráfagas de 1,000 eventos sin perder ninguno; cola llena aplica contrapresión a la capa asíncrona (o descarta
  con métrica, si así lo decides: justifícalo); el apagado procesa o devuelve lo encolado.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**22 🔴 🎯 🎤 ¿Dónde vive la exclusión mutua con 12 réplicas?** El stock se reserva desde 12 réplicas del servicio. Un
`synchronized` ya no sirve. Implementa y compara, con una "base" simulada con latencia: optimistic locking por versión,
`UPDATE … WHERE units >= ?` (condición en la sentencia), un lock distribuido simulado (como `RLock` de Redisson, con
lease) y una cola de reservas con un solo consumidor.
- Firma: `interface DistributedStock { boolean reserve(String sku, int units); }` con cuatro versiones.
- Casos: ninguna sobrevende con 12 "réplicas" × 8 hilos; el rendimiento y los conflictos de cada una en una tabla; el
  lock distribuido con una réplica que muere con el lock tomado (el lease lo libera). En un comentario, la respuesta de
  entrevista con la recomendación.

**23 🔴 Detector de carreras de datos.** Un detector mínimo estilo *lockset* (Eraser): instrumenta a mano los accesos a
campos compartidos de un objeto de la tienda (con un envoltorio) y reporta los campos accedidos por varios hilos sin un
lock común.
- Firma: `final class LocksetDetector { void onAccess(Object field, boolean write); void onLock(Object lock); void onUnlock(Object lock); List<String> races(); }`
- Casos: un contador sin lock se reporta; con `synchronized` siempre sobre el mismo objeto, no; con dos locks
  distintos en distintos accesos, sí.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**24 ⚡ 🎤 Ascensores.** Un edificio de 10 pisos con N cabinas, un despachador *single writer* y fallas de cabina, con
una prueba de carga que demuestre que ninguna petición se atiende dos veces. Es la pregunta de entrevista completa:
"clases, estado, asignación; ¿cómo evitas que dos ascensores atiendan la misma petición? ¿Muchos usuarios? ¿Y si un
ascensor falla?".
- Firma: `final class ElevatorSystem implements AutoCloseable { ElevatorSystem(int floors, int cars, Clock clock); CompletableFuture<Trip> request(int from, int to); Snapshot snapshot(); void fail(int car); }`
- Diseño exigido: el **despachador es el único que escribe** el estado de asignación (un hilo que consume una
  `BlockingQueue` **acotada** de eventos: peticiones, llegadas a piso, fallas, heartbeats); las cabinas son hilos (o
  hilos virtuales) que solo reportan eventos; los lectores ven **snapshots inmutables** (records) publicados en un
  `AtomicReference`; la asignación elige la cabina con menor costo estimado (distancia y dirección); una cabina sin
  heartbeat en 500 ms se da por caída y sus peticiones vuelven a asignarse.
- **Se verifica con:** pruebas unitarias del algoritmo de asignación sobre snapshots (sin hilos); una carga de 10,000
  peticiones de 200 "usuarios" concurrentes con 2 y 4 cabinas que verifica que **cada petición se atiende exactamente
  una vez** (un registro de entregas por id), que nadie espera más de un tope razonable, y que con una cabina que falla
  a mitad todas las peticiones igual se atienden; la cola acotada aplica contrapresión (las peticiones que no caben
  se rechazan con un error claro, nunca se pierden en silencio); todo con un `Clock` controlable para que las pruebas
  no dependan del tiempo real; y un `NOTAS.md` con el diagrama de clases y la respuesta de entrevista.

[↑ Volver al índice](#índice)
