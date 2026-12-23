# Ejercicios: recolectores de basura

<!-- toc -->
## Índice

- [Ejercicios: recolectores de basura](#ejercicios-recolectores-de-basura)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `gc` · **Guía:** [`docs/lessons/04-jvm-internals/04-gc.md`](../../../../../../../../../../docs/lessons/04-jvm-internals/04-gc.md) ·
> **Dónde se resuelven:** `gc/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../gc/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 04-jvm-internals/pom.xml test -Dtest='**/gc/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎯 = prioritario** (ruta corta) · **🎤** = pregunta
> típica de entrevista · **⚡** = miniproyecto que cierra la lección · `[8]`/`[9]`/`[11]`/`[15]`/`[21]` = versión de Java
> en que llegó · `[dep N]`/`[rm N]` = deprecado/removido. Cada ejercicio trae firma sugerida y los casos que su prueba
> debe cubrir como mínimo. Todo lo que cambia el GC se decide al arrancar: usa `ChildJvm` para correr cada
> experimento en una JVM hija y `Jdks` para encontrar las JDKs 8, 11, 17, 21 y 25 de SDKMAN (las pruebas que necesitan
> una JDK que no está se saltan con `assumeTrue`). Las clases de la lección se compilan con `release 21`: para correr
> código en la JDK 8 u 11, escríbelo como un `.java` de un solo archivo y córrelo desde el código fuente (`java
> Archivo.java`, desde 11) o compílalo con el `javac` de esa JDK. Las mediciones van con márgenes amplios y
> `@Tag("slow")`. La generación joven de ZGC por defecto (23) y lo que vino después va en `26-java25` · `jvm25`.

**Prioritarios (🎯):** 03, 06, 09, 12, 16, 20. **Entrevista (🎤):** 03, 06, 09, 12, 16, 20, 23.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 ¿Qué recolector tengo?** Imprime el recolector de la JVM actual de tres formas: los `GarbageCollectorMXBean`,
`-Xlog:gc` (la línea `Using …`) y `-XX:+PrintFlagsFinal` (qué `Use…GC` está en `true`).
- Firma: `static GcKind current()`
- Casos: en una máquina de desarrollo con Java 21 da `G1`; en una JVM hija con `-XX:+UseSerialGC` da `SERIAL`; los
  tres métodos coinciden.

**02 🟢 La hipótesis generacional.** Mide qué fracción de los objetos que asigna `GarbageWorkload` sobrevive a una
recolección joven, con `-Xlog:gc+age=trace` o comparando el antes y después de cada pausa joven.
- Firma: `static double survivalRatio(List<GcLog.GcEvent> youngPauses)`
- Casos: menos del 10 % sobrevive; con una ventana retenida diez veces mayor, la fracción sube. En un comentario: por
  qué esto justifica separar el heap en generaciones.

**03 🟢 🎯 🎤 Leer una línea de G1.** Explica cada parte de
`[0.032s][info][gc] GC(13) Pause Young (Concurrent Start) (G1 Evacuation Pause) 63M->63M(64M) 0.176ms` y de
`GC(14) Pause Full (G1 Compaction Pause) 61M->61M(64M) 1.470ms`.
- Firma: `static String diagnose(String line)`
- Casos: la primera es una pausa joven que además arranca un ciclo de marcado concurrente; la segunda es una
  recolección completa que no liberó nada: el heap está lleno de objetos vivos y viene un `OutOfMemoryError` (o
  una fuga). El diagnóstico se basa en `GcLog`.

**04 🟢 Los nombres de los beans.** Una tabla con los nombres de `GarbageCollectorMXBean` para cada recolector de
Java 21, obtenida corriendo JVMs hijas.
- Firma: `static Map<GcKind, List<String>> beanNames()`
- Casos: Serial da `Copy` y `MarkSweepCompact`; G1 da tres beans (con `G1 Concurrent GC`); con ZGC generacional
  (`-XX:+ZGenerational`) los nombres cambian. En un comentario: por qué un dashboard que filtra por
  `PS MarkSweep` deja de mostrar datos al pasar de 8 a 11.

**05 🟢 Epsilon para medir.** Usa Epsilon para medir cuánta memoria asigna una operación sin que el GC interfiera:
corre la operación N veces en una JVM hija con un heap grande y lee el heap usado al final.
- Firma: `static long bytesAllocated(String mainClass, int iterations)`
- Casos: `GarbageWorkload` con 100,000 asignaciones de 1 KB asigna unos 100 MB (márgenes amplios); con más
  asignaciones que heap, la JVM muere con `OutOfMemoryError` aunque casi nada siga vivo.

**06 🟢 🎯 🎤 ¿Qué recolector elijo?** Escribe una función que recomiende un recolector a partir de los requisitos y
justifica cada rama en un comentario.
- Firma: `static GcKind recommend(int feature, long heapBytes, int cpus, Duration maxPause, boolean throughputFirst)`
- Casos: un batch nocturno que prioriza throughput → Parallel; un servicio web con heap de 4 GB → G1; un heap de
  64 GB con pausas de menos de 1 ms → ZGC (generacional en 21); un contenedor de 1 CPU y 512 MB → Serial; Java 8 con
  pausas cortas → G1 (CMS no, explica por qué).

**07 🟢 `jstat` en vivo.** Corre `GarbageWorkload` en una JVM hija y léela con `jstat -gcutil <pid> 100` mientras
trabaja.
- Firma: `static List<Map<String, Double>> sample(long pid, int samples)`
- Casos: las columnas `E` (Eden) suben y bajan en diente de sierra; `YGC` crece; `FGC` sigue en 0. En un comentario:
  `jstat -gccause` y qué dice la columna `LGCC`.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Pausas frente a throughput.** La misma carga con Serial, Parallel, G1, ZGC y Shenandoah: tiempo total,
pausa máxima y suma de pausas.
- Firma: `static Map<GcKind, GcLog.Summary> compare(List<String> heapFlags)`
- Casos: Parallel o Serial tienen el mejor tiempo total con un heap chico; ZGC y Shenandoah tienen la pausa máxima
  más baja; con 256 MB ZGC tiene *allocation stalls* y con 1 GB desaparecen. Los resultados, con la máquina, en un
  comentario.

**09 🟡 🎯 🎤 Flags que rompen el arranque.** Clasifica los flags de un `JAVA_OPTS` de Java 8 contra 11, 17, 21 y 25
con `FlagMigration` y escribe el `JAVA_OPTS` equivalente para 21.
- Firma: `static Map<Integer, Map<String, FlagMigration.Verdict>> matrix(List<String> flags)` y
  `static List<String> migrate(List<String> java8Flags)`
- Casos: `UseConcMarkSweepGC` acepta en 8, avisa en 11 y falla en 17; `PrintGCDateStamps` falla desde 9;
  `MaxPermSize` avisa en 8 y 11 y falla en 17; `migrate` convierte `-XX:+PrintGCDetails -Xloggc:gc.log
  -XX:+PrintGCDateStamps` en `-Xlog:gc*:file=gc.log:time,uptime,level,tags` y el resultado arranca en 21.

**10 🟡 Unified logging a fondo.** Configura `-Xlog` con decoradores (`time`, `uptime`, `pid`, `tags`), rotación
(`filecount=5,filesize=10m`) y varios selectores (`gc`, `gc+heap`, `gc+phases=debug`, `safepoint`).
- Firma: `static List<String> logFlags(Path dir)`
- Casos: tras una carga larga hay como mucho cinco archivos de hasta 10 MB; las líneas traen los decoradores
  pedidos; `jcmd <pid> VM.log` cambia la configuración en caliente.

**11 🟡 Humongous.** Asigna objetos de más de la mitad de una región de G1 y muestra que van directo a regiones
*humongous*.
- Firma: `static int humongousRegions(int objectBytes, int regionSizeMb)`
- Casos: con regiones de 1 MB, un `byte[600_000]` es humongous y uno de 400,000 no; `-Xlog:gc+heap=debug` o
  `jcmd GC.heap_info` lo muestra; subir `G1HeapRegionSize` lo arregla. En un comentario: por qué los humongous
  llenan el heap antes de tiempo.

**12 🟡 🎯 🎤 Una pausa larga sin errores en el log.** Un servicio tiene respuestas lentas intermitentes sin
excepciones. Simúlalo: un hilo que mide su propia latencia (un `sleep(1)` en bucle) mientras otro llena el heap.
- Firma: `static List<Duration> hiccups(List<String> gcFlags, Duration threshold)`
- Casos: con un heap casi lleno y Serial o Parallel aparecen huecos de decenas de ms que coinciden con pausas del
  log; con ZGC desaparecen o son menores a 1 ms. En un comentario: cómo correlacionar el log de GC con las métricas
  de latencia (`jvm_gc_pause_seconds`).

**13 🟡 GC que se come la CPU.** Un servicio que asigna basura de vida corta a toda velocidad: mide qué porcentaje
del tiempo de CPU se va en GC (`GarbageCollectorMXBean.getCollectionTime` y el CPU del proceso).
- Firma: `static double gcCpuRatio(String mainClass, List<String> flags)`
- Casos: con la versión que asigna en el bucle, el GC pasa del 10 % (márgenes amplios); con la versión que reusa un
  búfer, baja a casi 0. En un comentario: por qué "darle más memoria al pod" no siempre lo arregla.

**14 🟡 `MaxGCPauseMillis`.** Corre G1 con objetivos de pausa de 10, 50 y 200 ms sobre la misma carga.
- Firma: `static Map<Integer, GcLog.Summary> pauseTargets(int... millis)`
- Casos: con un objetivo menor, las pausas promedio bajan y hay más recolecciones; el objetivo no es una
  garantía (alguna pausa lo supera). En un comentario: el tamaño de la generación joven como palanca.

**15 🟡 Métricas con Micrometer, sin Micrometer.** Implementa las métricas `jvm_gc_pause_seconds` (cuenta, suma,
máximo, por acción y causa) con `GarbageCollectionNotificationInfo` de `com.sun.management`.
- Firma: `final class GcPauseMeter implements AutoCloseable { static GcPauseMeter install(); Map<String, Stats> snapshot(); }`
- Casos: tras `System.gc()` hay al menos un evento `end of major GC` con causa `System.gc()`; las pausas jóvenes de
  G1 aparecen como `end of minor GC`; `close()` quita el listener.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 🎯 🎤 CMS y su *concurrent mode failure*.** Con la JDK 8 (o 11), provoca una *concurrent mode failure* de
CMS: la vieja se llena antes de que termine el ciclo concurrente.
- Firma: `static boolean concurrentModeFailure(Path javaHome)` (un programa de un solo archivo, compilado con el
  `javac` de esa JDK)
- Casos: el log de 8 contiene `concurrent mode failure` seguido de un `Full GC` de un solo hilo; con
  `CMSInitiatingOccupancyFraction` más bajo desaparece. En un comentario: la fragmentación (CMS no compacta) y por qué
  G1 lo reemplazó.

**17 🟠 *Evacuation failure* en G1.** Provoca en G1 un *to-space exhausted* o *evacuation failure*: no hay
regiones libres para copiar los sobrevivientes.
- Firma: `static boolean evacuationFailure(List<String> flags)`
- Casos: con un heap justo y muchos sobrevivientes aparece en el log (`To-space exhausted` o `Evacuation Failure`);
  con `G1ReservePercent` más alto o más heap desaparece.

**18 🟠 ZGC generacional frente a no generacional.** En 21, compara ZGC con y sin `-XX:+ZGenerational` en la misma
carga con muchos objetos de vida corta.
- Firma: `static Map<Boolean, GcLog.Summary> generational(List<String> heapFlags)`
- Casos: el modo generacional hace menos *allocation stalls* y usa menos CPU de GC con heaps chicos; los nombres de
  los beans cambian (`ZGC Minor Cycles`, `ZGC Major Cycles`). En un comentario: por qué se volvió el modo por defecto
  en 23 y el otro se quitó en 24.

**19 🟠 Uncommit: devolver memoria al sistema.** Mide el RSS de una JVM hija con G1 que asigna 1 GB, lo suelta y se
queda quieta.
- Firma: `static List<Long> rssOverTime(List<String> flags, Duration idle)`
- Casos: con `G1PeriodicGCInterval` el RSS baja tras el periodo de espera (JEP 346, [12]); sin él se queda arriba; con
  `-Xms` igual a `-Xmx` nunca baja. En un comentario: por qué un autoescalado por memoria no reduce réplicas.

**20 🟠 🎯 🎤 Lab de migración de flags en cinco JDKs.** El `JAVA_OPTS` completo de un servicio de 2016 (CMS, PermGen,
logs de 8, `UnlockCommercialFeatures`, `AggressiveOpts`, `UseParNewGC`, `PrintTenuringDistribution`,
`UseCGroupMemoryLimitForHeap`) contra 8, 11, 17, 21 y 25.
- Firma: `static String report(List<String> flags)` (tabla Markdown de flag × JDK)
- Casos: cada celda es `ACCEPTED`, `WARNS` o `FAILS` y coincide con lo medido; la primera JDK en la que falla cada
  flag queda resaltada; un comentario por flag con su reemplazo (o "borrar").

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 Parser de logs de G1 con fases.** Extiende `GcLog` para `-Xlog:gc*` completo: fases de cada pausa (`Pre
Evacuate`, `Evacuate Collection Set`, `Post Evacuate`, `Other`), ocupación por generación y metaspace.
- Firma: `static List<G1Pause> parsePhases(List<String> lines)`
- Casos: las fases suman la pausa con una tolerancia; la ocupación de Eden vuelve a 0 tras cada pausa joven; las
  líneas de otros recolectores se ignoran sin fallar.

**22 🔴 Barreras de escritura medidas.** Mide con JMH (o con un bucle cuidadoso si JMH todavía no está) el costo de
escribir referencias en un arreglo grande con Serial, Parallel, G1 y ZGC.
- Firma: `static Map<GcKind, Double> nanosPerStore(int size)`
- Casos: G1 y ZGC son más lentos por escritura que Parallel (barreras de escritura y de lectura); escribir
  primitivos no muestra la diferencia. En un comentario: card table, remembered sets y colored pointers.

**23 🔴 🎤 "¿Por qué no darle más memoria al pod?"** Un servicio tiene pausas de 2 s con `-Xmx8g` en Parallel.
Demuestra con JVMs hijas (a escala: 256 MB frente a 1 GB) qué pasa al duplicar el heap con Parallel, con G1 y con
ZGC, y escribe la respuesta de entrevista.
- Firma: `NOTAS.md` y `Ex23MoreMemoryTest`
- Casos: con Parallel, más heap significa menos pausas completas pero más largas; con G1 la pausa queda acotada por
  el objetivo; con ZGC la pausa no depende del tamaño del heap. La respuesta trata la fuga (si la hay, más memoria
  solo la retrasa).

**24 🔴 Lectura cruzada de versiones.** Corre `GarbageWorkload` reescrito como archivo único en 8, 11, 17, 21 y 25
con el recolector por defecto de cada una y parsea los dos formatos de log con el mismo código.
- Firma: `static Map<Integer, GcLog.Summary> perVersion(Path singleFileWorkload)`
- Casos: 8 usa Parallel y el formato antiguo; 11+ usa G1 y unified logging; los cinco resúmenes salen del mismo
  `GcLog.summarize`. Las JDKs ausentes se saltan.

**25 🔴 Elegir el recolector con datos.** Con los resultados del ejercicio 08 y una función de costo (peso de pausa
máxima, de throughput y de memoria), escribe un selector que elija el mejor recolector para tres perfiles: batch,
API con latencia p99 y contenedor chico.
- Firma: `static GcKind best(Map<GcKind, GcLog.Summary> measured, Weights weights)`
- Casos: los tres perfiles eligen recolectores distintos con los datos de tu máquina; el resultado coincide con la
  recomendación del ejercicio 06 (si no, explica por qué en un comentario).

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Olimpiadas GC.** La misma carga, con cada recolector disponible, en las cinco JDKs, con parseo de logs y un
reporte.
- Firma: `final class GcOlympics { static List<Run> runAll(Workload w); static String report(List<Run> runs); }` con
  `record Run(int jdk, GcKind gc, GcLog.Summary summary, Duration wallTime, long maxRssBytes)`
- Requisitos: la carga es un archivo único que compila en Java 8 (sin `var` ni records) y tiene tres perfiles
  (mucha basura de vida corta, una caché que crece y objetos grandes); cada combinación JDK × recolector × perfil
  corre en una JVM hija con el mismo heap y el log en el formato de su versión; usa `GcKind.availableIn` y
  `experimentalIn` para no lanzar combinaciones imposibles y registra las que fallan con su razón; repite cada
  medición tres veces y reporta la mediana.
- **Se verifica con:** una prueba `@Tag("slow")` que corre una matriz reducida (dos JDKs × dos recolectores × un
  perfil) y valida la forma del reporte; el reporte completo (tabla Markdown con pausa máxima, suma de pausas,
  tiempo total y RSS máximo, más un párrafo de conclusiones por perfil) en `NOTAS.md`, con la máquina y las
  versiones exactas de las JDKs.

[↑ Volver al índice](#índice)
