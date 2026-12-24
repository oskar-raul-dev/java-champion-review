# Guías de lección

Una guía por lección **con código**: la guía de estudio de la lección. Explica la teoría que hay detrás y cómo cambió
de Java 8 a 21 (y 25), dice qué archivo leer primero, qué muestra cada uno, qué prueba lo demuestra y cómo correrlo,
y junta las fuentes para profundizar: documentación oficial, JEPs, lecturas y videos. El temario es el resumen; la
guía es lo que se lee para aprender. Mismo formato que las guías de `kotlin-for-java-devs` (decisión 17 de
[`Decisions.md`](../Decisions.md)).

| Documento | Responde |
|---|---|
| [`docs/Temario.md`](../Temario.md) | **Qué** se aprende: conceptos, versiones, trampas, 🎤 y ⚡ |
| `<lección>/Exercises.md` | **Qué** se practica: enunciados graduados |
| `docs/lessons/…` (esto) | **Por qué** funciona así (teoría y mecanismo), **dónde** está y **por dónde** leerlo, y **qué leer o ver** después |
| [`CHECKLIST.md`](../../CHECKLIST.md) | **Cuánto** falta, en una tabla para todo el curso |

## Reglas

- **Una carpeta por sección**, con el nombre exacto del directorio de la raíz (`01-unit-testing`, `02-language`, …).
- **Un archivo por lección, `NN-<subpaquete>.md`**, con `NN` en el orden del temario dentro de la sección
  (`docs/lessons/02-language/02-strings.md`). El número solo vive en `docs/`: paquetes, directorios de código y
  nombres de prueba no cambian.
- Se citan **símbolos, no números de línea**, y cada fila del mapa apunta a una prueba que existe.
- **Partes:** qué vas a aprender, teoría (de 4 a 12 apartados), cómo correrla, recorrido, mapa del código, para
  profundizar y estado. La profundidad depende del tema: los temas largos o difíciles (`collections`, `functional`,
  `jmm`, `gc`, `persistence`…) llevan más apartados, más detalle del mecanismo (`javap`, JOL, logs, JMH) y más
  comparación entre versiones; los cortos, menos.
- **Fuentes:** primero la documentación oficial y los JEPs (en la versión fijada: Java SE 21, o 25 en `26-java25`),
  luego lecturas y videos reconocidos. Solo en inglés o en español (o con subtítulos fiables en inglés); inglés
  primero, español cuando hay material de la misma calidad, marcado *(es)*. Cada enlace se comprueba con
  `scripts/check-guide-links.sh` y la guía dice la fecha de revisión. Lo que la teoría afirma y no está en las
  fuentes se mide antes de escribirlo.
- La guía nace con el código, no con el temario: una lección sin código no tiene guía. Los tutoriales tampoco: su
  `README.md` ya es el recorrido.
- Cuando cambia el código de una lección (archivo nuevo, renombrado o borrado, símbolos que cambian), su guía se
  actualiza en el mismo cambio. Lección nueva → guía nueva y fila en este índice.
- Plantilla: [`_template.md`](_template.md).

## Índice

### `tutorials` (sin guía: el README de cada tutorial es el recorrido)

[`jshell`](../../tutorials/01-jshell/README.md) (listo) · [`clibuild`](../../tutorials/02-clibuild/README.md) (listo) · [`decompile`](../../tutorials/03-decompile/README.md) (listo) · [`clidiagnostics`](../../tutorials/04-clidiagnostics/README.md) (listo) · [`clidebug`](../../tutorials/05-clidebug/README.md) (listo) · [`climisc`](../../tutorials/06-climisc/README.md) (listo). Índice en [`tutorials/README.md`](../../tutorials/README.md).

Cada sección agrega aquí su tabla cuando escribe su primera lección (`#` es el orden dentro de la sección, el del
nombre del archivo). La producción va primero por la ruta corta ([`CHECKLIST.md`](../../CHECKLIST.md#rc-en-detalle)).

### `02-language`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`basics` — Primitivos, boxing y números](02-language/01-basics.md) | 36 | 29 |
| 02 | [`strings` — Inmutabilidad, pool, intern y regex](02-language/02-strings.md) | 36 | 30 |
| 03 | [`oop` — Clases, herencia e inicialización](02-language/03-oop.md) | 19 | 28 |
| 04 | [`immutability` — Tipos inmutables](02-language/04-immutability.md) | 11 | 25 |
| 05 | [`patterns` — Pattern matching y la sintaxis moderna](02-language/05-patterns.md) | 19 | 25 |
| 06 | [`generics` — Erasure, comodines y PECS](02-language/06-generics.md) | 17 | 25 |
| 07 | [`exceptions` — Checked, try-with-resources y causas](02-language/07-exceptions.md) | 19 | 25 |
| 08 | [`collections` — Colecciones por dentro](02-language/08-collections.md) | 24 | 26 |
| 09 | [`functional` — Lambdas y Streams](02-language/09-functional.md) | 24 | 25 |
| 10 | [`datetime` — `java.time` bien usado](02-language/10-datetime.md) | 20 | 25 |
| 11 | [`io` — `java.io`, NIO y NIO.2](02-language/11-io.md) | 14 | 25 |
| 12 | [`serialization` — Serialización nativa y sus riesgos](02-language/12-serialization.md) | 13 | 25 |

### `03-concurrency`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`jmm` — Java Memory Model](03-concurrency/01-jmm.md) | 13 | 25 |
| 02 | [`locks` — Sincronización](03-concurrency/02-locks.md) | 19 | 25 |
| 03 | [`concurrentcollections` — Colecciones concurrentes](03-concurrency/03-concurrentcollections.md) | 13 | 25 |
| 04 | [`executors` — Pools y `CompletableFuture`](03-concurrency/04-executors.md) | 16 | 25 |
| 05 | [`loom` — Hilos virtuales](03-concurrency/05-loom.md) | 7 | 25 |
| 06 | [`concurrencyproblems` — Problemas clásicos y patrones de concurrencia](03-concurrency/06-concurrencyproblems.md) | 11 | 25 |
| 07 | [`resilience` — Resiliencia en Java puro](03-concurrency/07-resilience.md) | 11 | 25 |

### `04-jvm-internals`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`classloading` — Carga de clases](04-jvm-internals/01-classloading.md) | 11 | 25 |
| 02 | [`bytecode` — El bytecode que genera javac](04-jvm-internals/02-bytecode.md) | 10 | 25 |
| 03 | [`memory` — Memoria y tamaño de los objetos](04-jvm-internals/03-memory.md) | 15 | 25 |
| 04 | [`gc` — Todos los recolectores en todas las versiones](04-jvm-internals/04-gc.md) | 19 | 25 |
| 05 | [`jit` — JIT y optimizaciones en caliente](04-jvm-internals/05-jit.md) | 7 | 25 |

### `12-data`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`persistence` — JDBC, JPA y Hibernate por dentro](12-data/01-persistence.md) | 24 | 25 |
| 02 | [`dataaccess` — Más allá de JPA (SQL mappers, DSLs, JDO y otros ORM)](12-data/02-dataaccess.md) | 18 | 25 |

### `15-design`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`solid` — Principios y código limpio](15-design/01-solid.md) | 23 | 25 |
| 02 | [`gof` — Patrones de diseño (los 23 del GoF)](15-design/02-gof.md) | 19 | 25 |
| 03 | [`peaa` — Patrones de aplicaciones empresariales (Fowler)](15-design/03-peaa.md) | 9 | 25 |
| 04 | [`architecture` — Arquitectura dentro de un proceso Java](15-design/04-architecture.md) | 10 | 25 |

### `25-interview`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`livecoding` — Entrevista de código en vivo](25-interview/01-livecoding.md) | 10 | 25 |

### `01-unit-testing`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`unittesting` — Pruebas unitarias desde el primer día](01-unit-testing/01-unittesting.md) | 26 | 25 |

### `08-jdk-apis`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`imaging` — Imágenes con el JDK](08-jdk-apis/01-imaging.md) | 22 | 25 |
| 02 | [`sound` — Audio y MIDI](08-jdk-apis/02-sound.md) | 14 | 25 |
| 03 | [`networking` — Redes: sockets, NIO y `HttpClient`](08-jdk-apis/03-networking.md) | 20 | 25 |
| 04 | [`security` — Criptografía con JCA/JCE](08-jdk-apis/04-security.md) | 22 | 25 |
| 05 | [`xmltext` — XML, texto e i18n](08-jdk-apis/05-xmltext.md) | 23 | 25 |
| 06 | [`platform` — El resto del JDK](08-jdk-apis/06-platform.md) | 22 | 25 |

### `09-sockets`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`sockets` — Cliente-servidor bloqueante frente a I/O asíncrono](09-sockets/01-sockets.md) | 33 | 25 |

### `10-gui`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`awt` — El toolkit nativo](10-gui/01-awt.md) | 15 | 25 |
| 02 | [`swing` — JFC por dentro](10-gui/02-swing.md) | 15 | 25 |
| 03 | [`javafx` — La GUI moderna fuera del JDK](10-gui/03-javafx.md) | 10 | 25 |

### `26-java25`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`language25` — El lenguaje después de 21](26-java25/01-language25.md) | 14 | 25 |
| 02 | [`apis25` — APIs nuevas de 22 a 25](26-java25/02-apis25.md) | 11 | 25 |
| 03 | [`concurrency25` — Concurrencia después de 21](26-java25/03-concurrency25.md) | 9 | 25 |
| 04 | [`jvm25` — La JVM de 22 a 25](26-java25/04-jvm25.md) | 7 | 25 |
| 05 | [`ffm` — Memoria fuera del heap y código nativo](26-java25/05-ffm.md) | 7 | 25 |

### `07-modules`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`modules` — JPMS](07-modules/01-modules.md) | 10 | 25 |

### `11-web`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`httpraw` — HTTP desde un socket](11-web/01-httpraw.md) | 9 | 25 |
| 02 | [`servlets` — Contenedores de servlets](11-web/02-servlets.md) | 8 | 25 |

### `16-testing`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`junit` — De JUnit 3 a JUnit 6](16-testing/01-junit.md) | 47 | 25 |
| 02 | [`mockito` — Dobles de prueba y Mockito por dentro](16-testing/02-mockito.md) | 21 | 25 |
| 03 | [`testingtools` — El resto de la caja de herramientas](16-testing/03-testingtools.md) | 17 | 25 |
| 04 | [`pitest` — Pruebas de mutación](16-testing/04-pitest.md) | 11 | 25 |

### `20-ant`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`ant` — Apache Ant (tutorial con build.xml)](20-ant/01-ant.md) | 0 | 25 |

### `23-legacy-jdks`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`versions` — Versiones de 6 a 25 y migraciones](23-legacy-jdks/01-versions.md) | 21 | 25 |

### `17-quality`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`coverage` — Cobertura de código](17-quality/01-coverage.md) | 13 | 25 |
| 02 | [`codequality` — Análisis estático y estilo](17-quality/02-codequality.md) | 8 | 25 |

### `05-metaprogramming`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`reflection` — Reflexión en runtime](05-metaprogramming/01-reflection.md) | 17 | 25 |
| 02 | [`annotations` — Definir y leer anotaciones](05-metaprogramming/02-annotations.md) | 10 | 25 |
| 03 | [`annotationprocessing` — Procesadores de anotaciones](05-metaprogramming/03-annotationprocessing.md) | 18 | 25 |
| 04 | [`mapping` — Lombok, MapStruct y librerías de mapeo](05-metaprogramming/04-mapping.md) | 14 | 25 |
| 05 | [`codegen` — Generadores de código](05-metaprogramming/05-codegen.md) | 14 | 25 |
| 06 | [`agents` — Agentes e instrumentación](05-metaprogramming/06-agents.md) | 7 | 25 |

### `13-logging`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`logging` — Logging desde el principio y por dentro](13-logging/01-logging.md) | 22 | 25 |

### `06-packaging`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`jar` — Anatomía de un JAR](06-packaging/01-jar.md) | 14 | 25 |

### `18-maven`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`maven` — Maven a fondo](18-maven/01-maven.md) | 11 | 25 |
| 02 | [`mavenadvanced` — Plugins, extensiones y el núcleo de Maven](18-maven/02-mavenadvanced.md) | 5 | 25 |

### `19-gradle`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`gradle` — Gradle con DSL de Groovy y de Kotlin](19-gradle/01-gradle.md) | `check.sh` (20) | 25 |
| 02 | [`gradleadvanced` — Plugins, caché y extensiones de Gradle](19-gradle/02-gradleadvanced.md) | 8 (TestKit) | 25 |

### `21-docs`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`javadoc` — Documentación del código y su HTML](21-docs/01-javadoc.md) | 8 | 25 |

### `24-ci`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`jenkins` — Integración continua con Jenkins en un contenedor](24-ci/01-jenkins.md) | `check.sh` (13) | 25 |

### `14-libraries`

| # | Guía | Pruebas | Ejercicios |
|---|---|---|---|
| 01 | [`apache` — Apache Commons y librerías casi core](14-libraries/01-apache.md) | 30 | 25 |
