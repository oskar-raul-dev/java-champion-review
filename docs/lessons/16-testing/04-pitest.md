# 04 · `pitest` — Pruebas de mutación

<!-- toc -->
## Índice

- [04 · `pitest` — Pruebas de mutación](#04--pitest--pruebas-de-mutación)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. La idea](#1-la-idea)
    - [2. Cobertura no es calidad: el experimento](#2-cobertura-no-es-calidad-el-experimento)
    - [3. Mutantes equivalentes](#3-mutantes-equivalentes)
    - [4. Cómo funciona PIT por dentro](#4-cómo-funciona-pit-por-dentro)
    - [5. Mutadores](#5-mutadores)
    - [6. Configuración en Maven](#6-configuración-en-maven)
    - [7. Usable en proyectos grandes, y Descartes](#7-usable-en-proyectos-grandes-y-descartes)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `16-testing` · **Paquete:** `dev.raul.oskar.learning.java.pitest` (módulo `mutation`) · **Lección:** 63 de 79
**Enlaces:** [temario](../../Temario.md#16--pitest--pruebas-de-mutación) · [ejercicios](../../../16-testing/mutation/src/main/java/dev/raul/oskar/learning/java/pitest/Exercises.md) · [código](../../../16-testing/mutation/src/main/java/dev/raul/oskar/learning/java/pitest/) · [pruebas](../../../16-testing/mutation/src/test/java/dev/raul/oskar/learning/java/pitest/PitestTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo saber si las pruebas detectan defectos o solo ejecutan código: las pruebas de mutación con PIT. Con unas reglas
de envío y dos suites, una débil con 100 % de cobertura y otra buena, PIT corre desde Maven y desde una prueba.
También: cómo funciona por dentro, qué son los mutantes equivalentes (y qué revelan del código) y cómo hacerlo usable
en un CI.

[↑ Volver al índice](#índice)

## Teoría

### 1. La idea

PIT introduce defectos pequeños en el código, los **mutantes** (`>=` por `>`, `+` por `-`, quitar una llamada,
devolver `0`), y corre las pruebas contra cada uno. Si alguna prueba falla, el mutante está **muerto** (*killed*); si
todas pasan, **sobrevivió** (*survived*): hay un defecto que las pruebas no detectarían. Otros estados: `NO_COVERAGE`
(ninguna prueba ejecuta esa línea), `TIMED_OUT` (el mutante colgó la prueba; cuenta como muerto), `MEMORY_ERROR` y
`RUN_ERROR`. El **mutation score** es el porcentaje de mutantes muertos.

### 2. Cobertura no es calidad: el experimento

`PitestTest.pit` corre PIT desde una prueba con la API de `pitest-entry`, la misma que usan los plugins de Maven y
Gradle, sobre `ShippingRules`:

| Suite | Líneas cubiertas | Mutantes muertos |
|---|---|---|
| `ShippingRulesWeakSuite` (aserciones `isPositive()`) | 100 % | **menos del 50 %** |
| `ShippingRulesTest` (límites exactos, cada aserción comentada) | 100 % | 19 de 22 (los 3 vivos son equivalentes) |

`fullLineCoverageDoesNotMeanGoodTests`: la suite débil recorre todas las líneas, pero no detecta que se quite la
llamada a `audit.accept` ni que `>=` pase a ser `>`. Es la respuesta 🎤 a "¿por qué el 90 % de cobertura no garantiza
buenas pruebas?". La cobertura dice qué se ejecutó; la mutación dice qué se **vigila**.

### 3. Mutantes equivalentes

Un mutante **equivalente** cambia el código pero no el comportamiento observable, y por eso ninguna prueba puede
matarlo. `ShippingRulesTest` deja vivos exactamente tres
(`theGoodSuiteKillsEverythingButTheEquivalentMutants`):

- `zoneDistance`: `from >= to` → `from > to`. Cuando `from == to`, las dos ramas dan `0`
  (`theEquivalentMutantReallyBehavesTheSame` compara las dos versiones en todo un rango).
- `costCents`, línea 34: `weightGrams <= 1_000` → `< 1_000`, y la condición cambiada por `false`. La rama de abajo
  calcula `extraKg = 0` para cualquier peso de 1 a 1,000 gramos, así que da lo mismo.

Los dos de `costCents` **revelan código redundante**: la rama del primer kilo sobra (ejercicio 6). Ante un
sobreviviente hay tres salidas: matarlo con una aserción, simplificar el código, o documentarlo como equivalente.

### 4. Cómo funciona PIT por dentro

1. Corre la suite una vez y mide **qué pruebas cubren cada línea**.
2. Genera los mutantes **en bytecode, en memoria**, con ASM. No recompila nada, y por eso es rápido.
3. Para cada mutante corre **solo las pruebas que cubren esa línea**, empezando por las más rápidas, y se detiene en
   la primera que falla (`pitOnlyRunsTheTestsThatCoverEachMutant`).
4. Todo corre en **JVMs hijas** (*minions*): un mutante que cuelga o revienta la JVM no tumba la corrida, y se
   reporta como `TIMED_OUT` o `MEMORY_ERROR`.

### 5. Mutadores

| Mutador (grupo `DEFAULTS`) | Qué cambia |
|---|---|
| Conditionals boundary | `<` ↔ `<=`, `>` ↔ `>=` |
| Negate conditionals | `==` ↔ `!=`, `<` ↔ `>=`… |
| Math | `+` ↔ `-`, `*` ↔ `/`… |
| Increments, invert negatives | `i++` ↔ `i--`, `-x` → `x` |
| Return values | devolver `0`, `false`, `true`, `null`, `""`, colecciones vacías |
| Void method calls | quitar una llamada `void` |
| Remove conditionals | cambiar una condición por `true` o `false` |

`STRONGER` y `ALL` agregan más (ejercicio 8). Una sorpresa medida en esta lección: **sin la lista `<mutators>`**, el
plugin de Maven genera otra mezcla de mutadores que con `DEFAULTS` explícito. El `pom.xml` la declara para que Maven y
`PitestTest` muten lo mismo.

### 6. Configuración en Maven

El `pom.xml` del módulo `mutation` configura `pitest-maven` con `pitest-junit5-plugin` (necesario para JUnit 5 y 6;
la 1.2.3 funciona con JUnit 6.1.3), `targetClasses`, `targetTests` (solo la suite buena), `excludedClasses` (`Main`),
`threads`, `timestampedReports=false`, `mutators` y `mutationThreshold=85`. No se ata a `verify` porque tarda; se corre
con su goal (abajo). Otras opciones útiles: `coverageThreshold`, `excludedMethods` y `avoidCallsTo` (no mutar
llamadas al logging).

→ [Inicio rápido de PIT con Maven][pit-maven]

### 7. Usable en proyectos grandes, y Descartes

- **Incremental**: `withHistory` guarda los resultados y la siguiente corrida solo recalcula lo que cambió
  (ejercicio 13).
- **Solo lo cambiado**: `scmMutationCoverage` muta las clases modificadas según Git (ejercicio 18). Arcmutate ofrece
  extensiones comerciales (PRs, Kotlin, Spring).
- **Descartes** (*extreme mutation*): en lugar de cambiar operadores, vacía métodos completos. Encuentra *pseudo-tested
  methods*: métodos que las pruebas ejecutan pero ninguna aserción vigila (ejercicio 16).

→ [Mutadores de PIT][pit-mutators] · [Descartes][descartes]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 16-testing/pom.xml -pl mutation test -Dtest='PitestTest'                                  # PIT desde una prueba (~10 s)
./mvnw -f 16-testing/pom.xml -pl mutation test-compile org.pitest:pitest-maven:mutationCoverage     # PIT desde Maven
open 16-testing/mutation/target/pit-reports/index.html                                               # el reporte (macOS)
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `ShippingRules.java`: los límites, la aritmética, la llamada `void` y los equivalentes.
2. `ShippingRulesWeakSuite.java` frente a `ShippingRulesTest.java`: cada aserción de la buena dice qué mutante mata.
3. Corre PIT desde Maven y lee el reporte HTML.
4. `PitestTest.java`: el experimento automatizado.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `ShippingRules.java` | El código que se muta | `costCents`, `zoneDistance` | `ShippingRulesTest` |
| `ShippingRulesTest.java` | La suite buena, con el mutante de cada aserción | — | PIT (umbral 85 %) |
| `ShippingRulesWeakSuite.java` | La suite débil: 100 % de líneas | `coversEveryLine` | `PitestTest` |
| `PitestTest.java` | PIT con la API de `pitest-entry` | `pit`, `survivors`, `WeakVersusGood` | — |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [PIT: inicio rápido con Maven][pit-maven] y [mutadores][pit-mutators] (pitest.org).
- [Descartes][descartes] (GitHub, STAMP project).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 11 pruebas (`ShippingRulesTest` 7, `PitestTest` 4); PIT 1.31.1 con `pitest-junit5-plugin` 1.2.3 en
  `mutation`; 25 ejercicios (6 🎤) y su ⚡ (100 % de mutantes muertos e incremental en el build); 0 resueltos en
  `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[pit-maven]: https://pitest.org/quickstart/maven/
[pit-mutators]: https://pitest.org/quickstart/mutators/
[descartes]: https://github.com/STAMP-project/pitest-descartes
