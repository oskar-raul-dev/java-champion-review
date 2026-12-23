# 02 · `codequality` — Análisis estático y estilo

<!-- toc -->
## Índice

- [02 · `codequality` — Análisis estático y estilo](#02--codequality--análisis-estático-y-estilo)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Qué ve cada herramienta](#1-qué-ve-cada-herramienta)
    - [2. Un olor, cuatro herramientas](#2-un-olor-cuatro-herramientas)
    - [3. Cada una con lo suyo](#3-cada-una-con-lo-suyo)
    - [4. Nulidad con JSpecify y NullAway](#4-nulidad-con-jspecify-y-nullaway)
    - [5. En el build](#5-en-el-build)
    - [6. Reglas propias, legado y el resto del ecosistema](#6-reglas-propias-legado-y-el-resto-del-ecosistema)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `17-quality` · **Paquete:** `dev.raul.oskar.learning.java.codequality` · **Lección:** 65 de 79
**Enlaces:** [temario](../../Temario.md#17--codequality--análisis-estático-y-estilo) · [ejercicios](../../../17-quality/src/main/java/dev/raul/oskar/learning/java/codequality/Exercises.md) · [código](../../../17-quality/src/main/java/dev/raul/oskar/learning/java/codequality/) · [pruebas](../../../17-quality/src/test/java/dev/raul/oskar/learning/java/codequality/CodequalityTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué detecta cada herramienta de análisis estático y por qué: Checkstyle, PMD con CPD, SpotBugs, Error Prone y
NullAway con JSpecify, sobre el mismo archivo con olores y con la misma regla, "prohibido `new BigDecimal(double)`".
Cada una mira algo distinto (texto, AST con tipos, el AST de javac o el bytecode), y eso decide qué encuentra y qué no.
Más la configuración en Maven que rompe el build y cómo meter todo esto en un proyecto legado.

[↑ Volver al índice](#índice)

## Teoría

### 1. Qué ve cada herramienta

| Herramienta | Mira | Cuándo corre | En la lección |
|---|---|---|---|
| **Checkstyle** | Texto y tokens (árbol propio con ANTLR) | `verify` | `config/checkstyle.xml` |
| **PMD** (+ **CPD**) | AST de Java **con tipos resueltos**; reglas en Java o XPath | `verify` | `config/pmd-ruleset.xml` |
| **Error Prone** (+ **NullAway**) | El AST de javac, **al compilar** (plugin de javac) | `compile` | `pom.xml`, `default-compile` |
| **SpotBugs** | **Bytecode**, con análisis de flujo | `verify` | `spotbugs-maven-plugin` |

### 2. Un olor, cuatro herramientas

`new BigDecimal(0.1)` no vale 0.1 sino 0.1000000000000000055511151231257827…, porque 0.1 no existe en binario.
`OneSmellFourTools` pasa `Smelly.java` por las cuatro herramientas. Ese archivo tiene el literal, un comentario que lo
menciona y un `double` en una variable:

| Línea de `Smelly.java` | Checkstyle (regex) | PMD | Error Prone | SpotBugs |
|---|---|---|---|---|
| `// Nunca escribas new BigDecimal(0.1)…` | **marca** (falso positivo) | — | — | — |
| `return new BigDecimal(0.16);` | marca | marca | marca | marca |
| `return new BigDecimal(amount);` | — | **marca** | — | — |

- **Checkstyle** solo ve texto: la regla `RegexpSinglelineJava` también marca el comentario
  (`checkstyleMatchesTextSoItAlsoFlagsTheComment`). Un check propio sobre tokens no lo marcaría (ejercicio 16).
- **PMD** resuelve el tipo del argumento: marca también el `double` en una variable
  (`pmdResolvesTypesSoItAlsoFlagsTheVariable`). Por eso necesita el classpath auxiliar. El `Main` de la lección usa
  un `// NOPMD` para su demostración a propósito.
- **Error Prone** (`BigDecimalLiteralDouble`) y **SpotBugs** (`DMI_BIGDECIMAL_CONSTRUCTED_FROM_DOUBLE`) buscan la
  constante (`errorProneFlagsTheLiteralWhileCompiling`, `spotbugsFindsItInTheBytecode`).

Ninguna herramienta es "la mejor": cada una ve una representación distinta del programa. Es la respuesta 🎤 a "fuente
frente a bytecode".

### 3. Cada una con lo suyo

`eachToolSeesItsOwnKindOfProblem` muestra qué encuentra cada una en el mismo archivo:

- **Checkstyle**: estilo (`TypeName`, `AvoidStarImport`, `NeedBraces`).
- **PMD**: prácticas y diseño (`UnusedPrivateField`, `CompareObjectsWithEquals`, `SimplifyBooleanReturns`) y una
  regla **propia en XPath**, `NoPrintStackTrace`: `//MethodCall[@MethodName='printStackTrace'][ArgumentList[@Size=0]]`.
  **CPD** encuentra el bloque copiado y pegado entre `DuplicateA` y `DuplicateB` (`cpdFindsTheCopyAndPaste`).
- **Error Prone**: bugs al compilar, como `ReferenceEquality` (`Integer == Integer`), con sugerencia de arreglo.
- **SpotBugs**: bugs de flujo en el bytecode, como `NP_NULL_ON_SOME_PATH`: el `text.length()` después de un
  `if (text == null)` que no retorna. Ninguna de las otras lo ve.

### 4. Nulidad con JSpecify y NullAway

JSpecify es el estándar de anotaciones de nulidad (lo adoptan JUnit 6 y Spring 7): `@NullMarked` en un paquete o clase
dice que todo tipo es no nulo salvo `@Nullable`. NullAway, un checker de Error Prone, lo hace cumplir al compilar.
`Lookup.find` devuelve `@Nullable String` y `find(key).length()` no lo revisa: NullAway lo rechaza
(`nullAwayRejectsAnUncheckedNullable`). El paquete `codequality` es `@NullMarked` (`package-info.java`), y
`Prices.priceOf` obliga a `withVat` a revisar el `null`.

→ [JSpecify][jspecify] · [NullAway][nullaway]

### 5. En el build

El `pom.xml` de `17-quality`:

- **Error Prone + NullAway** en `default-compile`, solo para el código principal. javac corre en otro proceso
  (`fork`) para pasarle los `--add-exports` que Error Prone necesita desde JDK 16, y en JDK 21 exige además
  `-XDaddTypeAnnotationsToSymbol=true`. NullAway está en `ERROR`.
- **Checkstyle**, **PMD** (`check` y `cpd-check`) y **SpotBugs** (`check`, esfuerzo máximo, umbral bajo) en `verify`:
  cualquier hallazgo rompe el build. Cada plugin fija la versión de su herramienta, que no es la que trae por defecto.
- Las pruebas compilan con `<proc>none</proc>`: las herramientas en su classpath traen procesadores de anotaciones.
- **Checkstyle 14 trae Saxon 13 y PMD 7 necesita Saxon 12**. En el classpath de pruebas se excluye el de Checkstyle,
  que solo lo usa para sus filtros XPath. En el build no hay choque, porque cada plugin tiene su classloader.
- `.mvn/maven.config` desactiva el filtro de prefijos del resolvedor: un POM viejo (`javax.annotation-api`, vía
  `jvnet-parent`) declara un repositorio con el certificado vencido, y Maven avisaba en cada build.
- Queda un aviso de PMD en `verify` ("Adding current platform jrt-fs.jar"). Es inofensivo: la plataforma actual es la
  correcta (JDK 21). En las pruebas se evita pasando el `jrt-fs.jar` explícito.

### 6. Reglas propias, legado y el resto del ecosistema

- **Reglas propias**: un check de Checkstyle (`AbstractCheck`), una regla de PMD en XPath o en Java, un detector de
  SpotBugs y un `BugChecker` de Error Prone. Es el ⚡, con la misma regla en las cuatro.
- **Legado con 10,000 avisos**: *baselines* (los avisos viejos no rompen, los nuevos sí), reglas por fases y análisis
  solo del código nuevo, como el quality gate de Sonar (ejercicio 9).
- **El resto**: SonarQube y SonarCloud (visión de conjunto e importan JaCoCo), Spotless con google-java-format
  (formato automático), OpenRewrite (migraciones), Modernizer (APIs legadas), OWASP Dependency-Check (CVEs) y ArchUnit
  (lección `testingtools`). Copiar las lecciones del curso a `17-quality` para analizarlas es parte del pipeline de
  `jenkins` (B11; ejercicio 24).

→ [Checkstyle][checkstyle] · [PMD 7][pmd] · [SpotBugs][spotbugs] · [Error Prone][errorprone]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 17-quality/pom.xml verify                                  # Error Prone, NullAway, pruebas, Checkstyle, PMD, CPD, SpotBugs
./mvnw -f 17-quality/pom.xml test -Dtest='CodequalityTest'           # las cuatro herramientas sobre el código con olores
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `src/test/resources/codequality/Smelly.java`: los olores a propósito.
2. `config/checkstyle.xml` y `config/pmd-ruleset.xml`.
3. `CodequalityTest.java`: un helper por herramienta y `OneSmellFourTools`.
4. `Prices.java` y `package-info.java`: el código limpio que pasa todo; luego el `pom.xml`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Prices.java`, `package-info.java` | Código limpio, `@NullMarked` y `@Nullable` | `priceOf`, `withVat`, `parse` | `theLessonCodeIsClean` y el build |
| `config/checkstyle.xml` | Estilo y la regla de texto `BigDecimalDouble` | — | `checkstyleMatchesTextSoItAlsoFlagsTheComment` |
| `config/pmd-ruleset.xml` | Reglas de PMD y `NoPrintStackTrace` en XPath | — | `pmdResolvesTypesSoItAlsoFlagsTheVariable` |
| `resources/codequality/*.java` | `Smelly`, `DuplicateA` y `DuplicateB`, `Lookup` | — | `CodequalityTest` |
| `CodequalityTest.java` | Las cuatro herramientas como librería o proceso | `checkstyle`, `pmd`, `errorProne`, `spotbugs` | — |
| `Main.java` | `BigDecimal` desde un double frente a texto | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Checkstyle][checkstyle], [PMD 7][pmd], [SpotBugs][spotbugs], [Error Prone][errorprone], [NullAway][nullaway] y
  [JSpecify][jspecify].

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 8 pruebas (`CodequalityTest`); las cinco herramientas en el build de `17-quality`; 25 ejercicios (6 🎤)
  y su ⚡ (la regla del `BigDecimal` en las cuatro herramientas y un quality gate); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[checkstyle]: https://checkstyle.org/
[pmd]: https://docs.pmd-code.org/latest/
[spotbugs]: https://spotbugs.readthedocs.io/en/latest/
[errorprone]: https://errorprone.info/docs/installation
[nullaway]: https://github.com/uber/NullAway
[jspecify]: https://jspecify.dev/docs/start-here/
