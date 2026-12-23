# Tutorial 04 · `clidiagnostics` — Mirar una JVM viva

<!-- toc -->
## Índice

- [Tutorial 04 · `clidiagnostics` — Mirar una JVM viva](#tutorial-04--clidiagnostics--mirar-una-jvm-viva)
  - [Antes de empezar](#antes-de-empezar)
  - [1. Encontrar la JVM: `jps` y `jcmd`](#1-encontrar-la-jvm-jps-y-jcmd)
  - [2. Banderas: `VM.flags` y `jinfo`](#2-banderas-vmflags-y-jinfo)
  - [3. Heap y GC: `jstat`, histogramas y dumps](#3-heap-y-gc-jstat-histogramas-y-dumps)
  - [4. Memoria nativa y metaspace](#4-memoria-nativa-y-metaspace)
  - [5. JFR: la caja negra](#5-jfr-la-caja-negra)
  - [6. Hilos: `jstack` y `Thread.print`](#6-hilos-jstack-y-threadprint)
  - [7. JMX y `jhsdb`](#7-jmx-y-jhsdb)
  - [8. Las herramientas gráficas](#8-las-herramientas-gráficas)
  - [9. Cómo se tomaba cada cosa en cada versión](#9-cómo-se-tomaba-cada-cosa-en-cada-versión)
  - [Chuleta](#chuleta)
  - [Trampas](#trampas)
<!-- /toc -->

**Pregunta:** ¿Cómo miro una JVM viva? · **Lección:** 4 de 79 · **Verificación:** [`check.sh`](check.sh), 24
comprobaciones · **Ejercicios:** [`Exercises.md`](Exercises.md) · **Temario:**
[`clidiagnostics`](../../docs/Temario.md#t--clidiagnostics--mirar-una-jvm-viva)

Este recorrido usa solo las herramientas del `bin/` de la JDK 21 contra las apps víctima de
[`22-cli-labs`](../../22-cli-labs/). Cada comando de este texto lo vuelve a correr `check.sh`.

[↑ Volver al índice](#índice)

## Antes de empezar

```bash
sdk env                                              # la JDK 21 del repo
./mvnw -q -f 22-cli-labs/pom.xml compile
CP=22-cli-labs/target/classes; V=dev.raul.oskar.learning.java.victims
java -Xmx256m -XX:NativeMemoryTracking=summary -cp $CP $V.HeapLeak 200 &   # "heapleak pid=<pid> listo"
PID=$!
```

El **attach** (cómo `jcmd` y compañía hablan con la JVM) exige el **mismo usuario**, el mismo `/tmp` (en contenedores,
el mismo espacio de nombres) y que la JVM no tenga `-XX:+DisableAttachMechanism`.

[↑ Volver al índice](#índice)

## 1. Encontrar la JVM: `jps` y `jcmd`

```bash
jps -l                    # PID y clase principal (o JAR) de cada JVM del usuario
jcmd                      # lo mismo
jcmd $PID help            # los comandos que entiende esa JVM (dependen de su versión)
```

`jcmd` es la navaja suiza: reemplaza a casi todas las demás herramientas, y es lo que conviene aprender primero.

[↑ Volver al índice](#índice)

## 2. Banderas: `VM.flags` y `jinfo`

```bash
jcmd $PID VM.flags                         # las banderas efectivas: -XX:MaxHeapSize=268435456, -XX:+UseG1GC…
jinfo -flag PrintConcurrentLocks $PID      # -XX:-PrintConcurrentLocks
jinfo -flag +PrintConcurrentLocks $PID     # cambiarla en caliente: es "manageable"
jcmd $PID VM.set_flag MaxHeapSize 1        # "only 'writeable' flags can be set"
```

Solo las banderas **manejables** (`java -XX:+PrintFlagsFinal -version | grep manageable`) cambian en caliente; el
tamaño del heap no es una de ellas.

[↑ Volver al índice](#índice)

## 3. Heap y GC: `jstat`, histogramas y dumps

```bash
jstat -gcutil $PID 1000                    # cada segundo: % de Eden (E), Old (O), Metaspace (M), cuántos GC y su tiempo
jstat -class $PID                          # clases cargadas y descargadas
jcmd $PID GC.heap_info                     # "garbage-first heap total …, used …"
jcmd $PID GC.class_histogram | head -20    # instancias y bytes por clase
jcmd $PID GC.heap_dump -gz=1 heap.hprof.gz # el heap completo, comprimido, para MAT
jcmd $PID VM.log what=gc output=gc.log     # activar el log de GC sin reiniciar
jcmd $PID GC.run                           # forzar un GC (aparece como "Pause Full (Diagnostic Command)")
```

La receta para una **fuga lenta**: dos histogramas espaciados. Lo que crece entre los dos es el sospechoso. En
`HeapLeak`, las instancias de `HeapLeak$Session` crecen en cada histograma. El heap dump confirma quién las retiene
(sección 8).

[↑ Volver al índice](#índice)

## 4. Memoria nativa y metaspace

```bash
jcmd $PID VM.native_memory summary         # requiere -XX:NativeMemoryTracking=summary al arrancar
jcmd $PID VM.metaspace                     # "Total Usage - 79 loaders, 1892 classes (1137 shared)"
```

**NMT** (*Native Memory Tracking*) reparte la memoria del proceso entre heap, clases, hilos, código, GC y otros: es la
respuesta a "el contenedor usa más que el `-Xmx`" (lección `memory`). `VM.metaspace` es el punto de partida para una
fuga de classloaders (lección `classloading`).

[↑ Volver al índice](#índice)

## 5. JFR: la caja negra

```bash
jcmd $PID JFR.start name=diag duration=3s filename=rec.jfr
jfr summary rec.jfr                        # eventos y cuántos hay de cada uno
jfr view gc rec.jfr                        # una tabla de GC lista para leer [21]
jfr print --events jdk.CPULoad rec.jfr     # los eventos en texto
```

**JFR** (*Java Flight Recorder*) graba eventos de la JVM y de la app (GC, asignaciones, locks, E/S, excepciones) con
un costo del orden del 1 %, y se puede dejar encendido en producción. JMC lo lee en gráficas; `jfr view` [21] da
vistas en la terminal (`hot-methods`, `allocation-by-class`, `contention-by-site`…). Los eventos propios se escriben
con `jdk.jfr.Event`.

[↑ Volver al índice](#índice)

## 6. Hilos: `jstack` y `Thread.print`

```bash
jcmd $PID Thread.dump_to_file -format=json threads.json   # en JSON, incluidos los hilos virtuales [21]
java -cp $CP $V.Deadlock &                                 # otra víctima
jstack <pid>                                               # "Found one Java-level deadlock"
jcmd <pid> Thread.print -e                                 # con cpu= y elapsed= de cada hilo
```

`jstack` y `Thread.print` dan lo mismo: el estado de cada hilo, sus locks y los deadlocks que encuentre. Dos thread
dumps seguidos, comparando el `cpu=`, encuentran el hilo que consume CPU. Las recetas de incidente con estas víctimas
están en el tutorial `05-clidebug`.

[↑ Volver al índice](#índice)

## 7. JMX y `jhsdb`

```bash
jcmd <pid> ManagementAgent.start_local     # JMX local en caliente, para conectar jconsole o VisualVM
jcmd <pid> ManagementAgent.status          # "Connection Type: local"
jhsdb jstack --pid <pid>                   # el Serviceability Agent [9]: también sirve sobre un core dump
```

`jhsdb` lee la memoria del proceso **sin su cooperación**, así que sirve con JVMs colgadas o con core dumps. En macOS
necesita permisos de depurador (falla con `task_for_pid` sin ellos); en Linux, `ptrace` del mismo usuario. Reemplaza a
`jstack -F` y `jmap -F`.

[↑ Volver al índice](#índice)

## 8. Las herramientas gráficas

| Herramienta | Para qué | Cómo |
|---|---|---|
| **JMC** (JDK Mission Control) | Leer grabaciones JFR | Abrir el `.jfr`; se descarga aparte |
| **VisualVM** | Monitor en vivo por JMX, muestreo de CPU y memoria | Conectar al PID local o por JMX |
| **Eclipse MAT** | Analizar heap dumps | Leak Suspects, dominator tree, path to GC roots, comparar dos dumps |
| **async-profiler** | Perfiles de CPU, asignación, locks y *wall-clock*, flame graphs | `asprof -d 30 -f flame.html <pid>` |

Con el `heap.hprof.gz` de la sección 3, MAT señala el `HashMap` estático de `HeapLeak` como dominador: el camino a la
raíz de GC dice quién retiene las sesiones.

[↑ Volver al índice](#índice)

## 9. Cómo se tomaba cada cosa en cada versión

| Qué | Java 6–8 | Java 11–17 | Java 21 |
|---|---|---|---|
| Heap dump | `jmap -dump:format=b` | `jcmd GC.heap_dump` | `jcmd GC.heap_dump -gz` |
| Analizarlo | `jhat` (removido en 9) | MAT, VisualVM | MAT, VisualVM |
| Permanent/Metaspace | `jmap -permstat` | `jcmd VM.metaspace` | `jcmd VM.metaspace` |
| JFR | Comercial (Oracle) | Abierto desde 11 | `jfr view` [21] |
| Hilos en JSON | — | — | `Thread.dump_to_file -format=json` |

[↑ Volver al índice](#índice)

## Chuleta

```bash
jcmd                                     # ¿qué JVMs hay?
jcmd <pid> VM.flags | VM.system_properties | VM.info
jcmd <pid> GC.class_histogram            # ¿qué ocupa el heap?
jcmd <pid> GC.heap_dump -gz=1 heap.hprof.gz
jcmd <pid> Thread.print -e               # ¿qué hace cada hilo?
jcmd <pid> JFR.start duration=60s filename=rec.jfr
jcmd <pid> VM.native_memory summary      # con -XX:NativeMemoryTracking=summary
jstat -gcutil <pid> 1000                 # GC en vivo
```

[↑ Volver al índice](#índice)

## Trampas

- `jcmd` "no ve" la JVM: otro usuario (o `sudo`), otro `/tmp` (contenedores) o `-XX:+DisableAttachMechanism`.
- `GC.class_histogram` (sin `-all`) y `GC.heap_dump` fuerzan un GC completo antes: no conviene hacerlos a cada rato en
  producción.
- El heap dump pesa lo que el heap usado: se necesita disco libre, y comprimirlo (`-gz`) cuesta CPU.
- `VM.native_memory` sin `-XX:NativeMemoryTracking` al arrancar responde "Native memory tracking is not enabled".

[↑ Volver al índice](#índice)
