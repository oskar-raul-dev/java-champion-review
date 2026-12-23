# 01 · `unittesting` — Pruebas unitarias desde el primer día

<!-- toc -->
## Índice

- [01 · `unittesting` — Pruebas unitarias desde el primer día](#01--unittesting--pruebas-unitarias-desde-el-primer-día)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Por qué va primero](#1-por-qué-va-primero)
    - [2. Anatomía de una prueba](#2-anatomía-de-una-prueba)
    - [3. Las aserciones de JUnit](#3-las-aserciones-de-junit)
    - [4. AssertJ y sus mensajes](#4-assertj-y-sus-mensajes)
    - [5. Pruebas parametrizadas](#5-pruebas-parametrizadas)
    - [6. Aislamiento: una instancia por prueba](#6-aislamiento-una-instancia-por-prueba)
    - [7. Correr pruebas y leer reportes](#7-correr-pruebas-y-leer-reportes)
    - [8. El ciclo de los ejercicios y TDD](#8-el-ciclo-de-los-ejercicios-y-tdd)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `01-unit-testing` · **Paquete:** `dev.raul.oskar.learning.java.unittesting` · **Lección:** 7 de 79
**Enlaces:** [temario](../../Temario.md#01--unittesting--pruebas-unitarias-desde-el-primer-día) · [ejercicios](../../../01-unit-testing/src/main/java/dev/raul/oskar/learning/java/unittesting/Exercises.md) · [código](../../../01-unit-testing/src/main/java/dev/raul/oskar/learning/java/unittesting/) · [pruebas](../../../01-unit-testing/src/test/java/dev/raul/oskar/learning/java/unittesting/UnittestingTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Lo justo de JUnit 6 y AssertJ para que, desde aquí, cada caso de una lección se demuestre con una prueba y no dando
play y mirando la consola: la forma de una prueba, las aserciones, las parametrizadas, cómo correr una sola y cómo
leer un reporte, y el ciclo rojo → verde → refactor con el que se resuelven todos los ejercicios del curso.

[↑ Volver al índice](#índice)

## Teoría

### 1. Por qué va primero

Un `main` que imprime "Total: $1,538.00 MXN" no dice si 1,538 es correcto, y nadie vuelve a mirarlo cuando el
código cambia. Una prueba lo afirma y lo vuelve a comprobar en cada build. Por eso cada lección del curso tiene un
`Main` corto para leer (`Main` de esta lección dice justo eso) y una clase de pruebas con la verdad. Lo avanzado
(extensiones, Mockito, PIT, la historia de JUnit 3 a 6) queda en `16-testing`.

### 2. Anatomía de una prueba

```java
@Test
@DisplayName("agregar el mismo SKU acumula la cantidad")
void addingTheSameSkuAccumulatesTheQuantity() {
    cart.add("CAF-0001", 2, COFFEE);   // arrange: el estado de partida
    cart.add("CAF-0001", 3, COFFEE);   // act: una sola acción
    assertEquals(5, cart.units());     // assert: lo que debe ser cierto
}
```

- **Arrange, act, assert**: tres bloques, una acción y un comportamiento por prueba (`UnittestingTest.Anatomy`).
- **El nombre dice el comportamiento** (`aNonPositiveQuantityIsRejected`), no el método (`testAdd`). `@DisplayName`
  pone un nombre legible en el reporte; `@Nested` agrupa pruebas relacionadas en clases internas.
- Una buena prueba es **FIRST**: rápida (*fast*), aislada (*isolated*), repetible, autoverificable (pasa o falla sin
  que alguien mire) y oportuna (escrita junto al código, o antes).

### 3. Las aserciones de JUnit

- `assertEquals(esperado, obtenido)`: **el esperado va primero**. Invertidos, el mensaje dice lo contrario de lo que
  pasó (ejercicio 3).
- `assertThrows(Tipo.class, () -> …)` devuelve la excepción para revisar su mensaje
  (`aNonPositiveQuantityIsRejected`), y además se comprueba que el carrito no cambió.
- `assertAll(...)` corre todas las aserciones y reporta **todos** los fallos juntos, no solo el primero
  (`assertAllReportsEveryFailureNotJustTheFirst`).

→ [Guía de usuario de JUnit][junit-guide]

### 4. AssertJ y sus mensajes

AssertJ encadena aserciones que se leen como una frase y, sobre todo, falla con mensajes que dicen **qué** está mal
(`UnittestingTest.AssertJ`):

```java
assertThat(cart.lines()).hasSize(2)
        .extracting(Cart.Line::sku, Cart.Line::quantity)
        .containsExactly(tuple("CAF-0001", 2), tuple("TAZ-0001", 1));
```

`assertJsFailureMessagesSayWhatIsMissing` compara los dos mensajes ante el mismo error. AssertJ dice "some elements
were not found: [TAZ-0002] and others were not expected: [TAZ-0001]". Un `assertTrue(lista.equals(otra))` dice
"expected: <true> but was: <false>", y hay que depurar para saber qué faltó. Además: `assertThatThrownBy` para
excepciones (tipo y mensaje), `Optional` (`get()`, `isEmpty()`) y `SoftAssertions`, que juntan varios fallos como
`assertAll`.

→ [AssertJ: documentación][assertj]

### 5. Pruebas parametrizadas

Cuando una regla tiene bordes, diez métodos casi iguales se reemplazan por una tabla (`UnittestingTest.Parameterized`):

- `@CsvSource` para pares entrada → salida: `Discounts.bulkPercent` con cada borde (9 → 0 %, 10 → 5 %, 49 → 5 %,
  50 → 10 %…). El `name = "{0} unidades → {1} %"` hace legible cada caso en el reporte.
- `@ValueSource` para "todas estas entradas son inválidas" (`invalidQuantities`).
- `@MethodSource` cuando los argumentos son objetos (`moneyFormatting` con varios `Money`).

La regla para elegir casos: **cada borde y un valor de cada lado**. Ahí viven los errores de "uno de más o de menos".

### 6. Aislamiento: una instancia por prueba

JUnit crea **una instancia nueva de la clase de prueba para cada método**, y `@BeforeEach` prepara el estado (aquí,
un `Cart` nuevo). Ninguna prueba ve lo que dejó otra, y el orden en que corren no importa
(`eachTestGetsAFreshCart`). El estado `static` mutable rompe esa garantía: es el origen típico de pruebas que pasan
solas y fallan juntas (ejercicio 10).

### 7. Correr pruebas y leer reportes

```bash
./mvnw -f 01-unit-testing/pom.xml test                                    # todas las de la sección
./mvnw -f 01-unit-testing/pom.xml test -Dtest='UnittestingTest'           # una clase
./mvnw -f 01-unit-testing/pom.xml test -Dtest='UnittestingTest$AssertJ'   # un @Nested
./mvnw -f 02-language/pom.xml test -Dtest='StringsTest#*Pool*'            # métodos que coinciden
./mvnw -f 02-language/pom.xml test -Dtest='**/strings/**/*Test'           # un paquete, con practice/
```

- `test` compila y corre las pruebas unitarias; `verify` además corre las de integración (sufijo `IT`, con Failsafe,
  en las secciones que lo configuran) y las verificaciones del build.
- En el IDE: el icono del margen corre una prueba o una clase; "Rerun failed tests" repite solo las que fallaron.
- **Reportes**: la consola resume; `target/surefire-reports/` tiene un `.txt` por clase (el detalle del fallo) y un
  `.xml` (lo que leen Jenkins y los IDE). En un stack trace de una prueba fallida, la primera línea con tu paquete
  bajo `org.opentest4j`/`org.assertj` es la aserción; más abajo está el código que llamaste.

→ [Maven Surefire: correr una sola prueba][surefire-single]

### 8. El ciclo de los ejercicios y TDD

Todos los ejercicios del curso empiezan igual: un stub con la firma que lanza
`UnsupportedOperationException("ejercicio NN")` (`ExerciseStub.shippingCents`) y una prueba que, por lo tanto,
**falla** (`aStubFailsOnPurposeUntilYouSolveIt`). Luego:

1. **Rojo**: escribe la prueba del caso más simple; falla.
2. **Verde**: el código mínimo que la hace pasar, aunque sea feo.
3. **Refactor**: limpia el código con las pruebas en verde.

`tddStartsWithTheSimplestFailingCase` muestra los tres primeros pasos para el total del carrito: vacío → 0, una
línea, y el descuento por volumen. Es el método del ⚡ (romanos con un commit por paso).

→ [Kent Beck, *Test-Driven Development: By Example*][tdd]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 01-unit-testing/pom.xml exec:java -Dlesson=unittesting             # el recorrido de Main
./mvnw -f 01-unit-testing/pom.xml test -Dtest='UnittestingTest'               # las pruebas de la lección
./mvnw -f 01-unit-testing/pom.xml test -Dtest='**/unittesting/**/*Test'       # la lección y tus ejercicios de practice/
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Money.java`, `Cart.java` y `Discounts.java`: lo que se prueba.
2. `UnittestingTest.java`, clase por clase: `Anatomy`, `AssertJ`, `Parameterized`, `TheExerciseCycle`.
3. Rompe algo a propósito (cambia el 5 % por 6 % en `Discounts`) y lee el reporte.
4. `ExerciseStub.java` y el ejercicio 01.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Money.java` | Un valor inmutable con reglas (moneda, desbordamiento, formato) | `mxn`, `plus`, `times`, `format` | `UnittestingTest.AssertJ`, `UnittestingTest.Parameterized` |
| `Cart.java` | Estado mutable con reglas: lo que se prueba | `add`, `remove`, `line`, `units`, `total` | `UnittestingTest.Anatomy`, `UnittestingTest.AssertJ` |
| `Discounts.java` | Una regla por tramos: bordes | `bulkPercent` | `UnittestingTest.Parameterized` |
| `ExerciseStub.java` | El stub con que empieza cada ejercicio | `shippingCents` | `UnittestingTest.TheExerciseCycle` |
| `Main.java` | Recorrido para leer, sin verificar nada | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Guía de usuario de JUnit][junit-guide] (junit.org): anotaciones, aserciones, parametrizadas y ciclo de vida.
- [AssertJ][assertj] (assertj.github.io): aserciones de colecciones, excepciones y suaves.
- [Maven Surefire: correr una sola prueba][surefire-single] (maven.apache.org): la sintaxis de `-Dtest`.

**Libros**

- [Kent Beck, *Test-Driven Development: By Example*][tdd] (2002): el ciclo rojo → verde → refactor.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 26 pruebas (`UnittestingTest`); 25 ejercicios (5 🎤) y su ⚡ (romanos con TDD); 0 resueltos en
  `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[junit-guide]: https://docs.junit.org/current/user-guide/
[assertj]: https://assertj.github.io/doc/
[surefire-single]: https://maven.apache.org/surefire/maven-surefire-plugin/examples/single-test.html
[tdd]: https://www.oreilly.com/library/view/test-driven-development/0321146530/
