# 05 · `patterns` — Pattern matching y la sintaxis moderna

<!-- toc -->
## Índice

- [05 · `patterns` — Pattern matching y la sintaxis moderna](#05--patterns--pattern-matching-y-la-sintaxis-moderna)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Switch expresión [14]](#1-switch-expresión-14)
    - [2. `instanceof` con patrón [16]](#2-instanceof-con-patrón-16)
    - [3. Patrones en `switch` y de record [21]](#3-patrones-en-switch-y-de-record-21)
    - [4. Exhaustividad, dominancia y `null`](#4-exhaustividad-dominancia-y-null)
    - [5. Programación orientada a datos](#5-programación-orientada-a-datos)
    - [6. Después de 21](#6-después-de-21)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `02-language` · **Paquete:** `dev.raul.oskar.learning.java.patterns` · **Lección:** 12 de 79
**Enlaces:** [temario](../../Temario.md#02--patterns--pattern-matching-y-la-sintaxis-moderna) · [ejercicios](../../../02-language/src/main/java/dev/raul/oskar/learning/java/patterns/Exercises.md) · [código](../../../02-language/src/main/java/dev/raul/oskar/learning/java/patterns/) · [pruebas](../../../02-language/src/test/java/dev/raul/oskar/learning/java/patterns/PatternsTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Lo que cambió en `switch` e `instanceof` de 14 a 21: expresiones sin caída entre casos, patrones que prueban,
convierten y deconstruyen en un paso, guardas, exhaustividad con tipos sellados y el manejo de `null`. Y la idea que
los une: programar con datos (records sellados) y funciones (`switch`), como alternativa al Visitor.

[↑ Volver al índice](#índice)

## Teoría

### 1. Switch expresión [14]

El `switch` sentencia tiene un error de fábrica: si falta un `break`, el caso "cae" al siguiente.
`Switches.deliveryDaysOld` lo muestra: el sábado da 1 día en lugar de 2
(`theOldSwitchFallsThroughWhenABreakIsMissing`). El `switch` **expresión** (JEP 361) lo elimina:

- **Flechas** (`case X -> …`): sin caída, un caso es una expresión o un bloque.
- **Varios valores** por caso (`case MONDAY, TUESDAY ->`).
- **`yield`** devuelve el valor de un caso con bloque (`Switches.shippingLabel`).
- **Exhaustividad**: una expresión sobre un `enum` sin `default` tiene que cubrir todos los valores; si falta uno,
  no compila (`aSwitchExpressionOverAnEnumMustBeExhaustive` lo prueba compilando en memoria con `javax.tools`). Y si
  mañana se agrega un valor, el compilador señala cada `switch` que falta actualizar, algo que un `default` escondería.

→ [JEP 361: Switch Expressions][jep361]

### 2. `instanceof` con patrón [16]

`o instanceof Card c` prueba, convierte y nombra en un paso (JEP 394). La variable existe **solo donde el patrón ya
coincidió**: en `o instanceof Card c && c.international()` (`Payments.isInternationalCard`), y después de un
`if (!(o instanceof Card c)) return …;`. Es el *flow scoping*. Elimina el cast repetido y los `ClassCastException`
por copiar y pegar.

→ [JEP 394: Pattern Matching for instanceof][jep394]

### 3. Patrones en `switch` y de record [21]

En 21 (JEP 441 y JEP 440), `switch` acepta patrones de tipo y de record, con guardas:

```java
return switch (method) {
    case Card(String brand, var last4, boolean intl) when intl -> amount * 45 / 1000;
    case Card(var brand, var last4, var intl) when brand.equals("AMEX") -> amount * 35 / 1000;
    case Card c -> amount * 29 / 1000;
    case Transfer t -> 500;
    case Cash cash -> 0;
};
```

- Un **patrón de record** deconstruye los componentes; `var` infiere su tipo.
- **`when`** agrega una condición al caso.
- Los patrones **se anidan**. `Orders.shippingCents` deconstruye pedido, cliente y dirección en un solo `case`, y se
  compara con la versión de getters e `if` (`nestedRecordPatternsReplaceGetterChains`).

→ [JEP 441: Pattern Matching for switch][jep441] · [JEP 440: Record Patterns][jep440]

### 4. Exhaustividad, dominancia y `null`

- **Exhaustividad con sealed**: `Payments.Method` solo permite `Card`, `Transfer` y `Cash`, así que un `switch` que
  las cubre no necesita `default`. Si olvida una, no compila (`aMissingSubtypeDoesNotCompile`). Si un subtipo nuevo
  aparece en runtime sin recompilar el `switch`, el compilador agregó un caso implícito que lanza `MatchException`
  (ejercicio 20).
- **Dominancia**: un caso general antes que uno específico (`case CharSequence` antes de `case String`) hace
  inalcanzable al segundo, y javac lo rechaza (`aGeneralCaseBeforeASpecificOneIsDominated`). Por eso, en `feeCents`,
  las tarjetas con guarda van antes que `case Card c`.
- **`null`**: un `switch` sobre `null` lanza `NullPointerException`, salvo que tenga `case null` [21]
  (`Payments.describe`, `caseNullOrANullPointerException`).

### 5. Programación orientada a datos

`Expr` es un AST de records sellados (`Num`, `Add`, `Mul`, `Neg`) y sus operaciones son funciones con un `switch`
exhaustivo: `eval`, `show` y `simplify`. Las reglas de simplificación son patrones anidados:

```java
case Add(var l, Num(var zero)) when zero == 0 -> simplify(l);   // x + 0 → x
case Neg(Neg(var x)) -> simplify(x);                            // −(−x) → x
```

Agregar una operación es escribir una función, sin tocar los records ni escribir un Visitor. Agregar un tipo obliga a
actualizar cada `switch`, y el compilador los encuentra. Es el *expression problem* de la lección `solid`, resuelto
del lado de las operaciones. Con los records, la igualdad es por contenido: `simplify` se prueba comparando árboles
con `equals` (`evaluateShowAndSimplifyAreJustFunctions`).

→ [Brian Goetz: *Data-Oriented Programming in Java*][dop]

### 6. Después de 21

➡️ Van en `26-java25` · `language25`: patrones sin nombre `_` [22], patrones primitivos (`case int i when i > 0`,
preview de 23 a 25), *flexible constructor bodies*, *compact source files* e `import module` [25].

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 02-language/pom.xml exec:java -Dlesson=patterns            # el recorrido de Main
./mvnw -f 02-language/pom.xml test -Dtest='PatternsTest'              # las pruebas de la lección
./mvnw -f 02-language/pom.xml test -Dtest='**/patterns/**/*Test'      # la lección y tus ejercicios de practice/
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Switches.java`: el `switch` viejo y el nuevo.
2. `Payments.java`: patrones de record, guardas y `case null`.
3. `Orders.java`: patrones anidados frente a getters.
4. `Expr.java`: datos y funciones.
5. `PatternsTest.java`, con el helper `compile` para lo que no compila; luego `Main`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Switches.java` | Caída entre casos, switch expresión, `yield` | `deliveryDaysOld`, `deliveryDays`, `shippingLabel` | `PatternsTest.SwitchExpressions` |
| `Payments.java` | Sealed, patrones de record, guardas, `case null`, `instanceof` con patrón | `Method`, `feeCents`, `describe`, `isInternationalCard` | `PatternsTest.PatternMatching` |
| `Orders.java` | Patrones anidados frente a getters | `shippingCents`, `shippingCentsOld` | `PatternsTest.PatternMatching` |
| `Expr.java` | Programación orientada a datos | `eval`, `simplify`, `show` | `PatternsTest.DataOrientedProgramming` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [JEP 361][jep361], [JEP 394][jep394], [JEP 440][jep440] y [JEP 441][jep441] (openjdk.org): switch expresión,
  `instanceof` con patrón, patrones de record y patrones en `switch`.
- [Pattern matching (Java SE 21)][guide-patterns] (docs.oracle.com): la guía del lenguaje.

**Artículos**

- [Brian Goetz, *Data-Oriented Programming in Java*][dop] (InfoQ, 2022): records, sealed y patrones como estilo.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 19 pruebas (`PatternsTest`); 25 ejercicios (6 🎤) y su ⚡ (parte 2 del evaluador de `oop`); 0
  resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[jep361]: https://openjdk.org/jeps/361
[jep394]: https://openjdk.org/jeps/394
[jep440]: https://openjdk.org/jeps/440
[jep441]: https://openjdk.org/jeps/441
[guide-patterns]: https://docs.oracle.com/en/java/javase/21/language/pattern-matching.html
[dop]: https://www.infoq.com/articles/data-oriented-programming-java/
