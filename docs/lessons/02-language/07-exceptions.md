# 07 · `exceptions` — Checked, try-with-resources y causas

<!-- toc -->
## Índice

- [07 · `exceptions` — Checked, try-with-resources y causas](#07--exceptions--checked-try-with-resources-y-causas)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. La jerarquía y el debate de las checked](#1-la-jerarquía-y-el-debate-de-las-checked)
    - [2. try-with-resources: orden de cierre y suprimidas](#2-try-with-resources-orden-de-cierre-y-suprimidas)
    - [3. Las trampas de `finally`](#3-las-trampas-de-finally)
    - [4. Multi-catch, rethrow preciso y lambdas](#4-multi-catch-rethrow-preciso-y-lambdas)
    - [5. Errores de dominio y traducción entre capas](#5-errores-de-dominio-y-traducción-entre-capas)
    - [6. Lo que cuesta una excepción](#6-lo-que-cuesta-una-excepción)
    - [7. Helpful NullPointerExceptions](#7-helpful-nullpointerexceptions)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `02-language` · **Paquete:** `dev.raul.oskar.learning.java.exceptions` · **Lección:** 14 de 79 · 🎯
**Enlaces:** [temario](../../Temario.md#02--exceptions--checked-try-with-resources-y-causas) · [ejercicios](../../../02-language/src/main/java/dev/raul/oskar/learning/java/exceptions/Exercises.md) · [código](../../../02-language/src/main/java/dev/raul/oskar/learning/java/exceptions/) · [pruebas](../../../02-language/src/test/java/dev/raul/oskar/learning/java/exceptions/ExceptionsTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-22.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo se manejan los errores sin perder información: qué hace de verdad try-with-resources (y por qué el try-finally
de antes perdía excepciones), las trampas de `finally`, cómo traducir errores entre capas sin tragarse la causa, cuánto
cuesta una excepción y qué dicen los NPE modernos.

[↑ Volver al índice](#índice)

## Teoría

### 1. La jerarquía y el debate de las checked

```text
Throwable
├── Error                     problemas de la JVM: OutOfMemoryError, StackOverflowError (no se atrapan)
└── Exception                 checked: el compilador obliga a manejarlas o declararlas
    └── RuntimeException      unchecked: errores de programación y, hoy, casi todo lo demás
```

La regla de *Effective Java* (ítem 70) es checked para lo **recuperable** por el llamador y unchecked para los
**errores de programación**. En la práctica el ecosistema se movió a unchecked: Spring traduce todo a
`DataAccessException`, Kotlin y Scala no tienen checked, y las interfaces funcionales del JDK (`Function`,
`Supplier`) no declaran ninguna, así que una checked dentro de una lambda obliga a envolverla
(`Rethrow.unchecked`, con `UncheckedIOException` [8]). Lo que no cambió: no uses excepciones para el flujo normal
(EJ-69); para un "no encontrado" esperado, `Optional` o un resultado sellado (EJ-71).

→ [*Unchecked Exceptions — The Controversy*][tutorial-runtime] (tutorial de Java) ·
[*The Trouble with Checked Exceptions*][hejlsberg] (Anders Hejlsberg, Artima)

### 2. try-with-resources: orden de cierre y suprimidas

`try (A a = …; B b = …) { … }` [7] garantiza que todo recurso que se abrió se cierra, en **orden inverso** a la
apertura (`b` y luego `a`), aunque el cuerpo o un `close` fallen. Lo que javac genera es equivalente a un
try-finally anidado por recurso, con una diferencia que importa:

- Si el cuerpo lanza y además un `close` lanza, la excepción del **cuerpo** es la principal y la del cierre se agrega
  con `addSuppressed` (`getSuppressed()` la devuelve). No se pierde nada.
- Con el try-finally de antes, la excepción del `close` en el `finally` **reemplaza** a la del cuerpo, que era la que
  explicaba el problema (`Resources.tryFinally`). Es la razón del ítem 9 de *Effective Java*.
- Si el constructor del segundo recurso falla, el primero se cierra igual (`Resources.secondConstructorFails`).
- Desde Java 9, un recurso ya declarado y efectivamente final entra sin redeclararse: `try (resource) { … }`.

`ExceptionsTest.TryWithResources` lo demuestra con `TrackedResource`, que anota cada apertura, trabajo y cierre.

→ [The try-with-resources Statement][tutorial-twr] (tutorial de Java) · [JLS §14.20.3][jls14]

### 3. Las trampas de `finally`

| Código | Qué pasa |
|---|---|
| `return` en el `finally` | La excepción del `try` **desaparece**; el llamador recibe el valor como si nada (`FinallyTraps.returnInFinallySwallows`) |
| `throw` en el `finally` | Reemplaza a la del `try`, sin suprimidas |
| `return x` en el `try` y `x = 2` en el `finally` | Se devuelve el valor viejo: el `return` se evalúa antes del `finally` |
| `return lista` en el `try` y `lista.add(…)` en el `finally` | La lista devuelta **sí** cambia: se evaluó la referencia, no el contenido |

javac avisa las dos primeras con `-Xlint:finally` ("finally clause cannot complete normally"); en la lección están
suprimidas a propósito. Un `return` en un `finally` es casi siempre un bug que oculta incidentes.

### 4. Multi-catch, rethrow preciso y lambdas

- **Multi-catch** [7]: `catch (IOException | URISyntaxException e)` maneja tipos no relacionados en un bloque; `e` es
  implícitamente `final` y su tipo estático es el supertipo común.
- **Rethrow preciso** [7]: si atrapas `Exception e` y la relanzas **sin reasignarla**, javac sabe que solo puede ser
  una de las checked que lanza el `try` y te deja declarar exactamente esas (`Rethrow.preciseRethrow`). Útil para
  registrar y relanzar sin perder el tipo.
- **Lambdas**: como las interfaces funcionales no declaran checked, hay que envolver (`UncheckedIOException`,
  `IllegalArgumentException` con la causa) o escribir una interfaz propia que sí las declare.

### 5. Errores de dominio y traducción entre capas

Cada capa lanza excepciones de **su nivel de abstracción** (EJ-73): el repositorio habla de SQL, el servicio de
inventario, el controlador de HTTP. `ShopErrors` lo muestra con la Tienda:

- `StockRepository.available` lanza `SQLException` (checked) cuando la base no responde.
- `InventoryService.reserve` la **traduce** a `InventoryUnavailableException` pasando la original como **causa**
  (`super(message, cause)`): la pila completa sigue disponible con `Caused by:`, pero la capa de arriba no depende de
  JDBC.
- Los errores de negocio esperados (`OutOfStockException`) llevan los **datos del fallo** en el mensaje (SKU, pedidas,
  disponibles: EJ-75) y un **código estable** (`code()`) para la API y los logs, que no cambia si cambia el texto.
- Lo que nunca: `catch (Exception e) {}` (tragar, EJ-77), `throw new RuntimeException(e.getMessage())` (perder la
  causa y el tipo), y traducir dos veces la misma excepción en cada capa.

### 6. Lo que cuesta una excepción

Crear una excepción es caro sobre todo por **`fillInStackTrace`**, que recorre la pila y guarda cada marco: el costo
crece con la profundidad (`CheapExceptions.stackDepth(200)` captura unos 200 marcos más que a profundidad 0). Lanzarla
y atraparla cerca es barato en comparación.

- Para excepciones de **control de flujo** muy frecuentes (un parser que rechaza millones de entradas), el constructor
  protegido `Throwable(message, cause, enableSuppression, writableStackTrace)` [7] crea una excepción sin pila ni
  supresión (`CheapExceptions.Rejected`). A cambio, no sirve para depurar.
- **`-XX:+OmitStackTraceInFastThrow`** (activo por defecto): cuando la JIT ve el mismo NPE, `ArithmeticException` o
  `ArrayIndexOutOfBoundsException` implícito lanzado muchas veces en el mismo punto, lo reemplaza por una instancia
  precreada **sin pila ni mensaje**. En producción aparecen logs con `java.lang.NullPointerException` a secas; la
  primera ocurrencia (con pila) quedó mucho más arriba. Se desactiva con `-XX:-OmitStackTraceInFastThrow`
  (ejercicio 20).

→ [*The Exceptional Performance of Lil' Exception*][shipilev-exc] (Aleksey Shipilëv)

### 7. Helpful NullPointerExceptions

Desde Java 14 (JEP 358; activas por defecto desde 15), el mensaje de un NPE dice **qué** era `null`:

```text
Cannot invoke "String.length()" because the return value of "…HelpfulNpe$Customer.email()" is null
Cannot invoke "java.lang.Integer.intValue()" because "quantity" is null
Cannot load from object array because "N.arr" is null
```

El mensaje se calcula de forma perezosa (solo si alguien llama a `getMessage`) analizando el bytecode. Los nombres de
variables locales y parámetros aparecen solo si la clase se compiló con información de depuración (`-g`, lo que Maven
hace por defecto); sin ella salen como `<local4>`. `HelpfulNpe` y `ExceptionsTest.CostAndMessages` lo prueban.

→ [JEP 358: Helpful NullPointerExceptions][jep358]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 02-language/pom.xml exec:java -Dlesson=exceptions       # el recorrido de Main
./mvnw -f 02-language/pom.xml test -Dtest='ExceptionsTest'         # las pruebas de la lección
./mvnw -f 02-language/pom.xml test -Dtest='**/exceptions/**/*Test' # la lección y tus ejercicios de practice/
```

Para ver lo que genera try-with-resources (las llamadas a `addSuppressed` y los cierres):

```bash
./mvnw -q -f 02-language/pom.xml compile
javap -c -p -cp 02-language/target/classes dev.raul.oskar.learning.java.exceptions.Resources | grep -E 'close|addSuppressed'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `TrackedResource.java` y `Resources.java`: el orden de cierre y las suprimidas, frente al try-finally.
2. `FinallyTraps.java`: predice cada resultado antes de mirar la prueba.
3. `Rethrow.java`: multi-catch, rethrow preciso y checked en lambdas.
4. `ShopErrors.java`: la jerarquía de dominio y la traducción del repositorio al servicio.
5. `CheapExceptions.java` y `HelpfulNpe.java`: el costo de la pila y los mensajes de los NPE.
6. `ExceptionsTest.java`: una clase `@Nested` por tema.
7. `Main.java`: el recorrido corto.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `TrackedResource.java` | Recurso que registra apertura, trabajo y cierre, y puede fallar | `work`, `close` | `ExceptionsTest.TryWithResources` |
| `Resources.java` | try-with-resources, suprimidas, try-finally que pierde la excepción, recurso efectivamente final | `twoResources`, `tryFinally`, `effectivelyFinal`, `secondConstructorFails` | `ExceptionsTest.TryWithResources` |
| `FinallyTraps.java` | `return` y `throw` en `finally`, evaluación del `return` | `returnInFinallySwallows`, `returnValueIsEvaluatedFirst`, `mutableResultChangesInFinally`, `exceptionInFinallyReplaces` | `ExceptionsTest.Finally` |
| `Rethrow.java` | Multi-catch, rethrow preciso, checked en lambdas | `multiCatch`, `preciseRethrow`, `unchecked` | `ExceptionsTest.CatchingAndRethrowing` |
| `ShopErrors.java` | Jerarquía de dominio, traducción entre capas, causa raíz | `ShopException`, `OutOfStockException`, `InventoryUnavailableException`, `InventoryService`, `rootCause` | `ExceptionsTest.DomainErrors` |
| `CheapExceptions.java` | Costo de la pila y excepciones sin stack trace | `Rejected`, `stackDepth`, `cheapStackDepth` | `ExceptionsTest.CostAndMessages` |
| `HelpfulNpe.java` | Mensajes de los NPE de Java 14+ | `emailLength`, `unbox` | `ExceptionsTest.CostAndMessages` |
| `Main.java` | Recorrido corto | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [`Throwable`][throwable] (docs.oracle.com, Java SE 21): `addSuppressed`, el constructor de cuatro argumentos y
  cómo imprime la pila con causas y suprimidas.
- [`AutoCloseable`][autocloseable] (docs.oracle.com, Java SE 21): por qué `close` debería ser idempotente y no lanzar
  `InterruptedException`.
- [JLS §11 (excepciones)][jls11] y [§14.20 (la sentencia `try`)][jls14].
- [JEP 358: Helpful NullPointerExceptions][jep358] (openjdk.org).
- [The try-with-resources Statement][tutorial-twr] y [*Unchecked Exceptions — The Controversy*][tutorial-runtime]
  (tutorial de Java, Oracle).

**Lecturas**

- [*The Exceptional Performance of Lil' Exception*][shipilev-exc] (Aleksey Shipilëv): mediciones con JMH de crear,
  lanzar y atrapar, con y sin pila.
- [*The Trouble with Checked Exceptions*][hejlsberg] (Anders Hejlsberg, Artima): por qué C# no las tiene; el otro lado
  del debate del ejercicio 24.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 19 pruebas (`ExceptionsTest`); 25 ejercicios (6 🎯, 6 🎤) y su ⚡; 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios; JMH se fija en `docs/Versions.md` al resolver el ⚡.

[↑ Volver al índice](#índice)

[throwable]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Throwable.html
[autocloseable]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/AutoCloseable.html
[jls11]: https://docs.oracle.com/javase/specs/jls/se21/html/jls-11.html
[jls14]: https://docs.oracle.com/javase/specs/jls/se21/html/jls-14.html#jls-14.20
[jep358]: https://openjdk.org/jeps/358
[tutorial-twr]: https://docs.oracle.com/javase/tutorial/essential/exceptions/tryResourceClose.html
[tutorial-runtime]: https://docs.oracle.com/javase/tutorial/essential/exceptions/runtime.html
[shipilev-exc]: https://shipilev.net/blog/2014/exceptional-performance/
[hejlsberg]: https://www.artima.com/articles/the-trouble-with-checked-exceptions
