# 06 · `generics` — Erasure, comodines y PECS

<!-- toc -->
## Índice

- [06 · `generics` — Erasure, comodines y PECS](#06--generics--erasure-comodines-y-pecs)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Erasure: qué se borra y qué sobrevive](#1-erasure-qué-se-borra-y-qué-sobrevive)
    - [2. Invarianza y comodines](#2-invarianza-y-comodines)
    - [3. PECS](#3-pecs)
    - [4. Captura de comodín](#4-captura-de-comodín)
    - [5. Contaminación del heap y varargs](#5-contaminación-del-heap-y-varargs)
    - [6. Type tokens y super type tokens](#6-type-tokens-y-super-type-tokens)
    - [7. Cotas recursivas](#7-cotas-recursivas)
    - [8. Inferencia](#8-inferencia)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `02-language` · **Paquete:** `dev.raul.oskar.learning.java.generics` · **Lección:** 13 de 79
**Enlaces:** [temario](../../Temario.md#02--generics--erasure-comodines-y-pecs) · [ejercicios](../../../02-language/src/main/java/dev/raul/oskar/learning/java/generics/Exercises.md) · [código](../../../02-language/src/main/java/dev/raul/oskar/learning/java/generics/) · [pruebas](../../../02-language/src/test/java/dev/raul/oskar/learning/java/generics/GenericsTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué hace el compilador con los genéricos y qué queda en runtime, por qué `List<String>` no es una `List<Object>`,
cuándo usar `? extends` y `? super`, de dónde salen los avisos `unchecked`, cómo recuperar el tipo borrado con type
tokens y qué significan las cotas recursivas de `Collections.max` y de `Enum`.

[↑ Volver al índice](#índice)

## Teoría

### 1. Erasure: qué se borra y qué sobrevive

Los genéricos llegaron en Java 5 con **erasure**: el compilador comprueba los tipos y luego los borra, para que el
bytecode siguiera siendo compatible con lo anterior. En runtime, `List<String>` y `List<Integer>` son la misma clase
(`theTypeArgumentsAreGoneAtRuntime`), y por eso no se puede sobrecargar `f(List<String>)` con `f(List<Integer>)`
("name clash: … have the same erasure", `youCannotOverloadOnTypeArguments`).

Lo que **sobrevive** es la firma: campos, parámetros, retornos y superclases guardan su tipo genérico en el atributo
`Signature` del `.class`, y la reflexión lo lee. `Erasure.genericTypeOfField` devuelve
`Map<String, List<Integer>>` completo.

Para que el polimorfismo siga funcionando después de borrar, javac genera **bridge methods**. `SkuComparator`
implementa `Comparator<String>`, así que tiene un `compare(String, String)`; la interfaz borrada pide
`compare(Object, Object)`, y javac agrega ese método puente, que hace el cast y delega (`javacAddsABridgeMethod`;
con `javap -c -p` se ve, ejercicio 8).

### 2. Invarianza y comodines

| | Arreglos | Genéricos |
|---|---|---|
| ¿`String[]` es un `Object[]`? / ¿`List<String>` es una `List<Object>`? | Sí (covariantes) | No (invariantes) |
| Dónde falla meter un `Integer` | En runtime: `ArrayStoreException` | Al compilar: "incompatible types" |

La invarianza es segura pero rígida: un método que suma `List<Number>` no acepta una `List<Integer>`. Los comodines
devuelven la flexibilidad con límites: `List<? extends Number>` es "una lista de algún subtipo de `Number`" (se puede
leer como `Number`, no se puede escribir), y `List<? super Integer>` es "una lista de algún supertipo de `Integer`" (se
puede escribir `Integer`, se lee como `Object`).

### 3. PECS

*Producer Extends, Consumer Super* (EJ-31). Si un parámetro **produce** valores que el método lee, `? extends T`. Si
los **consume** porque el método escribe en él, `? super T`. Si hace las dos cosas, `T`
(`producerExtendsConsumerSuper`):

```java
static double sum(Collection<? extends Number> src)          // acepta List<Integer>, List<Double>, …
static void addDefaults(List<? super Integer> dst)           // acepta List<Integer>, List<Number>, List<Object>
static <T> void copy(List<? super T> dst, List<? extends T> src)   // la firma de Collections.copy
```

Los comodines van en los **parámetros**, nunca en el tipo de retorno: obligarían al llamador a lidiar con ellos.

### 4. Captura de comodín

Con `List<?>` no se puede escribir nada, salvo `null`: `l.set(0, l.get(1))` no compila, porque el tipo de `l.get(1)`
es un "CAP#1" desconocido (`wildcardCaptureLetsAHelperWriteToAListOfUnknown`). El truco es un método auxiliar
genérico privado que **captura** el tipo con un nombre (`Variance.swapCaptured(List<E>)`). La API pública queda
simple (`swap(List<?>)`) y la implementación es segura.

### 5. Contaminación del heap y varargs

La **contaminación del heap** ocurre cuando una variable de tipo `List<String>` apunta a algo con un `Integer`
adentro. Pasa con tipos crudos (`HeapPollution.pollute`) y con varargs genéricos, y el `ClassCastException` sale
**lejos del culpable**, donde se lee el elemento (`heapPollutionExplodesFarFromTheCulprit`).

Un varargs genérico crea un arreglo, y como no existe `new T[]`, en un contexto genérico ese arreglo es un
`Object[]`. Si el método lo devuelve, el llamador que espera un `String[]` recibe un `ClassCastException`
(`HeapPollution.unsafeToArray`, `anUnsafeVarargsMethodLeaksAnObjectArray`). javac avisa "Possible heap pollution"
(`javacWarnsAboutPossibleHeapPollution`). `@SafeVarargs` promete que el método **ni escribe en el arreglo ni lo deja
escapar** (EJ-32): `listOf` lo cumple y `unsafeToArray` miente a propósito.

### 6. Type tokens y super type tokens

Como el tipo se borra, no se puede escribir `new T()`, `new T[n]` ni `instanceof T`. Hay dos salidas:

- **Type token**: pasar un `Class<T>`. Con él, `TypeTokens.newArray` crea el arreglo, y `TypeTokens.Settings` es un
  contenedor heterogéneo tipado (EJ-33) donde `get(Integer.class)` devuelve un `Integer` sin cast en el código de
  usuario. `type.cast` comprueba de verdad.
- **Super type token**: `Class` no puede representar `List<Order>`. Una subclase anónima
  (`new TypeRef<List<Order>>() {}`) guarda el tipo completo en la firma de su superclase, que la reflexión lee
  (`superTypeTokensRememberTheFullType`). Es lo que hacen `TypeReference` de Jackson y `TypeToken` de Gson.

### 7. Cotas recursivas

- **`<T extends Comparable<? super T>>`** (`Bounds.max`, la firma de `Collections.max`). `LocalDate` implementa
  `Comparable<ChronoLocalDate>`, no `Comparable<LocalDate>`: con la cota ingenua `<T extends Comparable<T>>` no
  compila (`superBoundAcceptsTypesComparableToASupertype`).
- **`B extends Builder<B>`** (`Bounds.NotificationBuilder`): un tipo que se nombra a sí mismo para que los métodos de
  la base devuelvan el builder concreto. Así, `to(...).text(...).subject(...)` compila sin casts
  (`aRecursiveBoundKeepsTheConcreteBuilderType`). Es el mismo truco que `Enum<E extends Enum<E>>`, gracias al cual
  `compareTo` de un enum acepta solo valores de ese enum.

### 8. Inferencia

Diamante `new ArrayList<>()` [7]; diamante con clases anónimas [9] (`diamondWithAnonymousClassesSinceNine`); `var`
[10] para variables locales; `var` en los parámetros de una lambda [11], útil para ponerles anotaciones. Una trampa:
`var list = new ArrayList<>();` infiere `ArrayList<Object>`.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 02-language/pom.xml exec:java -Dlesson=generics            # el recorrido de Main
./mvnw -f 02-language/pom.xml test -Dtest='GenericsTest'              # las pruebas de la lección
./mvnw -f 02-language/pom.xml test -Dtest='**/generics/**/*Test'      # la lección y tus ejercicios de practice/
javap -c -p -cp 02-language/target/classes 'dev.raul.oskar.learning.java.generics.Erasure$SkuComparator'   # el puente
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Erasure.java`: lo que se borra, lo que queda y el puente.
2. `Variance.java`: arreglos frente a genéricos, PECS y captura.
3. `HeapPollution.java`: tipos crudos y varargs.
4. `TypeTokens.java` y `Bounds.java`.
5. `GenericsTest.java`, con el helper `compile`; luego `Main`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Erasure.java` | Erasure, firmas que sobreviven y bridge methods | `sameRuntimeClass`, `genericTypeOfField`, `compareMethods`, `SkuComparator` | `GenericsTest.ErasureAndSignatures` |
| `Variance.java` | Covarianza de arreglos, PECS, captura de comodín | `storeIntegerInStringArray`, `sum`, `addDefaults`, `copy`, `swap` | `GenericsTest.VarianceAndPecs` |
| `HeapPollution.java` | Tipos crudos y varargs genéricos | `pollute`, `unsafeToArray`, `pairOfStrings`, `listOf` | `GenericsTest.PollutionAndTokens` |
| `TypeTokens.java` | Contenedor heterogéneo, super type tokens, `new T[]` | `Settings`, `TypeRef`, `newArray` | `GenericsTest.PollutionAndTokens` |
| `Bounds.java` | `Comparable<? super T>` y builder con cota recursiva | `max`, `NotificationBuilder`, `EmailBuilder` | `GenericsTest.BoundsAndInference` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Tutorial de genéricos][generics-tutorial] (docs.oracle.com): comodines, erasure, restricciones.
- [JLS §4.6: Type Erasure][jls-erasure] y [§4.7: Reifiable Types][jls-reifiable] (docs.oracle.com, Java SE 21).

**Artículos y libros**

- [Angelika Langer, *Java Generics FAQ*][langer]: la referencia exhaustiva sobre comodines y captura.
- Joshua Bloch, *Effective Java* (3.ª ed.): EJ-26 a EJ-33 (tipos crudos, PECS, varargs, contenedores heterogéneos).
- [Neal Gafter, *Super Type Tokens*][gafter] (2006): el origen del truco.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 17 pruebas (`GenericsTest`); 25 ejercicios (6 🎤) y su ⚡; 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[generics-tutorial]: https://docs.oracle.com/javase/tutorial/java/generics/index.html
[jls-erasure]: https://docs.oracle.com/javase/specs/jls/se21/html/jls-4.html#jls-4.6
[jls-reifiable]: https://docs.oracle.com/javase/specs/jls/se21/html/jls-4.html#jls-4.7
[langer]: http://www.angelikalanger.com/GenericsFAQ/JavaGenericsFAQ.html
[gafter]: https://gafter.blogspot.com/2006/12/super-type-tokens.html
