# 02 · `locks` — Sincronización

<!-- toc -->
## Índice

- [02 · `locks` — Sincronización](#02--locks--sincronización)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. `synchronized` y los monitores](#1-synchronized-y-los-monitores)
    - [2. `wait`/`notify` y las condiciones](#2-waitnotify-y-las-condiciones)
    - [3. `ReentrantLock`](#3-reentrantlock)
    - [4. `ReadWriteLock` y `StampedLock`](#4-readwritelock-y-stampedlock)
    - [5. Sincronizadores y sus trampas](#5-sincronizadores-y-sus-trampas)
    - [6. CAS, ABA y `updateAndGet`](#6-cas-aba-y-updateandget)
    - [7. Deadlock, livelock e inanición](#7-deadlock-livelock-e-inanición)
    - [8. Estados de hilo y thread dumps](#8-estados-de-hilo-y-thread-dumps)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `03-concurrency` · **Paquete:** `dev.raul.oskar.learning.java.locks` · **Lección:** 21 de 79 · 🎯
**Enlaces:** [temario](../../Temario.md#03--locks--sincronización) · [ejercicios](../../../03-concurrency/src/main/java/dev/raul/oskar/learning/java/locks/Exercises.md) · [código](../../../03-concurrency/src/main/java/dev/raul/oskar/learning/java/locks/) · [pruebas](../../../03-concurrency/src/test/java/dev/raul/oskar/learning/java/locks/LocksTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-22.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué primitiva de sincronización elegir y cómo no caer en sus trampas: `synchronized` frente a `ReentrantLock`, por qué
`wait` va en un `while`, el interbloqueo de subir de lectura a escritura, los sincronizadores que sorprenden, el
problema ABA, y cómo se ve un deadlock en un thread dump y cómo se evita.

[↑ Volver al índice](#índice)

## Teoría

### 1. `synchronized` y los monitores

Cada objeto tiene un **monitor**. `synchronized` lo toma al entrar y lo suelta al salir, aunque sea por una excepción;
da exclusión mutua y happens-before (lección `jmm`). Es **reentrante**: el hilo que ya lo tiene puede volver a
entrar (un método `synchronized` que llama a otro del mismo objeto).

Por dentro, el estado del lock vive en el **mark word** del encabezado del objeto: sin lock, lock ligero (*thin*, un
CAS sobre el encabezado cuando no hay contención) y lock pesado (*inflado*, un `ObjectMonitor` del sistema cuando hay
contención o `wait`). El *biased locking*, que evitaba hasta el CAS para un solo hilo, se deshabilitó en Java 15 (JEP
374) y se borró en 18: ya no compensaba su complejidad.

`StockReservations.SynchronizedStock` hace el *check-then-act* (comprobar stock y descontar) dentro del mismo lock: con
64 hilos nunca hay sobreventa (`LocksTest.MutualExclusion`).

→ [JEP 374: Deprecate and Disable Biased Locking][jep374]

### 2. `wait`/`notify` y las condiciones

`wait()` suelta el monitor y duerme hasta un `notify`; al despertar, vuelve a competir por el monitor. **Siempre en un
`while`** que revisa la condición, por dos razones:

1. **Despertares espurios**: la especificación permite que `wait` regrese sin `notify`.
2. **Otro hilo se adelanta**: entre el `notify` y la readquisición del monitor, otro consumidor puede tomar el
   elemento.

`notify` despierta a uno cualquiera, quizá del tipo equivocado (un productor cuando hacía falta un consumidor), y el
programa se queda parado; `notifyAll` es lo seguro con un solo monitor. Con `ReentrantLock` hay **varias
`Condition`** (`notFull`, `notEmpty`) y se despierta solo a quien sirve con `signal` (`BoundedBuffer`).

→ [`Object.wait` (Java SE 21)][object]

### 3. `ReentrantLock`

Lo mismo que `synchronized` más:

| Capacidad | Para qué |
|---|---|
| `tryLock()` y `tryLock(plazo)` | Rendirse en lugar de esperar para siempre; base de la evasión de deadlocks |
| `lockInterruptibly()` | Esperar el lock pudiendo ser interrumpido (con `synchronized` no se puede) |
| Equidad (`new ReentrantLock(true)`) | Orden de llegada; evita la inanición a costa de rendimiento |
| Varias `Condition` | Esperas separadas por motivo |
| `isLocked`, `getQueueLength` | Diagnóstico |

El precio: el `unlock()` es manual y **va siempre en `finally`**; un `unlock` olvidado tras una excepción deja el lock
tomado para siempre (ejercicio 24). Regla práctica: `synchronized` por defecto, `ReentrantLock` cuando necesitas una
de las capacidades de la tabla.

→ [`ReentrantLock` (Java SE 21)][reentrantlock] · [*The java.util.concurrent Synchronizer Framework*][aqs] (Doug Lea)

### 4. `ReadWriteLock` y `StampedLock`

`ReentrantReadWriteLock` permite **muchos lectores o un escritor**. Sirve con muchas lecturas largas y pocas
escrituras. Sus trampas:

- **No se puede subir de lectura a escritura**: el escritor espera a que se vayan todos los lectores, incluido él
  mismo, y se interbloquea consigo mismo de inmediato (`ReadWriteTraps.upgradeReadToWrite`, que con un plazo devuelve
  `false`). El patrón correcto: soltar la lectura, tomar la escritura y **volver a comprobar**.
- **Bajar sí**: tomar la de lectura antes de soltar la de escritura (`downgradeWriteToRead`).
- Sin equidad, un flujo continuo de lectores puede dejar **sin turno al escritor**.

`StampedLock` [8] agrega la **lectura optimista**: `tryOptimisticRead` no bloquea, se lee y luego `validate(stamp)`
dice si hubo una escritura en medio; si la hubo, se reintenta con un lock de lectura de verdad
(`ReadWriteTraps.PriceBoard`). Es muy rápido con escrituras raras, pero **no es reentrante** (pedir la escritura
teniendo la lectura se bloquea para siempre) y no tiene `Condition`.

→ [`ReentrantReadWriteLock`][rwlock] · [`StampedLock`][stampedlock] (Java SE 21)

### 5. Sincronizadores y sus trampas

| Sincronizador | Para qué | La trampa |
|---|---|---|
| `Semaphore` | Limitar la concurrencia a N | **No tiene dueño**: cualquiera hace `release` sin `acquire` y los permisos crecen (`Synchronizers.permitsAfterReleaseWithoutAcquire`) |
| `CountDownLatch` | Esperar a que pasen N cosas | **De un solo uso**: llegado a cero, se queda abierto |
| `CyclicBarrier` | N hilos se esperan por rondas | Si uno falla o vence su plazo, queda **`broken`** para todos; su acción corre en el **último hilo que llega** |
| `Phaser` | Fases con participantes dinámicos | Más complejo; para casos que la barrera no cubre |
| `Exchanger` | Dos hilos intercambian objetos | Si uno no llega, el otro espera (usa plazo) |

`LockSupport.park`/`unpark` es la primitiva sobre la que se construyen todos: un permiso por hilo, y un `unpark`
anterior al `park` no se pierde.

→ [`Semaphore`][semaphore] · [`CyclicBarrier`][cyclicbarrier] (Java SE 21)

### 6. CAS, ABA y `updateAndGet`

Los atomics se basan en **CAS** (*compare-and-swap*): "escribe el valor nuevo solo si el actual sigue siendo el que
leí". Si otro hilo lo cambió, se reintenta. Dos trampas:

- **La función de `updateAndGet`/`accumulateAndGet` puede ejecutarse varias veces**, una por cada reintento: tiene que
  ser pura, sin efectos secundarios (`CasTraps.CountingUpdater` cuenta más llamadas que actualizaciones con
  contención).
- **ABA**: un hilo lee `A`, otro cambia a `B` y de vuelta a `A`, y el CAS del primero tiene éxito aunque el estado
  cambió en medio (`abaGoesUnnoticed`). Importa en estructuras con nodos reusados (una pila sin locks). La solución es
  versionar: `AtomicStampedReference` guarda un sello junto al valor (`stampedReferenceDetectsAba`).

→ [`AtomicStampedReference` (Java SE 21)][stamped-ref]

### 7. Deadlock, livelock e inanición

Un **deadlock** necesita las cuatro **condiciones de Coffman**: exclusión mutua, retener y esperar, sin expropiación y
espera circular. Las transferencias de `Deadlocks.transferNaive` toman primero la cuenta de origen: de A a B y de B a
A a la vez se interbloquean. `LocksTest.Deadlock` lo provoca, lo detecta con `ThreadMXBean.findDeadlockedThreads` y lo
deshace interrumpiendo los hilos (por eso usa `lockInterruptibly`). Los dos arreglos rompen una condición cada uno:

- **Orden global de locks** (rompe la espera circular): siempre primero la cuenta de id menor
  (`transferOrdered`). Sin un id, `System.identityHashCode` con un lock de desempate para los empates; `hashCode` no
  sirve porque dos objetos iguales comparten hash.
- **`tryLock` con plazo y espera aleatoria** (rompe retener y esperar): si no consigue el segundo lock, suelta el
  primero y reintenta (`transferWithTryLock`). Sin la espera aleatoria, dos hilos simétricos pueden reintentar al
  unísono para siempre: un **livelock** (ocupados, sin avanzar).

La **inanición** es un hilo que nunca consigue el recurso porque otros siempre se le adelantan (un lock sin equidad,
un escritor frente a un río de lectores).

### 8. Estados de hilo y thread dumps

| Estado | Cuándo | En el thread dump |
|---|---|---|
| `RUNNABLE` | Corriendo o listo (también bloqueado en E/S nativa) | La pila con el código que corre |
| `BLOCKED` | Esperando **un monitor** (`synchronized`) | `waiting to lock <0x…>` y quién lo tiene |
| `WAITING` | `wait()`, `join()`, `LockSupport.park` (locks de `java.util.concurrent`) | `parking to wait for <0x…>` |
| `TIMED_WAITING` | `sleep`, `wait(t)`, `tryLock(t)` | Igual, con plazo |

Un hilo esperando un `ReentrantLock` está en `WAITING`, no en `BLOCKED` (`LocksTest.Deadlock`), porque esos locks se
construyen con `park`. Las firmas en un dump (`jstack <pid>` o `jcmd <pid> Thread.print`): un **deadlock** sale al
final como "Found one Java-level deadlock" con el ciclo; la **contención**, como muchos hilos `BLOCKED` o `WAITING`
sobre el mismo lock; la **inanición**, como un hilo que aparece esperando en dump tras dump. El tutorial `clidebug`
practica la lectura de dumps reales. `LocksTest.ThreadStates` provoca y verifica `BLOCKED`, `WAITING` y
`TIMED_WAITING`.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 03-concurrency/pom.xml exec:java -Dlesson=locks        # el recorrido de Main
./mvnw -f 03-concurrency/pom.xml test -Dtest='LocksTest'          # las pruebas de la lección
./mvnw -f 03-concurrency/pom.xml test -Dtest='**/locks/**/*Test'  # la lección y tus ejercicios de practice/
```

Para ver un deadlock en un thread dump: corre `Ex06DeadlockTest` (ejercicio 6) o un `main` con las dos
transferencias, y en otra terminal `jcmd <pid> Thread.print`.

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `StockReservations.java`: la reserva con `synchronized` y con `ReentrantLock`, y `tryReserve` con plazo.
2. `BoundedBuffer.java`: `wait` en `while` y las dos `Condition`.
3. `ReadWriteTraps.java`: la subida que se interbloquea, la bajada que funciona y la lectura optimista.
4. `Synchronizers.java` y `CasTraps.java`: las trampas de cada sincronizador, ABA y la función que se repite.
5. `Deadlocks.java`: el deadlock y sus dos arreglos.
6. `LocksTest.java`: una clase `@Nested` por tema, con los estados de hilo al final.
7. `Main.java`: el recorrido corto.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `StockReservations.java` | Reservas sin sobreventa con `synchronized` y `ReentrantLock` | `SynchronizedStock`, `LockedStock`, `reserve`, `tryReserve` | `LocksTest.MutualExclusion` |
| `BoundedBuffer.java` | `wait`/`notifyAll` en `while` y `Condition` | `MonitorBuffer`, `ConditionBuffer`, `put`, `take` | `LocksTest.WaitingForConditions` |
| `ReadWriteTraps.java` | Subir y bajar de lectura a escritura; `StampedLock` optimista | `upgradeReadToWrite`, `downgradeWriteToRead`, `PriceBoard` | `LocksTest.ReadWrite` |
| `Synchronizers.java` | Trampas de `Semaphore`, `CountDownLatch` y `CyclicBarrier` | `permitsAfterReleaseWithoutAcquire`, `latchStaysOpen`, `barrierActionThreads`, `barrierBreaksOnTimeout` | `LocksTest.SynchronizerTraps` |
| `CasTraps.java` | La función de `updateAndGet` que se repite; ABA | `CountingUpdater`, `abaGoesUnnoticed`, `stampedReferenceDetectsAba` | `LocksTest.CompareAndSet` |
| `Deadlocks.java` | Deadlock, orden global de locks, `tryLock` con espera aleatoria | `Account`, `transferNaive`, `transferOrdered`, `transferWithTryLock` | `LocksTest.Deadlock` |
| `Main.java` | Recorrido corto | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Paquete `java.util.concurrent.locks`][locks-pkg] (docs.oracle.com, Java SE 21): `Lock`, `Condition`,
  `ReadWriteLock`, `StampedLock` y `LockSupport`.
- [`ReentrantLock`][reentrantlock], [`ReentrantReadWriteLock`][rwlock] (con el ejemplo de bajar de escritura a
  lectura), [`StampedLock`][stampedlock] (con el ejemplo de la lectura optimista), [`Semaphore`][semaphore] y
  [`CyclicBarrier`][cyclicbarrier] (docs.oracle.com, Java SE 21).
- [JEP 374][jep374] (openjdk.org): por qué se quitó el biased locking.

**Lecturas**

- [*The java.util.concurrent Synchronizer Framework*][aqs] (Doug Lea): el diseño de `AbstractQueuedSynchronizer`, la
  base de todos los locks y sincronizadores.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 19 pruebas (`LocksTest`); 25 ejercicios (6 🎯, 6 🎤) y el ⚡ de jcstress, que cierra también
  `jmm`; 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios; jcstress se fija en `docs/Versions.md` al resolver el ⚡.

[↑ Volver al índice](#índice)

[jep374]: https://openjdk.org/jeps/374
[object]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Object.html
[locks-pkg]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/locks/package-summary.html
[reentrantlock]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/locks/ReentrantLock.html
[rwlock]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/locks/ReentrantReadWriteLock.html
[stampedlock]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/locks/StampedLock.html
[semaphore]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/Semaphore.html
[cyclicbarrier]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/CyclicBarrier.html
[stamped-ref]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/atomic/AtomicStampedReference.html
[aqs]: https://gee.cs.oswego.edu/dl/papers/aqs.pdf
