# Rutas de estudio

Recorridos por el curso según el objetivo: qué lecciones hacer, en qué orden y qué ejercicios de cada una. No hace
falta hacer el curso entero: elige una ruta y, cuando la termines, sigue por la que la continúa.

- El contenido de cada lección está en [`Temario.md`](Temario.md); las lecciones con código tendrán su guía en
  [`lessons/`](lessons/README.md). Qué existe hoy y en qué fase llega lo demás: [`CHECKLIST.md`](../CHECKLIST.md#fase-b).
- Las lecciones marcadas **(Bn)** todavía no existen: llegan en esa fase. Las que no llevan marca ya están listas.
  La producción fue primero por la ruta corta (decisión 22): la **ruta 1** quedó completa el 23 de diciembre de 2026.
  Después se producen las demás de la más corta a la más larga (decisión 23): 9, 3, 2, 8, 7, 5, 6, 4, 11 y 10.
- La **ruta corta** son las 17 lecciones 🎯 (decisión 10 de [`Decisions.md`](Decisions.md)), sacadas de las
  [preguntas tipo entrevista](Temario.md#preguntas-tipo-entrevista); cada una marca de 0 a 6 ejercicios 🎯 al
  escribirse su `Exercises.md`.

**Salto rápido:** [Cómo leer una ruta](#cómo-leer-una-ruta) · [Mapa](#mapa) · [1 · Corta](#1--corta) ·
[2 · Lenguaje](#2--lenguaje-moderno) · [3 · Concurrencia](#3--concurrencia-a-fondo) ·
[4 · JVM](#4--jvm-y-diagnóstico) · [5 · Backend](#5--backend-sin-framework) ·
[6 · Build](#6--build-empaquetado-y-herramientas) · [7 · Diseño](#7--diseño-pruebas-y-calidad) ·
[8 · Legacy](#8--legacy-y-migraciones) · [9 · Entrevista](#9--entrevista) · [10 · Completa](#10--completa) ·
[11 · El JDK a fondo](#11--el-jdk-a-fondo)

## Cómo leer una ruta

En cada paso se dice qué hacer en la lección con estas medidas, de menos a más:

| Medida | Qué incluye | Cuánto es, en una lección de 25 a 40 + ⚡ |
|---|---|---|
| **🎯** | Solo los ejercicios prioritarios (la ruta corta) | De 0 a 6 |
| **Lectura** | La guía de la lección y su `Main.java`, sin ejercicios | — |
| **Núcleo** | Los 🟢 y 🟡, más todos los 🎤 | Unos dos tercios: de 17 a 28 |
| **Núcleo + ⚡** | Lo anterior y el miniproyecto que la cierra | De 18 a 29 |
| **Todo** | Todos los ejercicios y el ⚡ | De 26 a 41 |

Las lecciones de un paso se hacen en el orden en que aparecen. En los tutoriales, "todo" son sus ejercicios y su
`check.sh` en verde. Un paso puede acotar su medida cuando ninguna de la tabla encaja: "opcional", "solo 🎤",
"🟠 y ⚡" o "hasta" un punto concreto del tutorial.

La fase en que se completa cada ruta está en [`CHECKLIST.md`](../CHECKLIST.md#rutas-y-fases): la 2 en B3; la 1, 5 y
7 en B9; la 6, 8 y 9 en B11; y la 3, 4 y 10 en B12.
La 11 se completa con B7 y B8.

## Mapa

| Ruta | Para quién | Secciones | Hoy |
|---|---|---|---|
| [1 · Corta](#1--corta) | Quien tiene una entrevista senior en pocos días | `tutorials`, `02`, `03`, `04`, `12`, `15` | ✅ 18 de 18 |
| [2 · Lenguaje moderno](#2--lenguaje-moderno) | La base de todas las demás: de Java 8 a 21 | `tutorials`, `01`, `02` | ✅ |
| [3 · Concurrencia a fondo](#3--concurrencia-a-fondo) | Quien escribe código concurrente | `02`, `03`, `09`, `26` | ✅ |
| [4 · JVM y diagnóstico](#4--jvm-y-diagnóstico) | Rendimiento, memoria, GC e incidentes en producción | `tutorials`, `04`, `05`, `22`, `26` | ✅ |
| [5 · Backend sin framework](#5--backend-sin-framework) | Entender lo que Spring hace por debajo | `03`, `05`, `11`, `12`, `13`, `15` | ✅ |
| [6 · Build, empaquetado y herramientas](#6--build-empaquetado-y-herramientas) | Quien mantiene builds y pipelines | `tutorials`, `06`, `07`, `17`–`21`, `24` | ✅ |
| [7 · Diseño, pruebas y calidad](#7--diseño-pruebas-y-calidad) | Revisiones de código y diseño | `15`, `16`, `17`, Effective Java | ✅ |
| [8 · Legacy y migraciones](#8--legacy-y-migraciones) | Proyectos en 8 u 11, `javax`, JUnit 4, Ant | `07`, `11`, `16`, `20`, `23` | ✅ |
| [9 · Entrevista](#9--entrevista) | Preparar una entrevista senior completa | Las 🎤 de todo el curso, `25` | ✅ (sus 🎤 crecen con cada lección nueva) |
| [10 · Completa](#10--completa) | Todo el curso | Todas | 🟡 67 de 79 y falta el 🐉 |
| [11 · El JDK a fondo](#11--el-jdk-a-fondo) | Quien quiere las APIs del JDK que casi nadie repasa: criptografía, redes, XML, JMX, imagen, audio y GUI | `08`, `10`, `14` | ⬜️ (B7, B8) |

Las rutas 3 a 8 comparten el [bloque común](#bloque-común-de-lenguaje); la 2 lo contiene entero.

---

## 1 · Corta

Lo que más se pregunta en una entrevista senior de Java, en el menor tiempo: las 17 lecciones 🎯, sacadas de las
[preguntas tipo entrevista](Temario.md#preguntas-tipo-entrevista). Qué cubre cada una en esta ruta está en la línea
**🎯 Prioritaria** de su entrada del temario.

| Paso | Qué | Medida |
|---|---|---|
| 1 | `tutorials/01-jshell` | Hasta abrir el curso en jshell |
| 2 | `strings`, `basics` (dinero, boxing), `oop` (`equals`/`hashCode`), `collections` (`HashMap`), `exceptions`, `functional` | 🎯 y 🎤 |
| 3 | `jmm`, `locks`, `executors`, `loom`, `concurrencyproblems` | 🎯 y 🎤 |
| 4 | `memory`, `gc` y `tutorials/05-clidebug` (el incidente en cinco partes) | 🎯 y 🎤 |
| 5 | `persistence` (`@Transactional`, N+1) | 🎯 y 🎤 |
| 6 | `solid`, `gof` (la revisión del `OrderService`) | 🎯 y 🎤 |

**Al terminar:** respuestas con código detrás para las preguntas de lenguaje, concurrencia, memoria e incidentes que
más salen. **Sigue con:** la [ruta 9](#9--entrevista).

## 2 · Lenguaje moderno

El lenguaje de 8 a 21 a fondo, con su bytecode; es la base de todas las demás rutas.

| Paso | Qué | Medida |
|---|---|---|
| 1 | `tutorials/01-jshell`, `02-clibuild`, `03-decompile` | Todos sus ejercicios |
| 2 | `01-unit-testing`: desde aquí todo se demuestra con pruebas | Todo |
| 3 | `strings`, `basics`, `oop`, `immutability` | Núcleo + ⚡ |
| 4 | `patterns`, `generics`, `exceptions` | Núcleo + ⚡ |
| 5 | `collections`, `functional` | Núcleo + ⚡ |
| 6 | `datetime`, `io`, `serialization` | Núcleo + ⚡ |
| 7 | `26 · language25` y `apis25` (lo que viene después de 21) | Opcional |

**Al terminar:** escribes Java 21 idiomático y sabes qué genera javac para cada construcción. **Sigue con:** la ruta
de tu objetivo (3 a 9).

### Bloque común de lenguaje

Lo mínimo del lenguaje para las rutas 3 a 8, si no hiciste la 2: `01-unit-testing`, `strings`, y `basics`,
`oop`, `patterns`, `generics`, `exceptions`, `collections` y `functional`, en **núcleo** (✅ completo desde el 23 de diciembre de 2026). Por eso la columna
"Hoy" del [mapa](#mapa) de esas rutas empieza en B2.

## 3 · Concurrencia a fondo

El modelo de memoria, las primitivas, los pools, los hilos virtuales y la resiliencia.

| Paso | Qué | Medida |
|---|---|---|
| 1 | [Bloque común](#bloque-común-de-lenguaje), más `immutability` | Núcleo |
| 2 | Las 7 lecciones de `03-concurrency`, en orden | Todo |
| 3 | `09 · sockets` (los seis modelos de servidor) | Núcleo + ⚡ |
| 4 | `26 · concurrency25` (scoped values, structured concurrency) | Núcleo |

**Al terminar:** el ⚡ de `concurrencyproblems` (ascensores) y el de `sockets` (C10K) están a tu alcance.

## 4 · JVM y diagnóstico

La JVM por dentro y la CLI del JDK para mirar una JVM viva y responder a incidentes.

| Paso | Qué | Medida |
|---|---|---|
| 1 | [Bloque común](#bloque-común-de-lenguaje) y `tutorials/03-decompile` | Núcleo |
| 2 | `classloading`, `bytecode`, `memory`, `gc`, `jit` | Núcleo + ⚡ |
| 3 | `tutorials/04-clidiagnostics`, `05-clidebug`, `06-climisc` con las apps víctima de `22-cli-labs` | Todo |
| 4 | `05 · agents` | Núcleo |
| 5 | `26 · jvm25` y `ffm` | Núcleo |

**Al terminar:** las Olimpiadas GC y el Forense JVM; el 🐉 (intérprete de bytecode) queda cerca.

## 5 · Backend sin framework

Lo que Spring y Hibernate hacen por debajo, en Java puro: proxies, anotaciones, servlets, JDBC, transacciones y
logging.

| Paso | Qué | Medida |
|---|---|---|
| 1 | [Bloque común](#bloque-común-de-lenguaje), más `datetime` e `io` | Núcleo |
| 2 | `reflection`, `annotations`, `mapping` | Núcleo + ⚡ de `reflection` / `annotations` (mini DI) |
| 3 | `httpraw`, `servlets` | Núcleo + ⚡ (mini servlet container) |
| 4 | `persistence`, `dataaccess` | Núcleo + ⚡ de `persistence` |
| 5 | `logging` | Núcleo |
| 6 | `03 · resilience` y `15 · architecture` | Núcleo + ⚡ de `architecture` |
| 7 | `05 · annotationprocessing` **(B6)** y `codegen` **(B6)**: generar al compilar lo que el paso 2 hace por reflexión | Opcional |

**Al terminar:** un servicio hexagonal con adaptadores HTTP y JDBC, sin framework, y las respuestas sobre
`@Transactional`, N+1 y proxies.

## 6 · Build, empaquetado y herramientas

Del `javac` a pelo a un pipeline de CI, pasando por JAR, módulos, Maven, Gradle y Ant.

| Paso | Qué | Medida |
|---|---|---|
| 1 | `tutorials/02-clibuild` | Todo |
| 2 | `06 · jar`, `07 · modules` | Núcleo + ⚡ de `jar` |
| 3 | `18 · maven`, `mavenadvanced` | Núcleo + ⚡ |
| 4 | `19 · gradle`, `gradleadvanced`, `20 · ant` | Núcleo |
| 5 | `17 · coverage`, `codequality` y `21 · javadoc` | Núcleo |
| 6 | `24 · jenkins` | Núcleo + ⚡ |

**Al terminar:** el pipeline del repo en Jenkins, con matriz de JDK y quality gate.

## 7 · Diseño, pruebas y calidad

Para revisiones de código y entrevistas de diseño.

| Paso | Qué | Medida |
|---|---|---|
| 1 | [Bloque común](#bloque-común-de-lenguaje) y [`EffectiveJava.md`](EffectiveJava.md) | Núcleo y lectura |
| 2 | `solid`, `gof`, `peaa`, `architecture` | Núcleo + ⚡ de `solid` / `gof` |
| 3 | `junit`, `mockito`, `testingtools`, `pitest` | Núcleo |
| 4 | `coverage`, `codequality` | Núcleo + ⚡ |

**Al terminar:** rescatas una clase dios con pruebas de caracterización y la refactorizas con patrones.

## 8 · Legacy y migraciones

Para proyectos que siguen en 8 u 11, con `javax`, JUnit 4 o builds de Ant.

| Paso | Qué | Medida |
|---|---|---|
| 1 | [Bloque común](#bloque-común-de-lenguaje) y [`LegacyJdks.md`](LegacyJdks.md) | Núcleo y lectura |
| 2 | `07 · modules` (migración 8 → 11 → 17) | Núcleo |
| 3 | `11 · servlets` (`javax` → `jakarta`) | Núcleo |
| 4 | `16 · junit` (de JUnit 3/4 a 6) | Núcleo + ⚡ |
| 5 | `20 · ant` (migrar a Maven y Gradle) | Núcleo + ⚡ |
| 6 | `23 · versions` | Todo |

**Al terminar:** sabes migrar un servicio de Java 8 a 21 paso a paso, con las JDK reales.

## 9 · Entrevista

Las preguntas típicas, el código en vivo y la revisión de PRs.

| Paso | Qué | Medida |
|---|---|---|
| 1 | [Ruta 1](#1--corta) | 🎯 |
| 2 | Los 🎤 de todas las lecciones (cada `Exercises.md` los lista al inicio) | 🎤 |
| 3 | Las [preguntas tipo entrevista](Temario.md#preguntas-tipo-entrevista), una por una, con su lección | Lectura |
| 4 | `03 · concurrencyproblems` (ascensores, fan-out) | 🟠 y ⚡ |
| 5 | `25 · livecoding` | Todo |

**Al terminar:** cinco simulacros cronometrados de 35 minutos y respuestas con código detrás.

## 10 · Completa

Todo el curso, en el orden del plan de fases (que respeta las dependencias entre secciones, no el número de la
sección).

| Paso | Qué | Medida |
|---|---|---|
| 1 | `tutorials/01-jshell`, `02-clibuild`, `03-decompile` | Todo |
| 2 | `01-unit-testing` y las 12 lecciones de `02-language` | Todo |
| 3 | `03-concurrency` | Todo |
| 4 | `04-jvm-internals`, tutoriales `04` a `06` y `22-cli-labs` | Todo |
| 5 | `05-metaprogramming`, `06-packaging`, `07-modules` **(B6)** | Todo |
| 6 | `08-jdk-apis`, `09-sockets`, `10-gui` **(B7)** | Todo |
| 7 | `11-web`, `12-data`, `13-logging`, `14-libraries` **(B8)** | Todo |
| 8 | `15-design`, `16-testing`, `17-quality` | Todo |
| 9 | `18-maven`, `19-gradle`, `20-ant`, `21-docs` | Todo |
| 10 | `23-legacy-jdks`, `24-ci`, `25-interview` | Todo |
| 11 | `26-java25` y el 🐉 **(B12)** | Todo |

**Al terminar:** el curso completo, de 79 entradas, y el 🐉 (intérprete de bytecode).

## 11 · El JDK a fondo

Las APIs del JDK fuera del lenguaje y la concurrencia, las GUI de escritorio y las librerías casi core. Hasta ahora
solo estaban en la ruta completa (decisión 21).

| Paso | Qué | Medida |
|---|---|---|
| 1 | [Bloque común](#bloque-común-de-lenguaje), más `io` | Núcleo |
| 2 | `14 · apache` **(B8)** | Núcleo |
| 3 | `08 · security`, `networking`, `xmltext`, `platform` **(B7)** | Núcleo + ⚡ de `security` |
| 4 | `08 · imaging`, `sound` **(B7)** | Núcleo |
| 5 | `10 · awt`, `swing`, `javafx` **(B7)** | Núcleo + ⚡ de `javafx` (mini VisualVM) |

**Al terminar:** sabes qué trae ya el JDK antes de agregar una dependencia, y qué librería elegir cuando no alcanza.
