# 06 · `concurrencyproblems` — Problemas clásicos y patrones de concurrencia

<!-- toc -->
## Índice

- [06 · `concurrencyproblems` — Problemas clásicos y patrones de concurrencia](#06--concurrencyproblems--problemas-clásicos-y-patrones-de-concurrencia)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Cómo se prueba una carrera](#1-cómo-se-prueba-una-carrera)
    - [2. Check-then-act](#2-check-then-act)
    - [3. Productor-consumidor y lectores-escritores](#3-productor-consumidor-y-lectores-escritores)
    - [4. Filósofos y transferencias](#4-filósofos-y-transferencias)
    - [5. Estampida y single-flight](#5-estampida-y-single-flight)
    - [6. Limitar la tasa](#6-limitar-la-tasa)
    - [7. Publicar después de guardar: el outbox](#7-publicar-después-de-guardar-el-outbox)
    - [8. Duplicados con réplicas: idempotencia](#8-duplicados-con-réplicas-idempotencia)
    - [9. Cuando la concurrencia sale del proceso](#9-cuando-la-concurrencia-sale-del-proceso)
    - [10. Patrones de concurrencia](#10-patrones-de-concurrencia)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `03-concurrency` · **Paquete:** `dev.raul.oskar.learning.java.concurrencyproblems` · **Lección:** 25 de 79 · 🎯
**Enlaces:** [temario](../../Temario.md#03--concurrencyproblems--problemas-clásicos-y-patrones-de-concurrencia) · [ejercicios](../../../03-concurrency/src/main/java/dev/raul/oskar/learning/java/concurrencyproblems/Exercises.md) · [código](../../../03-concurrency/src/main/java/dev/raul/oskar/learning/java/concurrencyproblems/) · [pruebas](../../../03-concurrency/src/test/java/dev/raul/oskar/learning/java/concurrencyproblems/ConcurrencyProblemsTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-22.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo resolver los problemas clásicos de concurrencia y, sobre todo, cómo **demostrar** con una prueba que la carrera
existe y que el arreglo la quita. Y los dos problemas que salen en entrevistas de backend: el evento que se publica
antes de que el commit falle, y el pago que se cobra dos veces con varias réplicas.

[↑ Volver al índice](#índice)

## Teoría

### 1. Cómo se prueba una carrera

Una carrera que no se ve en la prueba no está arreglada: está escondida. La receta de esta lección (sobre
`ConcurrencyHarness` de `jmm`):

1. **Pistoletazo de salida**: todos los hilos arrancan a la vez.
2. **Agrandar la ventana**: en la vida real, entre el "check" y el "act" hay una consulta a la base de ~1 ms; en la
   prueba se simula con `LockSupport.parkNanos(1_000_000)`. Con una ventana de nanosegundos (`Thread.onSpinWait`) la
   carrera casi nunca aparece: así fallaron las primeras versiones de las pruebas de esta lección.
3. **Repetir con tope**: "en 50 intentos, algún email quedó duplicado".
4. **Plazo en todo**, y una prueba aparte que demuestra el arreglo con la misma carga.

### 2. Check-then-act

"Si no existe, crear" (`existsByEmail` y luego `save`) son dos pasos. Entre los dos, otro hilo hace lo mismo y quedan
dos clientes con el mismo email (`CheckThenAct.BrokenRegistry`), aunque cada operación por separado sea segura (un
`ConcurrentHashMap`). El arreglo es **una sola operación atómica** que decide quién gana:

- En memoria: `putIfAbsent`, `computeIfAbsent`, `merge` (`CheckThenAct.AtomicRegistry`).
- Con varias réplicas: la **restricción `UNIQUE`** en la base es el árbitro; el segundo `INSERT` falla y se traduce a
  "ya existe".

### 3. Productor-consumidor y lectores-escritores

- **Productor-consumidor**: a mano con `wait`/`notifyAll` en `while` (lección `locks`), o con una `BlockingQueue`
  acotada, que además aplica contrapresión. Para apagar, una *poison pill* **por consumidor**.
- **Lectores-escritores**: `ReadWriteLock`, `StampedLock` o, si las escrituras son raras y el dato cabe entero en
  memoria, **copy-on-write**: un `AtomicReference<Map>` que se reemplaza por un mapa nuevo e inmutable; los lectores no
  toman ningún lock y nunca ven un estado a medias.

### 4. Filósofos y transferencias

Los dos son el mismo problema: tomar dos recursos en un orden que depende de quién llega. Las soluciones
(`DiningPhilosophers`, y `Deadlocks` en `locks`):

- **Orden global**: todos toman primero el recurso de menor número (el último filósofo toma primero el derecho).
- **Portero**: un `Semaphore(N-1)` que nunca deja sentarse a todos a la vez, así que siempre alguien puede comer.
- **`tryLock` con espera aleatoria**: suelta y reintenta; sin la parte aleatoria, livelock.

### 5. Estampida y single-flight

Cuando una entrada de caché vence y mil peticiones llegan a la vez, las mil van a la base: una **estampida**. Un caché
*single-flight* guarda en el mapa el **`CompletableFuture`** de la carga, no el valor: la primera petición crea el
futuro y carga; las demás encuentran el futuro y esperan su resultado (`SingleFlightCache`: cien hilos, una carga).
Si la carga falla, el futuro se **quita** del mapa para que el siguiente reintente, en lugar de cachear el error.

### 6. Limitar la tasa

- **Token bucket**: un balde de N fichas que se rellena a tasa fija; cada petición gasta una. Permite ráfagas hasta N
  y una tasa media fija (`TokenBucket`, probado con un `Clock` que avanza a mano, sin dormir).
- **Leaky bucket**: una cola que se vacía a tasa fija; suaviza las ráfagas en lugar de dejarlas pasar.
- Un limitador **local** con varias réplicas multiplica el límite por el número de réplicas: o se reparte el cupo, o
  hace falta un limitador compartido (ejercicio 17).

→ [Token bucket][token-bucket] (Wikipedia)

### 7. Publicar después de guardar: el outbox

La pregunta de entrevista: *"si `save()` se llama antes de `publish()`, ¿cómo puede ocurrir un error de base de datos
después de publicar?"*. Porque dentro de una transacción, `save()` **no es definitivo hasta el commit**, y el commit
puede fallar: un error de serialización, un deadlock detectado por la base, una restricción diferida, la conexión que
se cae. Si el evento ya salió al broker, el resto del sistema se enteró de un pedido que no existe
(`Outbox.placeAndPublishInline`, que `ConcurrencyProblemsTest.PublishAfterSave` demuestra con un commit que falla).

El patrón **transactional outbox**:

1. El evento se guarda en una tabla `outbox` **en la misma transacción** que el pedido: o se guardan los dos, o
   ninguno (`placeWithOutbox`).
2. Un **relevo** lee la outbox después del commit, publica y marca lo publicado (`relay`).
3. Si el relevo se cae entre publicar y marcar, publica otra vez: la entrega es **al menos una vez**, así que los
   **consumidores deduplican** por id de evento (`IdempotentConsumer`).

→ [*Transactional outbox*][outbox] (microservices.io)

### 8. Duplicados con réplicas: idempotencia

Un worker con 5 réplicas consume mensajes "cobrar pedido" con entrega al menos una vez: el mismo mensaje puede llegar
a dos réplicas. "¿Ya se cobró? Si no, cobrar" es otro check-then-act, ahora entre procesos: las dos réplicas pasan la
comprobación y el cliente paga dos veces (`IdempotentPayments.NaiveWorker`, la invariante 4 de
[`Casos.md`](../../Casos.md#invariantes)).

El arreglo es **reclamar la clave de idempotencia de forma atómica** antes de hacer el efecto (`tryClaim`): en
producción, un `INSERT` en una tabla con la clave como `UNIQUE`, o un `UPDATE payments SET status = 'PROCESSING' WHERE
id = ? AND status = 'PENDING'` y mirar cuántas filas cambió. Solo quien reclamó cobra (`ClaimingWorker`: 5 réplicas,
1,000 mensajes repetidos, cada pedido cobrado una vez). La clave la manda el cliente (`Idempotency-Key`) para que sus
reintentos también sean seguros.

→ [*Making retries safe with idempotent APIs*][aws-idempotency] (Amazon Builders' Library)

### 9. Cuando la concurrencia sale del proceso

Con 12 réplicas, un `synchronized` protege solo a los hilos de una réplica. La exclusión mutua tiene que vivir en un
lugar compartido:

| Técnica | Cómo | Cuidado con |
|---|---|---|
| Optimistic locking | Columna `version`: `UPDATE … WHERE version = ?`; si no cambió ninguna fila, reintentar | Muchos conflictos con mucha contención |
| Condición en la sentencia | `UPDATE stock SET units = units - ? WHERE sku = ? AND units >= ?` | Solo sirve si la regla cabe en una sentencia |
| `SELECT … FOR UPDATE SKIP LOCKED` | Cada réplica toma filas que nadie tiene; ideal para colas de trabajos en la base | Transacciones largas retienen las filas |
| Lock distribuido (Redisson `RLock`) | Un lock en Redis con *lease* | Pausas de GC y relojes: un lease vencido deja a dos "dueños" (usa tokens de fencing) |
| Un solo escritor | Una cola de reservas con un consumidor | Ese consumidor es el cuello de botella |

→ [*How to do distributed locking*][kleppmann] (Martin Kleppmann) · [`SELECT … FOR UPDATE`][pg-select] (PostgreSQL)

### 10. Patrones de concurrencia

Los de *Pattern-Oriented Software Architecture* vol. 2 y *Concurrent Programming in Java* de Doug Lea, con un ejemplo
de la tienda cada uno en los ejercicios: *immutable object* (snapshots), *monitor object* (`synchronized`), *guarded
suspension* (esperar a que llegue el paquete), *balking* (si ya corre, no hacer nada), *thread-per-message*, *worker
thread*, *future*, *two-phase termination* (apagado en dos fases), *active object* (un hilo dueño del estado),
*half-sync/half-async*, *leader/followers* y *thread-specific storage* (`ThreadLocal`). El ⚡ de los ascensores combina
varios: un *single writer* que consume una cola acotada, snapshots inmutables para los lectores y heartbeats para
detectar fallas.

→ [*Concurrent Programming in Java*][cpj] (Doug Lea) · [POSA 2][posa2] (Douglas Schmidt y otros)

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 03-concurrency/pom.xml exec:java -Dlesson=concurrencyproblems        # el recorrido de Main (outbox)
./mvnw -f 03-concurrency/pom.xml test -Dtest='ConcurrencyProblemsTest'          # las pruebas de la lección
./mvnw -f 03-concurrency/pom.xml test -Dtest='**/concurrencyproblems/**/*Test'  # la lección y tus ejercicios de practice/
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `CheckThenAct.java`: la versión rota, la ventana de 1 ms y `putIfAbsent`.
2. `SingleFlightCache.java`: el futuro en el mapa y el error que no se cachea.
3. `TokenBucket.java` y `DiningPhilosophers.java`: tasa con reloj inyectado y las dos soluciones de los filósofos.
4. `Outbox.java`: corre `Main` y mira el evento publicado de un pedido que no existe; luego la outbox y el relevo.
5. `IdempotentPayments.java`: el cobro doble y `tryClaim`.
6. `ConcurrencyProblemsTest.java`: cada problema con su carrera forzada y su arreglo.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `CheckThenAct.java` | "Si no existe, crear" roto y con una operación atómica | `BrokenRegistry`, `AtomicRegistry`, `register` | `ConcurrencyProblemsTest.CheckThenActRaces` |
| `SingleFlightCache.java` | Caché contra la estampida | `get`, `loads` | `ConcurrencyProblemsTest.Stampede` |
| `TokenBucket.java` | Limitador de tasa con `Clock` inyectado | `tryAcquire` | `ConcurrencyProblemsTest.RateLimiting` |
| `DiningPhilosophers.java` | Orden global y portero | `Strategy`, `eat`, `meals` | `ConcurrencyProblemsTest.Philosophers` |
| `Outbox.java` | Publicar antes del commit, outbox, relevo al menos una vez, consumidor idempotente | `placeAndPublishInline`, `placeWithOutbox`, `relay`, `IdempotentConsumer` | `ConcurrencyProblemsTest.PublishAfterSave` |
| `IdempotentPayments.java` | Cobro doble con réplicas y reclamo atómico de la clave | `Gateway`, `NaiveWorker`, `ClaimingWorker`, `tryClaim` | `ConcurrencyProblemsTest.DuplicatePayments` |
| `Main.java` | Recorrido corto (outbox) | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [`SELECT` (PostgreSQL)][pg-select]: la cláusula de bloqueo, con `FOR UPDATE` y `SKIP LOCKED`.
- [Locks de Redisson][redisson]: `RLock`, *lease time* y vigilancia.

**Lecturas**

- [*Transactional outbox*][outbox] (Chris Richardson, microservices.io).
- [*Making retries safe with idempotent APIs*][aws-idempotency] (Amazon Builders' Library).
- [*How to do distributed locking*][kleppmann] (Martin Kleppmann): por qué un lock distribuido con lease no basta sin
  tokens de fencing.
- [*Exponential Backoff And Jitter*][brooker] (Marc Brooker): la espera aleatoria de los reintentos, bien medida.
- [*Concurrent Programming in Java*][cpj] (Doug Lea) y [POSA 2][posa2]: los patrones del apartado 10.
- [Filósofos comensales][philosophers] y [token bucket][token-bucket] (Wikipedia).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 11 pruebas (`ConcurrencyProblemsTest`, estables en tres corridas); 25 ejercicios (6 🎯, 6 🎤) y
  el ⚡ de los ascensores; 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[outbox]: https://microservices.io/patterns/data/transactional-outbox.html
[pg-select]: https://www.postgresql.org/docs/current/sql-select.html
[redisson]: https://redisson.org/docs/data-and-services/locks-and-synchronizers/
[aws-idempotency]: https://aws.amazon.com/builders-library/making-retries-safe-with-idempotent-APIs/
[kleppmann]: https://martin.kleppmann.com/2016/02/08/how-to-do-distributed-locking.html
[brooker]: https://brooker.co.za/blog/2015/03/21/backoff.html
[cpj]: https://gee.cs.oswego.edu/dl/cpj/
[posa2]: https://www.dre.vanderbilt.edu/~schmidt/POSA/POSA2/
[philosophers]: https://en.wikipedia.org/wiki/Dining_philosophers_problem
[token-bucket]: https://en.wikipedia.org/wiki/Token_bucket
