# Tutorial: depurar a pelo y responder a incidentes

<!-- toc -->
## Índice

- [Tutorial: depurar a pelo y responder a incidentes](#tutorial-depurar-a-pelo-y-responder-a-incidentes)
  - [1. Las apps víctima](#1-las-apps-víctima)
  - [2. `jdb`: depurar sin IDE](#2-jdb-depurar-sin-ide)
  - [3. JDWP: depurar una JVM remota](#3-jdwp-depurar-una-jvm-remota)
  - [4. Thread dump frente a heap dump](#4-thread-dump-frente-a-heap-dump)
  - [5. Lento, parece colgado y la CPU baja](#5-lento-parece-colgado-y-la-cpu-baja)
  - [6. CPU al 100 %](#6-cpu-al-100-)
  - [7. OOM de heap y la fuga lenta](#7-oom-de-heap-y-la-fuga-lenta)
  - [8. Los otros `OutOfMemoryError`](#8-los-otros-outofmemoryerror)
  - [9. Fuga de descriptores](#9-fuga-de-descriptores)
  - [10. Pinning de hilos virtuales](#10-pinning-de-hilos-virtuales)
  - [11. Linux y contenedores](#11-linux-y-contenedores)
  - [12. Contar un incidente en cinco partes](#12-contar-un-incidente-en-cinco-partes)
  - [Chuleta](#chuleta)
  - [Trampas](#trampas)
<!-- /toc -->

Cómo depurar una JVM sin IDE y cómo responder a un incidente en producción solo con lo que trae el `bin/` del JDK:
`jdb` y JDWP para depurar, `jcmd` para thread dumps, heap dumps e histogramas, y los flags que dejan evidencia
cuando la JVM muere. Cada receta se practica con una **app víctima** de [`22-cli-labs`](../../22-cli-labs/) que
reproduce el síntoma.

> **Versión:** JDK **21** (`sdk env` en la raíz); las salidas están medidas con 21.0.12 en macOS y
> [`check.sh`](check.sh) vuelve a verificar cada receta. Lo que solo aplica a Linux o a contenedores (apartado 11) se
> explica pero no lo verifica `check.sh`. Las pruebas `VictimsTest` de `22-cli-labs` comprueban las mismas recetas
> desde Java.
> **Ejercicios:** [`Exercises.md`](Exercises.md), resueltos en `practice/` (scripts y un `NOTAS.md`).
> **Antes:** las lecciones `memory` y `gc` (qué es cada área de memoria y cómo se lee un log de GC) y
> `concurrencyproblems` (deadlock, contención e inanición).

```bash
sdk env install                                  # en la raíz del repo: JDK 21
./mvnw -q -f 22-cli-labs/pom.xml compile         # compila las víctimas en 22-cli-labs/target/classes
CP=22-cli-labs/target/classes
V=dev.raul.oskar.learning.java.victims
```

[↑ Volver al índice](#índice)

## 1. Las apps víctima

Cada víctima es un `main` que reproduce un síntoma. Las que se quedan corriendo imprimen su PID al arrancar
(`deadlock pid=27120 listo`), para apuntarles las herramientas:

| Víctima | Síntoma | Cómo se corre |
|---|---|---|
| `BuggyCheckout` | Un total mal calculado | `jdb -classpath $CP $V.BuggyCheckout` |
| `Deadlock` | Colgada, CPU baja | `java -cp $CP $V.Deadlock &` |
| `Contention` | Lenta, CPU baja | `java -cp $CP $V.Contention &` |
| `CpuHog` | Un hilo al 100 % | `java -cp $CP $V.CpuHog &` |
| `HeapLeak [rps]` | Fuga lenta y OOM de heap | `java -Xmx64m -cp $CP $V.HeapLeak` |
| `MetaspaceLeak` | OOM de metaspace | `java -XX:MaxMetaspaceSize=32m -cp $CP $V.MetaspaceLeak` |
| `DirectLeak` | OOM de memoria directa | `java -XX:MaxDirectMemorySize=16m -cp $CP $V.DirectLeak` |
| `FdLeak [por segundo]` | `Too many open files` | `(ulimit -n 128; java -cp $CP $V.FdLeak)` |
| `PinnedVirtualThreads` | Hilos virtuales fijados | `java -Djdk.tracePinnedThreads=short -cp $CP $V.PinnedVirtualThreads` |

```bash
java -cp $CP $V.Deadlock &          # la deja corriendo en segundo plano
PID=$!                              # el PID del último proceso en segundo plano
jcmd                                # lista las JVMs del usuario: PID y clase principal
kill $PID                           # al terminar
```

[↑ Volver al índice](#índice)

## 2. `jdb`: depurar sin IDE

`jdb` es el depurador de línea de comandos del JDK. Usa el mismo protocolo que el IDE (JDWP, apartado 3), así que
sirve donde no hay IDE: un servidor por SSH, un contenedor, un script. `BuggyCheckout` calcula el total de un pedido y
da 44,500 centavos cuando deberían ser 39,100:

```text
$ jdb -classpath $CP $V.BuggyCheckout
> stop in dev.raul.oskar.learning.java.victims.BuggyCheckout.discount
Deferring breakpoint dev.raul.oskar.learning.java.victims.BuggyCheckout.discount.
It will be set after the class is loaded.
> run
Breakpoint hit: "thread=main", dev.raul.oskar.learning.java.victims.BuggyCheckout.discount(), line=45 bci=0
main[1] locals
Method arguments:
grossCents = 24000
percent = 10
Local variables:
main[1] step
Step completed: "thread=main", dev.raul.oskar.learning.java.victims.BuggyCheckout.discount(), line=46 bci=6
main[1] print factor
 factor = 0
```

`factor` vale 0 con `percent = 10`: `percent / 100` es división entera. Los comandos que más se usan:

| Comando | Qué hace |
|---|---|
| `stop in Clase.metodo` / `stop at Clase:linea` | Breakpoint (diferido si la clase no cargó todavía) |
| `run`, `cont` | Arranca el programa / sigue hasta el próximo breakpoint |
| `step`, `next`, `step up` | Una línea entrando a métodos / sin entrar / hasta salir del método actual |
| `locals`, `print expr`, `dump obj` | Variables locales, una expresión, todos los campos de un objeto |
| `where`, `up`, `down` | La pila del hilo actual y moverse por sus marcos |
| `watch Clase.campo` | Se detiene cuando alguien escribe el campo |
| `catch java.lang.NullPointerException` | Se detiene al lanzarse la excepción, antes de que la atrapen |
| `threads`, `thread <id>`, `suspend`, `resume` | Hilos: listar, elegir, congelar |
| `clear`, `exit` | Quitar breakpoints / salir |

`jdb` lee los comandos de la entrada estándar, así que una sesión se puede guardar en un archivo y repetirse;
`check.sh` lo hace con pausas entre comandos. Las variables locales solo aparecen si las clases se compilaron con
información de depuración (`javac -g`; Maven la incluye por defecto).

[↑ Volver al índice](#índice)

## 3. JDWP: depurar una JVM remota

Para depurar una JVM que ya corre en otro lado, se arranca con el agente **JDWP** (Java Debug Wire Protocol) y el
depurador se conecta por un socket:

```bash
java -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005 -cp $CP $V.Contention &
jdb -attach localhost:5005          # o, en IntelliJ: Run → Edit Configurations → Remote JVM Debug
```

- `suspend=y` detiene la JVM hasta que se conecte un depurador: útil para depurar el arranque.
- `address=*:5005` escucha en todas las interfaces. Desde Java 9, `address=5005` escucha **solo en localhost**;
  antes escuchaba en todas, y por eso las configuraciones viejas que dicen `address=5005` dejan de servir dentro de
  un contenedor.
- **Nunca en producción expuesto**: quien se conecte puede ejecutar cualquier código en la JVM. Si hace falta, se
  abre solo en localhost y se llega con un túnel (`ssh -L` o `kubectl port-forward`).
- Un breakpoint detiene los hilos que pasan por él (o la JVM entera, según la política). En un servidor con tráfico
  real, eso es un incidente nuevo.

[↑ Volver al índice](#índice)

## 4. Thread dump frente a heap dump

| | Thread dump | Heap dump |
|---|---|---|
| Qué es | La pila de cada hilo, su estado y los locks que tiene o espera | Todos los objetos del heap y sus referencias |
| Cómo | `jcmd <pid> Thread.print` (o `jstack <pid>`, o `kill -3 <pid>` a la salida estándar) | `jcmd <pid> GC.heap_dump /ruta/heap.hprof` |
| Costo | Milisegundos | Detiene la JVM segundos o minutos (proporcional al heap) y escribe un archivo del tamaño del heap |
| Datos | Nombres de clases y métodos | **Todo**: contraseñas, tokens, datos personales de los usuarios |
| Para | Colgados, lentitud, CPU, deadlocks | Fugas de memoria, qué ocupa el heap |

Reglas prácticas:

- **Toma de 3 a 5 thread dumps espaciados** (cada 5 a 10 s). Uno solo es una foto; varios muestran qué hilos están
  siempre en el mismo lugar (colgados) y cuáles se mueven (lentos).
- Un heap dump es **evidencia sensible**: se trata como datos de producción (dónde se guarda, quién lo abre, cuándo
  se borra).
- Antes del heap dump, el **histograma de clases** (`jcmd <pid> GC.class_histogram`) suele bastar: es barato y no
  contiene datos.
- En 21, `jcmd <pid> Thread.dump_to_file -format=json archivo.json` incluye los **hilos virtuales**, que
  `Thread.print` no lista (lección `loom`).

[↑ Volver al índice](#índice)

## 5. Lento, parece colgado y la CPU baja

Cuatro causas posibles con el mismo síntoma. El thread dump las distingue:

| Causa | Qué muestra el thread dump |
|---|---|
| **Deadlock** | `Found one Java-level deadlock` al final, con los hilos y los locks del ciclo. Los dumps siguientes son iguales |
| **Contención** | Muchos hilos `BLOCKED (on object monitor)` esperando el mismo objeto; el dueño cambia entre un dump y otro |
| **Inanición** | Hilos `WAITING` en un pool o un semáforo que nunca se libera (pool de conexiones agotado, `Future.get` sin plazo) |
| **Memoria** | Los hilos parecen normales, pero el log de GC muestra pausas completas seguidas que no liberan nada (lección `gc`) |

Deadlock:

```text
$ java -cp $CP $V.Deadlock &
deadlock pid=27120 listo
$ jcmd 27120 Thread.print
...
Found one Java-level deadlock:
=============================
"transfer-A-to-B":
  waiting to lock monitor 0x0000000aec848e00 (object 0x0000000320414ae8, a java.lang.Object),
  which is held by "transfer-B-to-A"

"transfer-B-to-A":
  waiting to lock monitor 0x0000000aec848d20 (object 0x0000000320414ad8, a java.lang.Object),
  which is held by "transfer-A-to-B"
```

La sección `Java stack information` que sigue dice la línea exacta de cada hilo (`Deadlock.transfer`). La JVM
detecta los ciclos de `synchronized` y de `ReentrantLock`, pero no los de un semáforo o una cola.

Contención (`Contention`): 50 hilos pasan por un `synchronized` que duerme 50 ms adentro. El dump muestra uno en
`TIMED_WAITING (sleeping)` con el lock (`- locked <0x…>`) y casi todos los demás en
`BLOCKED (on object monitor)` con `- waiting to lock <0x…>` sobre el **mismo** objeto. Para contarlos:

```bash
jcmd $PID Thread.print | grep -c 'BLOCKED (on object monitor)'      # más de 30 de 50
```

[↑ Volver al índice](#índice)

## 6. CPU al 100 %

La receta clásica en Linux: `top -H -p <pid>` da el hilo del sistema que más CPU usa, su id se convierte a
hexadecimal (`printf '%x' 28675`) y se busca como `nid=0x7003` en `jstack`. En 21 hay un camino más directo y
portable: la cabecera de cada hilo en `Thread.print` trae el **tiempo de CPU acumulado** (`cpu=`) y el id del sistema
en decimal entre corchetes:

```text
$ java -cp $CP $V.CpuHog &
$ jcmd $PID Thread.print | grep -A2 '"price-recalc"'
"price-recalc" #20 [28675] daemon prio=5 os_prio=31 cpu=1646.86ms elapsed=1.65s tid=0x0000000b1543e300 nid=28675 runnable  [0x00000001720ae000]
   java.lang.Thread.State: RUNNABLE
	at dev.raul.oskar.learning.java.victims.CpuHog.recalculate(CpuHog.java:33)
```

1.6 s de CPU en 1.65 s de vida: ese hilo ocupa un núcleo entero. Con **dos dumps separados por unos segundos**, el
hilo cuyo `cpu=` más creció es el culpable, y su pila dice qué está haciendo. En macOS, `ps -M <pid>` lista los hilos
con su tiempo de CPU; en Linux, `top -H -p <pid>` o `ps -L -o tid,pcpu,comm -p <pid>`.

Causas típicas: un bucle sin salida (un `while` que espera una condición sin dormir), una regex con backtracking
catastrófico (lección `strings`), un `HashMap` corrompido por acceso concurrente en Java 7 o anterior, o el GC (los
hilos `GC Thread#…` con mucho `cpu=` apuntan a la lección `gc`).

[↑ Volver al índice](#índice)

## 7. OOM de heap y la fuga lenta

Cuando la JVM muere por `OutOfMemoryError`, la evidencia se pierde si no se pidió antes. Los flags que van en todo
servicio:

```bash
mkdir -p /tmp/dumps                 # si el directorio no existe, la JVM crea un archivo con ese nombre
java -Xmx64m \
     -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/tmp/dumps \
     -XX:+ExitOnOutOfMemoryError \
     -cp $CP $V.HeapLeak 0
```

```text
heapleak pid=72518 listo
Dumping heap to /tmp/dumps/java_pid72518.hprof ...
Heap dump file created [35743574 bytes in 0.031 secs]
Terminating due to java.lang.OutOfMemoryError: Java heap space
```

- `HeapDumpOnOutOfMemoryError` escribe el dump **en el momento del error**, con la fuga adentro. `HeapDumpPath` es un
  directorio (o un archivo); en un contenedor tiene que ser un volumen que sobreviva al reinicio.
- `ExitOnOutOfMemoryError` termina el proceso (código de salida **3**) en lugar de seguir medio vivo: tras un OOM,
  cualquier hilo puede haber quedado a medias. El orquestador lo reinicia. Sin este flag, el mensaje del error
  puede perderse: el propio manejador de excepciones no tiene memoria para imprimirlo.
- El `.hprof` se abre con Eclipse MAT, VisualVM o IntelliJ. Lo primero que se mira es el *dominator tree*: qué objeto
  retiene más memoria, y el camino a su raíz (aquí, el campo estático `HeapLeak.SESSIONS`).

La **fuga lenta**, la que aparece "a las 48 horas", se ve antes del OOM con dos histogramas espaciados.
`GC.class_histogram` fuerza un GC completo antes de contar, así que lo que queda está vivo:

```text
$ java -cp $CP $V.HeapLeak 2000 &
$ jcmd $PID GC.class_histogram | grep Session
   5:          6001         144024  dev.raul.oskar.learning.java.victims.HeapLeak$Session
$ sleep 60; jcmd $PID GC.class_histogram | grep Session        # la cuenta solo sube
```

Si la cuenta de una clase de negocio solo crece entre histogramas, es una fuga. Si sube y baja con la carga, es
**carga** (ley de Little, lección `memory`).

[↑ Volver al índice](#índice)

## 8. Los otros `OutOfMemoryError`

El mensaje dice qué área se llenó, y cada una tiene su flag y su causa típica:

| Mensaje | Víctima | Flag del límite | Causa típica |
|---|---|---|---|
| `Java heap space` | `HeapLeak` | `-Xmx`, `-XX:MaxRAMPercentage` | Una colección que crece sin límite |
| `Metaspace` | `MetaspaceLeak` | `-XX:MaxMetaspaceSize` | Classloaders retenidos (redeploys, generación de clases) |
| `Cannot reserve … bytes of direct buffer memory` | `DirectLeak` | `-XX:MaxDirectMemorySize` | Búferes de NIO o Netty que no se liberan |
| `unable to create native thread` | — | `ulimit -u`, memoria del contenedor | Un pool sin límite o un hilo por petición |
| `GC overhead limit exceeded` | — | — | El heap casi lleno: más del 98 % del tiempo en GC |

```text
$ java -XX:MaxMetaspaceSize=32m -XX:+ExitOnOutOfMemoryError -cp $CP $V.MetaspaceLeak
Terminating due to java.lang.OutOfMemoryError: Metaspace
$ java -XX:MaxDirectMemorySize=16m -cp $CP $V.DirectLeak
Exception in thread "main" java.lang.OutOfMemoryError: Cannot reserve 1048576 bytes of direct buffer memory (allocated: 16777216, limit: 16777216)
```

En la fuga de metaspace, el histograma muestra miles de copias de `MetaspaceLeak$Plugin`, cada una de otro
classloader. `jcmd <pid> VM.classloader_stats` y `jcmd <pid> VM.metaspace` lo confirman.
`unable to create native thread` no se reproduce aquí a propósito: agotar los hilos del sistema afecta a toda la
máquina. Se practica en el ejercicio 14, dentro de un contenedor con límites.

[↑ Volver al índice](#índice)

## 9. Fuga de descriptores

Cada archivo, socket o pipe abierto es un **descriptor** del proceso, y el sistema limita cuántos puede tener
(`ulimit -n`). Un `FileInputStream` sin `close` (sin try-with-resources) retiene el suyo hasta que el GC lo recoge, si
es que lo recoge:

```text
$ (ulimit -n 128; java -cp $CP $V.FdLeak)
fdleak pid=73012 listo
tras 122 archivos: /var/folders/…/fdleak6390746960241498052.txt (Too many open files)
```

Mientras corre (`FdLeak 50` abre 50 por segundo), `lsof -p <pid> | grep fdleak | wc -l` cuenta los abiertos. En
Linux, `ls /proc/<pid>/fd | wc -l` da lo mismo sin `lsof`, y `cat /proc/<pid>/limits` muestra el límite real del
proceso, que puede no ser el de tu shell. Con sockets, el síntoma es otro: conexiones en **`CLOSE_WAIT`** en
`ss -tanp` (o `netstat -an`). El otro lado cerró y tu código nunca llamó a `close()`.

[↑ Volver al índice](#índice)

## 10. Pinning de hilos virtuales

En Java 21, un hilo virtual que bloquea dentro de un `synchronized` queda fijado a su carrier (lección `loom`). La
JVM lo reporta con una propiedad del sistema:

```text
$ java -Djdk.tracePinnedThreads=short -cp $CP $V.PinnedVirtualThreads
pinned pid=70631 listo
VirtualThread[#26]/runnable@ForkJoinPool-1-worker-6 reason:MONITOR
    dev.raul.oskar.learning.java.victims.PinnedVirtualThreads.lambda$main$0(PinnedVirtualThreads.java:24) <== monitors:1
100 tareas de 20 ms en 302 ms
```

`short` muestra solo el marco con el monitor; `full`, la pila entera. En producción conviene JFR, que graba el evento
`jdk.VirtualThreadPinned` con su duración: `jcmd <pid> JFR.start duration=60s filename=pin.jfr` y luego
`jfr print --events jdk.VirtualThreadPinned pin.jfr`. Desde Java 24 (JEP 491), `synchronized` ya no fija el hilo.

[↑ Volver al índice](#índice)

## 11. Linux y contenedores

`check.sh` no verifica este apartado (depende de Linux, Docker o Kubernetes), pero es lo que se pregunta en una
entrevista de backend:

- **La JVM como PID 1.** Con `ENTRYPOINT ["java", "-jar", "app.jar"]` (forma exec), la JVM recibe `SIGTERM` y corre
  sus shutdown hooks. Con la forma shell (`ENTRYPOINT java -jar app.jar`), el PID 1 es `sh` y la señal no llega.
- **Imágenes sin JDK** (distroless o solo JRE): no hay `jcmd`. Opciones: `kubectl debug -it <pod> --image=eclipse-temurin:21
  --target=<contenedor>` (un contenedor efímero que comparte el espacio de procesos) o
  `docker run --pid=container:<id> eclipse-temurin:21 jcmd 1 Thread.print`. Hay que usar la misma versión de JDK que
  el proceso.
- **Logs del contenedor anterior**: `kubectl logs --previous <pod>` muestra la salida del contenedor que murió, con el
  `Terminating due to java.lang.OutOfMemoryError`.
- **Códigos de salida**: **137** = 128 + 9 (SIGKILL; casi siempre el OOM killer del kernel porque el proceso pasó el
  límite de memoria del contenedor, no un `OutOfMemoryError`), **143** = 128 + 15 (SIGTERM, apagado normal), **134** =
  128 + 6 (SIGABRT; la JVM se cayó y dejó un `hs_err_pid<pid>.log`), **3** = `ExitOnOutOfMemoryError`.
- **El kernel**: `dmesg | grep -i 'killed process'` confirma el OOM killer; los archivos del cgroup
  (`/sys/fs/cgroup/memory.max`, `memory.current`, `memory.events`) dicen el límite y cuántas veces se alcanzó.
- **Hilos y recursos**: `top -H -p <pid>`, `ps -o nlwp <pid>` (número de hilos), `/proc/<pid>/limits`,
  `/proc/<pid>/fd`, `lsof`, `ss -tanp`, `vmstat 1` (presión de memoria y swap), `iostat -x 1` (disco).
- **JMX remoto**: `kubectl port-forward <pod> 9010` y JMC o VisualVM contra `localhost:9010`, sin exponer el puerto
  fuera del clúster.

[↑ Volver al índice](#índice)

## 12. Contar un incidente en cinco partes

La pregunta "cuéntame un incidente real" se responde en cinco partes, cada una con algo verificable:

1. **Síntoma**: qué vio el usuario o qué alarma sonó, con números. *"La latencia p99 de `/checkout` pasó de 200 ms a 4
   s, y cada 2 días el pod se reiniciaba."*
2. **Evidencia**: qué datos se juntaron y con qué herramienta. *"`kubectl logs --previous` mostraba `Terminating due
   to java.lang.OutOfMemoryError: Java heap space`. Dos histogramas con una hora de diferencia: `Session` pasó de
   6,000 a 180,000 instancias."*
3. **Causa raíz**: el porqué, no el qué. *"Las sesiones se guardaban en un mapa estático y el `remove` del logout
   nunca se llamaba cuando la sesión expiraba por tiempo."*
4. **Acción**: el arreglo y la mitigación inmediata. *"Mitigación: reinicio programado. Arreglo: caché con expulsión
   por tiempo y una prueba con `WeakReference` que detecta la retención."*
5. **Verificación**: la **misma métrica** que disparó la alarma. *"La vieja después de un GC completo quedó plana
   durante una semana, y la p99 volvió a 200 ms."*

El error más común al contarlo es saltar de 1 a 4 sin evidencia, o verificar con otra métrica ("los tests pasan").

[↑ Volver al índice](#índice)

## Chuleta

```bash
jcmd                                         # JVMs del usuario
jcmd <pid> help                              # los comandos que soporta esa JVM
jcmd <pid> Thread.print                      # thread dump (= jstack <pid>)
jcmd <pid> Thread.dump_to_file -format=json f.json   # con hilos virtuales [21]
jcmd <pid> GC.class_histogram                # qué hay vivo, por clase (fuerza un GC completo)
jcmd <pid> GC.heap_dump /ruta/heap.hprof     # heap dump: detiene la JVM, contiene datos
jcmd <pid> VM.flags                          # los flags con que arrancó
jcmd <pid> VM.native_memory summary          # con -XX:NativeMemoryTracking=summary
jcmd <pid> JFR.start duration=60s filename=r.jfr
jdb -classpath <cp> <Clase>                  # depurar desde el arranque
jdb -attach localhost:5005                   # depurar una JVM con -agentlib:jdwp=…,address=*:5005
java -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=<dir> -XX:+ExitOnOutOfMemoryError …
java -Djdk.tracePinnedThreads=short …        # pinning de hilos virtuales [21]
```

[↑ Volver al índice](#índice)

## Trampas

- **Un solo thread dump.** No distingue un hilo colgado de uno que pasaba por ahí. Siempre de 3 a 5, espaciados.
- **El heap dump como primer recurso.** Detiene la JVM y contiene datos personales. Primero el histograma.
- **`jcmd` de otra versión o de otro usuario.** El attach falla si la JDK de `jcmd` no coincide con la del proceso, o
  si corre con otro usuario (en un contenedor, a veces hace falta `jcmd` con el mismo UID).
- **`address=5005` en un contenedor.** Desde 9 escucha solo en localhost: hace falta `*:5005`.
- **Sin `ExitOnOutOfMemoryError`.** La JVM sigue viva después del OOM, con hilos muertos a medias, y el mensaje del
  error puede no imprimirse.
- **Confundir exit 137 con un `OutOfMemoryError`.** El 137 es el kernel matando el proceso por pasarse del límite del
  contenedor: subir `-Xmx` lo empeora (lección `memory`).
- **Variables locales "ausentes" en `jdb`.** Las clases se compilaron sin `-g`.
