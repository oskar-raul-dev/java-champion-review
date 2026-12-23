# 01 · `jar` — Anatomía de un JAR

<!-- toc -->
## Índice

- [01 · `jar` — Anatomía de un JAR](#01--jar--anatomía-de-un-jar)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Un JAR es un ZIP](#1-un-jar-es-un-zip)
    - [2. `META-INF` y el manifiesto](#2-meta-inf-y-el-manifiesto)
    - [3. Crear y leer JARs](#3-crear-y-leer-jars)
    - [4. Ejecutar: `-jar`, `Class-Path` y duplicados](#4-ejecutar--jar-class-path-y-duplicados)
    - [5. Multi-release y reproducibles](#5-multi-release-y-reproducibles)
    - [6. Fat JARs, firmas y formatos vecinos](#6-fat-jars-firmas-y-formatos-vecinos)
    - [7. Seguridad](#7-seguridad)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `06-packaging` · **Paquete:** `dev.raul.oskar.learning.java.jar` · **Lección:** 38 de 79
**Enlaces:** [temario](../../Temario.md#06--jar--anatomía-de-un-jar) · [ejercicios](../../../06-packaging/src/main/java/dev/raul/oskar/learning/java/jar/Exercises.md) · [código](../../../06-packaging/src/main/java/dev/raul/oskar/learning/java/jar/) · [pruebas](../../../06-packaging/src/test/java/dev/raul/oskar/learning/java/jar/JarTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué hay dentro de un JAR y cómo lo lee la JVM: el formato ZIP leído con un parser propio, el manifiesto y sus trampas,
crear y leer JARs por API, por qué `java -jar` ignora `-cp`, qué pasa con las clases duplicadas, JARs multiversión y
reproducibles, el truco del shebang, y cómo extraer un ZIP sin caer en el *zip slip* ni en una zip bomb.

[↑ Volver al índice](#índice)

## Teoría

### 1. Un JAR es un ZIP

Un ZIP tiene, por cada entrada, un **local file header** con sus datos y, **al final**, el **central directory** (el
índice: nombre, método, tamaños y offset de cada entrada) cerrado por el **End of Central Directory** (EOCD).
`ZipReader` lo lee en unas 80 líneas sin `java.util.zip`: busca la firma del EOCD desde el final, salta al central
directory y recorre las entradas (`aHandWrittenParserReadsTheCentralDirectory`). Los números van en little-endian.

- **Deflated** (método 8) comprime. 1,600 bytes de texto repetido quedan en menos de 100. **Stored** (método 0) guarda
  tal cual, y hay que dar tamaño y CRC antes de escribir (`storedEntriesAreNotCompressed`).
- Por eso la JVM encuentra una clase sin leer todo el JAR: lee el índice del final.

### 2. `META-INF` y el manifiesto

`META-INF/` guarda el **manifiesto** (`MANIFEST.MF`), los servicios (`services/`), las firmas (`*.SF`, `*.RSA`/`*.EC`),
las versiones de un multi-release (`versions/N/`) y los datos de Maven (`maven/.../pom.properties`). El manifiesto
tiene reglas que muerden:

- **El salto de línea final es obligatorio**. Sin él, el último atributo **se pierde** sin error
  (`withoutTheFinalNewlineTheLastAttributeIsLost`).
- **Líneas de 72 bytes** como máximo. Un valor largo (un `Class-Path` con varios JARs) sigue en la línea siguiente,
  que empieza con un espacio (`longValuesWrapAt72BytesWithALeadingSpace`).
- `Implementation-Version` se lee en runtime con `Package.getImplementationVersion()`. Así sacan muchas apps su
  `--version` (`implementationVersionComesFromTheManifest`).
- Otros atributos: `Main-Class`, `Class-Path`, `Multi-Release`, `Automatic-Module-Name`, `Add-Opens` (solo con
  `-jar`), `Premain-Class` y `Launcher-Agent-Class` (lección `agents`), y `Enable-Native-Access` [22].

### 3. Crear y leer JARs

- **Crear**: con la herramienta `jar` (`--create`, `--main-class`, `--date` para fijar la fecha). También corre **en el
  mismo proceso** con `ToolProvider.findFirst("jar")` (`theJarToolInProcess`). Por API se usan `JarOutputStream` y
  `Manifest` (`Jars.write`).
- **Leer**: `JarFile`, URLs `jar:file:...!/ruta`, que son las que usa el classloader, y `FileSystems.newFileSystem(jar)`,
  que trata el JAR como un disco (`jarUrlsAndTheZipFileSystem`).

### 4. Ejecutar: `-jar`, `Class-Path` y duplicados

- **`java -jar app.jar` ignora `-cp`**: el classpath es el JAR y lo que diga su `Class-Path`. Con la librería en `-cp`,
  falla con `NoClassDefFoundError`. Con `Class-Path: lib.jar` en el manifiesto, o con `java -cp app.jar:lib.jar Main`,
  funciona (`javaDashJarIgnoresTheClasspath`). Es la pregunta 🎤 de la lección.
- **Clases duplicadas**: si dos JARs traen `tienda.Greeting`, gana **la primera del classpath**
  (`withDuplicateClassesTheClasspathOrderWins`). Por eso un conflicto de versiones aparece en runtime como
  `NoSuchMethodError`, y depende del orden.
- **El truco del shebang**: el ZIP se lee desde el final, así que se puede pegar un script delante
  (`#!/bin/sh` + `exec java -jar "$0"`) y el archivo sigue siendo un JAR válido y además un ejecutable de Unix
  (`aShebangInFrontStillLeavesAValidJar`). Los offsets guardados quedan corridos, y los lectores, incluido
  `ZipReader`, los corrigen con la diferencia entre donde está el central directory y donde dice el EOCD.

### 5. Multi-release y reproducibles

- **Multi-release** [9]: con `Multi-Release: true`, una entrada en `META-INF/versions/21/` reemplaza a la base cuando
  corre en Java 21 o más. `JarFile` con `Runtime.version()` da la versionada; con `baseVersion()`, la base
  (`aMultiReleaseJarServesTheVersionedEntry`).
- **Reproducibles**: el mismo contenido con la misma fecha y el mismo orden da **los mismos bytes**; cambiar solo la
  fecha los cambia (`fixedTimestampsAndOrderMakeIdenticalBytes`). En Maven, `project.build.outputTimestamp`
  (ejercicio 13). Importa para la cadena de suministro: cualquiera puede comprobar que un binario sale de su fuente.

### 6. Fat JARs, firmas y formatos vecinos

- **Fat/uber JARs**: Shade junta las dependencias en un JAR, con *relocation* (reubicar paquetes) y *transformers*
  (unir `META-INF/services`, el manifiesto). Spring Boot anida los JARs en `BOOT-INF/lib` y los lee con su propio
  classloader (ejercicios 9, 10 y 14).
- **Firmas**: `jarsigner` firma cada entrada. Un fat JAR que copia firmas de otro JAR rompe la verificación
  (ejercicio 8).
- **Vecinos**: WAR (`WEB-INF/classes` y `WEB-INF/lib`), EAR, JMOD (`jmod`), `lib/modules` como jimage (`jimage list`)
  y AAR de Android.

### 7. Seguridad

- **Zip slip**: una entrada llamada `../../fuera.txt` escribiría fuera del destino. `SafeUnzip` normaliza la ruta y
  comprueba que siga adentro (`zipSlipIsRejected`).
- **Zip bomb**: 10 MB de ceros comprimen a unos KB. Hay que limitar lo que se descomprime, no lo que pesa el archivo
  (`aSmallZipThatExpandsHugelyIsStopped`).

→ [Especificación de JAR][jar-spec] · [Especificación de ZIP (APPNOTE)][appnote]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
(cd 06-packaging && ./mvnw exec:java -Dlesson=jar)          # un JAR escrito por API y su central directory
(cd 06-packaging && ./mvnw test -Dtest='JarTest')           # las pruebas (unas JVMs hijas, menos de 2 s)
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `ZipReader.java`: el formato.
2. `Jars.java`: crear JARs, con y sin reproducibilidad.
3. `JarTest.java`: `TheZipFormat`, `TheManifest`, `RunningJars`, `MultiReleaseAndReproducible`, `Safety`.
4. `SafeUnzip.java`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `ZipReader.java` | El central directory sin `java.util.zip` | `centralDirectory`, `startsWithLocalHeader`, `Entry` | `JarTest.TheZipFormat`, `aShebangInFrontStillLeavesAValidJar` |
| `Jars.java` | JARs por API, reproducibles | `manifest`, `write` | `JarTest` |
| `SafeUnzip.java` | Extraer sin zip slip ni zip bomb | `extract` | `JarTest.Safety` |
| `JarTest.java` | Compilar en memoria y JVMs hijas | `compile`, `java` | — |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Especificación de JAR][jar-spec] (docs.oracle.com, Java SE 21).
- [La herramienta `jar`][jar-tool] (docs.oracle.com, Java SE 21).
- [APPNOTE de PKWARE: el formato ZIP][appnote] (pkware.cachefly.net).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 14 pruebas (`JarTest`); 25 ejercicios (6 🎤) y su ⚡ (inspector de JARs); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[jar-spec]: https://docs.oracle.com/en/java/javase/21/docs/specs/jar/jar.html
[jar-tool]: https://docs.oracle.com/en/java/javase/21/docs/specs/man/jar.html
[appnote]: https://pkware.cachefly.net/webdocs/casestudies/APPNOTE.TXT
