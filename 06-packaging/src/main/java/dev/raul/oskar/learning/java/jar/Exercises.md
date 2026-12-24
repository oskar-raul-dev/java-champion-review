# Ejercicios: anatomía de un JAR

<!-- toc -->
## Índice

- [Ejercicios: anatomía de un JAR](#ejercicios-anatomía-de-un-jar)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `jar` · **Guía:** [`docs/lessons/06-packaging/01-jar.md`](../../../../../../../../../../docs/lessons/06-packaging/01-jar.md) ·
> **Dónde se resuelven:** `jar/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../jar/practice/ExNN<Nombre>Test.java` · **Correr:**
> `(cd 06-packaging && ./mvnw test -Dtest='**/practice/*Test')`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[9]`/`[22]` = versión. Esta lección no es de la ruta corta: no tiene 🎯. Usa
> los helpers de `JarTest` (`compile` en memoria, `java` en una JVM hija) y `Jars.write`. Los plugins de Maven (Shade,
> Assembly) se fijan en `docs/Versions.md` al usarlos. Para mirar un JAR desde la terminal: `unzip -lv`, `zipinfo`,
> `jar tf` y `xxd`.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Por qué `java -cp lib/* -jar app.jar` no ve las librerías?** Explica qué hace `-jar` con el classpath y las tres salidas
(`Class-Path`, fat JAR, `java -cp ... Main`).
- Casos: `javaDashJarIgnoresTheClasspath` extendida con un comodín `lib/*`. En `NOTAS.md`: la respuesta.

**02 🟢 Leer un JAR desde la terminal.** Compara `unzip -lv`, `zipinfo -v` y `jar tvf` sobre un JAR del curso y anota qué muestra
cada uno.
- En `NOTAS.md`: la salida de los tres y en qué campo del central directory sale cada dato.

**03 🟢 El manifiesto completo.** Escribe un JAR con `Main-Class`, `Class-Path` con espacios en un nombre de archivo,
`Implementation-*` y `Specification-*`, y léelos de vuelta.
- Casos: el espacio en `Class-Path` se codifica (`%20`); los cuatro `Implementation-*` se leen con `Package`.

**04 🟢 `jar` desde la terminal.** Crea, actualiza (`--update`), lista y extrae un JAR con la herramienta `jar`, y fija la fecha con
`--date`.
- Casos: dos `jar --create --date` iguales dan los mismos bytes (`Files.mismatch`).

**05 🟢 🎤 ¿Qué pasa si dos JARs traen la misma clase?** Explica el orden del classpath y por qué el error aparece como
`NoSuchMethodError` en runtime.
- Casos: `withDuplicateClassesTheClasspathOrderWins` con una versión de la clase sin un método que la otra sí tiene.
  En `NOTAS.md`: la respuesta.

**06 🟢 `META-INF/services`.** Un JAR con una implementación de un servicio registrada en `META-INF/services` y su carga con
`ServiceLoader` (lección `modules`).
- Casos: el servicio aparece con el JAR en el classpath y no sin él.

**07 🟢 `pom.properties`.** Lee `META-INF/maven/<groupId>/<artifactId>/pom.properties` de un JAR del repositorio local para saber su
versión.
- Firma: `static Optional<String> mavenVersion(Path jar)`
- Casos: el JAR de AssertJ del repositorio local devuelve su versión.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Firmar y romper.** Firma un JAR con `jarsigner` (llave de `keytool`), verifícalo, modifica una entrada y verifícalo otra vez.
- Casos: la verificación pasa y luego falla; en `NOTAS.md`, qué hay en `META-INF/*.SF` y `*.RSA`.

**09 🟡 🎤 ¿Qué hace un fat JAR con los `services` y las firmas?** Arma un uber JAR a mano juntando dos JARs con el mismo
`META-INF/services/...` y uno firmado.
- Casos: sin unir los archivos de servicios se pierde una implementación; con la firma copiada, `java -jar` falla con
  `SecurityException`. En `NOTAS.md`: la respuesta y qué hacen los *transformers* de Shade.

**10 🟡 Shade con *relocation*.** Usa `maven-shade-plugin` para empaquetar una dependencia con sus paquetes reubicados (fija la
versión).
- Casos: dentro del JAR, las clases están en el paquete nuevo; dos versiones de la misma librería conviven.

**11 🟡 Multi-release con `--release`.** Arma un JAR multiversión con la herramienta `jar` (`--release 21`) con una clase compilada
para 17 y otra para 21.
- Casos: corrido en JDK 17 y 21 (lección `versions`), cada uno usa su clase.

**12 🟡 `Add-Opens` en el manifiesto.** Un JAR ejecutable que necesita reflexión profunda sobre el JDK, resuelto con `Add-Opens` en
el manifiesto en lugar de una bandera.
- Casos: con el atributo, `java -jar` funciona sin `--add-opens`; con `-cp`, no (solo vale con `-jar`).

**13 🟡 🎤 JARs reproducibles en Maven.** Configura `project.build.outputTimestamp` y compara dos builds de una sección.
- Casos: los dos JARs son iguales byte a byte. En `NOTAS.md`: por qué importa (cadena de suministro, cachés) y qué
  más rompe la reproducibilidad (permisos, orden, `Built-By`).

**14 🟡 El JAR anidado de Spring Boot.** Explica la estructura de un JAR de Spring Boot (`BOOT-INF/lib`, `JarLauncher`) y reprodúcela
en pequeño con un classloader que lee JARs dentro de un JAR.
- Casos: tu lanzador carga una clase de un JAR anidado sin extraerlo.

**15 🟡 Archivos abiertos.** Muestra que un `URLClassLoader` mantiene abierto su JAR y cómo cerrarlo (`close()`), y qué pasa en
Windows al borrarlo.
- Casos: después de `close()`, el archivo se puede borrar y reemplazar; en `NOTAS.md`, el comportamiento en Windows.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Local headers y data descriptors.** Extiende `ZipReader` para leer también los *local file headers* y los data
descriptors, y comprobar que coinciden con el central directory.
- Casos: un JAR escrito con `JarOutputStream` (con data descriptors) y otro con `STORED`.

**17 🟠 🎤 ¿Cómo encuentra la JVM una clase dentro de un JAR?** Del classpath al `JarFile`, al central directory y a los bytes de la
entrada, con `-verbose:class` y `-Xlog:class+load`.
- En `NOTAS.md`: la respuesta; la salida de `-Xlog:class+load` para `tienda.App`.

**18 🟠 JMOD y jimage.** Crea un JMOD con `jmod create` y lista las clases de `lib/modules` con `jimage list`.
- En `NOTAS.md`: la estructura de cada formato y para qué sirve cada uno (`jlink`, lección `modules`).

**19 🟠 WAR a mano.** Arma un WAR (`WEB-INF/classes`, `WEB-INF/lib`, `web.xml`) y despliégalo en el Tomcat embebido de la lección
`servlets`.
- Casos: el servlet del WAR responde.

**20 🟠 Zip64.** Crea un ZIP con más de 65,535 entradas o una entrada de más de 4 GB (simulada con *sparse files*) y ajusta
`ZipReader` para Zip64.
- Casos: tu lector cuenta las entradas igual que `ZipFile`.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 La cadena de suministro.** Explica cómo verificar un JAR descargado (firmas, checksums, SBOM, reproducibilidad) y qué
habría evitado un ataque como el de un JAR alterado en un repositorio.
- En `NOTAS.md`: la respuesta, con los pasos aplicados a un JAR del curso.

**22 🔴 Un classloader desde un ZIP en memoria.** Un classloader que carga clases de un JAR en un `byte[]` usando tu `ZipReader` e
`Inflater`.
- Casos: carga y corre `tienda.App` sin tocar el disco.

**23 🔴 Detectar clases duplicadas.** Un detector que recorre el classpath de una sección (`dependency:build-classpath`) y
reporta clases duplicadas con distinto contenido.
- Casos: un classpath con dos versiones de una librería reporta las clases que difieren.

**24 🔴 JARs ejecutables nativos.** Compara un JAR con shebang, un `jpackage` (tutorial `clibuild`) y una imagen nativa de
GraalVM para la misma app.
- En `NOTAS.md`: tamaño, arranque y requisitos de cada uno.

**25 🔴 Ataques de ZIP.** Prueba `SafeUnzip` contra entradas con rutas absolutas, enlaces simbólicos, nombres en otra codificación
y un ZIP recursivo (zip quine).
- Casos: cada ataque se rechaza o se contiene.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Inspector de JARs.** Parser del ZIP y del manifiesto, detector de clases duplicadas en el classpath y verificador de
reproducibilidad.
- Firma: `final class JarInspector { static Report inspect(Path jar); static List<Duplicate> duplicates(List<Path> classpath); static Diff reproducible(Path a, Path b); }`
- Requisitos: el central directory y los local headers con tu propio parser (sin `java.util.zip` para leer la
  estructura), el manifiesto con sus reglas (72 bytes, continuación, salto final), detección de multi-release,
  servicios y firmas; clases duplicadas con su hash; diferencia entre dos JARs entrada por entrada (contenido, fecha,
  orden, permisos).
- **Se verifica con:** JARs de prueba construidos con `Jars.write` (normal, multiversión, firmado, con prefijo), un
  classpath con duplicados y dos builds de la misma sección (iguales con `outputTimestamp`, distintos sin él).

[↑ Volver al índice](#índice)
