# 01 · `coverage` — Cobertura de código

<!-- toc -->
## Índice

- [01 · `coverage` — Cobertura de código](#01--coverage--cobertura-de-código)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Qué mide cada métrica](#1-qué-mide-cada-métrica)
    - [2. JaCoCo por dentro: sondas y agente](#2-jacoco-por-dentro-sondas-y-agente)
    - [3. Filtros](#3-filtros)
    - [4. Con Maven](#4-con-maven)
    - [5. Leer el reporte](#5-leer-el-reporte)
    - [6. Cobertura en el CI y alternativas](#6-cobertura-en-el-ci-y-alternativas)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `17-quality` · **Paquete:** `dev.raul.oskar.learning.java.coverage` · **Lección:** 64 de 79
**Enlaces:** [temario](../../Temario.md#17--coverage--cobertura-de-código) · [ejercicios](../../../17-quality/src/main/java/dev/raul/oskar/learning/java/coverage/Exercises.md) · [código](../../../17-quality/src/main/java/dev/raul/oskar/learning/java/coverage/) · [pruebas](../../../17-quality/src/test/java/dev/raul/oskar/learning/java/coverage/CoverageTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué mide la cobertura y cómo la obtiene JaCoCo: las métricas (y por qué la de ramas es la que importa), las sondas que
el agente inserta en el bytecode, los filtros que esconden el código generado por el compilador y la configuración
de Maven con `prepare-agent`, `report` y `check`. `CoverageLab` usa la API de JaCoCo para instrumentar, ejecutar y
analizar una clase en memoria: lo mismo que hace el agente, a la vista.

[↑ Volver al índice](#índice)

## Teoría

### 1. Qué mide cada métrica

| Contador | Qué cuenta |
|---|---|
| Instrucciones | Instrucciones de bytecode ejecutadas: la unidad más fina |
| **Ramas** | Cada salida de un `if`, `switch`, `&&`, `?:` |
| Líneas | Una línea cuenta si se ejecutó al menos una instrucción suya |
| Métodos y clases | Al menos una instrucción ejecutada |
| Complejidad | Complejidad ciclomática: decisiones + 1 |

Una línea puede estar verde con ramas sin probar. `everyLineCanBeGreenWhileBranchesAreMissing` ejecuta todas las
líneas de `Discounts.apply` con dos llamadas, pero la línea `if (vip && totalCents > 100_000)` tiene **cuatro ramas**
y falta una: VIP sin pasar de 1,000 MXN. El reporte la marca `PARTLY_COVERED`, con un diamante amarillo. La complejidad
de `apply` es 4: tres decisiones más uno (`cyclomaticComplexityCountsDecisions`). Y 100 % no significa probado: una
suite sin aserciones también lo logra (lección `pitest`).

### 2. JaCoCo por dentro: sondas y agente

- **Sondas**: JaCoCo inserta en el bytecode una escritura `probes[i] = true` en cada punto que distingue un camino.
  Las sondas de una clase son un `boolean[]`. En clases de Java 11+, ese arreglo vive en una **constante dinámica**
  (*condy*) cuyo método de arranque es `$jacocoInit`, no en un campo
  (`theInstrumentedClassCarriesAProbeArrayInAConstant`). Ejecutar un camino enciende solo sus sondas
  (`runningCodeTurnsProbesOn`).
- **Agente *on-the-fly***: `-javaagent:org.jacoco.agent.jar` transforma cada clase **al cargarla**, en memoria. El
  `.class` en disco no cambia. Al terminar la JVM, vuelca las sondas a `jacoco.exec`. La **instrumentación offline**
  reescribe los `.class` para entornos donde no se puede usar un agente (ejercicio 11).
- **El archivo `.exec`**: por cada clase, su id (el CRC64 de su bytecode, así que recompilar invalida los datos) y su
  `boolean[]`, más sesiones con id y hora (`executionDataRoundTripsThroughTheExecFormat`). También se puede volcar por
  TCP o JMX desde una JVM viva (ejercicio 10).
- **El análisis** cruza las sondas con el bytecode original y calcula los contadores: `CoverageLab.analyze` hace lo
  mismo que `jacoco:report`.

→ [JaCoCo: implementación del control de flujo][jacoco-flow]

### 3. Filtros

El compilador genera bytecode que nadie escribió. Sin filtros, pediría pruebas de ramas imposibles:

- **`switch` sobre un enum**: una rama por defecto que lanza `MatchException`. **`switch` sobre strings**: ramas de
  `hashCode` y `equals`. Con los casos escritos basta (`enumAndStringSwitchesNeedOnlyTheCasesYouWrote`).
- **try-with-resources**: las ramas del `close()` y de las excepciones suprimidas no cuentan
  (`tryWithResourcesHidesItsSyntheticBranches`).
- **Records**: `equals`, `hashCode` y `toString` generados no aparecen (`recordsCountOnlyWhatYouWrote`).
- También: métodos sintéticos, lambdas, `synchronized`, `@Generated` (Lombok) y los `valueOf` y `values` de los enums
  (ejercicio 8).

→ [JaCoCo: filtros][jacoco-filters]

### 4. Con Maven

El `pom.xml` de `17-quality`:

1. **`prepare-agent`** deja `-javaagent:...` en la propiedad `argLine`, que Surefire usa al lanzar la JVM de pruebas
   (`theBuildRunsTheTestsUnderTheJacocoAgent` lo comprueba desde adentro). Si Surefire ya tiene su propio `argLine`,
   hay que escribir `@{argLine}` para no pisarlo.
2. **`report`** en `verify` genera HTML, XML y CSV en `target/site/jacoco/`.
3. **`check`** con una regla por paquete: el paquete `coverage` debe cubrir el **90 % de sus ramas** (hoy, el 100 %).
   Si baja, el build falla.

Para multi-módulo: `merge` y `report-aggregate` (ejercicio 14). Las pruebas de integración usan
`prepare-agent-integration` con Failsafe (ejercicio 12).

→ [JaCoCo: plugin de Maven][jacoco-maven]

### 5. Leer el reporte

En `index.html`: verde (cubierto), amarillo (parcial) y rojo (sin cubrir). Los diamantes junto a una línea dicen
cuántas ramas se tomaron ("1 of 4 branches missed"). Cada diamante amarillo es un caso de prueba que falta: el que
recorre la rama que no se tomó.

### 6. Cobertura en el CI y alternativas

- Un umbral global fijo invita a pruebas sin aserciones. Funcionan mejor un *ratchet* (el umbral sube cuando la
  cobertura sube) y la cobertura del **código nuevo** (lo que mide Sonar en un PR, ejercicio 13).
- **Alternativas**: OpenClover (instrumenta el código fuente), el corredor de IntelliJ y Cobertura (sin releases desde
  2015).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 17-quality/pom.xml verify                                    # pruebas, reporte y check
open 17-quality/target/site/jacoco/index.html                          # el reporte (macOS)
./mvnw -f 17-quality/pom.xml test -Dtest='CoverageTest'                # JaCoCo por dentro, en memoria
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Discounts.java`: la condición compuesta, los dos `switch`, el try-with-resources y el record.
2. `DiscountsTest.java` y el reporte HTML después de `verify`.
3. `CoverageLab.java` y `CoverageTest.java`: sondas, contadores, filtros y el `.exec`.
4. El `pom.xml` de `17-quality`: las tres ejecuciones del plugin.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Discounts.java` | Código con ramas y bytecode generado | `apply`, `bonusPoints`, `region`, `firstLine`, `Coupon` | `DiscountsTest`, `CoverageTest` |
| `CoverageLab.java` (pruebas) | Instrumentar, cargar y analizar en memoria | `load`, `analyze`, `collect` | `CoverageTest` |
| `CoverageTest.java` | Sondas, contadores, filtros y datos | `Probes`, `Counters`, `Filters`, `Data` | — |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [JaCoCo: plugin de Maven][jacoco-maven], [filtros][jacoco-filters] y [control de flujo][jacoco-flow] (jacoco.org).
- [JaCoCo: contadores][jacoco-counters] (jacoco.org).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 13 pruebas (`CoverageTest` 9, `DiscountsTest` 4); JaCoCo 0.8.16 en `17-quality` con `check` del 90 % de
  ramas; 25 ejercicios (6 🎤) y su ⚡ (la regla del `BigDecimal` y un quality gate); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[jacoco-maven]: https://www.jacoco.org/jacoco/trunk/doc/maven.html
[jacoco-filters]: https://www.jacoco.org/jacoco/trunk/doc/faq.html
[jacoco-flow]: https://www.jacoco.org/jacoco/trunk/doc/flow.html
[jacoco-counters]: https://www.jacoco.org/jacoco/trunk/doc/counters.html
