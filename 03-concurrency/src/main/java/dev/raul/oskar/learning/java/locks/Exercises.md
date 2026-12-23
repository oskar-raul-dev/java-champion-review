# Ejercicios: sincronización

<!-- toc -->
## Índice

- [Ejercicios: sincronización](#ejercicios-sincronización)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `locks` · **Guía:** [`docs/lessons/03-concurrency/02-locks.md`](../../../../../../../../../../docs/lessons/03-concurrency/02-locks.md) ·
> **Dónde se resuelven:** `locks/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../locks/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 03-concurrency/pom.xml test -Dtest='**/locks/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎯 = prioritario** (ruta corta) · **🎤** = pregunta
> típica de entrevista · **⚡** = miniproyecto que cierra esta lección y `jmm` · `[9]` = versión de Java en que llegó ·
> `EJ-NN` = ítem de *Effective Java*. Cada ejercicio trae firma sugerida y los casos que su prueba debe cubrir como
> mínimo. **Toda prueba concurrente lleva plazo** y usa `ConcurrencyHarness` de la lección `jmm`; el stock es el de la
> [Tienda](../../../../../../../../../../docs/Casos.md#invariantes) (invariante 3: sin sobreventa). El 26 se
> agregó después y va dentro de su nivel; el ⚡ es el 25.

**Prioritarios (🎯):** 02, 06, 10, 13, 17, 21. **Entrevista (🎤):** 02, 06, 10, 13, 17, 24.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 Reentrancia.** Un `Inventory` con dos métodos `synchronized` donde uno llama al otro; demuestra que no se
interbloquea (reentrancia) y que con un `Semaphore(1)` como "lock" sí.
- Firma: `final class Inventory { synchronized boolean reserveAll(Map<String, Integer> lines); synchronized boolean reserve(String sku, int units); }`
- Casos: `reserveAll` llama a `reserve`; la versión con semáforo se cuelga (detéctalo con plazo y explica por qué un
  semáforo no es reentrante).

**02 🟢 🎯 🎤 `synchronized` frente a `ReentrantLock`.** Reescribe un `CartService` con `synchronized` usando
`ReentrantLock` y lista en un comentario qué da cada uno (`tryLock`, `lockInterruptibly`, equidad, varias
`Condition`, `unlock` manual) y cuándo elegirías cada uno.
- Firma: dos versiones de `final class CartService { void add(String sku, int qty); int count(); }`
- Casos: las dos dan el mismo resultado con 16 hilos; la versión con lock siempre suelta en `finally` (provoca una
  excepción dentro y muestra que otro hilo puede tomar el lock después).

**03 🟢 `wait` en `while`.** Un `PaymentGate` que bloquea hasta que el pago esté aprobado, con `wait`/`notifyAll`;
escribe la versión con `if` y explica en un comentario los dos casos en que falla (despertar espurio y otro hilo que
se adelanta).
- Firma: `final class PaymentGate { synchronized void awaitApproval() throws InterruptedException; synchronized void approve(); }`
- Casos: varios hilos esperan y todos pasan tras `approve`; `awaitApproval` después de aprobado no espera.

**04 🟢 `CountDownLatch`.** El servicio de pedidos no acepta tráfico hasta que tres dependencias (catálogo, stock,
pagos) arrancan en paralelo.
- Firma: `static boolean startAll(List<Runnable> dependencies, Duration timeout)`
- Casos: las tres arrancan; una se tarda más que el plazo (devuelve `false`); una lanza (no debe colgar al resto).

**05 🟢 `Semaphore` como límite.** Máximo 3 llamadas simultáneas a la pasarela de pago; cuenta el máximo de
concurrencia observado con 20 hilos.
- Firma: `final class GatewayLimiter { <T> T call(Callable<T> task) throws Exception; int maxObserved(); }`
- Casos: `maxObserved() <= 3`; una tarea que lanza devuelve el permiso (`release` en `finally`); el bug de hacer
  `release` sin `acquire` (los permisos crecen).

**06 🟢 🎯 🎤 Deadlock en un thread dump.** Provoca el deadlock de las transferencias de la lección, toma un thread
dump con `jstack <pid>` o `jcmd <pid> Thread.print` y pega en `NOTAS.md` la sección "Found one Java-level deadlock"
explicando cada línea.
- Firma: `Ex06DeadlockTest` que provoca el deadlock con hilos con nombre y lo detecta con `ThreadMXBean`.
- Casos: los dos hilos aparecen en `findDeadlockedThreads`; en `NOTAS.md`, el dump y las cuatro condiciones de
  Coffman señaladas.

**07 🟢 Estados de hilo.** Provoca y verifica los seis estados: `NEW`, `RUNNABLE`, `BLOCKED`, `WAITING`,
`TIMED_WAITING`, `TERMINATED`.
- Firma: `Ex07ThreadStatesTest`.
- Casos: un hilo esperando un `ReentrantLock` está en `WAITING` (no `BLOCKED`): explica en un comentario por qué
  (`LockSupport.park`).

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Cola acotada con `Condition`.** La cola de pedidos por despachar con capacidad fija, con `ReentrantLock` y dos
condiciones, más `offer(item, timeout)` y `poll(timeout)`.
- Firma: `final class DispatchQueue<T> { void put(T t); T take(); boolean offer(T t, Duration d); T poll(Duration d); }`
- Casos: productores y consumidores no pierden ni duplican elementos; `offer` en cola llena vence; `poll` en cola
  vacía vence; `put` interrumpido lanza `InterruptedException`.

**09 🟡 `ReadWriteLock` para el catálogo.** Un catálogo con muchas lecturas y pocas escrituras con
`ReentrantReadWriteLock`; mide contra `synchronized` con 15 lectores y 1 escritor.
- Firma: `final class Catalog { Product get(String sku); void put(Product p); }`
- Casos: resultados correctos; con muchas lecturas, el `ReadWriteLock` permite lectores simultáneos (cuéntalos); la
  inanición del escritor sin equidad (explícala en un comentario).

**10 🟡 🎯 🎤 Subir de lectura a escritura.** Un `getOrLoad(sku)` que lee con el lock de lectura y, si no está, intenta
tomar el de escritura **sin soltar** el de lectura. Demuestra el interbloqueo (con plazo) y arréglalo: soltar,
tomar el de escritura y **volver a comprobar**.
- Firma: `Product getOrLoad(String sku, Function<String, Product> loader)`
- Casos: la versión rota se cuelga (detectado con `tryLock` con plazo); la arreglada carga una sola vez aunque 16
  hilos la pidan a la vez.

**11 🟡 `StampedLock` optimista.** Una posición de un repartidor (`x`, `y`) leída con lectura optimista y escrita a
menudo; cuenta cuántas lecturas optimistas fallan la validación.
- Firma: `final class CourierPosition { void move(double dx, double dy); double distanceFromOrigin(); }`
- Casos: `distanceFromOrigin` nunca combina un `x` y un `y` de momentos distintos (valida con una invariante, por
  ejemplo `x == y` si siempre se mueven igual); con escrituras frecuentes hay validaciones fallidas.

**12 🟡 `CyclicBarrier` por fases.** Una simulación de cierre de día en tres fases (sumar ventas por sucursal,
consolidar, publicar), con una barrera entre fases y su acción.
- Firma: `static Report closeDay(List<Branch> branches) throws Exception`
- Casos: ninguna sucursal empieza la fase 2 antes de que todas terminen la 1; si una sucursal falla, la barrera se
  rompe y el cierre lanza con la causa.

**13 🟡 🎯 🎤 CAS y `updateAndGet`.** Un `TopSale` que guarda la venta más alta con `AtomicReference.updateAndGet`, y
demuestra que si la función tiene un efecto secundario (registrar en una lista) se repite.
- Firma: `final class TopSale { void offer(Sale s); Sale top(); }`
- Casos: con 16 hilos el máximo es correcto; la lista de "registros" tiene más entradas que ofertas; la versión sin
  efecto secundario.

**14 🟡 ABA en una pila sin locks.** Una pila de Treiber (lock-free) con `AtomicReference<Node>`, el escenario ABA
(con nodos reusados de un pool) que la corrompe, y el arreglo con `AtomicStampedReference`.
- Firma: `final class LockFreeStack<T> { void push(T t); T pop(); }`
- Casos: 8 hilos con push y pop no pierden elementos (sin reuso de nodos); el escenario ABA forzado paso a paso con
  dos hilos y latches; la versión con sello lo detecta.

**15 🟡 `Phaser` dinámico.** Despacho de pedidos en olas donde el número de repartidores cambia entre olas
(`register`/`arriveAndDeregister`).
- Firma: `static int runWaves(int waves, IntUnaryOperator couriersPerWave)`
- Casos: tres olas con 2, 5 y 1 repartidores; nadie empieza la ola siguiente antes de tiempo; el número de fase al
  final.

**16 🟡 `LockSupport`.** Un `OneShotSignal` mínimo con `LockSupport.park`/`unpark` y un hilo dueño; demuestra que
`unpark` antes de `park` no se pierde (el permiso).
- Firma: `final class OneShotSignal { void await(); void signal(); }`
- Casos: `signal` antes de `await` no bloquea; `await` sin `signal` se queda parado (con plazo); despertares espurios
  manejados con un bucle.

**26 🟡 `Exchanger` y doble búfer.** Un generador de etiquetas de envío llena un búfer mientras la impresora vacía
otro, y los intercambian con un `Exchanger` cuando los dos terminan.
- Firma: `static List<String> printAll(List<Order> orders, int bufferSize)`
- Casos: se imprimen todas las etiquetas en orden; el último búfer incompleto también se imprime; si un lado se
  interrumpe, el otro no se queda esperando para siempre (`exchange` con plazo).

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**17 🟠 🎯 🎤 Orden global de locks.** Transferencias entre N cuentas al azar con 16 hilos: la versión ingenua se
interbloquea; ordena por id. Luego quita los ids y ordena por `System.identityHashCode`, con un lock de desempate
para los empates, y explica por qué `hashCode` no basta.
- Firma: `static void transfer(Account from, Account to, long cents)` en tres versiones.
- Casos: la ingenua se interbloquea en algún momento (detecta con `ThreadMXBean` y plazo); la ordenada nunca, y el
  dinero total se conserva; fuerza un empate de `identityHashCode` con un comparador inyectado para probar el lock de
  desempate.

**18 🟠 Livelock.** Dos hilos que, al no conseguir el segundo lock, sueltan el primero y reintentan de inmediato y
de forma simétrica, sin avanzar nunca. Provócalo y arréglalo con espera aleatoria.
- Firma: `static int attemptsUntilSuccess(boolean randomBackoff, Duration budget)`
- Casos: sin espera aleatoria, muchos intentos (o ninguno exitoso en el presupuesto); con espera, éxito rápido.
  Explica en un comentario la diferencia entre deadlock, livelock e inanición.

**19 🟠 Inanición con un lock injusto.** Un hilo "lento" compite por un `ReentrantLock` no equitativo contra 8 hilos
que lo toman y sueltan en un bucle cerrado; mide cuántas veces lo consigue el lento con equidad y sin ella.
- Firma: `static int slowThreadAcquisitions(boolean fair, Duration duration)`
- Casos: con equidad el lento lo consigue mucho más; el costo en rendimiento total de la equidad.

**20 🟠 Lock de mark word.** Con JOL (o, si no lo fijas aún, con la explicación y `-XX:+PrintFlagsFinal`), muestra cómo
cambia el encabezado de un objeto al usarlo como monitor: sin lock, ligero (thin) y pesado (inflado), y por qué el
biased locking desapareció (`[dep 15]` `[rm 18]`).
- Firma: `Ex20MarkWordTest` (o un `NOTAS.md` con la salida de JOL).
- Casos: los tres estados con su patrón de bits; un `hashCode` de identidad que impide ciertos estados.

**21 🟠 🎯 Reservas sin sobreventa a fondo.** Reserva de varias líneas a la vez (todo o nada) sobre un stock por SKU con
un lock por SKU, sin deadlock (orden por SKU) y sin sobreventa con 64 hilos.
- Firma: `final class MultiSkuStock { boolean reserveAll(Map<String, Integer> lines); }`
- Casos: 64 hilos con pedidos de 1 a 3 líneas al azar; nunca un stock negativo; la suma de lo reservado más lo
  disponible se conserva; ningún deadlock (plazo).

**22 🟠 `VarHandle` con modos de acceso `[9]`.** Un `SpinLock` con `VarHandle.compareAndSet` y `setRelease`, con
`Thread.onSpinWait`, comparado con `ReentrantLock` en secciones críticas muy cortas y muy largas.
- Firma: `final class SpinLock { void lock(); void unlock(); }`
- Casos: exclusión mutua correcta con 8 hilos; con secciones largas el spin lock quema CPU (mídelo con
  `ThreadMXBean`).

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**23 🔴 Detector de deadlocks propio.** Un `TrackedLock` que envuelve `ReentrantLock` y mantiene un grafo de "quién
espera a quién"; al pedir un lock, detecta si cerraría un ciclo y lanza en lugar de interbloquearse.
- Firma: `final class TrackedLock { void lock() throws DeadlockException; void unlock(); }`
- Casos: el escenario de las dos transferencias lanza `DeadlockException` en uno de los dos hilos con el ciclo en el
  mensaje; un ciclo de tres hilos; ningún falso positivo en 10,000 transferencias ordenadas.

**24 🔴 🎤 Revisión: el lock que se queda tomado.** Un servicio de pagos con `lock.lock()` y el `unlock()` al final
del método, fuera de un `finally`, más un `synchronized` sobre un `String` interno (`"payments"`). Encuentra con
pruebas los tres problemas (lock tomado tras una excepción, monitor compartido con cualquier otro código que use el
mismo literal, y cómo se ve en un thread dump) y reescríbelo.
- Firma: `final class PaymentService { Receipt charge(Order o); }`
- Casos: tras una excepción, otro hilo no puede cobrar (con plazo); dos clases distintas que hacen
  `synchronized ("payments")` se bloquean entre sí; la versión arreglada pasa todo.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**25 ⚡ Reordenamientos reales con jcstress** (cierra `jmm` y `locks`). Un módulo de pruebas jcstress que demuestra en
tu máquina lo que el JMM permite y lo que prohíbe.
- Dónde: un proyecto Maven aparte en `03-concurrency/practice-jcstress/` (fuera del agregador, como los de Gradle), con
  el arquetipo de jcstress; la versión de jcstress se fija en `docs/Versions.md` al resolverlo.
- Pruebas mínimas, cada una con `@Outcome` para los resultados aceptables, interesantes y prohibidos:
  1. **Dekker** (`x = 1; r1 = y` / `y = 1; r2 = x`): `(0, 0)` aparece sin `volatile` y desaparece con él.
  2. **Publicación insegura**: un objeto con campos no `final` publicado en un campo normal; se ven campos en cero.
     Con campos `final`, no.
  3. **Double-checked locking** sin `volatile` frente a con `volatile`.
  4. **`count++`** con dos actores: se observa `1`; con `AtomicInteger`, solo `2`.
  5. **Word tearing** de `long` sin `volatile` (en 64 bits no aparece: documéntalo).
  6. **Bandera de parada** con `@JCStressTest(Mode.Termination)`: sin `volatile` no termina; con opaque, sí.
  7. **`StampedLock`** optimista sin validar frente a validado.
- **Se verifica con:** el reporte HTML de jcstress de cada prueba guardado en `practice-jcstress/results/`, un
  `NOTAS.md` con la tabla de resultados observados en tu máquina (arquitectura y JDK incluidos) y la explicación de
  cada resultado "interesante" con la regla del JMM que lo permite o lo prohíbe; y una corrida con `-XX:+UseSerialGC
  -Xint` comparada con la normal.

[↑ Volver al índice](#índice)
