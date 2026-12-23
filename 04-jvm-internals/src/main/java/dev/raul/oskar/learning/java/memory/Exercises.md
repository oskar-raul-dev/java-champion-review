# Ejercicios: memoria y tamaño de los objetos

<!-- toc -->
## Índice

- [Ejercicios: memoria y tamaño de los objetos](#ejercicios-memoria-y-tamaño-de-los-objetos)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `memory` · **Guía:** [`docs/lessons/04-jvm-internals/03-memory.md`](../../../../../../../../../../docs/lessons/04-jvm-internals/03-memory.md) ·
> **Dónde se resuelven:** `memory/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../memory/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 04-jvm-internals/pom.xml test -Dtest='**/memory/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎯 = prioritario** (ruta corta) · **🎤** = pregunta
> típica de entrevista · **⚡** = miniproyecto que cierra la lección · `[8]`/`[9]`/`[10]` = versión de Java en que
> llegó · `[dep N]`/`[rm N]` = deprecado/removido · `EJ-NN` = ítem de *Effective Java*. Cada ejercicio trae firma
> sugerida y los casos que su prueba debe cubrir como mínimo. Los tamaños se miden con JOL (ya está en el `pom.xml`) y
> se dan para una JVM de 64 bits con compressed oops; anota la JDK con la que mides. Lo que provoca un
> `OutOfMemoryError` corre en una **JVM hija** (como `HeapHog`), nunca en la de las pruebas. Las mediciones lentas se
> marcan `@Tag("slow")`. Compact Object Headers [25] va en `26-java25` · `jvm25`.

**Prioritarios (🎯):** 03, 08, 11, 14, 17, 21. **Entrevista (🎤):** 03, 08, 11, 14, 17, 21, 24.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 Cuánto pesa un objeto.** Mide con JOL el tamaño superficial de cinco clases tuyas: vacía, con un
`boolean`, con un `int` y un `long`, con tres referencias y con un `byte[]` de 10 elementos (superficial y profundo).
- Firma: `static Map<String, Long> sizes()`
- Casos: la vacía pesa 16; el `boolean` cabe en el hueco del header (16); la de `int` + `long` pesa 24; el arreglo de
  10 bytes pesa 16 + 10 redondeado a 8 (32). En un comentario: header (mark word + klass pointer) y alineación a 8.

**02 🟢 Las áreas de la JVM.** Lista los pools de memoria con `ManagementFactory.getMemoryPoolMXBeans()` y
clasifícalos en heap y no heap.
- Firma: `static Map<MemoryType, List<String>> poolsByType()`
- Casos: `Metaspace` y los tres segmentos del code cache están en no heap; los nombres del heap dependen del GC
  (corre con `-XX:+UseSerialGC` en una JVM hija y compara con G1). En un comentario: dónde viven los stacks de los
  hilos y la memoria directa, que no son pools.

**03 🟢 🎯 🎤 Adiós PermGen.** Demuestra que en 21 no existe PermGen: corre una JVM hija con `-XX:MaxPermSize=64m`
y otra con `-XX:MaxMetaspaceSize=16m` que carga clases generadas hasta fallar.
- Firma: `static String run(List<String> flags, String mainClass)`
- Casos: el flag de PermGen da "Unrecognized VM option" en 17+ (en 8 solo avisa: pruébalo con la JDK 8 de SDKMAN);
  la otra termina en `OutOfMemoryError: Metaspace`. En un comentario: por qué se movió a memoria nativa en [8].

**04 🟢 Boxing en una colección.** Compara la memoria de `List<Integer>` con un millón de elementos y la de un
`int[]` del mismo tamaño (`GraphLayout.totalSize`).
- Firma: `static long[] compare(int n)`
- Casos: la lista pesa unas 4–5 veces más que el arreglo; con valores en [-128, 127] la lista pesa menos (caché de
  `Integer`). En un comentario: cuánto pesa cada `Integer` y cada slot del `Object[]`.

**05 🟢 Referencia débil.** Un `WeakReference` a un objeto sin más referencias se limpia tras un GC; mientras hay
una referencia fuerte, no.
- Firma: `static boolean clearedAfterGc(Reference<?> ref, int attempts)`
- Casos: se limpia al soltar la fuerte; no se limpia mientras la variable sigue viva (usa
  `Reference.reachabilityFence`). En un comentario: por qué `System.gc()` es solo una sugerencia y por qué la prueba
  reintenta.

**06 🟢 Clear Static Cache.** El mapa estático de `Leaks.StaticCache` crece con cada pedido. Escribe una versión con
tamaño máximo que expulse al más viejo (`LinkedHashMap` con `removeEldestEntry`).
- Firma: `final class BoundedCache<K, V> { BoundedCache(int max); V put(K k, V v); int size(); }`
- Casos: tras un millón de `put` el tamaño es `max`; el último insertado sigue; el primero ya no.

**07 🟢 Memoria en vuelo.** Calcula con la ley de Little la memoria en vuelo de un servicio y decide si un `-Xmx`
alcanza.
- Firma: `static long inFlightBytes(double rps, double secondsPerRequest, long bytesPerRequest)`
- Casos: 1,000 rps × 0.2 s × 2 MB = 400 MB; si la latencia se triplica (una base lenta), el heap necesario se
  triplica sin que haya fuga. En un comentario: por qué esto no es una fuga.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 🎯 🎤 Compressed oops.** Mide el mismo objeto (dos referencias y un `long`) en tres JVM hijas: por defecto,
con `-XX:-UseCompressedOops` y con `-Xmx40g` (si la máquina lo permite, sin tocarlo).
- Firma: `static long sizeWith(List<String> flags)`
- Casos: 24 bytes por defecto, 32 sin compressed oops; con más de 32 GB de heap se desactivan solos. En un
  comentario: por qué un heap de 33 GB puede tener menos espacio útil que uno de 31.

**09 🟡 Reordenamiento de campos.** Declara una clase con `byte, long, byte, int, byte` en ese orden y muestra con
`ClassLayout.parseClass(...).toPrintable()` que la JVM los reordena.
- Firma: `static String layout(Class<?> type)`
- Casos: los `long` van primero y los `byte` rellenan huecos; el tamaño es menor que la suma con padding en orden de
  declaración. En un comentario: la herencia (los campos del padre van antes).

**10 🟡 Record frente a clase.** Compara el tamaño de un `record Money(long cents, String currency)` con una clase
equivalente y con un `long` que codifica centavos y moneda.
- Firma: `static Map<String, Long> deepSizes(int n)`
- Casos: record y clase pesan igual (24 superficial); con un millón, el arreglo de `long` pesa una fracción. En un
  comentario: qué promete Valhalla y por qué todavía no está en 21.

**11 🟡 🎯 🎤 Tres fugas clásicas.** Reproduce en pruebas tres fugas del catálogo: mapa estático, listener sin
desuscribir y `ThreadLocal` en un pool que nunca se limpia.
- Firma: `final class LeakLab { static int leakyStatic(int n); static boolean screenSurvives(); static long threadLocalBytes(ExecutorService pool, int tasks); }`
- Casos: cada fuga se ve con una `WeakReference` que no se limpia tras el GC; cada arreglo (quitar, `remove()` en
  `finally`, acotar) hace que se limpie. En un comentario: qué raíz (GC root) retiene a cada una.

**12 🟡 Llave mutable.** Un `HashSet` de objetos cuyo `hashCode` cambia después de insertarlos: crece sin fin y
`remove` no encuentra nada.
- Firma: `static int leakedAfter(int rounds)`
- Casos: tras mutar y reinsertar 1,000 veces, el set tiene 1,000 elementos; con una llave inmutable (record), 1. En un
  comentario: `EJ-17`.

**13 🟡 Soft frente a Weak.** Una caché con `SoftReference` sobrevive a un GC normal y se limpia cuando falta
memoria; con `WeakReference` se limpia en el primer GC.
- Firma: `static String survivor(String kind, int mbToAllocate)`
- Casos: en una JVM hija con `-Xmx64m`, la soft sobrevive a `System.gc()` y se limpia al asignar 100 MB; la weak
  muere en el primer GC. En un comentario: por qué las cachés soft son mala idea en un servidor
  (`-XX:SoftRefLRUPolicyMSPerMB`).

**14 🟡 🎯 🎤 `Cleaner` frente a `finalize`.** Un recurso (un archivo temporal) que se libera en `close()` y, si
alguien lo olvida, por un `Cleaner` como red de seguridad.
- Firma: `final class TempFile implements AutoCloseable { static TempFile create(); Path path(); }`
- Casos: `close()` borra el archivo una sola vez (dos `close` no fallan); sin `close`, el archivo se borra tras un GC
  (con espera acotada); la acción de limpieza no captura `this` (prueba que el objeto se recoge). En un comentario:
  por qué `finalize` [dep 9] es lento, peligroso (resurrección) y va a desaparecer, y `EJ-8`.

**15 🟡 Phantom y la cola.** Registra cien objetos con `PhantomReference` y una `ReferenceQueue`; suéltalos y cuenta
cuántos llegan a la cola.
- Firma: `static int enqueued(int n, Duration wait)`
- Casos: los cien llegan; `get()` siempre devuelve `null`; con uno todavía alcanzable llegan 99.

**16 🟡 Presión de asignación.** Mide con `ThreadMXBean.getThreadAllocatedBytes` (de `com.sun.management`) cuánto
asignan cuatro pares de variantes: `orElse` frente a `orElseGet`, `Pattern.compile` en el bucle frente a una
constante, concatenar en un log desactivado frente a `{}` y `Long` frente a `long` en una suma.
- Firma: `static Map<String, Long> allocatedBytes(int iterations)`
- Casos: en cada par, la segunda variante asigna mucho menos (márgenes amplios). En un comentario: por qué la
  presión de asignación cuesta aunque no haya fuga.

**17 🟡 🎯 🎤 Carga o fuga.** Un servicio simulado cuya memoria sube. Distingue con datos si es carga o fuga: mide
la vieja después de un GC completo en tres momentos.
- Firma: `static Diagnosis diagnose(Supplier<Object> workload, int rounds)` con
  `enum Diagnosis { LOAD, LEAK }`
- Casos: un workload que retiene en un mapa estático da `LEAK` (la vieja tras GC sube en cada ronda); uno que solo
  asigna mucho da `LOAD` (baja tras el GC). En un comentario: los dos heap dumps y qué comparas entre ellos.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**18 🟠 Los siete OOM.** Provoca en JVMs hijas cada `OutOfMemoryError` que puedas: Java heap space, GC overhead
limit exceeded, Metaspace, Direct buffer memory, unable to create native thread (con un límite bajo), Requested array
size exceeds VM limit y Compressed class space.
- Firma: `static String provoke(OomKind kind)` con un `enum OomKind`
- Casos: el mensaje de cada uno contiene su área; los que no logres provocar en tu sistema van como `@Disabled` con
  la razón. En un comentario: el flag que sube el límite de cada área.

**19 🟠 Escape analysis.** Mide la asignación de un método que crea un `Point` temporal en un bucle caliente, con y
sin `-XX:-DoEscapeAnalysis` (JVM hija).
- Firma: `static long allocatedBytes(boolean escapeAnalysis, int iterations)`
- Casos: con escape analysis la asignación es casi cero tras calentar; sin él, proporcional a las iteraciones; si el
  `Point` escapa (se guarda en un campo), se asigna siempre. En un comentario: scalar replacement y por qué no lo ves
  en el primer millón de iteraciones.

**20 🟠 Native Memory Tracking.** Corre una JVM hija con `-XX:NativeMemoryTracking=summary` y lee su resumen con
`jcmd <pid> VM.native_memory summary`.
- Firma: `static Map<String, Long> committedKb(long pid)`
- Casos: aparecen Java Heap, Class, Thread, Code y GC; crear 500 hilos sube Thread; asignar 64 MB de buffers directos
  sube Other (o NIO, según la JDK). En un comentario: por qué el RSS del proceso es mayor que `-Xmx`.

**21 🟠 🎯 🎤 La JVM en un contenedor.** Explica y demuestra la ergonomía: con `-XX:ActiveProcessorCount=1` y
`-Xmx` sin fijar en una JVM limitada a 1 GB (con `docker run --memory=1g` o los flags `-XX:MaxRAM`), qué GC y qué
heap elige; luego con `-XX:MaxRAMPercentage=75`.
- Firma: `static Ergonomics ergonomics(List<String> flags)` con `record Ergonomics(String gc, long maxHeapBytes)`
- Casos: con 1 CPU y menos de ~1.8 GB elige Serial; el heap por defecto es 25 % de la RAM; con 75 % sube; un proceso
  que asigna más de la RAM del contenedor muere con exit 137 (OOMKilled), no con un `OutOfMemoryError`. En un
  comentario: `UseContainerSupport` desde 8u191 y cgroups v2 desde 11.0.16.

**22 🟠 Stream infinito.** Un consumidor de eventos que guarda estadísticas por cliente en un `HashMap` que nunca
expulsa. Arréglalo de dos formas: ring buffer de los últimos N y conteo aproximado de tamaño fijo (Count-Min Sketch).
- Firma: `interface Stats { void record(String customerId); long estimate(String customerId); long bytes(); }`
- Casos: con 10 millones de clientes distintos, el mapa crece lineal y las dos alternativas se quedan en un tamaño
  fijo (`GraphLayout`); el sketch nunca subestima.

**23 🟠 Fuga de classloader.** Carga una clase con un `URLClassLoader` propio, guarda una instancia en un
`ThreadLocal` de un hilo que vive para siempre y suelta el loader: la clase y su loader no se descargan.
- Firma: `static boolean loaderCollected(boolean cleanThreadLocal)`
- Casos: sin limpiar, la `WeakReference` al loader no se limpia; al limpiar el `ThreadLocal`, sí. En un comentario: por
  qué los redeploys de un servidor de aplicaciones acababan en `OutOfMemoryError: Metaspace`.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**24 🔴 🎤 De 8 a 21, ¿qué cambió en memoria?** Escribe la respuesta modelo de nueve pasos y demuestra tres de ellos
con pruebas que corren JVMs hijas de la JDK 8 y la 21 (SDKMAN).
- Firma: `NOTAS.md` y `Ex24EightToTwentyOneTest`
- Casos: PermGen frente a Metaspace; G1 por defecto [9]; code cache segmentado [9]; strings compactos [9] (mide un
  `String` latino en las dos); contenedores; uncommit de G1 [12]; `finalize` [dep 9]; NMT y `System.trim_native_heap`;
  CDS. Las pruebas que dependen de la JDK 8 se saltan con `assumeTrue` si no está instalada.

**25 🔴 Tamaño retenido a mano.** Calcula el tamaño retenido de un objeto: lo que se liberaría si desapareciera (no el
tamaño profundo, que cuenta lo compartido).
- Firma: `static long retainedSize(Object root, Set<Object> otherRoots)`
- Casos: un objeto cuyos hijos nadie más ve retiene su tamaño profundo; si otra raíz comparte un hijo, ese hijo no
  cuenta; un ciclo no cuelga el recorrido. En un comentario: el árbol de dominadores que usa Eclipse MAT.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Detector de fugas: un parser HPROF propio.** Un programa que lee un heap dump (`jcmd <pid> GC.heap_dump` o
`HotSpotDiagnosticMXBean.dumpHeap`) y reporta los sospechosos de fuga, sin Eclipse MAT ni librerías.
- Firma: `final class LeakDetector { static HeapSummary read(Path hprof); static List<Suspect> compare(HeapSummary before, HeapSummary after); }`
- Requisitos: parsea el formato HPROF binario (header, registros `STRING`, `LOAD CLASS` y los subregistros de
  `HEAP DUMP SEGMENT`: `CLASS DUMP`, `INSTANCE DUMP`, `OBJECT ARRAY DUMP`, `PRIMITIVE ARRAY DUMP` y las raíces);
  agrupa instancias y bytes por clase; compara dos dumps y ordena las clases por crecimiento; para el primer
  sospechoso, muestra la cadena de referencias hasta una raíz (BFS inverso). Lee un dump de 500 MB sin cargarlo todo
  en el heap (`FileChannel` + lectura en streaming, índices en arreglos primitivos).
- **Se verifica con:** una app víctima con una de las fugas de `Leaks` que corre en una JVM hija, dos dumps con un
  minuto de diferencia y la prueba de que la clase que crece y su raíz (el campo estático `CACHE`) aparecen primero;
  una app sin fuga no reporta nada por encima del umbral. Compara tu salida con la de Eclipse MAT o
  `jhsdb` en `NOTAS.md`.

[↑ Volver al índice](#índice)
