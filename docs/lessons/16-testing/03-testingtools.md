# 03 · `testingtools` — El resto de la caja de herramientas

<!-- toc -->
## Índice

- [03 · `testingtools` — El resto de la caja de herramientas](#03--testingtools--el-resto-de-la-caja-de-herramientas)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. AssertJ más allá de `assertThat`](#1-assertj-más-allá-de-assertthat)
    - [2. Property-based testing con jqwik](#2-property-based-testing-con-jqwik)
    - [3. HTTP de verdad con WireMock](#3-http-de-verdad-con-wiremock)
    - [4. La base de verdad con Testcontainers](#4-la-base-de-verdad-con-testcontainers)
    - [5. Asincronía con Awaitility](#5-asincronía-con-awaitility)
    - [6. Arquitectura con ArchUnit](#6-arquitectura-con-archunit)
    - [7. Diseño de pruebas](#7-diseño-de-pruebas)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `16-testing` · **Paquete:** `dev.raul.oskar.learning.java.testingtools` (módulo `junit-modern`) · **Lección:** 62 de 79
**Enlaces:** [temario](../../Temario.md#16--testingtools--el-resto-de-la-caja-de-herramientas) · [ejercicios](../../../16-testing/junit-modern/src/main/java/dev/raul/oskar/learning/java/testingtools/Exercises.md) · [código](../../../16-testing/junit-modern/src/main/java/dev/raul/oskar/learning/java/testingtools/) · [pruebas](../../../16-testing/junit-modern/src/test/java/dev/raul/oskar/learning/java/testingtools/TestingtoolsTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Las herramientas que completan JUnit y Mockito en un proyecto real: AssertJ a fondo, propiedades con jqwik, un
servidor HTTP simulado con WireMock, PostgreSQL real en un contenedor con Testcontainers, esperas sin `sleep` con
Awaitility y reglas de arquitectura con ArchUnit. Más el diseño de pruebas: la pirámide, los builders y las pruebas
*flaky*. La cobertura y el análisis estático tienen lecciones propias (`coverage` y `codequality`).

[↑ Volver al índice](#índice)

## Teoría

### 1. AssertJ más allá de `assertThat`

- **Soft assertions**: en lugar de parar en la primera falla, juntan todas y las reportan de una vez
  (`softAssertionsReportEveryFailureAtOnce`: "Multiple Failures (2 failures)").
- **Comparación recursiva**: compara campo por campo sin depender de `equals`, y permite ignorar campos
  (`recursiveComparisonComparesFieldByFieldAndCanIgnoreSome`).
- `extracting`, `singleElement`, `satisfies` y aserciones propias (`AbstractAssert`, ejercicio 3). Hamcrest y
  Truth son alternativas con otro estilo (ejercicio 4).

### 2. Property-based testing con jqwik

En lugar de ejemplos, una **propiedad** que debe cumplirse para cualquier entrada. jqwik genera 1,000 entradas y, si
alguna falla, **reduce** el contraejemplo al más pequeño posible (*shrinking*). `SplitPropertiesTest` comprueba tres
propiedades de `Split.evenly`: la suma de las partes es el total, ninguna parte difiere en más de un centavo y no hay
partes negativas.

La versión ingenua `Split.naive` pasa el ejemplo "obvio" (1,000 entre 4). Un generador encuentra enseguida una entrada
donde inventa o pierde centavos (`aGeneratorFindsTheCounterexampleThatExamplesMissed`). jqwik es **otro motor** de la
JUnit Platform, junto a Jupiter. Guarda los contraejemplos para repetirlos primero en la siguiente corrida; aquí se
guardan en `target/` (`junit-platform.properties`).

→ [Guía de usuario de jqwik][jqwik]

### 3. HTTP de verdad con WireMock

Mockear `HttpClient` no prueba los tiempos de espera, los reintentos ni el análisis de la respuesta. WireMock levanta
un **servidor HTTP real** en un puerto libre y responde lo que programe la prueba. `ExchangeRates` se prueba con una
respuesta normal, un **503 que se reintenta** (un *scenario* con estado: primero falla, luego responde,
`aServerErrorIsRetried`), un servidor **lento** que vence el tiempo de espera en los tres intentos
(`aSlowServerTimesOutOnEveryAttempt`), un 404 que **no** se reintenta y un cuerpo inesperado. `server.verify` cuenta las
peticiones que recibió.

→ [Documentación de WireMock][wiremock]

### 4. La base de verdad con Testcontainers

`StockTable` usa el *upsert* de PostgreSQL (`INSERT ... ON CONFLICT ... DO UPDATE`). Contra un PostgreSQL 17 real en
un contenedor desechable funciona (`theUpsertWorksOnRealPostgres`); contra H2, la misma sentencia es un error de
sintaxis (`h2DoesNotSpeakThePostgresDialect`). Probar contra H2 prueba otra base. Testcontainers arranca el contenedor
antes de las pruebas y lo destruye al final. Con `@Testcontainers(disabledWithoutDocker = true)`, las pruebas se
saltan si no hay Docker. El primer arranque descarga la imagen; después tarda unos segundos.

→ [Testcontainers para Java][testcontainers]

### 5. Asincronía con Awaitility

`Mailer.send` vuelve enseguida y el correo sale después. `Thread.sleep(500)` es lento cuando sobra y falla de vez en
cuando cuando falta. `await().atMost(5s).until(...)` sondea la condición y sigue apenas se cumple
(`awaitPollsUntilTheConditionHolds`). Si vence el plazo, falla con un mensaje que dice cuánto esperó
(`awaitFailsWithAClearMessageWhenTheDeadlinePasses`).

→ [Awaitility][awaitility]

### 6. Arquitectura con ArchUnit

ArchUnit lee el **bytecode compilado** y comprueba reglas de dependencias: es la versión seria de la prueba de imports
de `architecture`. `onlyTheTableClassesTouchJdbc` exige que solo las clases `*Table` dependan de `java.sql`.
`aViolatedRuleReportsWhoBrokeIt` evalúa una regla rota y muestra el reporte, que nombra la dependencia culpable
(`java.net.http.HttpClient`). Hay reglas de capas (`layeredArchitecture()`), de ciclos y de nombres (ejercicio 14).

→ [Guía de usuario de ArchUnit][archunit]

### 7. Diseño de pruebas

- **Pirámide** (muchas unitarias, pocas de punta a punta) frente a **trofeo** (el peso en las de integración): depende
  de dónde están los riesgos del sistema (ejercicio 1).
- **Test data builders** y **object mothers** para que cada prueba fije solo lo que le importa (ejercicio 6).
- **Pruebas *flaky***: orden de colecciones, tiempo, hilos y estado compartido. Se detectan repitiéndolas y se aíslan
  en CI (ejercicio 15).
- Contratos (Pact), *approval/snapshot* y caracterización de legado (ejercicios 16, 17 y 25). La concurrencia con
  jcstress está en `jmm`, y el rendimiento con JMH, en las lecciones que miden.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 16-testing/pom.xml -pl junit-modern test -Dtest='TestingtoolsTest,SplitPropertiesTest'   # necesita Docker para Database
./mvnw -f 16-testing/pom.xml -pl junit-modern exec:java -Dlesson=testingtools                        # Split ingenuo frente al bueno
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Split.java` y `SplitPropertiesTest.java`.
2. `ExchangeRates.java` y `TestingtoolsTest.Http`.
3. `StockTable.java` y `TestingtoolsTest.Database`.
4. `Mailer.java` y `TestingtoolsTest.Async`; luego `Architecture` y `AssertJ`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Split.java` | Repartir un monto (bueno e ingenuo) | `evenly`, `naive` | `SplitPropertiesTest`, `TestingtoolsTest.Generators` |
| `ExchangeRates.java` | Cliente HTTP con tiempo de espera y reintentos | `rate` | `TestingtoolsTest.Http` |
| `StockTable.java` | *Upsert* de PostgreSQL | `add`, `quantity` | `TestingtoolsTest.Database` |
| `Mailer.java` | Envío en segundo plano | `send`, `sent` | `TestingtoolsTest.Async` |
| `TestingtoolsTest.java` | ArchUnit y AssertJ | `Architecture`, `AssertJ` | — |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [jqwik][jqwik], [WireMock][wiremock], [Testcontainers][testcontainers], [Awaitility][awaitility] y
  [ArchUnit][archunit].
- [AssertJ: aserciones básicas][assertj] (assertj.github.io).

**Artículos**

- [Martin Fowler, *Eradicating Non-Determinism in Tests*][flaky] (martinfowler.com).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 17 pruebas (`TestingtoolsTest` 14, `SplitPropertiesTest` 3; las de PostgreSQL necesitan Docker); 25
  ejercicios (6 🎤) y su ⚡ (suite completa del `OrderService`); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[jqwik]: https://jqwik.net/docs/current/user-guide.html
[wiremock]: https://wiremock.org/docs/
[testcontainers]: https://java.testcontainers.org/
[awaitility]: https://github.com/awaitility/awaitility/wiki/Usage
[archunit]: https://www.archunit.org/userguide/html/000_Index.html
[assertj]: https://assertj.github.io/doc/
[flaky]: https://martinfowler.com/articles/nonDeterminism.html
