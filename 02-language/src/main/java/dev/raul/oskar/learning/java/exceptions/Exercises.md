# Ejercicios: checked, try-with-resources y causas

<!-- toc -->
## Índice

- [Ejercicios: checked, try-with-resources y causas](#ejercicios-checked-try-with-resources-y-causas)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `exceptions` · **Guía:** [`docs/lessons/02-language/07-exceptions.md`](../../../../../../../../../../docs/lessons/02-language/07-exceptions.md) ·
> **Dónde se resuelven:** `exceptions/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../exceptions/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 02-language/pom.xml test -Dtest='**/exceptions/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎯 = prioritario** (ruta corta) · **🎤** = pregunta
> típica de entrevista · **⚡** = miniproyecto que cierra la lección · `[7]` = versión de Java en que llegó ·
> `EJ-NN` = ítem de *Effective Java*. Cada ejercicio trae firma sugerida y los casos que su prueba debe cubrir como
> mínimo. El dominio es el de la [Tienda](../../../../../../../../../../docs/Casos.md).

**Prioritarios (🎯):** 03, 06, 11, 14, 18, 21. **Entrevista (🎤):** 01, 06, 11, 16, 18, 24.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 Checked o unchecked.** Para diez situaciones de la tienda (archivo de catálogo que no existe, SKU mal
formado, sin stock, base caída, `null` donde no debía, pasarela que no responde, índice fuera de rango, pedido ya
cancelado, certificado vencido, JSON inválido), decide checked o unchecked y la excepción estándar o propia. EJ-70,
EJ-72.
- Firma: `Ex01CheckedOrNotTest` con una tabla (`@ParameterizedTest` con `@CsvSource`) y la justificación en
  comentarios.

**02 🟢 Validar parámetros.** `reserve(String sku, int quantity)` que valida con `Objects.requireNonNull`,
`Objects.checkIndex` `[9]` y `IllegalArgumentException`, con mensajes que incluyen el valor recibido. EJ-49, EJ-75.
- Firma: `static void reserve(String sku, int quantity, int maxPerOrder)`
- Casos: `sku` nulo (`NullPointerException` con `"sku"`), cantidad 0, cantidad mayor al máximo; el mensaje de cada
  una.

**03 🟢 🎯 Orden de cierre.** Tres recursos en un try-with-resources, el del medio falla al cerrarse: escribe la
bitácora esperada y las suprimidas.
- Firma: `Ex03CloseOrderTest` (usa `TrackedResource` de la lección o uno propio).
- Casos: orden de apertura y cierre; los tres se cierran aunque uno falle; sin falla en el cuerpo, la excepción del
  cierre es la principal.

**04 🟢 try-with-resources en lugar de try-finally.** Reescribe un método que copia un archivo con dos
`try`/`finally` anidados usando un solo try-with-resources. EJ-9.
- Firma: `static long copy(Path from, Path to) throws IOException`
- Casos: copia correcta (`@TempDir`); origen inexistente; los dos flujos quedan cerrados (con un `InputStream`
  envuelto que cuenta los `close`).

**05 🟢 Multi-catch.** Parsear una línea `sku;cantidad;fecha` que puede fallar con `NumberFormatException` o
`DateTimeParseException`, con un solo `catch` que traduce a `IllegalArgumentException` con la línea y la causa.
- Firma: `static OrderLine parseLine(String line)`
- Casos: línea válida; cantidad no numérica; fecha inválida; la causa original se conserva.

**06 🟢 🎯 🎤 `return` en `finally`.** Predice y demuestra qué devuelven cinco métodos con `try`/`catch`/`finally` y
`return` en distintos lugares (incluido uno que lanza en el `try` y devuelve en el `finally`).
- Firma: `Ex06FinallyTest`.
- Explica en un comentario por qué `-Xlint:finally` avisa y por qué un `return` en `finally` es casi siempre un bug.

**07 🟢 No ignorar excepciones.** Encuentra los tres `catch` vacíos de un método de importación de catálogo y
reemplaza cada uno por lo correcto (registrar y seguir, traducir, o dejar subir). EJ-77.
- Firma: `static ImportReport importCatalog(List<String> lines)`
- Casos: líneas válidas e inválidas; el reporte dice cuáles fallaron y por qué; una `IOException` real no se traga.

**08 🟢 Excepciones estándar.** Para seis errores de programación elige la estándar correcta (`IllegalArgumentException`,
`IllegalStateException`, `NullPointerException`, `IndexOutOfBoundsException`, `UnsupportedOperationException`,
`ConcurrentModificationException`) y provoca cada una en una clase de la tienda. EJ-72.
- Firma: `Ex08StandardExceptionsTest`.

[↑ Volver al índice](#índice)

## 🟡 Medios

**09 🟡 Rethrow preciso.** Un método que atrapa `Exception`, registra y relanza, declarando solo las dos checked
reales; luego reasigna `e` y muestra que deja de compilar.
- Firma: `static void load(String source) throws IOException, SQLException`
- Casos: cada checked sale con su tipo; una `RuntimeException` pasa sin declararse. Copia el error de compilación
  de la versión que reasigna en un comentario.

**10 🟡 Checked en lambdas.** Lee varios archivos de catálogo con un stream: `Files.readString` lanza `IOException`.
Escribe tres soluciones: envolver en `UncheckedIOException`, un `ThrowingFunction` propio con un adaptador, y
recolectar los fallos sin cortar el stream.
- Firma: `static Map<Path, String> readAll(List<Path> files)` y variantes.
- Casos: todos existen; uno no existe (cada estrategia reacciona distinto: documenta cuál usarías y por qué).

**11 🟡 🎯 🎤 Traducir entre capas.** Un repositorio JDBC simulado que lanza `SQLException` con distintos `SQLState`
(`23505` duplicado, `08001` conexión, `40001` serialización) y un servicio que los traduce a errores de dominio
distintos, conservando la causa. EJ-73.
- Firma: `final class OrderService { Order place(Cart cart); }`
- Casos: duplicado → `DuplicateOrderException`; conexión → `ServiceUnavailableException` (reintentable); el resto →
  `DataAccessException`; la causa siempre presente; el mensaje no filtra el SQL al cliente.

**12 🟡 Jerarquía de dominio.** La jerarquía de errores de la tienda: una raíz `ShopException` con un código estable
y si es reintentable, y cinco hijas. Un `ErrorMapper` que la convierte en una respuesta `{code, message, status}`.
- Firma: `record ErrorResponse(String code, String message, int status)` y `static ErrorResponse map(Throwable t)`
- Casos: cada hija con su estado HTTP; una excepción desconocida da `500` sin filtrar el mensaje interno; una cadena
  de causas se mapea por la de dominio más externa.

**13 🟡 Causa raíz y ciclos.** `rootCause` que soporta cadenas largas, causas cíclicas (construidas con `initCause`) y
`suppressed` anidadas; e imprime la cadena como `A → B → C`.
- Firma: `static Throwable rootCause(Throwable t)`, `static String chain(Throwable t)`
- Casos: una sola excepción; tres niveles; un ciclo (no se cuelga); compárala con lo que imprime
  `printStackTrace` (`... N more`, `[CIRCULAR REFERENCE: …]`).

**14 🟡 🎯 Suprimidas a mano.** Un `ResourceGroup` que cierra una lista de `AutoCloseable` en orden inverso, sigue
aunque alguno falle, y lanza la primera falla con las demás como suprimidas (como try-with-resources, pero para una
lista dinámica).
- Firma: `final class ResourceGroup implements AutoCloseable { <T extends AutoCloseable> T add(T resource); }`
- Casos: cero recursos; todos cierran bien; dos fallan (una principal y una suprimida, en el orden correcto); un
  `close` que lanza `Error`.

**15 🟡 Atomicidad ante fallos.** `Cart.addAll(List<Line>)` que, si una línea es inválida, deja el carrito como
estaba. EJ-76.
- Firma: `void addAll(List<Line> lines)`
- Casos: todas válidas; la tercera inválida (el carrito no cambia); compárala con una versión no atómica.

**16 🟡 🎤 Helpful NPE.** Provoca seis NPE distintos (cadena de llamadas, arreglo, campo, unboxing, `synchronized`,
`throw null`) y verifica el mensaje de cada uno. Luego compila la misma clase sin `-g` (con `ToolProvider`) y
compara. `[14]`
- Firma: `Ex16HelpfulNpeTest`.
- Explica en un comentario por qué el mensaje de una variable local cambia sin información de depuración, y si
  conviene activar `-XX:-ShowCodeDetailsInExceptionMessages` en producción.

**17 🟡 Excepciones y `Optional`.** Reescribe un `findCustomer` que lanza `CustomerNotFoundException` para un caso
esperado (buscar por email) con `Optional`, y deja la excepción para el caso que sí es excepcional (id que debe
existir). EJ-69, EJ-71.
- Firma: `Optional<Customer> findByEmail(String email)`, `Customer getById(CustomerId id)`
- Casos: encontrado; no encontrado (vacío); `getById` inexistente lanza con el id en el mensaje.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**18 🟠 🎯 🎤 Revisión: el `finally` que se traga todo.** Te llega un método de pago con `try`/`catch (Exception e) {}`/
`finally { return result; }` y un `close` manual de la conexión. Encuentra con pruebas los cuatro problemas
(excepción tragada, recurso que no se cierra si falla el constructor, causa perdida, `InterruptedException` sin
restaurar la interrupción) y reescríbelo.
- Firma: `static PaymentResult charge(PaymentGateway gateway, Money amount)`
- Casos: pago correcto; pasarela que lanza; cierre que lanza; hilo interrumpido (después de la llamada,
  `Thread.currentThread().isInterrupted()` sigue en `true`).

**19 🟠 Costo de las excepciones.** Mide con 1,000,000 de iteraciones el costo de crear y lanzar una excepción a
profundidad 10 y 200, con y sin stack trace (`CheapExceptions.Rejected`), frente a devolver un `Optional`.
- Firma: `static Duration measure(Runnable task, int iterations)`
- Casos: el stack trace domina el costo y crece con la profundidad (`@Tag("slow")`). Explica en un comentario por
  qué las cifras no son confiables sin JMH y qué haría JMH distinto.

**20 🟠 `OmitStackTraceInFastThrow`.** Lanza el mismo `NullPointerException` implícito en un bucle caliente cientos
de miles de veces y demuestra que la JIT termina reemplazándolo por una instancia precreada **sin stack trace ni
mensaje**; luego repite con `-XX:-OmitStackTraceInFastThrow` (en una JVM hija con `ProcessBuilder`).
- Firma: `static int iterationsUntilStackTraceDisappears()`
- Casos: en algún momento `getStackTrace().length == 0` y `getMessage() == null`; con la flag, nunca. Explica en un
  comentario por qué esto confunde en los logs de producción.

**21 🟠 🎯 Reintentos con causa.** Un `retry(Callable<T>, int attempts, Predicate<Throwable> retryable)` que reintenta
solo los errores reintentables y, si se agotan, lanza la última con las anteriores como suprimidas.
- Firma: `static <T> T retry(Callable<T> task, int attempts, Predicate<Throwable> retryable) throws Exception`
- Casos: éxito al primer intento; éxito al tercero; error no reintentable (sale al primero, sin reintentar);
  intentos agotados (3 excepciones: 1 principal y 2 suprimidas); `InterruptedException` corta los reintentos.

**22 🟠 Excepciones en hilos.** Una excepción en una tarea de un `ExecutorService` no se ve si nadie llama a
`get()`. Demuestra las tres formas de enterarte: `Future.get()` (con `ExecutionException` y la causa),
`UncaughtExceptionHandler` con `execute`, y `CompletableFuture.exceptionally`.
- Firma: `Ex22ThreadExceptionsTest`.
- Casos: `submit` sin `get` (la excepción desaparece); `execute` con el handler; la causa original en cada caso.

**23 🟠 `Error` frente a `Exception`.** Demuestra con pruebas (en una JVM hija con poco heap y pila) qué pasa al
atrapar `OutOfMemoryError` y `StackOverflowError`, y por qué `catch (Throwable t)` es peligroso.
- Firma: `Ex23ErrorsTest`.
- Casos: `StackOverflowError` con recursión infinita (y cuántos marcos tiene su stack trace: 1024 por defecto,
  `-XX:MaxJavaStackTraceDepth`); un `OutOfMemoryError` en la JVM hija con `-Xmx16m`; un `finally` que no corre
  después de `System.exit`.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**24 🔴 🎤 El debate de las checked.** Toma el `InventoryService` de la lección y escribe dos versiones de toda la
capa (repositorio, servicio y controlador simulado): una con checked de punta a punta y otra con unchecked y un
manejador central. En un comentario de 15–20 líneas, la respuesta de entrevista: cuándo checked, qué hicieron Kotlin,
Scala y Spring, y cómo afectan las lambdas.
- Firma: dos paquetes `practice.checked` y `practice.unchecked` con la misma prueba de comportamiento.

**25 🔴 Contexto en las excepciones.** Un mecanismo para agregar contexto (id de pedido, SKU, usuario) a una
excepción mientras sube por las capas sin envolverla en cada una, con `addSuppressed` de una excepción "de contexto"
o con un campo propio, y un formateador que lo imprime junto a la pila.
- Firma: `static <T> T withContext(String key, Object value, Callable<T> task) throws Exception`
- Casos: tres capas agregan contexto; el formateador lo imprime en orden; la excepción original y su tipo se
  conservan; sin excepción, el contexto no cuesta nada (no se crea ningún objeto: verifícalo con un contador).

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Errores de la tienda de punta a punta.** La jerarquía de errores de la tienda con traducción entre capas, un
`Result<T, E>` sellado como alternativa a las excepciones, y un registro de fallos.
- Firma: `sealed interface Result<T, E> permits Ok, Err` con `map`, `flatMap`, `mapErr`, `orElseThrow(Function<E,
  RuntimeException>)` y `static <T> Result<T, Throwable> of(Callable<T>)`; una jerarquía `ShopError` sellada
  (`OutOfStock`, `PaymentDeclined`, `Unavailable`) para los errores esperados; y un `FailureLog` que guarda
  excepciones con `cause` y `suppressed` y las imprime en JSON.
- Requisitos: el servicio de pedidos se escribe dos veces, con excepciones y con `Result`, con la misma prueba de
  comportamiento; un `switch` exhaustivo sobre `ShopError` en el controlador simulado; el `FailureLog` nunca pierde
  una causa ni una suprimida (con una prueba que construye una cadena de 3 causas y 2 suprimidas).
- **Se verifica con:** las pruebas de comportamiento de las dos versiones; las leyes de `Result` (`map` con la
  identidad, composición de `flatMap`) sobre 100 casos; y un benchmark con JMH que compara el camino de error con
  excepciones normales, con excepciones sin stack trace (`CheapExceptions.Rejected`) y con `Result`, con sus
  resultados y su conclusión en un comentario. JMH se fija en `docs/Versions.md` al resolverlo.

[↑ Volver al índice](#índice)
