# Ejercicios: resiliencia en Java puro

<!-- toc -->
## Índice

- [Ejercicios: resiliencia en Java puro](#ejercicios-resiliencia-en-java-puro)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `resilience` · **Guía:** [`docs/lessons/03-concurrency/07-resilience.md`](../../../../../../../../../../docs/lessons/03-concurrency/07-resilience.md) ·
> **Dónde se resuelven:** `resilience/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../resilience/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 03-concurrency/pom.xml test -Dtest='**/resilience/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Esta lección no es de la ruta corta: no tiene 🎯. Todo lo que depende del tiempo
> recibe un `Clock` (como `ResilienceTest.ManualClock`) para probarlo sin dormir; lo que necesita un proveedor lento o
> mudo usa `Timeouts.BlackHole` o un `HttpServer` local. Sin Resilience4j: aquí se construye a mano para entenderlo,
> y se compara en los ejercicios marcados.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 El default infinito.** Encuentra cinco lugares del JDK donde la espera por defecto es infinita
(`HttpClient`, `Future.get`, `Socket.getInputStream().read`, `URLConnection`, `BlockingQueue.take`) y ponles plazo.
- Casos: una prueba por lugar contra `BlackHole` o una cola vacía, que termina en menos de 2 s con el plazo. En un
  comentario: por qué es el error de producción más común.

**02 🟢 Los tres timeouts.** Distingue con pruebas el timeout de conexión (a un puerto donde nadie escucha o a una IP
no enrutable), el de lectura (proveedor mudo) y el total (proveedor que responde byte a byte muy lento).
- Casos: cada uno con su excepción y su tiempo; en un comentario, cuál configuras en `HttpClient` y cómo.

**03 🟢 Backoff con números.** Calcula las esperas de un backoff exponencial con base 100 ms y tope 5 s, sin jitter,
con *full jitter* y con *equal jitter*, para 8 intentos.
- Firma: `static List<Duration> delays(Strategy s, int attempts, long seed)`
- Casos: sin jitter, 100, 200, 400… hasta 5 s; con jitter, dentro de los límites de cada intento.

**04 🟢 ¿Qué es idempotente?** Clasifica diez operaciones de la Tienda (leer catálogo, crear pedido, cobrar, cancelar,
reservar stock…) en idempotentes o no, y cómo hacer idempotentes las que no lo son.
- En `NOTAS.md`: la tabla; una prueba que reintenta un cobro con y sin clave de idempotencia (lección
  `concurrencyproblems`).

**05 🟢 🎤 Circuit breaker en una frase.** Usa `CircuitBreaker` delante de un proveedor que falla el 100 % durante 10
llamadas y luego se recupera, y grafica (en texto) los estados en el tiempo.
- Casos: cerrado → abierto → semiabierto → cerrado, con el `ManualClock`. En un comentario: la diferencia con un retry.

**06 🟢 Fallback.** Un precio con tres niveles: el proveedor, la caché vieja y un precio por defecto marcado como
"estimado".
- Firma: `static Price priceOf(String sku)` con `record Price(long cents, boolean estimated)`
- Casos: cada nivel con su prueba; el estimado nunca se usa para cobrar (lanza si se intenta).

**07 🟢 Bulkhead con semáforo.** Limita a 5 las llamadas simultáneas a la pasarela de pago y mide cuántas se rechazan
con 50 llamadas concurrentes.
- Casos: nunca más de 5 adentro (cuéntalo con un `AtomicInteger` y su máximo); con `maxWait` cero se rechazan 45; con
  espera, menos.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Retry que respeta el plazo total.** Un retry que nunca pasa de un plazo total (por ejemplo, 2 s) aunque le
queden intentos, y que no duerme más de lo que queda.
- Firma: `<T> T call(Callable<T> action, Duration budget)`
- Casos: con un proveedor que siempre falla, termina antes de 2 s con la última excepción; con uno que se recupera,
  devuelve el resultado.

**09 🟡 🎤 Caída en cascada.** Simula tres servicios en cadena (A llama a B, B llama a C) con pools de 10 hilos, donde
C se vuelve lento. Muestra cómo A deja de responder y cómo lo evitan timeouts y bulkheads.
- Casos: sin protección, la latencia de A crece hasta el plazo de la prueba; con timeout en B y bulkhead en A, A sigue
  respondiendo a lo que no depende de C. En `NOTAS.md`: la respuesta de entrevista.

**10 🟡 Circuit breaker por porcentaje.** Una versión con ventana deslizante de las últimas N llamadas que abre si
fallan más del X %, y cuenta como fallo una llamada lenta.
- Firma: `final class RateCircuitBreaker`
- Casos: 10 llamadas con 4 fallos y umbral 50 % no abre; con 6, sí; una llamada de 2 s con umbral de lentitud de 1 s
  cuenta como fallo.

**11 🟡 Retry y circuit breaker juntos.** ¿En qué orden se componen? Prueba las dos órdenes con un proveedor caído y
cuenta las llamadas reales.
- Casos: retry por fuera del breaker deja de llamar al proveedor cuando abre; breaker por fuera del retry cuenta un
  "fallo" por cada tanda de reintentos. En un comentario: el orden que usa Resilience4j por defecto.

**12 🟡 Load shedding.** Un servidor que rechaza peticiones (503) cuando su cola de trabajo pasa de un umbral, en lugar
de aceptarlas y responder tarde a todas.
- Firma: `final class SheddingServer implements AutoCloseable` con `HttpServer`
- Casos: bajo una carga mayor a su capacidad, las aceptadas responden rápido y el resto recibe 503 al instante.

**13 🟡 🎤 Caché y datos viejos.** Responde la 🎤 de la lección con código: una caché local con TTL, una invalidación
por evento y la medición de cuánto tiempo un usuario ve un precio viejo.
- Casos: con solo TTL, el precio viejo se ve hasta que vence; con invalidación por evento, se ve hasta que llega el
  evento. En `NOTAS.md`: local frente a distribuida y las métricas que vigilarías (tasa de aciertos, edad del dato).

**14 🟡 Estampida de caché.** Cuando una clave popular vence, 100 hilos llaman al proveedor a la vez. Arréglalo con
*single-flight* (lección `concurrencyproblems`) y con "refresco anticipado probabilístico".
- Casos: sin arreglo, 100 llamadas; con single-flight, una; con refresco anticipado, la clave se renueva antes de
  vencer.

**15 🟡 Rate limiter de salida.** No pasar de 10 llamadas por segundo a un proveedor que cobra por exceso, con un token
bucket compartido por varios hilos.
- Casos: en 3 s no salen más de 30 (más la ráfaga permitida); las llamadas que esperan no consumen CPU.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Métricas de resiliencia.** Instrumenta el breaker, el bulkhead y el retry con contadores e histogramas
propios (llamadas, fallos, rechazos, estado, latencia p50/p99).
- Firma: `final class Metrics { void record(String name, Duration latency, Outcome o); Snapshot snapshot(); }`
- Casos: tras una carga simulada, las cuentas cuadran (llamadas = éxitos + fallos + rechazos); el p99 se calcula con
  un histograma de cubetas fijas.

**17 🟠 🎤 Diseña la resiliencia de un checkout.** El checkout llama a stock, precios, pagos y correo. Decide timeout,
retry, breaker, bulkhead y fallback para cada uno, y defiéndelo.
- En `NOTAS.md`: la tabla con cada decisión y su porqué; una prueba de integración con los cuatro proveedores
  simulados que muestra que una caída del correo no impide pagar.

**18 🟠 Hedging.** Si la respuesta tarda más que el p95, lanzar una segunda petición a otra réplica y quedarse con la
primera que llegue.
- Firma: `static <T> CompletableFuture<T> hedged(Supplier<CompletableFuture<T>> call, Duration after)`
- Casos: con una réplica lenta, la latencia baja al nivel de la rápida; la petición perdedora se cancela; solo para
  operaciones idempotentes.

**19 🟠 Comparar con Resilience4j.** Implementa el mismo escenario con tu breaker y con el de Resilience4j (fija la
versión en `docs/Versions.md`) y compara estados, configuración y métricas.
- Casos: las mismas transiciones con la misma secuencia de fallos; en `NOTAS.md`, qué tiene Resilience4j que el tuyo no.

**20 🟠 Retry seguro con idempotencia.** Un cliente de pagos que reintenta con la misma clave de idempotencia y un
servidor simulado que, a veces, cobra pero pierde la respuesta.
- Casos: con la clave, el cliente reintenta y el servidor cobra una sola vez; sin clave, cobra dos (la prueba lo
  atrapa).

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 "El servicio de precios tarda 30 s y se cae todo".** Reproduce el incidente (un pool compartido, sin
timeouts, con reintentos agresivos) y escribe el informe en cinco partes (tutorial `clidebug`) con la evidencia
(thread dumps con todos los hilos esperando al proveedor) y el arreglo.
- Firma: `NOTAS.md` y `Ex21IncidentTest`
- Casos: la prueba muestra el antes (la latencia del endpoint sano también sube) y el después (no sube).

**22 🔴 Bulkhead con hilos virtuales.** Con hilos virtuales no hay pool que agotar. ¿Sigue haciendo falta el bulkhead?
Demuéstralo con 10,000 llamadas a un proveedor que acepta 20.
- Casos: sin semáforo, el proveedor recibe 10,000 a la vez (y se cae); con semáforo, nunca más de 20 (lección `loom`).

**23 🔴 Backpressure de punta a punta.** Una cadena productor → procesador → proveedor lento con colas acotadas, donde
la lentitud del proveedor frena al productor en lugar de llenar la memoria.
- Casos: la memoria se mantiene acotada (cuenta los elementos en vuelo); el productor baja su ritmo al del proveedor.

**24 🔴 Adaptive concurrency.** Un límite de concurrencia que se ajusta solo según la latencia observada (AIMD: sube de
a uno si va bien, baja a la mitad si la latencia pasa un umbral), como el *concurrency limiter* de Netflix.
- Firma: `final class AdaptiveLimit { boolean tryAcquire(); void release(Duration latency); int limit(); }`
- Casos: con un proveedor que se degrada al pasar de 20 llamadas simultáneas, el límite converge cerca de 20.

**25 🔴 Caos controlado.** Un proxy de fallos inyectables (latencia, errores, respuestas cortadas) delante de un
proveedor simulado, y una batería de pruebas de resiliencia que corre el checkout contra cada tipo de fallo.
- Casos: el checkout mantiene su contrato (o falla rápido con un error claro) ante cada fallo inyectado.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Mini Resilience4j.** Timeout, retry con jitter, circuit breaker y bulkhead **componibles**, con un proveedor
lento simulado y métricas.
- Firma: `interface Policy { <T> T execute(Callable<T> call) throws Exception; }` con implementaciones `Timeout`,
  `RetryPolicy`, `Breaker`, `Bulkhead` y `Policy.compose(Policy... inner)`, más un `Metrics` compartido.
- Requisitos: cualquier orden de composición funciona y el orden recomendado está documentado; el `Clock` y el
  `Random` se inyectan; las políticas son seguras entre hilos; cada una publica métricas (llamadas, fallos, rechazos,
  estado del breaker, latencias) con nombre; una configuración por proveedor desde un `record` de opciones.
- **Se verifica con:** pruebas de cada política por separado con el `ManualClock`; una prueba de la composición
  completa contra un proveedor que alterna fases (sano, lento, caído, recuperado) con las métricas esperadas en cada
  fase; y una carga de 64 hilos que demuestra que el bulkhead nunca deja pasar más de su cupo.

[↑ Volver al índice](#índice)
