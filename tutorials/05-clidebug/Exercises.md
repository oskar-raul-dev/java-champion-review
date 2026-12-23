# Ejercicios: depurar a pelo y responder a incidentes

<!-- toc -->
## Índice

- [Ejercicios: depurar a pelo y responder a incidentes](#ejercicios-depurar-a-pelo-y-responder-a-incidentes)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Tutorial:** [`clidebug`](README.md) · **Dónde se resuelven:** `tutorials/05-clidebug/practice/` (scripts de
> shell, sesiones de `jdb` guardadas, víctimas nuevas como programas `.java` de un solo archivo y un `NOTAS.md` con
> los comandos, las salidas y las respuestas) · **Verificar:** cada ejercicio trae lo que debe salir; los scripts
> siguen el estilo de [`check.sh`](check.sh) (fallan si la salida no es la esperada). Las víctimas de
> `22-cli-labs` se compilan con `./mvnw -q -f 22-cli-labs/pom.xml compile` y se corren con
> `-cp 22-cli-labs/target/classes`.
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎯 = prioritario** (ruta corta: el incidente en
> cinco partes, thread dump frente a heap dump, CPU al 100 % y fuga de descriptores) · **🎤** = pregunta típica de
> entrevista · `[9]`/`[21]` = versión de Java. Lo que necesita Linux o Docker lo dice en el enunciado; en macOS se
> corre en un contenedor (`docker run --rm -it eclipse-temurin:21`).

**Prioritarios (🎯):** 04, 07, 10, 13, 17, 21. **Entrevista (🎤):** 04, 07, 13, 17, 20, 21, 24.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 Arreglar `BuggyCheckout` con `jdb`.** Encuentra el error con `jdb` (sin leer el código antes) y anota la
sesión completa.
- En `NOTAS.md`: los comandos (`stop in`, `run`, `locals`, `step`, `print`) y en qué línea está el error. Escribe el
  arreglo en una copia de un solo archivo y comprueba que el total da 39,100.

**02 🟢 `watch` y `catch`.** Con `jdb`, detén `HeapLeak` cuando alguien escriba en `SESSIONS` y detén un programa
tuyo cuando se lance una `NumberFormatException`, antes de que la atrapen.
- En `NOTAS.md`: `watch` frente a `stop in`, y qué muestra `where` en cada caso.

**03 🟢 Una sesión de `jdb` repetible.** Guarda una sesión de `jdb` en un archivo y córrela con
`jdb ... < sesion.txt`.
- Verificar: el script falla si la salida no contiene `factor = 0`. En un comentario: por qué hacen falta pausas
  entre comandos (`check.sh` usa `sleep`).

**04 🟢 🎯 🎤 Thread dump frente a heap dump.** Toma un thread dump y un heap dump de `Contention`, y compara tamaño,
tiempo y contenido.
- En `NOTAS.md`: una tabla con tamaño del archivo, cuánto tardó cada uno (`time`) y si contiene datos de negocio
  (busca un `String` tuyo con `strings heap.hprof | grep`). La respuesta de entrevista en tres frases.

**05 🟢 `kill -3`.** Manda `kill -3 <pid>` a `Deadlock` y encuentra dónde quedó el thread dump.
- Verificar: aparece en la salida estándar del proceso (no en tu terminal), con el mismo `Found one Java-level
  deadlock`. En un comentario: por qué en un contenedor termina en `kubectl logs`.

**06 🟢 Exit codes.** Escribe un script que corra cuatro programas y explique su código de salida: 0, 1 (excepción no
atrapada), 3 (`ExitOnOutOfMemoryError`) y 143 (`kill -TERM`).
- Verificar: el script imprime `exit=N` y la explicación de cada uno. En un comentario: qué serían 137 y 134 y por
  qué no los provocas en tu máquina.

**07 🟢 🎯 🎤 CPU al 100 %.** Con `CpuHog`, encuentra el hilo culpable de dos formas: con `ps -M` (macOS) o `top -H`
(Linux) más la conversión a hexadecimal, y con dos `jcmd Thread.print` comparando `cpu=`.
- En `NOTAS.md`: los comandos, el id del hilo en decimal y en hexadecimal, y la línea de código que gasta la CPU. En
  un comentario: por qué un solo thread dump no alcanza.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Debug remoto.** Arranca `Contention` con JDWP en el puerto 5005, conéctate con `jdb -attach` y con IntelliJ
(Remote JVM Debug), y pon un breakpoint dentro del `synchronized`.
- En `NOTAS.md`: qué pasa con los otros 49 hilos mientras estás detenido en el breakpoint (toma un thread dump desde
  otra terminal) y por qué eso es peligroso en producción. La diferencia entre `address=5005` y `address=*:5005` desde
  [9].

**09 🟡 Depurar el arranque.** Una víctima propia que falla en un bloque `static` al arrancar. Depúrala con
`suspend=y` y `stop in <clinit>`.
- Verificar: la sesión se detiene antes de que falle; `NOTAS.md` explica `ExceptionInInitializerError` y
  `NoClassDefFoundError` la segunda vez.

**10 🟡 🎯 Fuga de descriptores con sockets.** Una víctima nueva: un servidor que acepta conexiones y nunca las
cierra. Conecta 100 clientes que cierran su lado y observa las conexiones en `CLOSE_WAIT`.
- Verificar: `lsof -p <pid> -i` (o `netstat -an | grep CLOSE_WAIT`) cuenta 100; con `try-with-resources` en el
  servidor, 0. En un comentario: `CLOSE_WAIT` frente a `TIME_WAIT` y de qué lado está el error en cada uno.

**11 🟡 Tres thread dumps espaciados.** Un script que toma 5 thread dumps cada 2 s de una víctima y clasifica cada
hilo como "quieto" (misma pila en todos) o "moviéndose".
- Verificar: con `Deadlock`, los dos `transfer-*` salen quietos; con `Contention`, los `order-worker-*` cambian
  entre `BLOCKED` y `TIMED_WAITING`.

**12 🟡 `HeapDumpPath` en un directorio que no existe.** Corre `HeapLeak` con `HeapDumpPath` apuntando a un
directorio que no existe, a uno que sí y a un archivo con nombre fijo, dos veces seguidas.
- En `NOTAS.md`: qué archivo queda en cada caso y qué pasa la segunda vez con el nombre fijo (no sobrescribe). En un
  comentario: por qué en Kubernetes va en un volumen.

**13 🟡 🎯 🎤 Lento, parece colgado y la CPU baja.** Tres víctimas nuevas más `Deadlock`: contención en un
`ReentrantLock`, inanición de un pool de conexiones (10 conexiones, 50 hilos y una que nunca se devuelve) y un heap
casi lleno con pausas de GC.
- Verificar: un script que, con thread dumps y el log de GC, dice cuál de las cuatro es cada víctima. La respuesta
  de entrevista en `NOTAS.md`, con la repregunta: "¿y en un contenedor sin JDK?".

**14 🟡 `unable to create native thread`.** En un contenedor de Linux con `--pids-limit 200`, una víctima que crea un
hilo de plataforma por petición hasta fallar.
- Verificar: el mensaje `unable to create native thread`; con un pool acotado, o con hilos virtuales, no falla. En un
  comentario: `ulimit -u`, `ps -o nlwp` y por qué no se prueba fuera de un contenedor.

**15 🟡 Histograma con diferencias.** Un script que toma dos `GC.class_histogram` con N segundos de diferencia y
muestra las 10 clases que más crecieron.
- Verificar: con `HeapLeak`, `HeapLeak$Session` y `[B` aparecen primero; con `Contention`, nada crece.

**16 🟡 JFR en un incidente.** Graba 30 s de JFR de `PinnedVirtualThreads` modificada para que corra en bucle, y de
`CpuHog`, y lee los eventos con `jfr print` y `jfr summary`.
- Verificar: `jdk.VirtualThreadPinned` aparece en la primera; `jdk.ExecutionSample` apunta a `CpuHog.recalculate` en
  la segunda.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**17 🟠 🎯 🎤 Heap dump de una fuga, de punta a punta.** Con `HeapLeak` y los flags del apartado 7, analiza el
`.hprof` con Eclipse MAT o VisualVM.
- En `NOTAS.md`: el *dominator tree*, el *retained size* de `SESSIONS` y el camino a la raíz (GC root), con capturas
  o con la salida en texto. La explicación de *shallow* frente a *retained* (lección `memory`).

**18 🟠 Fuga de classloaders.** Con `MetaspaceLeak`, encuentra la fuga sin leer el código: `VM.classloader_stats`,
`VM.metaspace` y el histograma.
- En `NOTAS.md`: cuántos classloaders hay, cuántas clases carga cada uno y qué referencia los retiene. Escribe la
  versión que suelta el loader y demuestra que el metaspace se estabiliza.

**19 🟠 Contenedor sin JDK.** Una imagen distroless (o JRE) que corre `Deadlock`. Saca un thread dump sin modificar la
imagen.
- Verificar (Docker): con `docker run --pid=container:<id>` y una imagen con JDK, o con `kubectl debug --target` si
  tienes un clúster local (kind o minikube). En un comentario: por qué la versión de `jcmd` tiene que coincidir y qué
  pasa con el UID.

**20 🟠 🎤 OOMKilled frente a `OutOfMemoryError`.** En Docker, corre `HeapLeak` con `--memory=256m` dos veces: con
`-Xmx512m` y con `-XX:MaxRAMPercentage=75`.
- Verificar: la primera muere con exit 137 sin mensaje de Java (el OOM killer, `docker inspect` dice
  `OOMKilled: true`); la segunda con `Terminating due to java.lang.OutOfMemoryError` y exit 3. La respuesta de
  entrevista en `NOTAS.md`.

**21 🟠 🎯 🎤 Contar un incidente en cinco partes.** Elige dos víctimas, provoca su incidente y escribe el informe en
cinco partes (síntoma, evidencia, causa raíz, acción, verificación).
- Verificar: cada parte tiene un comando y su salida real; la verificación usa la **misma métrica** que el síntoma.
  Una versión oral de dos minutos para cada una.

**22 🟠 `hs_err_pid`.** Provoca una caída de la JVM (con `Unsafe` escribiendo en la dirección 0, o con
`-XX:+CrashOnOutOfMemoryError`) y lee el `hs_err_pid<pid>.log`.
- En `NOTAS.md`: las secciones del archivo (problemático, hilo, registros, memoria, flags) y qué buscarías primero. El
  código de salida (134).

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**23 🔴 Detector automático de deadlocks.** Un agente o un hilo de vigilancia dentro de la víctima que usa
`ThreadMXBean.findDeadlockedThreads` cada segundo y, si encuentra uno, escribe el thread dump y sale con un código
propio.
- Verificar: con `Deadlock` sale en menos de 2 s con el dump en un archivo; con `Contention` nunca sale. En un
  comentario: por qué no detecta un ciclo de semáforos.

**24 🔴 🎤 Sin herramientas: solo `/proc`.** En un contenedor de Linux sin JDK ni `ps`, diagnostica `CpuHog` y
`FdLeak` usando solo `/proc/<pid>/task/*/stat`, `/proc/<pid>/fd` y `/proc/<pid>/limits`.
- Verificar: un script que imprime el hilo con más tiempo de CPU (con su nombre, de `/proc/<pid>/task/*/comm`) y la
  cuenta de descriptores frente al límite.

**25 🔴 Un `jstack` propio.** Con la Attach API (`com.sun.tools.attach.VirtualMachine`), un programa que se adjunta a
otra JVM y ejecuta `Thread.print` (o carga un agente que lo haga).
- Verificar: su salida contiene lo mismo que `jcmd <pid> Thread.print` para `Deadlock`. En un comentario:
  `-XX:+EnableDynamicAgentLoading` y el aviso de agentes dinámicos de 21.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Forense JVM.** Una víctima en "producción" y solo puedes usar la CLI del JDK. Alguien (tú, en otra terminal,
o un compañero) elige al azar una víctima secreta, que combina dos síntomas: por ejemplo una fuga lenta más
contención, o CPU alta más descriptores. La corre con los flags de un servicio real.
- Requisitos: un script `forense.sh <pid>` que junte la evidencia sin detener la JVM más de lo necesario: 5 thread
  dumps espaciados, 2 histogramas, `VM.flags`, `VM.native_memory` si está activado, `lsof` y `GC.heap_info`. El
  script empaqueta todo en un directorio con fecha y escribe un primer diagnóstico automático (deadlock sí o no, hilo
  más caliente, clases que crecen, descriptores frente al límite). El heap dump solo se toma si el diagnóstico apunta
  a memoria, y se avisa que contiene datos.
- **Se verifica con:** un `check.sh` propio que corre `forense.sh` contra cuatro combinaciones de víctimas y comprueba
  que el diagnóstico automático acierta los dos síntomas de cada una; y en `NOTAS.md`, el informe en cinco partes de
  una de ellas.

[↑ Volver al índice](#índice)
