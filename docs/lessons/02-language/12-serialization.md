# 12 · `serialization` — Serialización nativa y sus riesgos

<!-- toc -->
## Índice

- [12 · `serialization` — Serialización nativa y sus riesgos](#12--serialization--serialización-nativa-y-sus-riesgos)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Lo básico: `Serializable`, `serialVersionUID`, `transient`](#1-lo-básico-serializable-serialversionuid-transient)
    - [2. Un constructor escondido](#2-un-constructor-escondido)
    - [3. Records y singletons](#3-records-y-singletons)
    - [4. Bytes que no controlas](#4-bytes-que-no-controlas)
    - [5. Filtros (JEP 290 y JEP 415)](#5-filtros-jep-290-y-jep-415)
    - [6. Alternativas](#6-alternativas)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `02-language` · **Paquete:** `dev.raul.oskar.learning.java.serialization` · **Lección:** 19 de 79
**Enlaces:** [temario](../../Temario.md#02--serialization--serialización-nativa-y-sus-riesgos) · [ejercicios](../../../02-language/src/main/java/dev/raul/oskar/learning/java/serialization/Exercises.md) · [código](../../../02-language/src/main/java/dev/raul/oskar/learning/java/serialization/) · [pruebas](../../../02-language/src/test/java/dev/raul/oskar/learning/java/serialization/SerializationTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo funciona la serialización nativa de Java, por qué es un constructor escondido que se salta tus validaciones, qué
cambian los records, por qué deserializar bytes que no controlas puede ejecutar código, y cómo se defiende con
filtros. Todo con flujos manipulados a mano, como haría un atacante, en pruebas inofensivas.

[↑ Volver al índice](#índice)

## Teoría

### 1. Lo básico: `Serializable`, `serialVersionUID`, `transient`

- `implements Serializable` marca la clase; `ObjectOutputStream.writeObject` escribe el grafo entero de objetos
  alcanzables. Si algo adentro no es serializable, falla al escribir con `NotSerializableException`
  (`somethingNotSerializableInsideFailsAtWriteTime`).
- **`serialVersionUID`** identifica la versión de la clase. Sin uno explícito, la JVM lo **calcula** a partir de la
  estructura de la clase (`ObjectStreamClass.lookup`, `withoutAnExplicitUidTheJvmComputesOneFromTheClassShape`), y un
  método nuevo lo cambia. Los datos guardados con un UID distinto se rechazan con "local class incompatible"
  (`aChangedSerialVersionUidRejectsTheOldData`). Con `@Serial` [14], el compilador revisa que esté bien declarado.
- **`transient`** excluye un campo. Al leer vuelve con el valor por defecto del tipo (`null`), **ni siquiera** con el
  de su inicializador, porque no se llama al constructor (`aRoundTripKeepsFieldsAndDropsTransientOnes`).

### 2. Un constructor escondido

La deserialización crea el objeto **sin llamar a su constructor** (EJ-86, EJ-88): reconstruye los campos con los
valores del flujo. Si el constructor validaba algo, esa validación no corre. `NaiveRange` rechaza `min > max` en su
constructor, pero un flujo forjado con `Streams.forgeInt` (cambiar el `min` de 1 a 9 en los bytes) produce un rango
inválido (`aForgedStreamBypassesTheConstructor`). El formato es público y fácil de editar. Dos defensas:

- **Validar en `readObject`** (`GuardedRange`): leer los campos con `defaultReadObject` y repetir la validación
  (`readObjectCanValidate`).
- Copias defensivas de los campos mutables, también en `readObject` (ejercicio 8), y el patrón *serialization proxy*
  (EJ-90, ejercicio 10).

### 3. Records y singletons

- Un **record** se deserializa **pasando por su constructor canónico** [16]: el flujo forjado se rechaza con la
  validación del constructor compacto (`recordsAreDeserializedThroughTheirCanonicalConstructor`). Es la mejor razón
  para que un dato serializable sea un record.
- Un **singleton** serializable deja de serlo: deserializar crea otra instancia (`aSerializableSingletonStopsBeingOne`).
  `readResolve` devuelve la instancia canónica en lugar de la leída, y un `enum` lo resuelve solo
  (`readResolveAndEnumsKeepTheSingleInstance`).

### 4. Bytes que no controlas

`(Order) in.readObject()` parece seguro, pero el cast llega **después** de deserializar, y deserializar ya ejecutó el
`readObject` de cada clase del flujo. `DangerousReadObject` simula una clase de librería cuyo `readObject` "ejecuta un
comando" (en la lección solo cuenta). Un flujo que la menciona la ejecuta aunque el código esperara un `Order`
(`readObjectRunsBeforeTheCastCanCheckAnything`).

Las **cadenas de gadgets** reales encadenan varias clases así. La de commons-collections (2015) llegaba de un
`readObject` del JDK a `Runtime.exec` pasando por métodos de clases que solo tenían que estar **en el classpath**.
Durante años, cualquier servidor que deserializara bytes de la red (RMI, JMX, colas de mensajes, sesiones) quedaba
expuesto. La regla: **nunca deserializar datos no confiables** con `ObjectInputStream`.

### 5. Filtros (JEP 290 y JEP 415)

Un `ObjectInputFilter` [9] decide, **antes de crear cada objeto**, si su clase se acepta:

```java
ObjectInputFilter onlyOrders = ObjectInputFilter.Config.createFilter(
        "dev.raul.oskar.learning.java.serialization.Order;java.base/*;!*");   // lista blanca
```

Con el filtro, el flujo de ataque se rechaza con `REJECTED` y el `readObject` peligroso **no llega a correr**
(`anAllowListFilterRejectsTheUnexpectedClass`), mientras el `Order` esperado pasa
(`theFilterStillLetsTheExpectedClassThrough`). Los filtros también limitan tamaño, profundidad y número de referencias
(`maxbytes`, `maxdepth`, `maxrefs`, `filtersCanAlsoLimitSizeAndDepth`), contra los flujos "bomba".

- Se pueden fijar **por flujo** (`setObjectInputFilter`) o **globalmente** con `-Djdk.serialFilter=...` (ejercicio
  7).
- **JEP 415** [17] agrega un *filter factory* que elige el filtro según el contexto (ejercicio 16).
- Siempre **lista blanca** (`!*` al final), nunca lista negra: siempre aparece un gadget nuevo que no estaba en la
  lista.

→ [JEP 290: Filter Incoming Serialization Data][jep290] · [JEP 415: Context-Specific Deserialization Filters][jep415]

### 6. Alternativas

| Formato | Ventajas | Cuidado |
|---|---|---|
| JSON (Jackson, Gson) | Legible, interoperable, evoluciona bien | La deserialización polimórfica (`@JsonTypeInfo` con nombres de clase) reabre el problema: tipos explícitos, no por nombre |
| Protobuf, Avro | Compacto, con esquema y evolución definida | Código generado, esquema a mantener |
| Records + un formato propio | Control total, pasa por el constructor | Hay que escribirlo |

Brian Goetz describió la serialización nativa como un error de diseño (crea objetos "por fuera" del lenguaje) y propuso
reemplazarla por un mecanismo basado en constructores y métodos explícitos ("Towards Better Serialization", 2019).

→ [Brian Goetz: *Towards Better Serialization*][goetz]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 02-language/pom.xml exec:java -Dlesson=serialization            # transient, flujo forjado y el readObject peligroso
./mvnw -f 02-language/pom.xml test -Dtest='SerializationTest'              # las pruebas de la lección
./mvnw -f 02-language/pom.xml test -Dtest='**/serialization/**/*Test'      # la lección y tus ejercicios de practice/
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Streams.java`: serializar, deserializar y forjar.
2. `Order.java`: UID y `transient`.
3. `Ranges.java`: el constructor escondido y sus dos defensas.
4. `Singletons.java` y `DangerousReadObject.java`.
5. `SerializationTest.java`; luego `Main`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Streams.java` | Ida y vuelta, filtros, flujos forjados | `serialize`, `deserialize`, `forgeInt`, `forgeLong` | todas |
| `Order.java` | `serialVersionUID` explícito y `transient` | `displayCache` | `SerializationTest.Basics` |
| `Ranges.java` | Validación saltada, `readObject` que valida, record | `NaiveRange`, `GuardedRange`, `RangeRecord` | `SerializationTest.AHiddenConstructor` |
| `Singletons.java` | Singleton roto, `readResolve`, `enum` | `PlainConfig`, `ResolvedConfig`, `EnumConfig` | `SerializationTest.Singletons_` |
| `DangerousReadObject.java` | Código que corre al deserializar | `EXECUTIONS`, `readObject` | `SerializationTest.UntrustedBytes` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [JEP 290][jep290] y [JEP 415][jep415] (openjdk.org).
- [Especificación de serialización][spec] (docs.oracle.com, Java SE 21): el formato y los cambios compatibles.
- [Guía de filtros de serialización][filter-guide] (docs.oracle.com, Java SE 21).

**Artículos y libros**

- [Brian Goetz, *Towards Better Serialization*][goetz] (openjdk.org, 2019).
- Joshua Bloch, *Effective Java* (3.ª ed.), cap. 12: EJ-85 a EJ-90.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 13 pruebas (`SerializationTest`); 25 ejercicios (6 🎤) y su ⚡ (explotar y blindar); 0
  resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[jep290]: https://openjdk.org/jeps/290
[jep415]: https://openjdk.org/jeps/415
[spec]: https://docs.oracle.com/en/java/javase/21/docs/specs/serialization/index.html
[filter-guide]: https://docs.oracle.com/en/java/javase/21/core/serialization-filtering1.html
[goetz]: https://openjdk.org/projects/amber/design-notes/towards-better-serialization
