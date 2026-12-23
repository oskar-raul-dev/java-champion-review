# 03 · `memory` — Memoria y tamaño de los objetos

<!-- toc -->
## Índice

- [03 · `memory` — Memoria y tamaño de los objetos](#03--memory--memoria-y-tamaño-de-los-objetos)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Las áreas de la JVM](#1-las-áreas-de-la-jvm)
    - [2. Cuánto pesa un objeto](#2-cuánto-pesa-un-objeto)
    - [3. Compressed oops y el límite de 32 GB](#3-compressed-oops-y-el-límite-de-32-gb)
    - [4. Escape analysis](#4-escape-analysis)
    - [5. Referencias Soft, Weak y Phantom](#5-referencias-soft-weak-y-phantom)
    - [6. `Cleaner` en lugar de `finalize`](#6-cleaner-en-lugar-de-finalize)
    - [7. Catálogo de fugas](#7-catálogo-de-fugas)
    - [8. Carga frente a fuga](#8-carga-frente-a-fuga)
    - [9. La JVM en un contenedor](#9-la-jvm-en-un-contenedor)
    - [10. Memoria nativa](#10-memoria-nativa)
    - [11. De 8 a 21, ¿qué cambió en memoria?](#11-de-8-a-21-qué-cambió-en-memoria)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `04-jvm-internals` · **Paquete:** `dev.raul.oskar.learning.java.memory` · **Lección:** 29 de 79 · 🎯
**Enlaces:** [temario](../../Temario.md#04--memory--memoria-y-tamaño-de-los-objetos) · [ejercicios](../../../04-jvm-internals/src/main/java/dev/raul/oskar/learning/java/memory/Exercises.md) · [código](../../../04-jvm-internals/src/main/java/dev/raul/oskar/learning/java/memory/) · [pruebas](../../../04-jvm-internals/src/test/java/dev/raul/oskar/learning/java/memory/MemoryTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Dónde vive cada cosa en una JVM de Java 21, cuánto pesa de verdad un objeto (medido con JOL, no adivinado), cómo se
ve una fuga lenta y cómo se distingue de la carga, para qué sirven las referencias débiles y el `Cleaner`, y por qué
un proceso Java en un contenedor ocupa más que su `-Xmx`.

[↑ Volver al índice](#índice)

## Teoría

### 1. Las áreas de la JVM

| Área | Qué guarda | Flag | Su `OutOfMemoryError` |
|---|---|---|---|
| **Heap** (joven y vieja) | Los objetos | `-Xms`, `-Xmx`, `-XX:MaxRAMPercentage` [10] | `Java heap space`, `GC overhead limit exceeded` |
| **Metaspace** [8] | Metadatos de clases (antes PermGen) | `-XX:MaxMetaspaceSize` | `Metaspace`, `Compressed class space` |
| **Stacks** | Un stack por hilo de plataforma | `-Xss` | `StackOverflowError`; `unable to create native thread` |
| **Code cache** (segmentado [9]) | Código compilado por el JIT | `-XX:ReservedCodeCacheSize` | El JIT se apaga ("CodeCache is full") |
| **Memoria directa** | `ByteBuffer.allocateDirect`, NIO | `-XX:MaxDirectMemorySize` | `Direct buffer memory` |
| **Nativa** | El GC, los hilos, JNI, la propia JVM | — | El proceso muere (OOMKilled, exit 137) |

`MemoryAreas.pools` lista los pools que ve `ManagementFactory`: `Metaspace`, los tres `CodeHeap '…'` del code cache
segmentado (JEP 197) y los del heap, cuyos nombres dependen del GC. `MemoryTest.Areas` comprueba que ninguno se llama
`Perm…`: PermGen desapareció en Java 8 (JEP 122) y sus flags (`-XX:MaxPermSize`) ya ni se reconocen en 17.
`HeapHog` provoca un `OutOfMemoryError: Java heap space` en una **JVM hija** con `-Xmx32m`, para no tumbar la de las
pruebas.

→ [JEP 122: Remove the Permanent Generation][jep122] · [JEP 197: Segmented Code Cache][jep197]

### 2. Cuánto pesa un objeto

En una JVM de 64 bits con compressed class pointers, cada objeto empieza con un **header de 12 bytes**: la *mark word*
(8 bytes: hash, edad, estado del lock) y el *klass pointer* (4 bytes). Después van los campos, que la JVM
**reordena** (los `long` y `double` primero, los `byte` rellenan huecos) y todo se **alinea a 8 bytes**. Medido con
JOL (`ObjectSizes.shallowSize`, `MemoryTest.Sizes`):

| Objeto | Bytes | Por qué |
|---|---|---|
| Clase vacía (`Empty`) | 16 | 12 de header + 4 de padding |
| Con un `byte` (`OneByte`) | 16 | El byte cabe en el hueco |
| `Price(long cents, String currency)` | 24 | 12 + 4 (ref) + 8 (`long`) |
| `Integer` | 16 | 4 bytes de dato, 16 de objeto |
| `Long` | 24 | 8 de dato, 24 de objeto |
| `int[1000]` | 4,016 | 16 de header de arreglo (incluye la longitud) + 4,000 |
| `record Money(long, String)` | 24 | Un record es un objeto como cualquier otro |

`ObjectSizes.boxedListVersusPrimitiveArray` lo lleva a colecciones: un `ArrayList<Integer>` de mil elementos pesa más
de **cuatro veces** que el `int[]` (un `Integer` de 16 bytes más su referencia de 4 en el arreglo interno, contra 4
bytes). `ObjectSizes.layout` imprime el desglose con `ClassLayout.toPrintable()`.

Dos notas de JOL: para medir records hace falta `jol.magicFieldOffset=true` (lo pone el bloque estático de
`ObjectSizes`), y al arrancar imprime dos avisos, `Unable to get Instrumentation` y `Unable to attach Serviceability
Agent`. Son inofensivos: JOL usa otro método para los offsets y los tamaños son los mismos.

➡️ Compact Object Headers (JEP 450 experimental en 24, producto en 25) baja el header de 12 a 8 bytes; se mide en
`26-java25` · `jvm25`.

→ [JOL][jol]

### 3. Compressed oops y el límite de 32 GB

Con menos de 32 GB de heap, la JVM guarda las referencias en **32 bits** (*compressed oops*): como los objetos están
alineados a 8, un entero de 32 bits desplazado 3 bits direcciona 32 GB. Por encima de ese tamaño las referencias pasan
a 64 bits y cada objeto con referencias crece: `Price` pasa de 24 a 32 bytes con `-XX:-UseCompressedOops`. Por eso un
heap de 33 GB puede tener **menos** espacio útil que uno de 31 (ejercicio 8).

### 4. Escape analysis

Si el JIT (C2) demuestra que un objeto no **escapa** del método (no se guarda en un campo ni se devuelve), puede no
crearlo: reemplaza sus campos por variables locales (*scalar replacement*). Un `Point` temporal en un bucle caliente
acaba sin asignar nada, pero solo tras calentar y solo si el método se compila. Se mide con
`ThreadMXBean.getThreadAllocatedBytes` y `-XX:-DoEscapeAnalysis` (ejercicio 19); el JIT a fondo está en `jit`.

### 5. Referencias Soft, Weak y Phantom

| Tipo | Se limpia | Uso |
|---|---|---|
| Fuerte | Nunca, mientras sea alcanzable | Lo normal |
| `SoftReference` | Cuando falta memoria | Cachés sensibles a memoria (mala idea en servidores) |
| `WeakReference` | En el primer GC en que solo quedan débiles | `WeakHashMap`, metadatos asociados, detectar fugas en pruebas |
| `PhantomReference` | Tras finalizar; `get()` siempre es `null` | Saber que el objeto ya no está, con una `ReferenceQueue` (la base del `Cleaner`) |

`References.weakIsClearedWhenUnreachable` y `References.weakSurvivesWhileStronglyReachable` lo muestran. La segunda
usa `Reference.reachabilityFence` para que el JIT no dé por muerta una variable local que ya no se lee.
`References.phantomIsEnqueued` espera el aviso en la cola. `References.clearedAfterGc` reintenta `System.gc()` porque
es una sugerencia, no una orden: así se prueban fugas de forma estable (`MemoryTest.ReferenceKinds`).

### 6. `Cleaner` en lugar de `finalize`

`finalize` [dep 9, dep-rm 18] corre en un hilo que nadie controla, retrasa la recolección un ciclo, puede resucitar
objetos y no garantiza que corra nunca. Su reemplazo es **`java.lang.ref.Cleaner`** [9], que se usa solo como **red
de seguridad**. El camino normal sigue siendo `AutoCloseable` con try-with-resources (EJ-8, EJ-9).

`References.TempFileHandle` sigue el patrón: la acción de limpieza es un objeto aparte que **no captura `this`** (si
lo capturara, el objeto nunca sería inalcanzable). `close()` llama a `cleanable.clean()`, que corre la acción una sola
vez. Si alguien olvida cerrar, el `Cleaner` la corre tras el GC. `MemoryTest.ReferenceKinds` prueba los dos caminos.

→ [JEP 421: Deprecate Finalization for Removal][jep421]

### 7. Catálogo de fugas

Una fuga en Java es un objeto que ya no sirve pero sigue **alcanzable desde una raíz** (un campo estático, un hilo
vivo, una variable local de un stack). La memoria sube despacio y la generación vieja no baja tras un GC completo.
`Leaks` reúne las clásicas:

- **Mapa estático sin expulsión** (`Leaks.StaticCache`): diez mil pedidos retienen ~10 MB para siempre. Arreglo:
  acotarlo (`LinkedHashMap.removeEldestEntry`, una caché con expulsión).
- **Listeners que nunca se quitan** (`Leaks.EventBus`, `Leaks.OrderScreen`): el bus retiene la lambda, que retiene la
  pantalla y sus 10 KB. La prueba lo detecta con una `WeakReference` que no se limpia.
- **Stream infinito en un mapa** (`Leaks.RecentEvents` como alternativa): un búfer circular de los últimos N tiene
  tamaño fijo aunque lleguen un millón de eventos.
- Otras, en los ejercicios: `ThreadLocal` en un pool sin `remove()`, llaves mutables en un `HashSet`, recursos sin
  cerrar y **classloaders** retenidos (los redeploys que acaban en `OutOfMemoryError: Metaspace`).

### 8. Carga frente a fuga

No toda memoria que sube es una fuga. Con la **ley de Little**, la memoria en vuelo es aproximadamente
`tasa × latencia × memoria por petición`. Con 500 peticiones/s, 0.2 s y 2 MB por petición hay 200 MB en vuelo
(`MemoryAreas.inFlightBytes`). Si la base se vuelve lenta y la latencia se triplica, la memoria se triplica sin
ninguna fuga. Para distinguir las dos cosas:

1. Mirar la generación **vieja después de un GC completo**: con una fuga sube en cada ciclo; con carga, baja.
2. Tomar **dos heap dumps** con minutos de diferencia (`jcmd <pid> GC.heap_dump`) y comparar qué clase crece y qué
   raíz la retiene (Eclipse MAT, o el ⚡ de esta lección).
3. Revisar la **presión de asignación** (`orElse` frente a `orElseGet`, `Pattern.compile` en bucles, boxing, logs
   sin `{}`) con JFR o async-profiler: no es fuga, pero hace trabajar al GC.

### 9. La JVM en un contenedor

- El proceso ocupa **más que `-Xmx`**: metaspace, stacks, code cache, memoria directa, estructuras del GC. Si el total
  pasa el límite del contenedor, el kernel lo mata (**OOMKilled, exit 137**) sin `OutOfMemoryError` ni heap dump.
- La JVM lee los límites del contenedor (`UseContainerSupport`) desde 8u191 y 10, y cgroups v2 desde 11.0.16 y 15.
  Sin `-Xmx`, el heap es el 25 % de la RAM visible; `-XX:MaxRAMPercentage=75` [10] es lo habitual.
- Ergonomía: con 1 CPU o menos de ~1.8 GB, la JVM se considera "cliente" y elige **SerialGC**.
- La JVM devuelve memoria al sistema solo con *uncommit*: G1 lo hace desde 12 (JEP 346) y hay `SoftMaxHeapSize` en
  ZGC. Un autoescalado (HPA) que escala por memoria casi nunca vuelve a bajar.

→ [JEP 346: Promptly Return Unused Committed Memory from G1][jep346]

### 10. Memoria nativa

Native Memory Tracking (`-XX:NativeMemoryTracking=summary` y `jcmd <pid> VM.native_memory summary`) desglosa la
memoria que la JVM reserva fuera del heap: Class, Thread, Code, GC, Internal, Other. `jcmd <pid>
System.trim_native_heap` devuelve al sistema lo que glibc retiene (Linux). El tutorial `clidebug` lo usa sobre una app
víctima.

→ [Native Memory Tracking][nmt]

### 11. De 8 a 21, ¿qué cambió en memoria?

La respuesta modelo de entrevista, en nueve pasos:

1. PermGen → **Metaspace** [8], en memoria nativa.
2. **G1 por defecto** [9], en lugar de Parallel.
3. **Code cache segmentado** [9].
4. **Strings compactos** [9]: un `String` latino usa un byte por carácter (lección `strings`).
5. La JVM **entiende los contenedores** (8u191, 10; cgroups v2 en 11.0.16).
6. G1 **devuelve memoria** al sistema [12].
7. `finalize` deprecado [9] y marcado para remover [18]; llega `Cleaner`.
8. **NMT** y `System.trim_native_heap` para la memoria nativa.
9. **CDS** por defecto (Class Data Sharing, [12]) y AppCDS: metadatos compartidos entre procesos.

➡️ Después de 21: Compact Object Headers (24–25) y la generación joven en ZGC (21, por defecto en 23), en `gc` y en
`26-java25`.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 04-jvm-internals/pom.xml exec:java -Dlesson=memory        # el recorrido de Main con los tamaños
./mvnw -f 04-jvm-internals/pom.xml test -Dtest='MemoryTest'          # las pruebas de la lección
./mvnw -f 04-jvm-internals/pom.xml test -Dtest='**/memory/**/*Test'  # la lección y tus ejercicios de practice/
```

Para ver un layout sin compressed oops (en una JVM aparte, porque `exec:java` corre dentro de la de Maven):

```bash
MAVEN_OPTS='-XX:-UseCompressedOops' ./mvnw -q -f 04-jvm-internals/pom.xml exec:java -Dlesson=memory
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `ObjectSizes.java`: los tamaños y el layout impreso por JOL.
2. `MemoryAreas.java`: los pools, el heap máximo, los recolectores y la ley de Little.
3. `References.java`: débil, fantasma y el `Cleaner` de `TempFileHandle`.
4. `Leaks.java`: las tres fugas y el búfer circular.
5. `HeapHog.java` y la prueba que lo corre en una JVM hija.
6. `MemoryTest.java`: las cuatro clases `@Nested`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `ObjectSizes.java` | Tamaño superficial y profundo, layout y boxing, con JOL | `Empty`, `OneByte`, `Price`, `shallowSize`, `deepSize`, `layout`, `boxedListVersusPrimitiveArray` | `MemoryTest.Sizes` |
| `MemoryAreas.java` | Pools de memoria, heap máximo, recolectores y memoria en vuelo | `Pool`, `pools`, `poolNames`, `maxHeapBytes`, `garbageCollectors`, `inFlightBytes` | `MemoryTest.Areas` |
| `HeapHog.java` | Un `OutOfMemoryError` real en una JVM hija | `main` | `MemoryTest.Areas` |
| `References.java` | Referencias débiles y fantasma, `Cleaner` | `clearedAfterGc`, `weakIsClearedWhenUnreachable`, `weakSurvivesWhileStronglyReachable`, `phantomIsEnqueued`, `TempFileHandle` | `MemoryTest.ReferenceKinds` |
| `Leaks.java` | Catálogo de fugas y su alternativa acotada | `StaticCache`, `EventBus`, `OrderScreen`, `RecentEvents` | `MemoryTest.LeakCatalog` |
| `Main.java` | Recorrido con los tamaños impresos | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [JEP 122][jep122], [JEP 197][jep197], [JEP 346][jep346] y [JEP 421][jep421] (openjdk.org): Metaspace, el code cache
  segmentado, el uncommit de G1 y el fin de `finalize`.
- [Native Memory Tracking][nmt] (docs.oracle.com, Java SE 21): cómo activarlo y leer el resumen.
- [`Cleaner`][cleaner] (docs.oracle.com, Java SE 21): el patrón con la acción en una clase estática.

**Herramientas**

- [JOL: Java Object Layout][jol] (github.com/openjdk): la herramienta de esta lección, con sus ejemplos.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 15 pruebas (`MemoryTest`); 25 ejercicios (6 🎯, 7 🎤) y su ⚡; 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[jep122]: https://openjdk.org/jeps/122
[jep197]: https://openjdk.org/jeps/197
[jep346]: https://openjdk.org/jeps/346
[jep421]: https://openjdk.org/jeps/421
[nmt]: https://docs.oracle.com/en/java/javase/21/vm/native-memory-tracking.html
[cleaner]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/ref/Cleaner.html
[jol]: https://github.com/openjdk/jol
