# Java Champion Review

Repaso de Java senior para entrevistas, de Java 8 (legacy) a **Java 21 LTS** (base), con Java 22–25 como radar:
lenguaje, concurrencia, la JVM por dentro, la CLI del JDK, build, empaquetado, APIs del JDK, web, persistencia,
logging, diseño, testing y calidad. Cada lección tiene código que corre, pruebas, de 25 a 40 ejercicios graduados
**sin soluciones** y un miniproyecto ⚡ Saiyajin. Sigue el formato de `kotlin-for-java-devs`.

> **Estado:** fase A cerrada (monorepo de 26 secciones con sus builds en verde y pruebas de humo, base Java 21,
> radar `26-java25` y documentos alineados con el curso de Kotlin). **B0** (cerrar el temario) quedó cerrado el
> 22 de diciembre de 2026; la producción empieza por la **ruta corta** (decisión 22), con `strings` como piloto.
> Las lecciones listas están en la [tabla de lecciones](#lecciones). El avance y el orden de lo que falta
> están en [`CHECKLIST.md`](CHECKLIST.md#fase-b).

**Salto rápido:** [Documentos](#documentos) · [Requisitos](#requisitos) · [Cómo se usa](#cómo-se-usa) ·
[Índice de secciones](#índice-de-secciones) · [Versiones](#versiones) · [Lecciones](#lecciones) ·
[Ejercicios](#ejercicios) · [Ruta prioritaria](#ruta-prioritaria) · [JDK viejas y radar](#jdk-viejas-y-radar) ·
[Estructura](#estructura) · [Trampas](#trampas-encontradas-al-armarlo) · [Convenciones](#convenciones) ·
[Agregar una lección](#agregar-una-lección)

## Documentos

| Documento | Para qué |
|---|---|
| [`CHECKLIST.md`](CHECKLIST.md) | Avance por sección y por lección, el plan por fases y la bitácora con fechas |
| [`docs/Decisions.md`](docs/Decisions.md) | Las decisiones de diseño del curso, con su fecha; las pendientes, con su propuesta |
| [`docs/Casos.md`](docs/Casos.md) | El caso de estudio común (la Tienda: pedidos, pagos, inventario): entidades, invariantes, datos y qué usa cada lección |
| [`docs/Temario.md`](docs/Temario.md) | Temario por lección: concepto, mecanismo, versión, trampas, 🎤 y ⚡; mapa general, preguntas tipo entrevista y trazabilidad |
| [`docs/Rutas.md`](docs/Rutas.md) | Rutas de estudio según el objetivo: corta, lenguaje, concurrencia, JVM, backend sin framework, build, diseño, legacy, entrevista y completa |
| [`docs/Versions.md`](docs/Versions.md) | Todas las versiones fijadas (JDK, Maven, Gradle, JUnit, plugins) y cómo actualizarlas |
| [`docs/LegacyJdks.md`](docs/LegacyJdks.md) | Qué trajo cada LTS de 6 a 25, las JDK instaladas y cómo correr cada una |
| [`docs/EffectiveJava.md`](docs/EffectiveJava.md) | Los 90 ítems de *Effective Java* (3.ª ed.) llevados a Java 21 y 25 |
| [`docs/lessons/`](docs/lessons/README.md) | Guías de estudio por lección: teoría, mapa del código y fuentes (nacen con cada lección) |
| [`tutorials/`](tutorials/README.md) | Índice de los tutoriales de la terminal y del JDK |

## Requisitos

- **JDK 21** (base del curso). Con SDKMAN, `sdk env install` en la raíz lee [`.sdkmanrc`](.sdkmanrc).
- **JDK 25** solo para [`26-java25/`](26-java25/), el radar de Java 22–25 (tiene su propio `.sdkmanrc`).
- Opcionales para labs y comparaciones: JDK 8, 11 y 17 (SDKMAN, ver [`docs/LegacyJdks.md`](docs/LegacyJdks.md)) y
  Docker (bases de datos, Jenkins y las pruebas con Testcontainers de `testingtools`, que se saltan sin él).
- No hace falta instalar Maven ni Gradle: el repo trae Maven Wrapper (Maven 3.10.0) y Gradle Wrapper (9.9.0).

## Cómo se usa

**En el IDE:**

- **IntelliJ IDEA**: abrir la carpeta raíz. Importa el agregador Maven, enlaza los tres proyectos de `19-gradle/` y
  registra `20-ant/build.xml`. El SDK del proyecto se llama `zulu-21`; si en tu IntelliJ tiene otro nombre,
  elígelo en *Project Structure*. `26-java25` se importa como proyecto Maven aparte y necesita JDK 25 como SDK
  de sus módulos (*Project Structure → Modules*).
- **VS Code**: un `java-champion-review.code-workspace` propio (no se versiona; es configuración personal).
- Cada lección se corre dando play a su `main`, pero la verdad está en sus pruebas.

**En la terminal** (desde la raíz):

```bash
sdk env                                                   # JDK 21
./mvnw verify                                             # construye y prueba todos los proyectos Maven (con JDK 25 suma 26-java25)
./mvnw -f 02-language/pom.xml verify                      # una sección
./mvnw -f 02-language/pom.xml test -Dtest='**/strings/**/*Test'   # una lección (incluye su práctica)
./mvnw -f 02-language/pom.xml exec:java -Dlesson=strings  # el Main de una lección
JAVA_HOME=~/.sdkman/candidates/java/25.0.4-tem ./mvnw verify   # con JDK 25: suma 26-java25 (profile java25)
(cd 19-gradle/mirror && ./gradlew build)                  # proyectos Gradle (fuera del agregador)
./mvnw -f 04-jvm-internals/pom.xml test -Pboss            # el contrato del 🐉 (falla hasta que lo resuelvas)
./mvnw -f 10-gui/pom.xml test -Pwindows                   # las 9 pruebas de GUI que abren ventanas (verify no las corre)
19-gradle/check.sh                                        # las comprobaciones de la lección gradle
ant -f 20-ant/build.xml                                   # Ant (fuera del agregador; sdk install ant)
```

- El repo es un **monorepo**: cada sección es un proyecto autocontenido (sin parent común). El `pom.xml` raíz solo
  las agrega; `./mvnw verify` en la raíz corre todas y `-f <sección>/pom.xml` entra a una.
- `-Dlesson=<subpaquete>` elige qué `Main` corre `exec:java` (`dev.raul.oskar.learning.java.<lesson>.Main`).
- En IntelliJ, `.run/` trae 17 configuraciones listas, agrupadas por carpeta: las de `26-java25` con preview, y las que
  necesitan flags o argumentos (`memory`, `gc`, `jit`, `loom`, `sound`, `imaging`, `versions` y las GUI con `--show`).
- `-Dtest` filtra por clase con comodines: `'StringsTest'`, `'**/strings/**/*Test'` (la lección y su `practice/`).

Estado actual: 1,158 pruebas en verde con JDK 21 (75 de humo, una por paquete con `Main`, y 1,083 de las lecciones); con JDK 25
se suman las 53 de `26-java25` (5 de humo, 14 de `language25`, 11 de `apis25`, 9 de `concurrency25`, 7 de `jvm25` y 7 de `ffm`). Verificado con las dos JDKs el 23 de diciembre de 2026.

## Índice de secciones

El número del directorio es el orden de estudio; el plan de [`CHECKLIST.md`](CHECKLIST.md#fase-b) las escribe por
fases. El nivel indica qué tan complejo es el build de la sección (0 sin build · 1 Maven simple · 2 Maven con
dependencias · 3 empaquetado · 4 herramientas de build · 5 CLI y operaciones). El detalle de cada lección está en
[`docs/Temario.md`](docs/Temario.md#mapa-general).

| Sección | Tema | Build | Lecciones | Estado |
|---|---|---|---|---|
| [`tutorials/`](tutorials/) | [Tutoriales de herramientas del JDK](docs/Temario.md#tutorials) | 0 · sin build | `01-jshell`, `02-clibuild`, `03-decompile`, `04-clidiagnostics`, `05-clidebug`, `06-climisc` | ✅ 6 de 6 |
| [`01-unit-testing/`](01-unit-testing/) | [Pruebas unitarias desde el día uno](docs/Temario.md#01-unit-testing) | 1 · Maven simple | `unittesting` | ✅ 1 de 1 (fase B2) |
| [`02-language/`](02-language/) | [Lenguaje de 8 a 25](docs/Temario.md#02-language) | 1 · Maven simple | `basics`, `strings`, `oop`, `immutability`, `patterns`, `generics`, `exceptions`, `collections`, `functional`, `datetime`, `io`, `serialization` | ✅ 12 de 12 (fase B2, B3) |
| [`03-concurrency/`](03-concurrency/) | [Concurrencia](docs/Temario.md#03-concurrency) | 1 · Maven simple | `jmm`, `locks`, `concurrentcollections`, `executors`, `loom`, `concurrencyproblems`, `resilience` | ✅ 7 de 7 (fase B4) |
| [`04-jvm-internals/`](04-jvm-internals/) | [La JVM por dentro](docs/Temario.md#04-jvm-internals) | 2 · Maven + deps | `classloading`, `bytecode`, `memory`, `gc`, `jit` | ✅ 5 de 5 (fase B5) |
| [`05-metaprogramming/`](05-metaprogramming/) | [Metaprogramación](docs/Temario.md#05-metaprogramming) | Multi-módulo | `reflection`, `annotations`, `annotationprocessing`, `mapping`, `codegen`, `agents` | ✅ 6 de 6 (fase B6) |
| [`06-packaging/`](06-packaging/) | [Empaquetado: el JAR por dentro](docs/Temario.md#06-packaging) | 3 · empaquetado | `jar` | ✅ 1 de 1 (fase B6) |
| [`07-modules/`](07-modules/) | [Módulos (JPMS)](docs/Temario.md#07-modules) | 3 · multi-módulo | `modules` | ✅ 1 de 1 (fase B6) |
| [`08-jdk-apis/`](08-jdk-apis/) | [Paqueterías especiales del JDK](docs/Temario.md#08-jdk-apis) | 2 · Maven + deps | `imaging`, `sound`, `networking`, `security`, `xmltext`, `platform` | ✅ 6 de 6 (fase B7) |
| [`09-sockets/`](09-sockets/) | [Sockets: cliente-servidor frente a I/O asíncrono](docs/Temario.md#09-sockets) | 3 · multi-módulo | `sockets` | ✅ 1 de 1 (fase B7) |
| [`10-gui/`](10-gui/) | [GUI de escritorio](docs/Temario.md#10-gui) | 2 · Maven + deps | `awt`, `swing`, `javafx` | ✅ 3 de 3 (fase B7) |
| [`11-web/`](11-web/) | [Web desde las tripas](docs/Temario.md#11-web) | 2 · Maven + deps | `httpraw`, `servlets` | ✅ 2 de 2 (fase B8) |
| [`12-data/`](12-data/) | [Persistencia](docs/Temario.md#12-data) | 2 · Maven + deps | `persistence`, `dataaccess` | ✅ 2 de 2 (fase B8) |
| [`13-logging/`](13-logging/) | [Logging](docs/Temario.md#13-logging) | Multi-módulo | `logging` | ✅ 1 de 1 (fase B8) |
| [`14-libraries/`](14-libraries/) | [Apache y librerías casi core](docs/Temario.md#14-libraries) | 2 · Maven + deps | `apache` | ✅ 1 de 1 (fase B8) |
| [`15-design/`](15-design/) | [Diseño: SOLID, patrones y arquitectura en core Java](docs/Temario.md#15-design) | 1 · Maven simple | `solid`, `gof`, `peaa`, `architecture` | ✅ 4 de 4 (fase B9) |
| [`16-testing/`](16-testing/) | [Testing a fondo](docs/Temario.md#16-testing) | Multi-módulo | `junit`, `mockito`, `testingtools`, `pitest` | ✅ 4 de 4 (fase B9) |
| [`17-quality/`](17-quality/) | [Calidad de código](docs/Temario.md#17-quality) | 4 · herramientas | `coverage`, `codequality` | ✅ 2 de 2 (fase B9) |
| [`18-maven/`](18-maven/) | [Maven](docs/Temario.md#18-maven) | 4 · herramientas | `maven`, `mavenadvanced` | ✅ 2 de 2 (fase B10) |
| [`19-gradle/`](19-gradle/) | [Gradle](docs/Temario.md#19-gradle) | 4 · Gradle | `gradle`, `gradleadvanced` | ✅ 2 de 2 (fase B10) |
| [`20-ant/`](20-ant/) | [Apache Ant](docs/Temario.md#20-ant) | 4 · Ant | `ant` | ✅ 1 de 1 (fase B10) |
| [`21-docs/`](21-docs/) | [Documentación](docs/Temario.md#21-docs) | 4 · herramientas | `javadoc` | ✅ 1 de 1 (fase B10) |
| [`22-cli-labs/`](22-cli-labs/) | [Labs de CLI](docs/Temario.md#22-cli-labs) | 5 · CLI | — (apps víctima y scripts) | ✅ apps víctima y [scripts](22-cli-labs/README.md) (fase B5) |
| [`23-legacy-jdks/`](23-legacy-jdks/) | [Versiones y migraciones](docs/Temario.md#23-legacy-jdks) | 5 · CLI | `versions` | ✅ 1 de 1 (fase B11) |
| [`24-ci/`](24-ci/) | [Integración continua](docs/Temario.md#24-ci) | 5 · Docker | `jenkins` | ✅ 1 de 1 (fase B11) |
| [`25-interview/`](25-interview/) | [Remate de entrevista](docs/Temario.md#25-interview) | 1 · Maven simple | `livecoding` | ✅ 1 de 1 (fase B11) |
| [`26-java25/`](26-java25/) | [Radar de Java 22 a 25](docs/Temario.md#26-java25) | Radar 25 · multi-módulo | `language25`, `apis25`, `concurrency25`, `jvm25`, `ffm` | ✅ 5 de 5 (fase B12) |

## Versiones

| Pieza | Versión |
|---|---|
| JDK base / radar | 21 (Zulu 21.0.12) / 25 (Temurin 25.0.4) |
| Maven / Gradle | 3.10.0 (Maven Wrapper 3.3.4) / 9.9.0 |
| JUnit / AssertJ | 6.1.3 / 3.27.7 |
| maven-compiler / surefire / exec | 3.16.0 / 3.6.1 / 3.7.0 |

El detalle por sección, lo que se fija en cada fase y cómo actualizar: [`docs/Versions.md`](docs/Versions.md).

## Lecciones

Paquete raíz: `dev.raul.oskar.learning.java`. Cada subpaquete tiene su `Main.java` y su `Exercises.md` en
`<sección>/src/main/java/…/<subpaquete>/`, y sus pruebas en el mismo paquete bajo `<sección>/src/test/java`. Cada
lección con código tiene su **guía** en [`docs/lessons/`](docs/lessons/README.md): la teoría y cómo cambió de Java 8
a 21, por dónde empezar a leer, qué muestra cada archivo, qué prueba lo demuestra y qué leer o ver después.

Esta tabla suma una fila por lección cuando nace (el número es el global del temario); la producción va primero por
la ruta corta ([`CHECKLIST.md`](CHECKLIST.md#rc-en-detalle)), con `strings` como piloto:

| # | Subpaquete | Qué repasa | Ejercicios | 🎯 |
|---|---|---|---|---|
| 7 | [`unittesting`](docs/lessons/01-unit-testing/01-unittesting.md) | JUnit 6 y AssertJ: anatomía, aserciones, parametrizadas, aislamiento, correr y leer reportes, el ciclo rojo-verde-refactor | 25 | — |
| 8 | [`basics`](docs/lessons/02-language/01-basics.md) | Primitivos, overflow y aritmética exacta, `double` y numérico extremo, `BigDecimal` y `Money`, autoboxing | 29 | 01, 04, 10, 12, 15, 22 |
| 9 | [`strings`](docs/lessons/02-language/02-strings.md) | Inmutabilidad, pool e `intern`, Compact Strings, concatenación con `invokedynamic`, regex y Unicode | 30 | 03, 10, 13, 16, 19, 22 |
| 10 | [`oop`](docs/lessons/02-language/03-oop.md) | Orden de inicialización, clases anidadas, contrato de `equals`/`hashCode`, records, sealed y enums | 28 | 02, 08, 11, 14, 17, 23 |
| 11 | [`immutability`](docs/lessons/02-language/04-immutability.md) | `final` frente a inmutable, copias defensivas, vista frente a copia, fuga de `this`, value-based, campos `final` y JMM | 25 | — |
| 12 | [`patterns`](docs/lessons/02-language/05-patterns.md) | Switch expresión, `instanceof` con patrón, patrones de record y guardas, exhaustividad con sealed, programación orientada a datos | 25 | — |
| 13 | [`generics`](docs/lessons/02-language/06-generics.md) | Erasure, firmas y bridge methods, invarianza, PECS, captura, contaminación del heap, type tokens, cotas recursivas | 25 | — |
| 14 | [`exceptions`](docs/lessons/02-language/07-exceptions.md) | try-with-resources y suprimidas, trampas de `finally`, rethrow preciso, traducción entre capas, costo de la pila, helpful NPE | 25 | 03, 06, 11, 14, 18, 21 |
| 15 | [`collections`](docs/lessons/02-language/08-collections.md) | `HashMap` por dentro y treeify, LRU con `LinkedHashMap`, `TreeMap`, top-k con heap, comparadores, fail-fast, Sequenced Collections | 26 | 01, 08, 12, 15, 19, 22 |
| 16 | [`functional`](docs/lessons/02-language/09-functional.md) | Lambdas en bytecode, `Optional`, pereza de los streams, `Spliterator`, colectores, parallel streams y el common pool | 25 | 03, 08, 12, 15, 18, 21 |
| 17 | [`datetime`](docs/lessons/02-language/10-datetime.md) | Los tipos de `java.time`, `Duration` frente a `Period`, horario de verano, `YYYY`/`uuuu` y `STRICT`, `Clock` inyectado, el mundo de `Date` | 25 | — |
| 18 | [`io`](docs/lessons/02-language/11-io.md) | Bytes y caracteres, codificaciones, `ByteBuffer` y `FileChannel`, archivos mapeados, `Path`/`Files`, `WatchService` | 25 | — |
| 19 | [`serialization`](docs/lessons/02-language/12-serialization.md) | `Serializable`, UID y `transient`, el constructor escondido, records y singletons, `readObject` peligroso y filtros | 25 | — |
| 20 | [`jmm`](docs/lessons/03-concurrency/01-jmm.md) | Atomicidad, visibilidad y orden, happens-before, `volatile`, publicación segura, DCL, `VarHandle`, cómo probar concurrencia | 25 | 01, 04, 08, 11, 15, 18 |
| 21 | [`locks`](docs/lessons/03-concurrency/02-locks.md) | `synchronized` frente a `ReentrantLock`, `wait` en `while`, `ReadWriteLock` y `StampedLock`, sincronizadores, CAS y ABA, deadlock y thread dumps | 25 | 02, 06, 10, 13, 17, 21 |
| 22 | [`concurrentcollections`](docs/lessons/03-concurrency/03-concurrentcollections.md) | Check-then-act en mapas concurrentes, `merge`/`compute`, la función que bloquea el bin, iterar con escritores, el catálogo de colas | 25 | — |
| 23 | [`executors`](docs/lessons/03-concurrency/04-executors.md) | Cómo crece `ThreadPoolExecutor`, rechazo y contrapresión, excepciones perdidas, inanición, `CompletableFuture`, dimensionar pools | 25 | 01, 05, 09, 12, 16, 19 |
| 24 | [`loom`](docs/lessons/03-concurrency/05-loom.md) | Hilos virtuales y carriers, pinning en 21 medido, el límite con `Semaphore`, `ThreadLocal`, observabilidad, cuándo no sirven | 25 | 01, 04, 08, 11, 15, 19 |
| 25 | [`concurrencyproblems`](docs/lessons/03-concurrency/06-concurrencyproblems.md) | Cómo probar una carrera, check-then-act, single-flight, token bucket, filósofos, outbox, idempotencia con réplicas | 25 | 03, 07, 11, 14, 18, 22 |
| 26 | [`resilience`](docs/lessons/03-concurrency/07-resilience.md) | Timeouts en todo, retry con backoff y jitter, circuit breaker, bulkhead, fallback y caché con datos viejos | 25 | — |
| 27 | [`classloading`](docs/lessons/04-jvm-internals/01-classloading.md) | Carga, enlace e inicialización con sus usos activos, jerarquía y delegación, child-first, hot reload y fugas, clases ocultas, CDS y AppCDS | 25 | — |
| 28 | [`bytecode`](docs/lessons/04-jvm-internals/02-bytecode.md) | El formato .class con un lector propio, la máquina de pila, los cinco invoke con indy para concatenar y lambdas, StackMapTable, nestmates y ASM | 25 | — |
| 29 | [`memory`](docs/lessons/04-jvm-internals/03-memory.md) | Áreas de la JVM, tamaño de objetos con JOL, referencias y `Cleaner`, catálogo de fugas, carga frente a fuga, contenedores | 25 | 03, 08, 11, 14, 17, 21 |
| 30 | [`gc`](docs/lessons/04-jvm-internals/04-gc.md) | Recolectores y versiones, ergonomía, leer logs de 8 y de 21, la misma carga con cada GC, flags de 8 que rompen 17 | 25 | 03, 06, 09, 12, 16, 20 |
| 31 | [`jit`](docs/lessons/04-jvm-internals/05-jit.md) | Intérprete, C1 y C2 por niveles, OSR, desoptimización, inlining e intrínsecos, escape analysis medido en bytes, y por qué hace falta JMH | 25 | — |
| 32 | [`reflection`](docs/lessons/05-metaprogramming/01-reflection.md) | Class y miembros, setAccessible frente al encapsulamiento fuerte, genéricos en runtime, records y sellados, MethodHandles y un @Transactional casero con Proxy | 25 | — |
| 33 | [`annotations`](docs/lessons/05-metaprogramming/02-annotations.md) | Elementos y defaults, retención SOURCE/CLASS/RUNTIME vista en el bytecode, @Inherited, @Repeatable, anotaciones de tipo, records, validador y meta-anotaciones | 25 | — |
| 34 | [`annotationprocessing`](docs/lessons/05-metaprogramming/03-annotationprocessing.md) | Procesadores con Filer y Messager, el modelo javax.lang.model, rondas, isolating y aggregating, registro (y el cambio de JDK 23) y pruebas en memoria | 25 | 02, 10, 11, 17, 65 |
| 35 | [`mapping`](docs/lessons/05-metaprogramming/04-mapping.md) | Lombok por dentro y sus trampas, @Value frente a record, MapStruct generado al compilar, ModelMapper que adivina en runtime, Jackson y el mapeo a mano | 25 | — |
| 36 | [`codegen`](docs/lessons/05-metaprogramming/05-codegen.md) | Text blocks, JavaPoet, FreeMarker y Velocity, compilar en memoria, JShell, subclases con ByteBuddy, un plugin de javac y generar desde esquemas | 25 | 10 |
| 37 | [`agents`](docs/lessons/05-metaprogramming/06-agents.md) | premain y agentmain, el manifiesto, un ClassFileTransformer con ASM, getObjectSize, retransformar y redefinir, y la Attach API con JEP 451 | 25 | — |
| 38 | [`jar`](docs/lessons/06-packaging/01-jar.md) | El ZIP leído a mano, el manifiesto y sus trampas, -jar frente a -cp, clases duplicadas, multi-release, reproducibles, shebang, zip slip | 25 | — |
| 39 | [`modules`](docs/lessons/07-modules/01-modules.md) | Directivas de `module-info`, servicios con `ServiceLoader`, encapsulamiento fuerte, classpath frente a module path, migrar de 8 a 17 | 25 | — |
| 40 | [`imaging`](docs/lessons/08-jdk-apis/01-imaging.md) | `BufferedImage` por dentro, filtros con `ConvolveOp` y a mano, Java2D sin pantalla, los silencios de `ImageIO`, límite de píxeles antes de decodificar, ASCII art y un lector PPM por SPI | 25 | — |
| 41 | [`sound`](docs/lessons/08-jdk-apis/02-sound.md) | Muestras, Nyquist y timbre medidos con Goertzel, WAV byte a byte, saturación y chasquidos, líneas de audio, y una melodía de texto a WAV y a MIDI | 25 | — |
| 42 | [`networking`](docs/lessons/08-jdk-apis/03-networking.md) | DNS y SSRF, `URI` frente a `URL`, UDP y multicast, `HttpClient` con timeouts, redirecciones, HTTP/2 y proxy, un servidor WebSocket mínimo, TLS con `SSLSocket` y `SSLEngine`, sockets Unix | 25 | — |
| 43 | [`security`](docs/lessons/08-jdk-apis/04-security.md) | Proveedores, resúmenes y HMAC, contraseñas con PBKDF2, AES-GCM y las formas de usarlo mal, firmas Ed25519, X25519 con HKDF, `KeyStore`, `SecureRandom`, SecurityManager y JAAS | 25 | — |
| 44 | [`xmltext`](docs/lessons/08-jdk-apis/05-xmltext.md) | DOM, SAX y StAX con su memoria medida, XXE y expansión de entidades, XSD, XPath y XSLT, `ResourceBundle` y `MessageFormat`, números y moneda por país, grafemas, `Normalizer`, `Collator` y charsets | 25 | — |
| 45 | [`platform`](docs/lessons/08-jdk-apis/06-platform.md) | Los 22 módulos `java.*` y los que quitó Java 11, JMX local y remoto con notificaciones, procesos externos sin sus trampas, `RandomGenerator`, RMI, JNDI, `RowSet` y CRC32C | 25 | — |
| 46 | [`sockets`](docs/lessons/09-sockets/01-sockets.md) | TCP desde Java, framing, los seis modelos de servidor (iterativo a hilos virtuales), reactor y proactor, generador de carga | 25 | — |
| 47 | [`awt`](docs/lessons/10-gui/01-awt.md) | Componentes pesados, un layout propio, el hilo de eventos y cómo medir lo que tarda, pintado pasivo y activo con `BufferStrategy`, portapapeles, impresión y HiDPI | 25 | — |
| 48 | [`swing`](docs/lessons/10-gui/02-swing.md) | Modelo y vista, la regla del EDT y un detector de violaciones, `SwingWorker` con progreso y cancelación, `JTable` ordenada y filtrada, `DocumentFilter`, deshacer, acciones y fugas | 25 | — |
| 49 | [`javafx`](docs/lessons/10-gui/03-javafx.md) | OpenJFX fuera del JDK y su error de arranque, propiedades y enlaces perezosos, referencias débiles, listas observables, MVVM con FXML y CSS, y `Task` | 25 | — |
| 50 | [`httpraw`](docs/lessons/11-web/01-httpraw.md) | HTTP/1.1 a mano sobre ServerSocket: cabeceras, Content-Length y chunked, keep-alive, pool frente a hilos virtuales, HttpServer y jwebserver | 25 | — |
| 51 | [`servlets`](docs/lessons/11-web/02-servlets.md) | Tomcat embebido, ciclo de vida y estado compartido, `ServletContainerInitializer`, filtros, sesiones, despacho, async, `javax` → `jakarta` | 25 | — |
| 52 | [`persistence`](docs/lessons/12-data/01-persistence.md) | JDBC a mano, aislamiento y sus anomalías, locking optimista y pesimista, contexto de persistencia, N+1, `@Transactional` por dentro, outbox | 25 | 03, 06, 09, 13, 16, 20 |
| 53 | [`dataaccess`](docs/lessons/12-data/02-dataaccess.md) | El mismo catálogo con JDBC, JDBI, MyBatis y jOOQ y el SQL de cada uno, HikariCP, migraciones con Flyway y el mapa de ORM, JDO y repositorios | 25 | — |
| 54 | [`logging`](docs/lessons/13-logging/01-logging.md) | JUL, SLF4J con Logback y Log4j 2 por dentro: jerarquía, additividad, costo, ubicación, MDC en pools, async que descarta, Log4Shell y puentes | 25 | — |
| 55 | [`apache`](docs/lessons/14-libraries/01-apache.md) | Commons (lang, text, io, csv, compress, cli, collections, pool, dbcp, math), Guava, HttpClient 5, POI, PDFBox, Tika y un índice invertido con Lucene, con la trampa de cada una | 25 | — |
| 56 | [`solid`](docs/lessons/15-design/01-solid.md) | Los cinco principios sobre la revisión de un `OrderService` legado: caracterización con seams, refactor, LSP en el JDK, Demeter | 25 | 02, 06, 09, 12, 16, 20 |
| 57 | [`gof`](docs/lessons/15-design/02-gof.md) | Los nueve patrones más preguntados en Java 21, Composite, Command, State, Chain, Visitor frente a sealed, los 23 en el JDK, antipatrones | 25 | 01, 05, 08, 12, 16, 20 |
| 58 | [`peaa`](docs/lessons/15-design/03-peaa.md) | Transaction Script y Domain Model, Gateway, Active Record, Data Mapper, Identity Map, Unit of Work, Lazy Load, Optimistic Lock sobre JDBC | 25 | — |
| 59 | [`architecture`](docs/lessons/15-design/04-architecture.md) | Capas y hexagonal, la regla de dependencias, DDD táctico, adaptadores de memoria, JDBC, HTTP y CLI, event sourcing y CQRS | 25 | — |
| 60 | [`junit`](docs/lessons/16-testing/01-junit.md) | JUnit 3, 4 y Jupiter con la misma suite, Platform y motores, migración, extensiones (`Store`, resolvers), JUnit 6 | 25 | — |
| 61 | [`mockito`](docs/lessons/16-testing/02-mockito.md) | Dummy, stub, spy, mock y fake, la API de Mockito 5, el ThreadLocal y la pila de matchers, inline frente a subclase, el agente en JDK 21 | 25 | — |
| 62 | [`testingtools`](docs/lessons/16-testing/03-testingtools.md) | AssertJ a fondo, propiedades con jqwik, WireMock, Testcontainers con PostgreSQL, Awaitility, ArchUnit y el diseño de pruebas | 25 | — |
| 63 | [`pitest`](docs/lessons/16-testing/04-pitest.md) | Mutantes y estados, cobertura frente a mutación medida con dos suites, equivalentes, PIT por dentro, mutadores, configuración e incremental | 25 | — |
| 64 | [`coverage`](docs/lessons/17-quality/01-coverage.md) | Métricas y por qué ramas, sondas y agente de JaCoCo en memoria, filtros del código generado, prepare-agent, report y check | 25 | — |
| 65 | [`codequality`](docs/lessons/17-quality/02-codequality.md) | Checkstyle, PMD y CPD, SpotBugs, Error Prone y NullAway con JSpecify: qué ve cada una (texto, AST, javac, bytecode), en el build y sobre un archivo con olores | 25 | — |
| 66 | [`maven`](docs/lessons/18-maven/01-maven.md) | Maven corrido en procesos hijos sobre proyectos de prueba: mediación, dependencyManagement, BOMs, exclusiones, scopes, enforcer, POM efectivo, ciclo de vida, reactor y perfiles | 25 | — |
| 67 | [`mavenadvanced`](docs/lessons/18-maven/02-mavenadvanced.md) | Arquitectura de Maven, un mojo que genera código y su descriptor, una core extension que revisa el reactor, y cómo se prueban instalándolos en un repo temporal | 25 | — |
| 68 | [`gradle`](docs/lessons/19-gradle/01-gradle.md) | Las tres fases, Kotlin frente a Groovy, catálogo de versiones, api frente a implementation, highest wins y strictly, y el espejo de una lección de Maven | 25 | — |
| 69 | [`gradleadvanced`](docs/lessons/19-gradle/02-gradleadvanced.md) | Un plugin binario en Java con extensión y Provider API, una tarea incremental y cacheable (UP-TO-DATE, FROM-CACHE), configuración perezosa y caché de configuración, probado con TestKit | 25 | — |
| 70 | [`ant`](docs/lessons/20-ant/01-ant.md) | Targets y `depends`, propiedades inmutables, filesets, `macrodef`, Ivy y antrun, migrar a Maven y Gradle (tutorial con `build.xml`) | 25 | — |
| 71 | [`javadoc`](docs/lessons/21-docs/01-javadoc.md) | Etiquetas (y las del JDK que no son estándar), {@snippet} validado, -Xdoclint, enlaces al JDK, hoja de estilos, un taglet y un doclet propios | 25 | — |
| 72 | [`versions`](docs/lessons/23-legacy-jdks/01-versions.md) | Qué rompe en cada salto de 8 a 25 medido en las cinco LTS, `jdeps`, `jdeprscan`, `--release`, Spring y el calendario | 25 | — |
| 73 | [`jenkins`](docs/lessons/24-ci/01-jenkins.md) | Jenkins en Docker reproducible: plugins fijados, JCasC y Job DSL, un Jenkinsfile declarativo con parámetros, junit y matrix, validado y corrido por la API | 25 | — |
| 74 | [`livecoding`](docs/lessons/25-interview/01-livecoding.md) | Protocolo de 35 minutos, pruebas sin JUnit, kit de plataforma, top-k, ventanas, streaming y map-reduce, revisión de PRs | 25 | — |
| 75 | [`language25`](docs/lessons/26-java25/01-language25.md) | `_`, flexible constructors, archivos compactos, varios archivos, `import module`, patrones primitivos, Javadoc en Markdown (JDK 25) | 25 | — |
| 76 | [`apis25`](docs/lessons/26-java25/02-apis25.md) | Gatherers, ClassFile API, Stable Values, KDF, ML-KEM, ML-DSA y PEM (JDK 25) | 25 | — |
| 77 | [`concurrency25`](docs/lessons/26-java25/03-concurrency25.md) | Scoped values, structured concurrency con joiners y cancelación, sin pinning en `synchronized` (JDK 25) | 25 | — |
| 78 | [`jvm25`](docs/lessons/26-java25/04-jvm25.md) | Compact Object Headers medidos, la caché AOT de Leyden, ZGC solo generacional y Shenandoah generacional, JFR method-timing y lo que se cierra (Unsafe, SecurityManager) | 25 | — |
| 79 | [`ffm`](docs/lessons/26-java25/05-ffm.md) | Arenas y segmentos con límites y dueño, layouts de structs, downcalls a strlen y qsort con un upcall, métodos restringidos | 25 | — |

Lo que cubre cada una de las 79 entradas ya está en el [temario](docs/Temario.md#mapa-general), y su fase en
[`CHECKLIST.md`](CHECKLIST.md#lecciones).

## Ejercicios

Llegan con cada lección, **de 25 a 40 por lección** (más si el tema lo pide) más su ⚡, sin soluciones: del orden de
2,000 a 3,000 en todo el curso. Cuántos tiene cada lección lista: la [tabla de lecciones](#lecciones).

**Semáforo:**

| | Nivel | Qué esperar |
|---|---|---|
| 🟢 | Fácil | Una idea de la lección. 5–15 min |
| 🟡 | Medio | Combina dos o tres ideas o tiene bordes delicados. 15–30 min |
| 🟠 | Difícil | Diseño, algoritmo no trivial o comportamiento que hay que demostrar. 30–90 min |
| 🔴 | Muy difícil | Experimento con medición o diseño grande. Una sesión |
| ⚡ | Saiyajin | Miniproyecto que cierra la lección, con un criterio verificable. Varias sesiones |
| 🐉 | Jefe final | Un [intérprete de bytecode](04-jvm-internals/src/main/java/dev/raul/oskar/learning/java/interpreter/Exercises.md) en nueve hitos, con sus pruebas |
| 🎤 | Entrevista | Pregunta típica de una entrevista senior |
| 🎯 | Prioritario | Ruta recomendada (ver [Ruta prioritaria](#ruta-prioritaria)) |

Los tiempos son una estimación, no una medición. Los enunciados llevan además la versión de lo que tocan (`[8]`,
`[11]`, `[17]`, `[21]`, `[pv N]`, `[dep N]`, `[rm N]`) y, cuando aplica, el ítem de *Effective Java* (`EJ-NN`, ver
[`docs/EffectiveJava.md`](docs/EffectiveJava.md)). Leyenda completa en el [temario](docs/Temario.md#leyenda).

**Convención para resolverlos:**

- Código en el subpaquete `practice` de la lección: `<sección>/src/main/java/…/<lección>/practice/ExNN<Nombre>.java`.
- Prueba en el espejo: `<sección>/src/test/java/…/<lección>/practice/ExNN<Nombre>Test.java`, con JUnit 6 y AssertJ.
- Cada enunciado trae una **firma sugerida** y los **casos mínimos** que la prueba debe cubrir.
- Los stubs lanzan `UnsupportedOperationException("ejercicio NN")`: mientras no esté resuelto, su prueba falla, y así
  se ve qué falta.
- Los ejercicios que dicen "explica en un comentario" se responden en la prueba, junto al caso que lo demuestra.

```bash
./mvnw -f 02-language/pom.xml test -Dtest='**/strings/practice/*Test'   # solo tus ejercicios de una lección
```

## Ruta prioritaria

La ruta corta son las **17 lecciones 🎯** (decisión 10 de [`docs/Decisions.md`](docs/Decisions.md)), sacadas de las
[preguntas tipo entrevista](docs/Temario.md#preguntas-tipo-entrevista), en este orden:

1. Lenguaje: `basics`, `strings`, `oop`, `collections`, `exceptions`, `functional`.
2. Concurrencia: `jmm`, `locks`, `executors`, `loom`, `concurrencyproblems`.
3. JVM e incidentes: `memory`, `gc`, `tutorials/05-clidebug`.
4. Datos y diseño: `persistence`, `solid`, `gof`.

Cada una marca de 0 a 6 ejercicios 🎯 en su `Exercises.md`; a medida que nacen, esta sección los lista uno por uno,
como en el curso de Kotlin:

- `strings`: 03 (`==` frente a `equals`), 10 (concatenar en un bucle), 13 (regex compilada una vez), 16 (la palabra
  con mayor puntaje), 19 (code points y emojis), 22 (pool e `intern` medidos).
 Qué cubre cada lección en la ruta: la línea **🎯 Prioritaria** de su entrada en el
[temario](docs/Temario.md). Muchos de esos ejercicios usan el caso de la [Tienda](docs/Casos.md#la-ruta-prioritaria).
- `basics`: 01 (la caché de `Integer`), 04 (overflow), 10 (revisión: dinero en `double`), 12 (repartir sin perder
  centavos), 15 (el ternario que desenvuelve), 22 (numérico extremo: Poisson).
- `oop`: 02 (orden de inicialización), 08 (`equals` y `hashCode`), 11 (simetría con herencia), 14 (records con
  validación), 17 (tipo algebraico para resultados), 23 (entidad JPA sin JPA).
- `exceptions`: 03 (orden de cierre), 06 (`return` en `finally`), 11 (traducir entre capas), 14 (suprimidas a
  mano), 18 (revisión: el `finally` que se traga todo), 21 (reintentos con causa).
- `collections`: 01 (frecuencias), 08 (LRU), 12 (`ConcurrentModificationException`), 15 (dimensionar un
  `HashMap`), 19 (ataque de colisiones), 22 (mediana en flujo).
- `functional`: 03 (efectivamente final), 08 (lambdas en bytecode), 12 (parallel streams y el common pool), 15
  (`teeing` y colectores compuestos), 18 (revisión: el stream infinito), 21 (parallel streams frente a
  `CompletableFuture`).
- `jmm`: 01 (el contador que sigue mal), 04 (bandera de parada), 08 (double-checked locking roto), 11 (`AtomicLong`
  frente a `LongAdder`), 15 (reordenamiento de Dekker), 18 (caché con publicación segura).
- `locks`: 02 (`synchronized` frente a `ReentrantLock`), 06 (deadlock en un thread dump), 10 (subir de lectura a
  escritura), 13 (CAS y `updateAndGet`), 17 (orden global de locks), 21 (reservas sin sobreventa a fondo).
- `executors`: 01 (core 5, max 10, cola acotada), 05 (`submit` se traga la excepción), 09 (inanición por
  subtareas), 12 (plazos), 16 (dimensionar pools), 19 (parallel streams frente a `CompletableFuture`).
- `loom`: 01 (plataforma frente a virtual), 04 (fan-out de E/S), 08 (el límite lo pone un semáforo), 11 (volcado de
  hilos virtuales), 15 (defender la decisión E/S frente a CPU), 19 (Tomcat con 200 hilos frente a virtuales).
- `concurrencyproblems`: 03 (check-then-act en el carrito), 07 (filósofos comensales), 11 (single-flight con plazo y
  errores), 14 (outbox completo), 18 (worker de fan-out con réplicas), 22 (¿dónde vive la exclusión mutua con 12
  réplicas?).
- `memory`: 03 (adiós PermGen), 08 (compressed oops), 11 (tres fugas clásicas), 14 (`Cleaner` frente a `finalize`), 17
  (carga o fuga), 21 (la JVM en un contenedor).
- `gc`: 03 (leer una línea de G1), 06 (¿qué recolector elijo?), 09 (flags que rompen el arranque), 12 (una pausa larga
  sin errores en el log), 16 (CMS y su *concurrent mode failure*), 20 (lab de migración de flags en cinco JDKs).
- `tutorials/05-clidebug`: 04 (thread dump frente a heap dump), 07 (CPU al 100 %), 10 (fuga de descriptores con
  sockets), 13 (lento, parece colgado y la CPU baja), 17 (heap dump de una fuga), 21 (un incidente en cinco partes).
- `persistence`: 03 (los niveles de aislamiento), 06 (¿qué hace `@Transactional`?), 09 (N+1 en tres formas), 13 (una
  transferencia con cada estrategia), 16 (`REQUIRED` frente a `REQUIRES_NEW` y rollback-only), 20 (revisión del
  `OrderService`).
- `solid`: 02 (SRP: razones para cambiar), 06 (DIP sin framework), 09 (el cuadrado y el rectángulo), 12 (revisión SOLID
  de un `OrderService`), 16 (seams en código legado), 20 (code smells en vivo).
- `gof`: 01 (Singleton de cuatro formas), 05 (Strategy con lambdas), 08 (Observer sin fugas), 12 (State con sealed),
  16 (cuándo no usar un patrón), 20 (los nueve patrones en una página).

No hace falta hacer el curso entero: [`docs/Rutas.md`](docs/Rutas.md) propone 10 recorridos según el objetivo
(corta para entrevista, lenguaje moderno, concurrencia, JVM y diagnóstico, backend sin framework, build, diseño,
legacy, entrevista y completa), con qué hacer en cada lección.

## JDK viejas y radar

Las JDK 8, 11 y 17 corren **en nativo con SDKMAN**, sin contenedores (decisión 20): el núcleo compila con
`release 21`, `23-legacy-jdks` usa `--release 8/11/17` y toolchains, y `22-cli-labs` elige la JDK con `JAVA_HOME`.
Guía completa en [`docs/LegacyJdks.md`](docs/LegacyJdks.md).

```bash
sdk env install                                                     # JDK 21 en la raíz (y JDK 25 dentro de 26-java25/)
JAVA_HOME=~/.sdkman/candidates/java/25.0.4-tem ./mvnw -f 26-java25/pom.xml verify   # solo el radar 22–25
ls ~/.sdkman/candidates/java/                                       # las JDK instaladas: 8, 11, 17, 21 y 25
```

`26-java25` es el **radar**: proyectos aparte con `release 25` y `--enable-preview`; el agregador raíz lo incluye
solo con el profile `java25`, que se activa al correr Maven con JDK 25. Las lecciones del núcleo remiten allí con ➡️.

## Estructura

```text
java-champion-review/
├── README.md, CHECKLIST.md, CLAUDE.md
├── pom.xml                     # agregador sin herencia: solo <modules>; profile java25 para 26-java25
├── mvnw, .mvn/                 # Maven Wrapper (Maven 3.10.0)
├── .sdkmanrc                   # JDK 21 (Zulu) para `sdk env`
├── docs/
│   ├── Temario.md              # temario por lección (79 entradas y la trazabilidad)
│   ├── Decisions.md            # decisiones del curso con su fecha
│   ├── Rutas.md                # rutas de estudio por objetivo
│   ├── Versions.md             # versiones fijadas y cómo actualizarlas
│   ├── LegacyJdks.md           # Java 6 → 25 y cómo correr las JDK viejas
│   ├── EffectiveJava.md        # los 90 ítems de Effective Java
│   └── lessons/                # guías de estudio: README (reglas e índice), _template.md, <sección>/NN-<lección>.md
├── tutorials/                  # 01-jshell … 06-climisc: README, Exercises.md y check.sh cada uno
├── scripts/                    # check-guide-links.sh: comprueba los enlaces externos de las guías
├── 01-unit-testing/ … 25-interview/   # una sección por directorio, cada una con su pom.xml (o Gradle, Ant, Docker)
│   └── src/
│       ├── main/java/dev/raul/oskar/learning/java/<lección>/Main.java, *.java, Exercises.md
│       ├── main/java/…/<lección>/practice/   # tus soluciones (ExNN<Name>.java)
│       └── test/java/…/<lección>/<Lección>Test.java y practice/
├── 19-gradle/                  # fuera del agregador: mirror/ (DSL de Kotlin), groovy/, extensions/
├── 20-ant/                     # fuera del agregador: build.xml
├── 24-ci/                      # Jenkins en Docker
└── 26-java25/                  # radar 22–25: release 25 con preview, .sdkmanrc propio
```

La arquitectura completa (niveles de build, multi-módulo, qué va fuera del agregador) está en el
[temario](docs/Temario.md#arquitectura).

## Trampas encontradas al armarlo

- **Los comentarios XML no pueden contener `--`**: nunca escribir flags como `--enable-preview` dentro de `<!-- -->`
  en un `pom.xml`.
- **`.gitignore` ignora los archivos `core`** (volcados de memoria) pero vuelve a incluir los directorios con
  `!core/`, porque `05-metaprogramming/core/` es un módulo.
- **`exec:java` corre dentro de la JVM de Maven**: las lecciones de `26-java25` que usan preview necesitan
  `--enable-preview` en `MAVEN_OPTS` o una run configuration de IntelliJ (`.run/`).
- **IntelliJ importa `26-java25/pom.xml` como proyecto Maven aparte**; sus módulos necesitan JDK 25 como SDK,
  elegido a mano en *Project Structure → Modules*. Las configuraciones de `.run/` ya corren con la JDK 25 de SDKMAN, pero
  el IDE no compila esos módulos sin ese paso.
- **`release 21` genera bytecode 65 aunque Maven corra con JDK 25**; `26-java25` genera bytecode 69.

## Convenciones

- **Código en inglés, comentarios en español.** Identificadores, paquetes, directorios y módulos en inglés;
  comentarios, Javadoc, tutoriales, ejercicios y documentos en español.
- Paquete raíz: `dev.raul.oskar.learning.java`; cada lección es un subpaquete (`…java.strings`, `…java.locks`).
- Cada proyecto Maven es autocontenido (sin parent común); el `pom.xml` raíz solo agrega. Las versiones se repiten a
  propósito y se mantienen en sincronía con [`docs/Versions.md`](docs/Versions.md).
- Cada lección tiene un `Main.java` (recorrido corto) y la lógica en clases aparte, probada en `<Lección>Test.java`;
  las pruebas de integración terminan en `IT`.
- Ejercicios: solución en `<lesson>/practice/ExNN<Name>.java` y prueba en el espejo de `src/test`. Los stubs lanzan
  `UnsupportedOperationException("ejercicio NN")`.
- Semáforo de ejercicios: 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · ⚡ Saiyajin · 🐉 jefe final · 🎤 pregunta
  de entrevista · 🎯 prioritario.
- Al terminar algo se actualizan juntos: este README, [`CHECKLIST.md`](CHECKLIST.md) (estado y bitácora), la entrada
  y la trazabilidad del temario, la guía de la lección en [`docs/lessons/`](docs/lessons/README.md), las marcas de
  [`docs/Rutas.md`](docs/Rutas.md) y, si cambia una versión, `docs/Versions.md`.

## Agregar una lección

1. En la sección que corresponda, crear `src/main/java/dev/raul/oskar/learning/java/<tema>/Main.java` (casi todas
   ya lo tienen, con su `MainTest` de humo, desde la fase A).
2. Poner la lógica en clases aparte (no en `main`) para poder probarla.
3. Crear `src/test/java/dev/raul/oskar/learning/java/<tema>/<Tema>Test.java` con JUnit 6 y AssertJ.
4. Escribir `<tema>/Exercises.md`: 25–40 ejercicios con semáforo, firma sugerida y casos mínimos, 🎤 en las preguntas
   de entrevista, 🎯 en la ruta prioritaria, `EJ-NN` de Effective Java y su ⚡ al final.
5. Correr con `./mvnw -f <sección>/pom.xml exec:java -Dlesson=<tema>` y `./mvnw -f <sección>/pom.xml test -Dtest='<Tema>Test'`.
6. Escribir su guía en `docs/lessons/<sección>/NN-<tema>.md` a partir de
   [`_template.md`](docs/lessons/_template.md) y agregarla al [índice de guías](docs/lessons/README.md).
7. Agregar su fila a la [tabla de lecciones](#lecciones) y actualizar el índice de secciones, la entrada del temario
   (estado) y su trazabilidad, `CHECKLIST.md` y las marcas **(Bn)** de `docs/Rutas.md`.
