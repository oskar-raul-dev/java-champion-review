# Ejercicios: concurrencia después de 21

<!-- toc -->
## Índice

- [Ejercicios: concurrencia después de 21](#ejercicios-concurrencia-después-de-21)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `concurrency25` · **Guía:** [`docs/lessons/26-java25/03-concurrency25.md`](../../../../../../../../../../../docs/lessons/26-java25/03-concurrency25.md) ·
> **Dónde se resuelven:** `concurrency25/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../concurrency25/practice/ExNN<Nombre>Test.java` · **Correr:**
> `JAVA_HOME=~/.sdkman/candidates/java/25.0.4-tem ./mvnw -f 26-java25/pom.xml -pl concurrency test -Dtest='**/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[24]`/`[25]` = versión de Java · `[pv 25]` = preview en 25. Esta lección no es
> de la ruta corta: no tiene 🎯. Todo corre con JDK 25 y `--enable-preview` (ya en el `pom.xml`); las clases que usan
> la API en preview llevan `@SuppressWarnings("preview")`. La API de Structured Concurrency puede cambiar antes de ser
> final: anota la JDK con la que resolviste.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 `ThreadLocal` frente a `ScopedValue`.** El mismo contexto de petición con las dos APIs, y los tres problemas
de `ThreadLocal` que `ScopedValue` no tiene.
- Casos: un `ThreadLocal` olvidado en un pool de dos hilos "contagia" la petición siguiente; un `ScopedValue` no puede;
  el valor no se puede cambiar dentro del bloque. En un comentario: mutabilidad, vida sin límite y costo con 100,000
  hilos virtuales.

**02 🟢 Ligar varios valores.** Liga id de petición, cliente y zona horaria con `where(...).where(...)` y léelos desde
una función a tres llamadas de distancia.
- Casos: los tres visibles adentro; ninguno afuera (`isBound()` es falso).

**03 🟢 `orElse` y `orElseThrow`.** Un logger que usa `orElse("-")` y un servicio que exige el contexto con
`orElseThrow`.
- Casos: el logger funciona con y sin contexto; el servicio lanza una excepción propia con un mensaje claro sin él.

**04 🟢 Fan-out con `StructuredTaskScope`.** Consulta precio, stock y envío de un pedido en paralelo con
`StructuredTaskScope.open()`.
- Casos: el tiempo total es el de la más lenta, no la suma; los tres resultados se leen con `Subtask.get()` después
  de `join()`.

**05 🟢 🎤 ¿Qué pasa si una falla?** Haz fallar el stock en el ejercicio anterior y muestra qué les pasa a las otras dos
subtareas y qué recibe el llamador.
- Casos: las otras se interrumpen (cuéntalo); el llamador recibe `FailedException` con la causa. En un comentario: la
  diferencia con `CompletableFuture.allOf`.

**06 🟢 Hedging.** La misma consulta a tres réplicas con `Joiner.anySuccessfulResultOrThrow()`.
- Casos: gana la más rápida que responde bien; si todas fallan, la excepción trae una de las causas; las perdedoras
  se cancelan.

**07 🟢 Pinning en 21 y en 25.** Corre `PinningGone.sleepInsideSynchronized` con JDK 25 y la misma carga con la
lección `loom` en JDK 21.
- En `NOTAS.md`: los dos tiempos y la explicación de JEP 491.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Joiner propio.** Un `Joiner` que espera hasta tener 2 de 3 respuestas (quórum) y cancela la tercera.
- Firma: `final class Quorum<T> implements StructuredTaskScope.Joiner<T, List<T>>`
- Casos: con 3 sanas devuelve 2 resultados; con 2 caídas lanza; la tercera se cancela al llegar el quórum.

**09 🟡 🎤 Plazo para todo el scope.** Configura un timeout en el scope (`open(joiner, cfg -> cfg.withTimeout(...))`) y
compáralo con poner un timeout en cada subtarea.
- Casos: con el plazo del scope, una subtarea lenta lo hace vencer y se cancelan todas; en un comentario, cuál elegir
  y por qué.

**10 🟡 Scopes anidados.** Un checkout cuyo cálculo de envío abre su propio scope con dos transportistas.
- Casos: un fallo adentro se propaga al scope de afuera; cancelar el de afuera cancela también las subtareas del de
  adentro.

**11 🟡 MDC con scoped values.** Un "logger" mínimo que agrega el id de petición a cada línea leyendo un `ScopedValue`, y
la prueba de que las subtareas lo heredan.
- Casos: cada línea de las subtareas lleva el id de la petición que las creó, con 100 peticiones concurrentes.

**12 🟡 Migrar un `ExecutorService` a structured concurrency.** Un servicio escrito con `invokeAll` y futuros, migrado a
`StructuredTaskScope`.
- Casos: los mismos resultados; con una falla, la versión vieja deja tareas corriendo y la nueva no (cuéntalas).

**13 🟡 🎤 "¿Cuándo usarías un `ThreadLocal` todavía?"** Encuentra dos casos donde `ScopedValue` no sirve (un valor que
se cambia durante la petición, un caché por hilo de plataforma en un pool) y escríbelos.
- Casos: los dos casos con su prueba; la respuesta de entrevista en `NOTAS.md`.

**14 🟡 Observabilidad.** Toma un thread dump en JSON (`jcmd <pid> Thread.dump_to_file -format=json`) de un programa con
scopes anidados y muestra cómo aparecen agrupados.
- En `NOTAS.md`: el fragmento del dump con la jerarquía de scopes.

**15 🟡 Cancelación cooperativa.** Una subtarea que hace trabajo de CPU (sin `sleep`) y no revisa la interrupción: muestra
que la cancelación no la detiene, y arréglala.
- Casos: sin revisar `Thread.interrupted()`, la subtarea termina su trabajo aunque el scope se canceló; con la
  revisión, se detiene pronto.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Mismo servicio en 21 y en 25.** Un agregador de cotizaciones con `CompletableFuture` en 21 (núcleo del curso) y con
structured concurrency en 25; las mismas pruebas para los dos.
- Casos: resultados iguales; la versión 25 sin hilos huérfanos tras un fallo (cuéntalos con un contador de hilos
  vivos).

**17 🟠 🎤 Explica la cancelación en structured concurrency.** Qué hace exactamente `join()` cuando falla una subtarea,
qué pasa con `close()` si no se llamó a `join()`, y qué ve el hilo de una subtarea cancelada.
- Casos: una prueba por punto; la respuesta en `NOTAS.md`.

**18 🟠 Rendimiento de `ScopedValue`.** Mide leer un `ScopedValue` frente a un `ThreadLocal` en un bucle caliente, y el
costo en memoria de cada uno con 100,000 hilos virtuales vivos.
- En `NOTAS.md`: los números (JMH si lo tienes) y la conclusión.

**19 🟠 Pinning residual.** Busca qué sigue fijando un hilo virtual en 25 (llamadas nativas, `Object.wait` en ciertos
casos, clases de carga) y mídelo con `jdk.VirtualThreadPinned` en JFR.
- En `NOTAS.md`: los casos encontrados con su evento de JFR.

**20 🟠 Contexto que cruza a otro executor.** Un `ScopedValue` no viaja a un `ExecutorService` normal. Muestra el problema
y dos soluciones (pasar el valor explícito, o re-ligarlo en la tarea).
- Casos: sin solución, la tarea ve el valor no ligado; con cada solución, lo ve.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 "¿Qué cambia Loom en el diseño de un servicio?"** Escribe la respuesta de entrevista que junta hilos
virtuales (21), sin pinning (24), scoped values (25) y structured concurrency (preview), con un ejemplo de antes y
después.
- En `NOTAS.md`: la respuesta y el código del ejemplo con sus pruebas.

**22 🔴 Un `StructuredTaskScope` de juguete en 21.** Implementa en Java 21 (sin la API en preview) una versión mínima: fork
en hilos virtuales, join, cancelación de las hermanas al primer fallo, y la garantía de que no quedan hilos al salir.
- Casos: las mismas pruebas que la lección pasan contra tu versión (adaptadas).

**23 🔴 Fan-out con límite.** Un scope que procesa 10,000 pedidos en subtareas pero con como mucho 50 a la vez (semáforo
o lotes), cancelando todo si más del 1 % falla.
- Casos: nunca más de 50 concurrentes; con 2 % de fallas, se cancela y reporta cuántas terminaron.

**24 🔴 Comparar con Kotlin coroutines.** El mismo checkout con `coroutineScope`/`async` en Kotlin (en `NOTAS.md` o con
`kotlinc`) y con `StructuredTaskScope`: cancelación, contexto (`CoroutineContext` frente a `ScopedValue`) y errores.
- En `NOTAS.md`: la tabla de equivalencias.

**25 🔴 Seguir la API.** Lee los JEP de structured concurrency de 21 a 25 (JEP 453, 462, 480, 499, 505) y resume qué
cambió en cada preview y por qué.
- En `NOTAS.md`: la línea de tiempo con un fragmento de código por versión.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ El chat de `sockets` con scoped values y structured concurrency.** Toma el servidor de chat del ⚡ de `sockets`
(modelo de hilos virtuales), pásalo a 25 con scoped values para el contexto de cada conexión y structured concurrency
para la difusión, y córrelo en 21 y en 25 con *compact object headers* y caché AOT.
- Firma: el `ChatServer` del ⚡ de `sockets`, en una versión 21 y otra 25 que comparten el protocolo
- Requisitos: el id de conexión y la sala viajan en `ScopedValue` (sin `ThreadLocal`); la difusión a una sala usa un
  scope por mensaje que cancela las entregas si el emisor se desconecta; la versión 25 corre con
  `-XX:+UseCompactObjectHeaders` y con la caché AOT (JEP 483/514/515) generada en una corrida de entrenamiento.
- **Se verifica con:** las pruebas funcionales del chat pasan en las dos versiones; y la tabla en `NOTAS.md` con 1,000
  clientes: memoria (RSS y heap usado), tiempo de arranque hasta el primer mensaje, y pinning (eventos de JFR) en 21
  frente a 25.

[↑ Volver al índice](#índice)
