# 04 · `immutability` — Tipos inmutables

<!-- toc -->
## Índice

- [04 · `immutability` — Tipos inmutables](#04--immutability--tipos-inmutables)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. `final` no es inmutable](#1-final-no-es-inmutable)
    - [2. Las reglas y el record](#2-las-reglas-y-el-record)
    - [3. Vista frente a copia](#3-vista-frente-a-copia)
    - [4. Fuga de `this`](#4-fuga-de-this)
    - [5. Clases value-based](#5-clases-value-based)
    - [6. Inmutabilidad y concurrencia](#6-inmutabilidad-y-concurrencia)
    - [7. Radar: Valhalla](#7-radar-valhalla)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `02-language` · **Paquete:** `dev.raul.oskar.learning.java.immutability` · **Lección:** 11 de 79
**Enlaces:** [temario](../../Temario.md#02--immutability--tipos-inmutables) · [ejercicios](../../../02-language/src/main/java/dev/raul/oskar/learning/java/immutability/Exercises.md) · [código](../../../02-language/src/main/java/dev/raul/oskar/learning/java/immutability/) · [pruebas](../../../02-language/src/test/java/dev/raul/oskar/learning/java/immutability/ImmutabilityTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué hace falta para que un tipo sea inmutable de verdad, por qué `final` no alcanza, la diferencia entre una vista no
modificable y una copia inmutable, cómo se escapa `this` de un constructor, qué son las clases *value-based* y por qué
no se sincroniza sobre ellas, y qué ganan los objetos inmutables al compartirse entre hilos.

[↑ Volver al índice](#índice)

## Teoría

### 1. `final` no es inmutable

`FakeImmutable` tiene la clase `final`, los campos `final` y ningún setter, y aun así cambia
(`theFakeChangesWhenTheCallerChangesItsList`). `final` congela la **referencia**, no el objeto. Tiene tres fugas:

1. Guarda la lista que le pasaron; el llamador sigue teniéndola y la cambia.
2. Devuelve su lista interna en el getter; quien la recibe la vacía.
3. Guarda un `Date`, que es mutable (`setTime`).

### 2. Las reglas y el record

Las reglas de EJ-17: ningún método cambia el estado; la clase no se puede extender; todos los campos son `final` y
privados; y el acceso a los componentes mutables es **exclusivo**, con copias defensivas al entrar y al salir. Un
**record** cumple las tres primeras solo. La cuarta sigue siendo trabajo tuyo, en el constructor compacto (`Order`):

```java
public record Order(String customer, List<String> skus, Instant placedAt) {
    public Order {
        skus = List.copyOf(skus);   // copia al entrar: inmutable y sin null
        ...
    }
}
```

`List.copyOf` hace dos cosas: copia (el llamador ya no la toca) y devuelve una lista inmodificable (el accesor puede
devolverla tal cual). Si la lista de entrada ya era inmutable, no copia (`copyOfAnImmutableListDoesNotCopy`).
`Instant` reemplaza a `Date` sin copias. Los "cambios" devuelven otro objeto (`Order.withSku`, como `String`). La
copia se hace **antes** de validar (EJ-50): si se valida primero, otro hilo puede cambiar la lista entre la validación
y la copia.

### 3. Vista frente a copia

| | `Collections.unmodifiableList(l)` | `List.copyOf(l)` [10] | `List.of(...)` [9] | `stream.toList()` [16] |
|---|---|---|---|---|
| Qué es | Vista sobre `l` | Copia inmutable | Lista inmutable | Lista inmodificable |
| Refleja cambios de `l` | **Sí** | No | — | — |
| Acepta `null` | Si `l` lo tiene | No | No | **Sí** |
| `contains(null)` | `false` | Lanza NPE | Lanza NPE | `false` |

"No modificable" no es "inmutable": la vista no deja modificar **a través de ella**, pero cambia cuando cambia la lista
de abajo (`anUnmodifiableViewReflectsTheBackingList`). Y `Stream.toList()` no es igual a
`Collectors.toUnmodifiableList()`: la primera acepta `null` y la segunda lanza
(`streamToListAcceptsNullsButTheCollectorDoesNot`).

### 4. Fuga de `this`

La garantía de los campos `final` (siempre se ven con su valor, sin sincronizar) vale solo si `this` **no escapa
antes de que termine el constructor**. `ThisEscape` se registra en un bus en la primera línea del constructor. El bus
lo usa enseguida y lee un campo `final` todavía en `null` (`leakingThisShowsAFinalFieldAsNull`). Las formas típicas
de esta fuga: registrar un listener, arrancar un hilo y llamar a un método sobrescribible desde el constructor. El
arreglo es construir primero y registrar después, desde una fábrica (`ThisEscape.createAndRegister`). Desde 21,
`javac -Xlint:this-escape` avisa en las clases que pueden extenderse.

### 5. Clases value-based

`Integer`, `Long`, `Optional`, `LocalDate` y otras son ***value-based***: su identidad no importa, la plataforma
puede compartir instancias (el caché de `Integer` de -128 a 127) y eso puede cambiar entre versiones
(`identityOfValueBasedClassesIsAnAccident`: `==` es verdadero con 127 y falso con 128). De ahí salen dos reglas:

- Nunca `==` entre ellas; siempre `equals`.
- **Nunca sincronizar sobre ellas**: dos partes del código que no se conocen pueden bloquear el mismo `Integer` del
  caché. Desde 16, `javac` avisa (`warning: [synchronization]`; con JDK 25 la categoría es `[identity]`) y la JVM
  lo diagnostica con
  `-XX:+UnlockDiagnosticVMOptions -XX:DiagnoseSyncOnValueBasedClasses=2`
  (`theJvmFlagsSynchronizationOnValueBasedClasses` lo comprueba en una JVM aparte).

→ [JEP 390: Warnings for Value-Based Classes][jep390]

### 6. Inmutabilidad y concurrencia

Un objeto inmutable bien construido (sin fuga de `this`) se puede **compartir entre hilos sin sincronizar**. El JMM
garantiza que quien obtiene la referencia ve los campos `final` con su valor del constructor, aunque la referencia se
haya publicado sin `volatile`. Con campos no `final` no hay esa garantía (lección `jmm`, `SafePublication`). Por eso la
regla práctica de concurrencia es "primero inmutable; si no se puede, confinado a un hilo; y solo al final, compartido
con locks".

### 7. Radar: Valhalla

Valhalla (JEP 401, *value classes*, en desarrollo y posterior a 25) convierte la regla de las clases value-based en
lenguaje: objetos sin identidad, que la JVM puede aplanar en memoria (un `Money[]` sin un header por elemento), donde
`==` compara contenido y `synchronized` falla siempre. Las clases value-based de hoy son las candidatas a migrar.

→ [JEP 401: Value Classes and Objects][jep401]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 02-language/pom.xml exec:java -Dlesson=immutability           # el falso y el verdadero frente al mismo ataque
./mvnw -f 02-language/pom.xml test -Dtest='ImmutabilityTest'             # las pruebas de la lección
./mvnw -f 02-language/pom.xml test -Dtest='**/immutability/**/*Test'     # la lección y tus ejercicios de practice/
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `FakeImmutable.java` y `Order.java`, uno al lado del otro.
2. `Views.java`: vista frente a copia.
3. `ThisEscape.java` y `ValueBased.java`.
4. `ImmutabilityTest.java`, clase por clase; luego `Main`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `FakeImmutable.java` | `final` sin inmutabilidad: tres fugas | `skus`, `placedAt` | `ImmutabilityTest.FinalIsNotImmutable` |
| `Order.java` | Record inmutable con copia defensiva | `Order`, `withSku` | `ImmutabilityTest.FinalIsNotImmutable` |
| `Views.java` | Vista frente a copia, `toList()` frente al colector | `viewAndBacking`, `streamToList`, `collectUnmodifiable` | `ImmutabilityTest.ViewsAndCopies` |
| `ThisEscape.java` | Fuga de `this` en el constructor y su arreglo | `Bus`, `createAndRegister` | `ImmutabilityTest.ThisEscapeAndValueBased` |
| `ValueBased.java` | Identidad accidental y `synchronized` sobre un `Integer` | `sameLock`, `lockedIncrement` | `ImmutabilityTest.ThisEscapeAndValueBased` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [JEP 390: Warnings for Value-Based Classes][jep390] y [JEP 401: Value Classes and Objects][jep401] (openjdk.org).
- [`List`: listas no modificables][list-unmod] (docs.oracle.com, Java SE 21): qué garantizan `List.of` y `copyOf`.
- [Clases value-based][value-based] (docs.oracle.com, Java SE 21): la definición oficial.

**Libros**

- Joshua Bloch, *Effective Java* (3.ª ed.): EJ-17 (minimizar la mutabilidad), EJ-50 (copias defensivas), EJ-13
  (`clone`).
- Brian Goetz y otros, *Java Concurrency in Practice* (2006), cap. 3: publicación segura e inmutabilidad.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 11 pruebas (`ImmutabilityTest`); 25 ejercicios (6 🎤) y su ⚡; 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[jep390]: https://openjdk.org/jeps/390
[jep401]: https://openjdk.org/jeps/401
[list-unmod]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/List.html#unmodifiable
[value-based]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/doc-files/ValueBased.html
