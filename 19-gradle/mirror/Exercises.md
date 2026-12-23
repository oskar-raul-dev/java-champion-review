# Ejercicios: Gradle con DSL de Groovy y de Kotlin

<!-- toc -->
## Índice

- [Ejercicios: Gradle con DSL de Groovy y de Kotlin](#ejercicios-gradle-con-dsl-de-groovy-y-de-kotlin)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `gradle` · **Guía:** [`docs/lessons/19-gradle/01-gradle.md`](../../docs/lessons/19-gradle/01-gradle.md) ·
> **Dónde se resuelven:** en `19-gradle/mirror` (proyectos nuevos con `include(...)` en `settings.gradle.kts`) o en
> `19-gradle/groovy`, con pruebas JUnit en cada proyecto y, para lo que se ve en la terminal, comprobaciones nuevas en
> una copia de `19-gradle/check.sh` · **Correr:** `(cd 19-gradle/mirror && ./gradlew build)` y `19-gradle/check.sh`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Esta lección no es de la ruta corta: no tiene 🎯. Gradle 9.9.0 por el wrapper de
> cada proyecto, fuera del agregador de Maven. Las versiones nuevas van en `gradle/libs.versions.toml` y en
> `docs/Versions.md`.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Diferencia entre `api` e `implementation`?** Explica con `money`, `rounding` y `checkout` qué se filtra a quien te usa y
por qué importa en un multiproyecto (recompilaciones, encapsulamiento).
- Casos: las dos comprobaciones de "api frente a implementation" de `check.sh`. En `NOTAS.md`: la respuesta.

**02 🟢 El mismo build en los dos DSL.** Escribe `rounding/build.gradle` en Groovy y compáralo con su `build.gradle.kts`.
- Casos: los dos producen el mismo JAR; en `NOTAS.md`, tres diferencias de sintaxis y una de comportamiento
  (tipado, autocompletado).

**03 🟢 Una dependencia nueva en el catálogo.** Agrega Commons Lang 3 a `libs.versions.toml` y úsala en `money` con
`libs.commons.lang3`.
- Casos: `:money:dependencies` la muestra con la versión del catálogo.

**04 🟢 Filtrar pruebas.** Corre una sola prueba con `--tests`, todas las de un paquete y las que tengan una etiqueta de JUnit.
- Casos: el reporte de pruebas tiene solo lo filtrado.

**05 🟢 🎤 ¿Por qué Gradle y Maven pueden elegir versiones distintas?** Explica "highest wins" frente a "nearest wins" con el
conflicto de SLF4J de `checkout`, y arma el mismo grafo en Maven (lección `maven`).
- Casos: Gradle resuelve 2.0.20 y Maven, 1.7.36. En `NOTAS.md`: la respuesta.

**06 🟢 El trabajo en la fase de configuración.** Escribe una tarea que lea un archivo en su bloque de configuración y otra que lo
haga en `doLast`, y mide `./gradlew help` con cada una.
- Casos: la primera hace trabajo en cada build; la segunda, solo al correrla.

**07 🟢 El wrapper.** Actualiza el wrapper a otra versión (en una copia) con `./gradlew wrapper --gradle-version` y verifica el
checksum del distributable (`distributionSha256Sum`).
- En `NOTAS.md`: los archivos que cambian y para qué sirve el checksum.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 `require`, `prefer` y `reject`.** Prueba las cuatro formas de versión rica (`strictly`, `require`, `prefer`, `reject`) sobre
SLF4J en `checkout`.
- Casos: una comprobación por forma con lo que resuelve `dependencyInsight`.

**09 🟡 🎤 ¿Qué es una platform?** Usa `platform()` y `enforcedPlatform()` con el BOM de JUnit y explica la diferencia con un BOM
importado en Maven.
- Casos: con `enforcedPlatform`, una versión más alta pedida aparte se baja a la del BOM. En `NOTAS.md`: la respuesta.

**10 🟡 Dependency locking.** Activa el bloqueo de dependencias (`dependencyLocking`), genera los archivos `gradle.lockfile` y
rompe el build cambiando una versión.
- Casos: con el lock, un cambio de versión transitiva hace fallar la resolución hasta actualizar el lock.

**11 🟡 Verificación de dependencias.** Genera `gradle/verification-metadata.xml` con checksums y comprueba que un JAR alterado
rompe el build.
- Casos: el build falla con el JAR cambiado en la caché (en una copia).

**12 🟡 Toolchains con otra versión.** Compila `rounding` con la toolchain 17 y prueba `money` con 21, y muestra la detección y el
aprovisionamiento.
- Casos: `javaToolchains` lista las JDK de SDKMAN; el bytecode de `rounding` es 61.

**13 🟡 🎤 `allprojects` y `subprojects`.** Reescribe la configuración común con `subprojects {}` y luego con un plugin de
convención en `buildSrc` o un build incluido.
- Casos: los dos dan el mismo resultado. En `NOTAS.md`: por qué el primero es un antipatrón (acoplamiento, configuración
  aislada, caché de configuración).

**14 🟡 El espejo de otra lección.** Agrega un proyecto `lesson-strings` que copie la lección `strings` de `02-language` y su
`verifyMirror`.
- Casos: Maven y Gradle corren las mismas pruebas de `strings`.

**15 🟡 Capacidades.** Declara una capacidad para dos librerías que dan la misma API (por ejemplo, dos implementaciones de
logging) y muestra el error de conflicto de capacidades.
- Casos: el build falla con el conflicto; una regla de resolución elige una.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Publicar en un repositorio.** Publica `money` con `maven-publish` a un repositorio en disco, con fuentes, Javadoc y firma
(`signing`).
- Casos: el POM generado tiene las dependencias con el scope correcto (`api` → compile, `implementation` → runtime).

**17 🟠 🎤 ¿Qué se hereda del POM al publicar desde Gradle?** Compara el POM que genera `maven-publish` con el `module` de Gradle
(Gradle Module Metadata) y explica qué se pierde para un consumidor de Maven.
- En `NOTAS.md`: los dos archivos y la respuesta.

**18 🟠 Ant desde Gradle.** Reemplaza `syncLesson` por un target `sync-gradle` en `20-ant/build.xml` y llámalo desde Gradle con
`ant.importBuild`.
- Casos: el espejo funciona igual con la copia hecha por Ant.

**19 🟠 Un build incluido.** Convierte `rounding` en un build incluido (`includeBuild`) y muestra la sustitución de dependencias.
- Casos: `money` sigue compilando contra el `rounding` local aunque declare coordenadas de un repositorio.

**20 🟠 `--scan` y el perfil.** Corre el build con `--profile` y lee el reporte; identifica la tarea más lenta.
- En `NOTAS.md`: el reporte resumido y una mejora.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 ¿Gradle o Maven para un proyecto nuevo?** Compara con este curso como ejemplo: modelo, rendimiento (caché, daemon),
flexibilidad, curva de aprendizaje y ecosistema.
- En `NOTAS.md`: la respuesta de entrevista con evidencia de las dos lecciones.

**22 🔴 Espejo de una sección entera.** Haz el espejo de `03-concurrency` completa (siete lecciones) y explica cada diferencia que
aparezca entre los dos builds.
- Casos: `verifyMirror` de la sección pasa; en `NOTAS.md`, las diferencias encontradas (versiones, banderas, recursos).

**23 🔴 Resolución personalizada.** Una regla de resolución (`resolutionStrategy.eachDependency`) que reemplace un módulo por otro
(`commons-logging` → `jcl-over-slf4j`) y otra con `componentMetadata` que corrija un POM roto.
- Casos: el árbol muestra la sustitución con su razón.

**24 🔴 Configuración cacheable.** Activa la caché de configuración y arregla lo que la rompa en `mirror` (el `println` de la raíz,
lecturas de archivos, `project` en `doLast`).
- Casos: la segunda corrida reutiliza la configuración (se ve en el log).

**25 🔴 Builds reproducibles en Gradle.** Haz que los JARs de `mirror` sean idénticos entre dos builds (`preserveFileTimestamps`,
`reproducibleFileOrder`) y compáralos con la lección `jar`.
- Casos: `Files.mismatch` da -1 entre dos builds limpios.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ El `champion-maven-plugin` portado a Gradle.** Un plugin binario de Gradle (Java y Kotlin) con TestKit y tarea cacheable.
- Requisitos: una tarea `championIndex` con entradas y salidas declaradas (`@InputFiles`, `@OutputFile`) que genere el
  índice de lecciones y ejercicios, `@CacheableTask`; el mismo plugin escrito en Java y en Kotlin; pruebas con TestKit
  (lección `gradleadvanced`).
- **Se verifica con:** TestKit: la primera corrida genera el índice, la segunda está `UP-TO-DATE`, y con la caché de
  builds y otro directorio sale `FROM-CACHE`; el índice coincide con el del plugin de Maven.

[↑ Volver al índice](#índice)
