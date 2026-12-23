# 07 · `resilience` — Resiliencia en Java puro

<!-- toc -->
## Índice

- [07 · `resilience` — Resiliencia en Java puro](#07--resilience--resiliencia-en-java-puro)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Cómo un servicio lento tumba a los demás](#1-cómo-un-servicio-lento-tumba-a-los-demás)
    - [2. Timeouts en todo](#2-timeouts-en-todo)
    - [3. Retry con backoff y jitter](#3-retry-con-backoff-y-jitter)
    - [4. Circuit breaker](#4-circuit-breaker)
    - [5. Bulkhead](#5-bulkhead)
    - [6. Rate limiting, load shedding y fallback](#6-rate-limiting-load-shedding-y-fallback)
    - [7. Cachés y datos viejos](#7-cachés-y-datos-viejos)
    - [8. Métricas](#8-métricas)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `03-concurrency` · **Paquete:** `dev.raul.oskar.learning.java.resilience` · **Lección:** 26 de 79
**Enlaces:** [temario](../../Temario.md#03--resilience--resiliencia-en-java-puro) · [ejercicios](../../../03-concurrency/src/main/java/dev/raul/oskar/learning/java/resilience/Exercises.md) · [código](../../../03-concurrency/src/main/java/dev/raul/oskar/learning/java/resilience/) · [pruebas](../../../03-concurrency/src/test/java/dev/raul/oskar/learning/java/resilience/ResilienceTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo evitar que un proveedor lento o caído tumbe a tu servicio, con las piezas que Resilience4j empaqueta, escritas
a mano para ver qué hacen: timeouts, reintentos con backoff y jitter, circuit breaker, bulkhead, fallback y cachés que
sirven datos viejos. Y cómo se prueba todo lo que depende del tiempo sin dormir: con un `Clock` inyectado.

[↑ Volver al índice](#índice)

## Teoría

### 1. Cómo un servicio lento tumba a los demás

Un proveedor **caído** falla rápido (conexión rechazada) y se nota. Uno **lento** o **mudo** es peor: cada llamada
retiene un hilo esperando. Con un pool de 200 hilos y 50 peticiones por segundo que tardan 30 s, el pool se agota en
4 segundos. A partir de ahí, también esperan las peticiones que no tienen nada que ver con ese proveedor. Si otros
servicios te llaman a ti, se contagian igual: es la **caída en cascada**. Cada pieza de la lección corta un eslabón
de esa cadena.

### 2. Timeouts en todo

El valor por defecto de casi todo en Java es **esperar para siempre**: `HttpClient` sin `timeout`, `Future.get()`
sin plazo, `Socket` sin `setSoTimeout`, `BlockingQueue.take()`. `Timeouts.BlackHole` es un "proveedor" que acepta la
conexión y nunca responde, el peor caso. Con plazo, la petición termina en el tiempo pedido
(`aSilentProviderIsCutByTheRequestTimeout`); sin plazo, el hilo nunca volvería. Hay tres plazos distintos:

| Plazo | Qué corta | En `HttpClient` |
|---|---|---|
| Conexión | No se puede abrir la conexión (host caído, red) | `HttpClient.newBuilder().connectTimeout(...)` |
| Lectura / respuesta | Conectado, pero no responde | `HttpRequest.newBuilder().timeout(...)` |
| Total de la operación | Todo junto, con reintentos incluidos | Tuyo: `CompletableFuture.orTimeout` (`Timeouts.withTimeout`) |

El plazo de cada llamada sale del presupuesto de la petición entera: si el usuario espera 2 s como mucho, una
llamada interna con plazo de 30 s no tiene sentido.

### 3. Retry con backoff y jitter

Reintentar arregla los fallos **transitorios** (una conexión reiniciada, un 503 momentáneo), con tres condiciones
(`Retry`):

- **Solo lo reintentable**: una tarjeta rechazada no se arregla reintentando (`doesNotRetryWhatIsNotRetryableNorBeyondTheLimit`).
- **Solo lo idempotente**: una lectura, o una escritura con **clave de idempotencia**. Un cobro sin ella puede cobrar
  dos veces si la respuesta se perdió (lección `concurrencyproblems`).
- **Con espera creciente y al azar**: el *backoff* exponencial evita martillar a un proveedor que ya está mal, y el
  *jitter* evita que mil clientes que fallaron a la vez reintenten a la vez. `Retry.backoff` usa *full jitter*: un
  tiempo al azar entre 0 y `min(tope, base · 2^intento)` (`backoffGrowsExponentiallyUpToTheCapWithJitter`).

→ [AWS: *Exponential Backoff and Jitter*][aws-jitter]

### 4. Circuit breaker

Si un proveedor falla seguido, seguir llamándolo solo acumula timeouts. El breaker deja de llamarlo un rato y falla
**al instante** (`CircuitBreaker`):

```text
CERRADO ──(N fallos seguidos)──▶ ABIERTO ──(pasa openFor)──▶ SEMIABIERTO ──(la prueba sale bien)──▶ CERRADO
                                    ▲                              │
                                    └─────(la prueba falla)────────┘
```

`opensAfterConsecutiveFailuresAndFailsFast`: tras 3 fallos, la cuarta llamada lanza `OpenException` sin tocar al
proveedor. `halfOpenLetsOneTrialThroughAndClosesOnSuccess` y `aFailedTrialOpensItAgain` usan un `ManualClock` para
"pasar" 30 segundos sin esperar. Resilience4j agrega una ventana deslizante por porcentaje, llamadas lentas contadas
como fallo, varias llamadas de prueba y métricas (ejercicio 10).

→ [Martin Fowler: *CircuitBreaker*][fowler-cb]

### 5. Bulkhead

Como los compartimentos estancos de un barco, un **bulkhead** limita cuántos recursos puede ocupar cada proveedor.
`Bulkheads.fastCallLatency` lo mide. Con un pool de 4 hilos tomado por 4 llamadas lentas, una llamada rápida a otro
proveedor espera unos 400 ms. Con un bulkhead de 2 cupos para el lento, la rápida pasa al instante
(`aSlowProviderStarvesASharedPoolButNotABulkheadedOne`). Se hace con un **semáforo** (`Bulkheads.Bulkhead`; lo que no
consigue lugar se rechaza, `aFullBulkheadRejectsInsteadOfQueueing`) o con **pools separados** por proveedor. Con hilos
virtuales no hay pool que agotar, pero el semáforo sigue haciendo falta para no aplastar al proveedor (lección `loom`).

### 6. Rate limiting, load shedding y fallback

- **Rate limiting**: no pasar de N llamadas por segundo, con el token bucket de `concurrencyproblems`.
- **Load shedding**: cuando el propio servicio está saturado, rechazar rápido (503) lo que no podrá atender a tiempo,
  en vez de aceptarlo todo y responder tarde a todos (ejercicio 12).
- **Fallback**: qué devolver cuando todo falla: un valor viejo de la caché, un valor por defecto marcado como
  estimado o un error claro. Es una decisión de negocio, no técnica.

### 7. Cachés y datos viejos

`StaleCache` es un *cache-aside* con dos plazos. Dentro de `fresh` devuelve sin llamar. Si el proveedor falla y el
valor tiene menos de `staleIfError`, devuelve el viejo en lugar del error (`aStaleValueBeatsAnErrorWithinItsWindow`).
Los problemas típicos de las cachés:

- **Datos viejos**: el usuario ve un precio de hace 10 minutos. Se acota con un TTL y con invalidación por evento.
- **Estampida**: cuando vence una clave popular, cien hilos llaman a la vez. Se resuelve con *single-flight*
  (lección `concurrencyproblems`).
- **Local frente a distribuida**: con varias réplicas, cada caché local tiene su copia y dos usuarios pueden ver
  precios distintos. Una caché distribuida (Redis) unifica, a cambio de otra dependencia de red con sus propios
  timeouts.

### 8. Métricas

Sin métricas no se ve si la resiliencia funciona. Lo mínimo es: latencia p50 y p99 por proveedor, estado del breaker
y cuántas veces se abrió, rechazos del bulkhead, reintentos por llamada y tasa de aciertos de la caché. En Spring
Boot las publica Micrometer; JFR muestra los hilos bloqueados esperando E/S (ejercicio 16).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 03-concurrency/pom.xml exec:java -Dlesson=resilience            # proveedor mudo y caída en cascada
./mvnw -f 03-concurrency/pom.xml test -Dtest='ResilienceTest'              # las pruebas de la lección
./mvnw -f 03-concurrency/pom.xml test -Dtest='**/resilience/**/*Test'      # con tus ejercicios
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Timeouts.java`: el proveedor mudo.
2. `Retry.java` y `CircuitBreaker.java`.
3. `Bulkheads.java`: la caída en cascada medida.
4. `StaleCache.java`.
5. `ResilienceTest.java`, con el `ManualClock`; luego `Main`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Timeouts.java` | Proveedor mudo, plazos de `HttpClient`, `orTimeout` | `BlackHole`, `get`, `withTimeout` | `ResilienceTest.Timeouts_` |
| `Retry.java` | Backoff exponencial con full jitter, qué se reintenta | `backoff`, `call`, `waits` | `ResilienceTest.Retries` |
| `CircuitBreaker.java` | Cerrado, abierto, semiabierto con `Clock` | `State`, `call`, `OpenException` | `ResilienceTest.Breaker` |
| `Bulkheads.java` | Semáforo como bulkhead y la caída en cascada | `Bulkhead`, `fastCallLatency`, `RejectedException` | `ResilienceTest.BulkheadsAndFallbacks` |
| `StaleCache.java` | Cache-aside con valor viejo ante error | `get` | `ResilienceTest.BulkheadsAndFallbacks` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Artículos**

- [AWS: *Exponential Backoff and Jitter*][aws-jitter] (aws.amazon.com): las variantes de jitter medidas.
- [Martin Fowler: *CircuitBreaker*][fowler-cb] (martinfowler.com).
- [Resilience4j: documentación][r4j] (resilience4j.readme.io): la librería de referencia en Java.

**Libros**

- Michael T. Nygard, *Release It!* (2.ª ed., 2018): timeouts, breakers, bulkheads y los antipatrones de estabilidad.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 13 pruebas (`ResilienceTest`, estables en tres corridas); 25 ejercicios (6 🎤) y su ⚡ (mini
  Resilience4j); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[aws-jitter]: https://aws.amazon.com/blogs/architecture/exponential-backoff-and-jitter/
[fowler-cb]: https://martinfowler.com/bliki/CircuitBreaker.html
[r4j]: https://resilience4j.readme.io/docs
