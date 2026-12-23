# 01 · `junit` — De JUnit 3 a JUnit 6

<!-- toc -->
## Índice

- [01 · `junit` — De JUnit 3 a JUnit 6](#01--junit--de-junit-3-a-junit-6)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. JUnit 3: herencia y convenciones](#1-junit-3-herencia-y-convenciones)
    - [2. JUnit 4: anotaciones, runners y reglas](#2-junit-4-anotaciones-runners-y-reglas)
    - [3. JUnit 5: Platform, Jupiter y Vintage](#3-junit-5-platform-jupiter-y-vintage)
    - [4. Migrar de 4 a Jupiter](#4-migrar-de-4-a-jupiter)
    - [5. El modelo de extensiones](#5-el-modelo-de-extensiones)
    - [6. Lo que trajo Jupiter](#6-lo-que-trajo-jupiter)
    - [7. JUnit 6](#7-junit-6)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `16-testing` (módulos `junit-legacy` y `junit-modern`) · **Paquete:**
`dev.raul.oskar.learning.java.junit` · **Lección:** 60 de 79
**Enlaces:** [temario](../../Temario.md#16--junit--de-junit-3-a-junit-6) · [ejercicios](../../../16-testing/junit-modern/src/main/java/dev/raul/oskar/learning/java/junit/Exercises.md) · [código legado](../../../16-testing/junit-legacy/src/test/java/dev/raul/oskar/learning/java/junit/legacy/) · [código nuevo](../../../16-testing/junit-modern/src/test/java/dev/raul/oskar/learning/java/junit/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo cambió JUnit en veinte años y por qué: de heredar de `TestCase` (3) a anotaciones, runners y reglas (4), a una
plataforma con motores intercambiables y un modelo de extensiones (5), y lo que limpió JUnit 6. Con la misma suite en
cada estilo, la migración de 4 a Jupiter y extensiones propias que reemplazan a las reglas. Lo básico de JUnit y
AssertJ está en `unittesting`.

[↑ Volver al índice](#índice)

## Teoría

### 1. JUnit 3: herencia y convenciones

Una prueba de JUnit 3 (2002) **hereda de `TestCase`**, y sus métodos de prueba son los que empiezan con `test`
(`CalculatorJUnit3Test`). `setUp` y `tearDown` van antes y después de cada uno, y las excepciones se prueban con
`try`/`fail`. El problema de las convenciones de nombres (EJ-39): un método mal nombrado (`totalWithDiscountTypo`)
**no corre y nadie se entera**. El `Launcher` descubre 2 pruebas, no 3 (`junit3NamingConventionsSilentlySkipATypo`).
Todavía aparece en código legado y corre con el motor Vintage.

### 2. JUnit 4: anotaciones, runners y reglas

JUnit 4 (2006) cambió la herencia por **anotaciones** (`CalculatorJUnit4Test`): `@Test`, `@Before`, `@BeforeClass`,
`@Ignore`, `@Test(expected = …)`, `@Test(timeout = …)` y `Assume`. Su mecanismo de extensión eran dos cosas:

- **Runners** (`@RunWith`): toman el control de toda la clase. `Parameterized` (`DiscountParameterizedTest`) arma un
  caso por fila. El límite: **un solo runner por clase**, así que `Parameterized` no se combina con
  `SpringRunner` ni con `MockitoJUnitRunner`.
- **Reglas** (`@Rule`, `@ClassRule`): comportamiento reutilizable alrededor de cada prueba, como `TemporaryFolder`,
  `TestName` o una propia (`TimingRule`, un `TestWatcher` que mide la duración, `aCustomRuleSawEveryJUnit4Test`).
  Guardan estado en sus campos y no siempre componen bien entre sí.

### 3. JUnit 5: Platform, Jupiter y Vintage

JUnit 5 (2017) separó dos cosas que en 4 estaban juntas:

- **JUnit Platform**: el `Launcher`, que descubre y ejecuta pruebas, y la API para que IDE, Maven y Gradle lo usen.
- **Engines** que entienden cada estilo: **Jupiter** (el modelo nuevo) y **Vintage** (corre JUnit 3 y 4). Otros
  frameworks traen el suyo (Spock, Kotest, Cucumber).

`LauncherTest` usa la API del `Launcher` para correr la suite de JUnit 4 y su gemela migrada. La primera la ejecuta el
motor `junit-vintage` y la segunda `junit-jupiter`, en el mismo build
(`vintageRunsJUnit4AndJupiterRunsTheMigratedSuite`). Así se migra de a poco: Vintage mantiene corriendo lo viejo
mientras se reescribe.

→ [Guía de usuario de JUnit: arquitectura][junit-guide]

### 4. Migrar de 4 a Jupiter

`CalculatorJupiterTest` es la suite de JUnit 4 migrada, prueba por prueba:

| JUnit 4 | Jupiter |
|---|---|
| `@Before` / `@After` / `@BeforeClass` / `@AfterClass` | `@BeforeEach` / `@AfterEach` / `@BeforeAll` / `@AfterAll` |
| `@Ignore` | `@Disabled` |
| `@Test(expected = X.class)` | `assertThrows(X.class, …)` o AssertJ |
| `@Test(timeout = 1000)` | `@Timeout` o `assertTimeoutPreemptively` |
| `@RunWith(Parameterized.class)` | `@ParameterizedTest` con una fuente |
| `@Rule TemporaryFolder` / `TestName` | `@TempDir` / un parámetro `TestInfo` |
| `@Rule` propia, `@RunWith` propio | Una extensión (`@ExtendWith`) |
| `@Category` | `@Tag` |
| `org.junit.Assume` | `org.junit.jupiter.api.Assumptions` |

OpenRewrite tiene recetas que hacen la mayor parte de esto solas (ejercicio 22).

### 5. El modelo de extensiones

En lugar de runners y reglas, Jupiter tiene **extensiones**: interfaces para cada punto del ciclo de vida, que se
pueden combinar sin límite.

- **Callbacks** (`BeforeEachCallback`, `BeforeTestExecutionCallback`…): `TimingExtension` reemplaza a la `TimingRule`.
  En lugar de campos, guarda el inicio en el **`ExtensionContext.Store`**, con un espacio de nombres propio. Así la
  extensión no tiene estado y es segura en paralelo (`theTimingExtensionRecordedThePreviousTest`).
- **`ParameterResolver`**: `InventoryExtension` inyecta un `Inventory` preparado en cualquier prueba que lo pida. Lo
  guarda en el `Store` del método, y dos parámetros de la misma prueba reciben la misma instancia
  (`bothParametersAreTheSameInventory`), mientras cada prueba recibe una nueva (`eachTestGetsAFreshOne`). Es como
  `MockitoExtension` y `SpringExtension` entregan sus objetos.
- **`TestExecutionExceptionHandler`**: `KnownBugExtension` convierte la excepción declarada en una prueba
  **abortada** (omitida con motivo) en lugar de fallida (`aKnownBugIsReportedAsAbortedNotFailed`).
- **Registro**: declarativo (`@ExtendWith`, también dentro de una anotación propia como `@KnownBug`), programático
  (`@RegisterExtension` en un campo, `theCallbackRanBeforeThisTest`) y automático por `ServiceLoader` (ejercicio 18).
  Otros puntos de extensión: `InvocationInterceptor`, `TestWatcher` y `ExecutionCondition`.

→ [Guía de usuario de JUnit: extensiones][junit-extensions]

### 6. Lo que trajo Jupiter

- Pruebas parametrizadas con varias fuentes y **conversores** propios (`MoneyConverter` convierte "12.50 MXN" en un
  `Money`, `anArgumentConverterParsesMoney`), y agregadores.
- **Pruebas dinámicas** (`@TestFactory`, `dynamicTestsFromData`) y repetidas (`@RepeatedTest`).
- `assertTimeout` (deja terminar el bloque y después compara) frente a `assertTimeoutPreemptively` (lo corta en otro
  hilo, `assertTimeoutWaitsButPreemptiveAborts`).
- Condiciones (`@EnabledIf`, `@EnabledOnOs`), tags, orden de métodos (`@TestMethodOrder`), `@Nested`, y
  `@TestInstance(PER_CLASS)`, donde todas las pruebas comparten una instancia (`bothTestsSharedTheInstance`).
- Ejecución en paralelo configurable, con `@ResourceLock` para lo compartido (ejercicio 13).

### 7. JUnit 6

JUnit 6 (2025), la versión del curso, pide **Java 17** como mínimo, unifica el número de versión de Platform, Jupiter
y Vintage, agrega anotaciones de nulabilidad JSpecify y soporte de funciones `suspend` de Kotlin, **depreca Vintage**
(sigue incluido, para migrar) y elimina APIs deprecadas de la serie 5. Migrar de 5 a 6 suele ser cambiar la versión
y arreglar lo que usaba APIs eliminadas (ejercicio 20).

→ [JUnit 6: notas de la versión][junit6]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 16-testing/pom.xml verify                                         # los tres módulos de la sección
./mvnw -f 16-testing/pom.xml -pl junit-legacy test                          # JUnit 3 y 4 con Vintage, y el Launcher
./mvnw -f 16-testing/pom.xml -pl junit-modern test -Dtest='JunitTest'       # extensiones de Jupiter
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `junit-legacy`: `CalculatorJUnit3Test`, `CalculatorJUnit4Test`, `TimingRule`, `DiscountParameterizedTest`.
2. `CalculatorJupiterTest`: la misma suite migrada.
3. `LauncherTest`: los dos motores.
4. `junit-modern`: `TimingExtension`, `InventoryExtension`, `KnownBugExtension`, `MoneyConverter` y `JunitTest`.

[↑ Volver al índice](#índice)

## Mapa del código

| Módulo / archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `junit-legacy/PriceCalculator.java` | El código bajo prueba de las tres suites | `totalCents`, `discountPercent` | las suites de `junit-legacy` |
| `junit-legacy/CalculatorJUnit3Test.java` | JUnit 3: `TestCase`, `setUp`, convención `test…` | — | `LauncherTest.junit3NamingConventionsSilentlySkipATypo` |
| `junit-legacy/CalculatorJUnit4Test.java`, `TimingRule.java`, `DiscountParameterizedTest.java` | JUnit 4: anotaciones, reglas, `Parameterized` | `TimingRule.TIMINGS` | `LauncherTest` |
| `junit-legacy/CalculatorJupiterTest.java` | La suite migrada | — | `LauncherTest.vintageRunsJUnit4AndJupiterRunsTheMigratedSuite` |
| `junit-modern/TimingExtension.java`, `InventoryExtension.java`, `KnownBugExtension.java` | Callbacks con `Store`, `ParameterResolver`, manejo de excepciones | `TIMINGS`, `KnownBug` | `JunitTest.Extensions`, `ParameterResolution`, `KnownBugs` |
| `junit-modern/MoneyConverter.java`, `Money.java`, `Inventory.java` | Conversor de argumentos y el dominio que se inyecta | `parse`, `reserve` | `JunitTest.Parameterized` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Guía de usuario de JUnit][junit-guide] (docs.junit.org): arquitectura, extensiones, parametrizadas y migración.
- [Extensiones][junit-extensions] (docs.junit.org): cada punto de extensión y el `Store`.
- [Notas de la versión de JUnit 6][junit6] (docs.junit.org).

**Libros**

- Joshua Bloch, *Effective Java* (3.ª ed.): EJ-39 (anotaciones en lugar de convenciones de nombres).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 47 pruebas (27 en `junit-legacy` sobre dos motores, 20 en `junit-modern`, una abortada a
  propósito); 25 ejercicios (6 🎤) y su ⚡; 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[junit-guide]: https://docs.junit.org/current/user-guide/
[junit-extensions]: https://docs.junit.org/current/user-guide/#extensions
[junit6]: https://docs.junit.org/current/release-notes/
