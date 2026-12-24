# Ejercicios: JIT y optimizaciones en caliente

<!-- toc -->
## Índice

- [Ejercicios: JIT y optimizaciones en caliente](#ejercicios-jit-y-optimizaciones-en-caliente)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `jit` · **Guía:** [`docs/lessons/04-jvm-internals/05-jit.md`](../../../../../../../../../../docs/lessons/04-jvm-internals/05-jit.md) ·
> **Dónde se resuelven:** `jit/practice/ExNN<Nombre>.java` (cargas nuevas, como un modo de `JitLab`) y su prueba en
> `src/test/java/.../jit/practice/ExNN<Nombre>Test.java` con el helper `JitTest.run` · **Correr:**
> `./mvnw -f 04-jvm-internals/pom.xml test -Dtest='**/jit/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Esta lección no es de la ruta corta: no tiene 🎯. Los ejercicios con JMH fijan
> su versión en `docs/Versions.md` (y el procesador de anotaciones, en un módulo o perfil aparte). Las banderas de
> diagnóstico necesitan `-XX:+UnlockDiagnosticVMOptions`; JITWatch lee los logs de `-XX:+LogCompilation`.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué es la compilación escalonada?** Explica los niveles 0 a 4 con la salida de `aHotMethodGoesFromC1ToC2` y por qué
existe C1 si C2 genera mejor código.
- En `NOTAS.md`: la respuesta de entrevista con las líneas de `PrintCompilation` de `square`.

**02 🟢 Lee `PrintCompilation`.** Anota cada columna de una línea (tiempo, id, marcas `%`, `s`, `!`, `n`, nivel, método, tamaño) con
ejemplos de `JitLab`.
- Casos: un método `synchronized` muestra `s`; uno con manejador de excepciones, `!`.

**03 🟢 Umbrales.** Cambia `-XX:Tier3InvocationThreshold` y `-XX:Tier4InvocationThreshold` y mide cuándo se compila `square`.
- Casos: con umbrales bajos, la compilación aparece antes (el tiempo de la línea baja).

**04 🟢 `-Xint` y `-Xcomp`.** Mide el tiempo de `hot` en intérprete puro, con JIT y con todo compilado de entrada.
- En `NOTAS.md`: los tres tiempos y por qué `-Xcomp` no es lo más rápido.

**05 🟢 🎤 ¿Por qué un microbenchmark hecho a mano miente?** Escribe un benchmark con `System.nanoTime()` que caiga en eliminación de
código muerto y otro sin calentamiento.
- Casos: el primero "mide" tiempos imposibles; el segundo, el intérprete. En `NOTAS.md`: la respuesta y cómo lo evita JMH.

**06 🟢 OSR a fondo.** Muestra que el código OSR se descarta cuando el método se llama de nuevo y se compila "normal".
- Casos: el log muestra la versión `%` y luego la versión sin `%` del mismo método.

**07 🟢 Inlining en cadena.** Tres métodos chicos que se llaman en cadena (`a → b → c`) y cómo los inlinea C2 todos en el bucle.
- Casos: `PrintInlining` muestra la cadena indentada.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Bimórfico y megamórfico.** Llama a `areaOf` con dos tipos y luego con tres, y compara `PrintInlining` y el tiempo.
- Casos: con dos tipos se inlinean ambos; con tres, la llamada queda virtual (anota el mensaje de tu JDK).

**09 🟡 🎤 ¿Qué es la desoptimización?** Explica `aFailedBetLeadsToDeoptimization` con `-Xlog:deoptimization=debug` y las razones
(`class_check`, `unstable_if`).
- En `NOTAS.md`: la respuesta con el log de la razón.

**10 🟡 Escape analysis y lambdas.** Muestra que una lambda que no escapa no asigna memoria (bytes por iteración en 0) y una que
se guarda en un campo, sí.
- Casos: dos modos nuevos de `JitLab` con sus bytes por iteración.

**11 🟡 Eliminación de bounds checks.** Un bucle sobre un arreglo que C2 compila sin revisar límites, y uno con índices que no
puede probar.
- En `NOTAS.md`: el ensamblador (`-XX:+PrintAssembly` con hsdis, si lo tienes) o la diferencia medida.

**12 🟡 JMH: tu primer benchmark.** `square` contra `Math.multiplyExact` con JMH, con `Blackhole` y sin él.
- En `NOTAS.md`: los resultados y por qué cambia el de sin `Blackhole`.

**13 🟡 🎤 *Profile pollution*.** Un método genérico llamado con muchos tipos en una parte del programa que se vuelve lento en otra
donde solo usa uno.
- Casos: el mismo método es más rápido si se separan los sitios de llamada. En `NOTAS.md`: la respuesta.

**14 🟡 `-prof gc` en JMH.** Mide `gc.alloc.rate.norm` de `distance` con y sin escape analysis.
- En `NOTAS.md`: 0 frente a 32 bytes por operación, como en `escapeAnalysisRemovesTemporaryObjects`.

**15 🟡 Code cache.** Llena la code cache con `-XX:ReservedCodeCacheSize` pequeño y mira el aviso y la compilación detenida.
- Casos: el log dice "CodeCache is full. Compiler has been disabled".

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 JITWatch.** Genera `-XX:+LogCompilation` de `deopt` y analízalo con JITWatch.
- En `NOTAS.md`: lo que muestra JITWatch del inlining y la desoptimización.

**17 🟠 🎤 Loop unrolling y vectorización.** Un bucle que C2 desenrolla y vectoriza (SuperWord) y uno que no puede.
- En `NOTAS.md`: la diferencia medida con JMH y por qué uno se vectoriza.

**18 🟠 Graal como JIT.** Corre `JitLab` con GraalVM (o con el JIT de Graal en el JDK, si está disponible) y compara inlining y
escape analysis.
- En `NOTAS.md`: las diferencias (Graal hace escape analysis parcial).

**19 🟠 `@OperationsPerInvocation` y estados.** Un benchmark JMH con `@State`, `@Setup` y operaciones por invocación sobre las
colecciones de la lección `collections`.
- En `NOTAS.md`: los resultados y los errores de método que evitaste.

**20 🟠 Compilación de métodos grandes.** Un método de más de 8,000 bytes de bytecode que nunca se compila (`DontCompileHugeMethods`).
- Casos: `PrintCompilation` no lo muestra; con `-XX:-DontCompileHugeMethods`, sí.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 ¿Por qué Java puede ser tan rápido como C++?** Explica optimizaciones guiadas por perfil, desoptimización e inlining
especulativo, con evidencia de la lección.
- En `NOTAS.md`: la respuesta y sus límites (calentamiento, memoria).

**22 🔴 Native image.** Compila `JitLab` con GraalVM Native Image y compara arranque, memoria y rendimiento sostenido.
- En `NOTAS.md`: la tabla y por qué la AOT pierde con las optimizaciones especulativas.

**23 🔴 Un caso real de desoptimización en bucle.** Provoca una tormenta de desoptimizaciones (compilar, desoptimizar, recompilar) y
encuéntrala con JFR (`jdk.Deoptimization`).
- En `NOTAS.md`: el evento de JFR y el arreglo.

**24 🔴 Benchmark de ida y vuelta.** Un benchmark JMH de `String` frente a `StringBuilder` en bucle (lección `strings`), con su
análisis de asignaciones e inlining.
- En `NOTAS.md`: resultados y explicación con `PrintInlining`.

**25 🔴 Leyden y la caché AOT.** Compara el calentamiento con y sin la caché AOT de JDK 25 (`jvm25`).
- En `NOTAS.md`: tiempos hasta el rendimiento máximo.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Laboratorio JMH de la JIT.** Inlining, megamorfismo, escape analysis y eliminación de bounds checks, cada uno con un
benchmark, el log de `PrintCompilation`/`PrintInlining` que lo explica y la flag que lo desactiva.
- Requisitos: cuatro benchmarks JMH (fija la versión) con su contraparte "rota" por una bandera
  (`-XX:-Inline`, tres tipos en el sitio de llamada, `-XX:-DoEscapeAnalysis`, `-XX:-RangeCheckElimination` u otra), el
  log que lo explica y `-prof gc` donde aplique.
- **Se verifica con:** un reporte en `NOTAS.md` con la tabla de JMH de cada par, el fragmento de log que explica la
  diferencia y la bandera usada; y pruebas que corren las variantes en JVMs hijas y comprueban los logs.

[↑ Volver al índice](#índice)
