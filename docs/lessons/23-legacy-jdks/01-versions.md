# 01 · `versions` — Versiones de 6 a 25 y migraciones

<!-- toc -->
## Índice

- [01 · `versions` — Versiones de 6 a 25 y migraciones](#01--versions--versiones-de-6-a-25-y-migraciones)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. La matriz medida](#1-la-matriz-medida)
    - [2. De 6/7 a 8](#2-de-67-a-8)
    - [3. De 8 a 11](#3-de-8-a-11)
    - [4. De 11 a 17](#4-de-11-a-17)
    - [5. De 17 a 21 y a 25](#5-de-17-a-21-y-a-25)
    - [6. Las herramientas: `jdeps`, `jdeprscan`, `--release`](#6-las-herramientas-jdeps-jdeprscan---release)
    - [7. Lo que se engancha al JDK y Spring](#7-lo-que-se-engancha-al-jdk-y-spring)
    - [8. El modelo de releases](#8-el-modelo-de-releases)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `23-legacy-jdks` · **Paquete:** `dev.raul.oskar.learning.java.versions` · **Lección:** 72 de 79
**Enlaces:** [temario](../../Temario.md#23--versions--versiones-de-6-a-25-y-migraciones) · [ejercicios](../../../23-legacy-jdks/src/main/java/dev/raul/oskar/learning/java/versions/Exercises.md) · [código](../../../23-legacy-jdks/src/main/java/dev/raul/oskar/learning/java/versions/) · [pruebas](../../../23-legacy-jdks/src/test/java/dev/raul/oskar/learning/java/versions/VersionsTest.java) · [matriz de LTS](../../LegacyJdks.md)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué se rompe al subir de versión de Java y cómo se encuentra antes de producción. Con seis programas pequeños que se
compilan y corren en las cinco LTS reales (8, 11, 17, 21 y 25), las herramientas que hacen el inventario (`jdeps`,
`jdeprscan`, `--release`), lo que hay que actualizar junto con el JDK y el calendario de versiones.

[↑ Volver al índice](#índice)

## Teoría

### 1. La matriz medida

`Migration.matrix` compila cada programa de `Probes` con el `javac` de cada JDK y lo corre con su `java`
(`theWholeMatrixMatchesTheGuide`):

| Programa | 8 | 11 | 17 | 21 | 25 |
|---|---|---|---|---|---|
| `Jaxb` (`javax.xml.bind`) | OK | **no compila** | no compila | no compila | no compila |
| `Base64Old` (`sun.misc.BASE64Encoder`) | OK | **no compila** | no compila | no compila | no compila |
| `Nashorn` (`getEngineByName("nashorn")`) | OK | avisa | **corre sin motor** | corre sin motor | corre sin motor |
| `DeepReflection` (`String.value`) | OK | avisa | **falla** | falla | falla |
| `ThreadStop` (`Thread.stop`) | OK | OK | OK | **falla** | falla |
| `SecMgr` (`setSecurityManager`) | OK | OK | avisa | **falla** | falla |

La celda más peligrosa es la de Nashorn en 17. El programa **compila y corre**, pero `getEngineByName` devuelve `null`
y la salida cambia sin ningún error (`nashornDisappearsSilently`). Una migración se prueba con pruebas de
comportamiento, no solo compilando.

### 2. De 6/7 a 8

PermGen se reemplazó por Metaspace (los flags `-XX:MaxPermSize` pasan a ser avisos, lección `memory`).
`String.substring` dejó de compartir el arreglo de la cadena original (7u6). Llegaron lambdas, streams, `java.time` y
`java.util.Base64`, que reemplazan a las APIs internas `sun.misc` que se usaban por falta de otra cosa.

### 3. De 8 a 11

- **JEP 320** sacó del JDK los módulos de Java EE y CORBA: JAXB, JAX-WS, `javax.annotation`, `java.corba`
  (`jaxbLeftTheJdkInEleven`). Ahora son dependencias de Jakarta.
- El sistema de módulos [9] escondió las APIs internas. `sun.misc.BASE64Encoder` ya no existe
  (`internalApisLikeSunMiscBase64AreGone`), y la reflexión profunda sobre el JDK avisa "illegal reflective access"
  (`deepReflectionWarnsInEleven`).
- Nashorn se deprecó, los flags de GC de 8 cambiaron (lección `gc`) y JavaFX salió del JDK.

→ [JEP 320][jep320]

### 4. De 11 a 17

- **Encapsulamiento fuerte** (JEP 396 en 16, JEP 403 en 17): la reflexión profunda sobre el JDK falla con
  `InaccessibleObjectException` (`deepReflectionFailsSinceStrongEncapsulation`). La salida es `--add-opens`, caso por
  caso (lección `modules`).
- Nashorn se removió en 15 (JEP 372); CMS, en 14 (JEP 363).
- El `SecurityManager` quedó **deprecado para remoción** en 17 (JEP 411): avisa al usarse
  (`theSecurityManagerIsTerminallyDeprecatedIn17`).

→ [JEP 403][jep403] · [JEP 411][jep411]

### 5. De 17 a 21 y a 25

- `Thread.stop` lanza `UnsupportedOperationException` desde 20 (`threadStopThrowsSince20`).
- El `SecurityManager` está **desactivado** desde 18 (activarlo pide `-Djava.security.manager=allow`) y **sin
  soporte** desde 24 (JEP 486, `theSecurityManagerCannotBeEnabledIn21NorSupportedIn25`).
- Los agentes cargados en caliente avisan desde 21 (JEP 451). Los métodos de memoria de `sun.misc.Unsafe` avisan en 24
  y 25 (JEP 471, JEP 498). El ZGC de una sola generación se removió en 24.

→ [JEP 486][jep486]

### 6. Las herramientas: `jdeps`, `jdeprscan`, `--release`

- **`jdeps --jdk-internals`** encuentra en los `.class` el uso de APIs internas del JDK. Sobre `Base64Old` compilado
  con la JDK 8, la de 21 reporta `sun.misc.BASE64Encoder` como "JDK removed internal API"
  (`jdepsFindsRemovedInternalApis`).
- **`jdeprscan --for-removal --release 21`** encuentra el uso de APIs deprecadas para remoción
  (`jdeprscanFindsApisDeprecatedForRemoval`: `Thread::stop()V (forRemoval=true)`).
- **`--release N`** compila contra la API de la versión `N` (tutorial `clibuild`). Detecta las APIs que no existen,
  pero no los cambios de comportamiento: para eso hay que **correr** en la JDK real (toolchains de Maven, ejercicio
  16).

### 7. Lo que se engancha al JDK y Spring

Lombok, Mockito (ByteBuddy), JaCoCo y los agentes APM manipulan bytecode o usan APIs internas, y cada JDK nueva pide
versiones nuevas de ellos (ejercicio 18). Con Spring, el orden recomendado es Boot 2.7 → JDK 17 → Boot 3. Boot 3
exige `jakarta.*` (lección `servlets`), Spring Security 6 con `SecurityFilterChain`, springdoc en lugar de springfox y
HttpClient 5. OpenRewrite automatiza buena parte (ejercicio 17).

### 8. El modelo de releases

Desde 10, hay una versión cada seis meses (marzo y septiembre). Las LTS fueron 8, 11 y 17, y desde 17 hay una cada
**dos años**: 21, 25, 29… (`Releases.isLts`, `ltsEveryTwoYearsSince17`). Las distribuciones de OpenJDK (Oracle,
Temurin, Zulu, Corretto, Microsoft) comparten el código y difieren en licencia, plataformas y años de soporte. El
curso usa Zulu y Temurin.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 23-legacy-jdks/pom.xml exec:java -Dlesson=versions -Dexec.args=--matrix    # la matriz con tus JDK
./mvnw -f 23-legacy-jdks/pom.xml test -Dtest='VersionsTest'                           # las pruebas (unos 20 s)
```

Necesita las JDK de SDKMAN (`~/.sdkman/candidates/java`); las que falten se saltan.

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Probes.java`: los seis programas y el salto en que rompe cada uno.
2. `Migration.java`: cómo se corre cada uno en cada JDK y se clasifica.
3. `VersionsTest.java`, salto por salto; luego `--matrix`.
4. [`docs/LegacyJdks.md`](../../LegacyJdks.md): la matriz completa de cada LTS.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Jdks.java` | Las JDK de SDKMAN por versión | `find`, `LTS` | todas |
| `Probes.java` | Programas que rompen en cada salto | `SOURCES` | `VersionsTest` |
| `Migration.java` | Compilar y correr en cada JDK, la matriz, `jdeps` y `jdeprscan` | `run`, `matrix`, `jdkInternals`, `deprecatedForRemoval` | `VersionsTest` |
| `Releases.java` | El calendario y las LTS | `isLts`, `releaseYear` | `VersionsTest.ReleaseModel` |
| `Main.java` | Recorrido con `--matrix` | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [JEP 320][jep320], [JEP 403][jep403], [JEP 411][jep411] y [JEP 486][jep486] (openjdk.org).
- [Guía de migración de Oracle (Java SE 21)][migration] (docs.oracle.com).
- [`jdeps`][jdeps] (docs.oracle.com, Java SE 21).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 21 pruebas (`VersionsTest`, sobre las JDK 8, 11, 17, 21 y 25); 25 ejercicios (6 🎤) y su ⚡ (migrar
  una app de pedidos de 8 a 21); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[jep320]: https://openjdk.org/jeps/320
[jep403]: https://openjdk.org/jeps/403
[jep411]: https://openjdk.org/jeps/411
[jep486]: https://openjdk.org/jeps/486
[migration]: https://docs.oracle.com/en/java/javase/21/migrate/getting-started.html
[jdeps]: https://docs.oracle.com/en/java/javase/21/docs/specs/man/jdeps.html
