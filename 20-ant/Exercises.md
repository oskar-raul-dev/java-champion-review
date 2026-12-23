# Ejercicios: Apache Ant

<!-- toc -->
## Índice

- [Ejercicios: Apache Ant](#ejercicios-apache-ant)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `ant` · **Tutorial:** [`README.md`](README.md) · **Guía:** [`docs/lessons/20-ant/01-ant.md`](../docs/lessons/20-ant/01-ant.md) ·
> **Dónde se resuelven:** `20-ant/practice/build-ejercicios.xml` (un target por ejercicio, `ejNN-…`), con los
> scripts o archivos que haga falta en `20-ant/practice/` y un `NOTAS.md` · **Verificar:** cada ejercicio dice qué
> debe pasar; un `practice/check.sh` en el estilo de [`check.sh`](check.sh) lo comprueba.
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Esta lección no es de la ruta corta: no tiene 🎯. Ant 1.10.18 con la JDK 21.
> Los ejercicios que **borran** archivos del repo empiezan siempre por un modo de prueba (`-Ddry.run=true`) que solo
> lista.

**Entrevista (🎤):** 01, 06, 11, 16, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 Ant, Maven y Gradle en una frase.** Explica qué tiene cada uno que el anterior no (convenciones, dependencias, DSL
y caché) y cuándo te encontrarías Ant hoy.
- En `NOTAS.md`: la respuesta y el mismo "compilar y empaquetar" en los tres (el de Ant es `build.xml`).

**02 🟢 Propiedades desde archivo.** Lee la versión de un `build.properties` y deja que un `local.properties` (si existe) la
pise, aprovechando la inmutabilidad.
- Verificar: sin `local.properties` sale la versión del archivo; con él, la local; con `-D`, la de la línea de comandos.

**03 🟢 Targets encadenados.** Un target `all` que depende de `clean`, `dist` y `run`, y uno `quick` que se salta `clean`.
- Verificar: `ant -v all` muestra el orden; `init` corre una sola vez.

**04 🟢 Filesets con selectores.** Lista los `.java` del repo que contienen `TODO` (`<contains>`) y los modificados en los
últimos 7 días (`<date>`).
- Verificar: la cuenta coincide con `grep -rl TODO --include=*.java` y con `find -mtime -7`.

**05 🟢 Un ZIP del entregable.** Un target que arma `tienda-${version}.zip` con el JAR, el `README` y el checksum.
- Verificar: `unzip -l` muestra los tres archivos en una carpeta con la versión.

**06 🟢 🎤 ¿Por qué las propiedades son inmutables?** Escribe un build que muestre el error clásico (fijar un valor por defecto
antes de leer el archivo del usuario) y su arreglo.
- En `NOTAS.md`: la respuesta de entrevista y el porqué de diseño (las propiedades de la línea de comandos mandan).

**07 🟢 `macrodef` con elementos.** Una tarea `compile-module` con atributos (`src`, `dest`) y un elemento anidado para el
classpath.
- Verificar: compila dos "módulos" del ejemplo con la misma tarea.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Ejercicio 1 del temario: copiar una lección.** Copia una lección de un proyecto a otro (por ejemplo, de
`02-language` a `17-quality` para lintearla), cambiando el paquete con `replaceregexp`, y verifica la copia con
`checksum`.
- Verificar: la copia compila en su destino; los checksums de los archivos no modificados coinciden con los
  originales.

**09 🟡 Ejercicio 4 del temario: versiones consistentes.** Verifica que las versiones de JUnit, AssertJ y los plugins
coinciden en todos los `pom.xml` del repo (salvo los que difieren a propósito) y falla si no.
- Verificar: con el repo como está, pasa; cambiando a mano una versión en una copia, falla con el archivo y la
  propiedad.

**10 🟡 Ejercicio 5 del temario: limpieza del monorepo.** `ant clean -Dsections=02-language,19-gradle` borra los residuos
(`target/`, `build/`, `.gradle/`, `out/`, `bin/`, `*.class`, logs, `*.hprof`, `*.jfr`) con `fileset`/`dirset` y
`includeemptydirs`, con un modo de prueba y el espacio liberado.
- Verificar: `-Ddry.run=true` lista sin borrar; sin él, borra solo en las secciones pedidas y reporta los MB.

**11 🟡 🎤 `antcall` frente a `depends`.** Muestra con `-v` que `antcall` vuelve a correr las dependencias del target llamado y
mide el costo.
- En `NOTAS.md`: la diferencia y cuándo `macrodef` es mejor que los dos.

**12 🟡 Pruebas con Ant.** Corre las pruebas de JUnit 5/6 de una lección con la tarea `junitlauncher` (bajando los JAR de
JUnit de `~/.m2`).
- Verificar: el reporte XML se genera y cuenta las mismas pruebas que Surefire.

**13 🟡 `exec` y códigos de salida.** Un target que corre `./mvnw -q verify` en una sección con `exec` y falla el build de Ant si
Maven falla.
- Verificar: con una prueba rota (en una copia), Ant falla con el código de salida de Maven.

**14 🟡 Filtros al copiar.** Copia una plantilla de `application.properties` reemplazando `@version@` y `@fecha@` con `filterset`.
- Verificar: el archivo copiado tiene los valores; el original queda igual.

**15 🟡 Condiciones compuestas.** Un target que solo corre si existe Docker y la JDK es 21 o más (`<and>`, `<available>`,
`<os>`).
- Verificar: en una máquina sin Docker se salta con un mensaje.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 🎤 Ejercicio 2 del temario: de Maven a Gradle.** Copia las fuentes y pruebas de una lección a `19-gradle/mirror` y lanza
los dos builds con `exec` para comparar resultados.
- Verificar: los dos builds pasan y producen el mismo número de pruebas; en `NOTAS.md`, la respuesta a "¿cómo migras un
  build sin romper nada?".

**17 🟠 Ejercicio 3 del temario: un entregable con git.** Genera un entregable en otro directorio (estructura, JAR,
documentación, `README`) e inicializa ahí un repositorio de git con un primer commit.
- Verificar: el directorio tiene un `git log` con un commit y los archivos esperados; correrlo dos veces no duplica.

**18 🟠 Builds incrementales.** Haz que `dist` no reconstruya el JAR si nada cambió (`<uptodate>`), y mide.
- Verificar: la segunda corrida es casi instantánea; tocar un `.java` vuelve a construir.

**19 🟠 Ivy.** Instala Ivy 2.6.0 en `~/.ant/lib`, declara las dependencias de una lección en `ivy.xml` y compílala con
`<ivy:retrieve>`.
- Verificar: las dependencias bajan a `lib/` y la lección compila sin Maven.

**20 🟠 `maven-antrun-plugin`.** Lleva el target de checksum a un `pom.xml` con `maven-antrun-plugin` en la fase `package`.
- Verificar: `mvn package` deja el `.sha256` junto al JAR.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Migrar un build de Ant de 2008.** Un `build.xml` "de época" (dado en el enunciado: `lib/` con JARs, targets con
`antcall`, propiedades por entorno) migrado a Maven con un plan por pasos.
- En `NOTAS.md`: el plan, los problemas (JARs sin coordenadas, pasos raros) y la respuesta de entrevista.

**22 🔴 Una tarea propia en Java.** Una tarea de Ant escrita en Java (`extends Task`) que cuenta líneas de código por
paquete, registrada con `taskdef`.
- Verificar: la tarea corre desde el build y su conteo coincide con `wc -l`.

**23 🔴 Builds reproducibles.** Haz que el JAR de Ant sea reproducible (fechas fijas, orden) y compáralo byte a byte entre dos
corridas.
- Verificar: dos construcciones dan el mismo SHA-256.

**24 🔴 Paralelismo.** Usa `<parallel>` para compilar tres "módulos" independientes a la vez y mide.
- En `NOTAS.md`: el tiempo con y sin paralelo y los riesgos (salidas mezcladas, dependencias ocultas).

**25 🔴 Leer el build de un proyecto real.** Toma el `build.xml` de un proyecto open source viejo (por ejemplo, de
Apache) y explica qué hace cada target.
- En `NOTAS.md`: el mapa de targets y su equivalente en Maven.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Migrar un build de Ant + Ivy a Maven y a Gradle, comparando los JARs byte a byte.** Un proyecto de ejemplo con
`build.xml` e `ivy.xml` (dos dependencias reales), migrado a un `pom.xml` y a un `build.gradle.kts`.
- Requisitos: los tres builds compilan, prueban y empaquetan; los tres JAR se hacen reproducibles (fechas fijas, orden
  de entradas, mismo manifiesto) para poder compararlos.
- **Se verifica con:** un `check.sh` que corre los tres builds desde cero y compara los JAR: mismo contenido
  (`unzip -l` y checksums por entrada) y, con los builds reproducibles, el mismo SHA-256; y en `NOTAS.md`, las
  diferencias que hubo que resolver.

[↑ Volver al índice](#índice)
