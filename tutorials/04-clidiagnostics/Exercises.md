# Ejercicios: mirar una JVM viva

<!-- toc -->
## Índice

- [Ejercicios: mirar una JVM viva](#ejercicios-mirar-una-jvm-viva)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Tutorial:** [`04-clidiagnostics`](README.md) · **Dónde se resuelven:** scripts en `tutorials/04-clidiagnostics/practice/`
> (uno por ejercicio, `exNN-<nombre>.sh`) y las respuestas en `NOTAS.md`; cada script, con sus comprobaciones al
> estilo de `check.sh` · **Víctimas:** [`22-cli-labs`](../../22-cli-labs/)
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra el tutorial · `[9]`/`[21]` = versión. Solo herramientas del `bin/` de la JDK, salvo los
> ejercicios que nombran MAT, JMC, VisualVM o async-profiler.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 "La app va lenta en producción: ¿qué miras primero?"** Arma el orden de comandos (`jcmd`, `jstat`, `Thread.print`,
JFR) y por qué ese orden.
- En `NOTAS.md`: la respuesta de entrevista con la salida de cada comando sobre `CpuHog`.

**02 🟢 Todas las banderas manejables.** Lista las banderas manejables de la JDK 21 y cambia tres en caliente sobre una víctima.
- Script: `ex02-manageable.sh` con las tres comprobaciones `jinfo -flag` antes y después.

**03 🟢 `jstat` en serie.** Corre `jstat -gcutil <pid> 500 20` sobre `HeapLeak` y explica cómo se llena el old gen.
- En `NOTAS.md`: la tabla y cuándo ocurrió cada GC.

**04 🟢 `VM.info`.** Lee las secciones de `jcmd <pid> VM.info` (versión, banderas, memoria, hilos, cgroup en Linux).
- En `NOTAS.md`: qué sección usarías para cada pregunta de un incidente.

**05 🟢 🎤 ¿Thread dump o heap dump?** Explica cuándo tomar cada uno, cuánto cuesta y qué responde.
- En `NOTAS.md`: la respuesta, con un ejemplo de cada uno sobre `Deadlock` y `HeapLeak`.

**06 🟢 Propiedades del sistema.** Encuentra con `jcmd` qué `file.encoding`, zona horaria y `java.io.tmpdir` usa la víctima.
- Script: `ex06-props.sh` con las tres comprobaciones.

**07 🟢 JFR desde el arranque.** Arranca una víctima con `-XX:StartFlightRecording=duration=10s,filename=start.jfr` y lee el
resumen.
- Script: `ex07-jfr-start.sh` que comprueba que el archivo existe y tiene eventos de GC.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 La fuga con MAT.** Toma un heap dump de `HeapLeak`, ábrelo en MAT y sigue el camino a la raíz de GC de `Session`.
- En `NOTAS.md`: el reporte de Leak Suspects y el dominador.

**09 🟡 🎤 ¿Cómo encuentras el hilo que consume CPU?** Con `CpuHog`, dos `Thread.print -e` y la diferencia de `cpu=`.
- Script: `ex09-cpu.sh` que imprime el nombre del hilo culpable (`price-recalc`). En `NOTAS.md`: la respuesta, también con
  `top -H` en Linux.

**10 🟡 Vistas de `jfr view`.** Graba 30 s de `CpuHog` y usa `hot-methods`, `allocation-by-class` y `thread-cpu-load`.
- En `NOTAS.md`: lo que dice cada vista.

**11 🟡 Un evento propio de JFR.** Escribe un `jdk.jfr.Event` para "pedido procesado" en una app pequeña y encuéntralo con
`jfr print`.
- Script: `ex11-event.sh` que graba y comprueba que aparece el evento.

**12 🟡 NMT en el tiempo.** `VM.native_memory baseline` y luego `summary.diff` sobre `DirectLeak`.
- En `NOTAS.md`: la categoría que crece y por qué no aparece en el heap.

**13 🟡 🎤 ¿Por qué el contenedor mata a la JVM si el heap está bien?** Usa NMT para repartir la memoria del proceso y explica
el límite del cgroup.
- En `NOTAS.md`: la respuesta con la salida de NMT (lección `memory`).

**14 🟡 JMX remoto.** Arranca una víctima con JMX remoto (`-Dcom.sun.management.jmxremote.port`, `rmi.port`, `hostname`) y
conéctate con jconsole o un cliente JMX propio.
- Casos: un cliente que lee el uso del heap por JMX.

**15 🟡 Metaspace que crece.** Usa `VM.metaspace` y `GC.class_histogram` sobre `MetaspaceLeak` para encontrar el loader que se
fuga.
- En `NOTAS.md`: los números en dos momentos y el culpable.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 async-profiler.** Un flame graph de CPU de `CpuHog` y uno de asignación de `HeapLeak`.
- En `NOTAS.md`: qué muestra cada uno y el método culpable.

**17 🟠 🎤 Un heap dump de 30 GB.** Cómo tomarlo y analizarlo sin tumbar el servicio (tiempo, disco, `-gz`, `jhsdb` sobre un
core, MAT en modo *headless*).
- En `NOTAS.md`: la respuesta paso a paso.

**18 🟠 Comparar dos dumps.** Dos heap dumps de `HeapLeak` con un minuto de diferencia, comparados en MAT.
- En `NOTAS.md`: el histograma de diferencias.

**19 🟠 jhsdb sobre un core.** En Linux (o en un contenedor), genera un core de una víctima y léelo con `jhsdb`.
- En `NOTAS.md`: los comandos y la salida de `jhsdb jstack --core`.

**20 🟠 JFR continuo.** Configura una grabación continua con `maxage` y `maxsize` y vuélcala solo cuando pase algo (`JFR.dump`).
- Script: `ex20-continuous.sh` que comprueba que el volcado tiene los últimos minutos.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Cuéntame un incidente de memoria.** Con `HeapLeak`, del síntoma al arreglo, contado en cinco partes (tutorial
`05-clidebug`) con la evidencia de las herramientas.
- En `NOTAS.md`: el relato completo.

**22 🔴 Lo mismo en Java 8 y 11.** Repite las secciones 3, 5 y 6 con la JDK 8 y 11 y anota qué cambia (lección `versions`).
- En `NOTAS.md`: la tabla de equivalencias.

**23 🔴 Un agente de diagnóstico.** Un agente (lección `agents`) que, al recibir una señal o por JMX, haga un histograma y un
thread dump.
- Casos: el agente cargado en caliente produce los dos archivos.

**24 🔴 Diagnóstico en un contenedor.** Corre una víctima en Docker y diagnóstícala desde afuera y desde adentro (`jcmd` en el
contenedor, `docker exec`).
- En `NOTAS.md`: qué funcionó en cada lado y por qué.

**25 🔴 Hilos virtuales en un dump.** Un thread dump JSON de `PinnedVirtualThreads` con miles de hilos virtuales, y un script que
cuente cuántos están fijados.
- Script: `ex25-virtual.sh` que cuenta hilos virtuales por estado.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Tablero de una JVM en la terminal.** Un script que, con solo `jcmd` y `jstat`, muestra cada pocos segundos heap, GC, hilos,
clases cargadas y la grabación JFR de una app víctima, y avisa cuando el old gen crece entre ciclos.
- Requisitos: `tablero.sh <pid>` que refresca cada N segundos; columnas de heap usado, % old, GC jóvenes y completos,
  hilos, clases; una grabación JFR continua que vuelca al detectar crecimiento del old gen tras tres GC completos.
- **Se verifica con:** un `check.sh` que corre el tablero contra `HeapLeak` (detecta el crecimiento y vuelca la
  grabación) y contra una víctima estable (no avisa).

[↑ Volver al índice](#índice)
