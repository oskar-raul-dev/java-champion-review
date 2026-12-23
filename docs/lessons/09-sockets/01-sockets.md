# 01 · `sockets` — Cliente-servidor bloqueante frente a I/O asíncrono

<!-- toc -->
## Índice

- [01 · `sockets` — Cliente-servidor bloqueante frente a I/O asíncrono](#01--sockets--cliente-servidor-bloqueante-frente-a-io-asíncrono)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. TCP desde Java](#1-tcp-desde-java)
    - [2. Diseño de protocolo: framing](#2-diseño-de-protocolo-framing)
    - [3. Los seis modelos de servidor](#3-los-seis-modelos-de-servidor)
    - [4. NIO: el reactor](#4-nio-el-reactor)
    - [5. NIO.2: el proactor](#5-nio2-el-proactor)
    - [6. Hilos virtuales: lo bloqueante vuelve a escalar](#6-hilos-virtuales-lo-bloqueante-vuelve-a-escalar)
    - [7. Medido](#7-medido)
    - [8. Por debajo y por encima](#8-por-debajo-y-por-encima)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `09-sockets` (multi-módulo: `protocol`, `server`, `client`, `load-generator`) · **Paquete:**
`dev.raul.oskar.learning.java.sockets.*` · **Lección:** 46 de 79
**Enlaces:** [temario](../../Temario.md#09--sockets--cliente-servidor-bloqueante-frente-a-io-asíncrono) · [ejercicios](../../../09-sockets/Exercises.md) · [código](../../../09-sockets/) · [pruebas](../../../09-sockets/load-generator/src/test/java/dev/raul/oskar/learning/java/sockets/loadgenerator/SocketsTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo se escribe un servidor TCP en Java y por qué hay seis formas de hacerlo: el mismo servidor de eco en los seis
modelos (iterativo, hilo por conexión, pool acotado, NIO con `Selector`, NIO.2 asíncrono e hilos virtuales), con un
protocolo propio que resiste las lecturas parciales y un generador de carga que los mide.

[↑ Volver al índice](#índice)

## Teoría

### 1. TCP desde Java

- `ServerSocket(puerto, backlog)` escucha. El sistema completa el *handshake* y deja las conexiones en la cola del
  **backlog** hasta que `accept()` las toma. Un servidor que no llama a `accept` igual deja conectar a los primeros
  (`theIterativeServerMakesTheSecondClientWait`).
- Plazos: el de conexión va en `connect(dirección, ms)`, porque un host que no responde tarda lo que diga el sistema
  operativo; el de lectura es `SO_TIMEOUT` (`EchoClient`, `theReadTimeoutCutsAServerThatNeverAnswers`).
- `TCP_NODELAY` apaga el algoritmo de Nagle, que retrasa los paquetes chicos para juntarlos: para un protocolo de
  mensajes cortos, latencia de más.
- **Cierre parcial** (`shutdownOutput`): "ya no escribo, sigo leyendo". El otro lado ve el fin del flujo, termina y
  cierra lo suyo (`aHalfCloseLetsTheServerFinishAndCloseItsSide`).
- Estados que se ven con `ss -tan` o `netstat -an`: **`TIME_WAIT`** en el lado que cierra primero (normal, dura unos
  minutos) y **`CLOSE_WAIT`** en el lado que recibió el cierre y nunca cerró el suyo (siempre un error de código,
  tutorial `clidebug`).

### 2. Diseño de protocolo: framing

TCP es un **flujo de bytes, no de mensajes**. Un `write` de 100 bytes puede llegar en dos `read`, y dos mensajes,
en uno. El protocolo tiene que marcar dónde termina cada mensaje:

- **Delimitador** (`\n`): simple y legible, pero hay que escapar el delimitador dentro del mensaje.
- **Longitud prefijada** (`Frames`): un `int` big endian con la longitud y luego los bytes UTF-8. `Frames.read` usa
  `readFully` para juntar las lecturas parciales, distingue un cierre limpio entre mensajes de uno a la mitad
  (`aCloseInTheMiddleOfAFrameIsAnError`) y rechaza longitudes absurdas **antes** de reservar memoria
  (`absurdLengthsAreRejectedBeforeAllocating`). Sin tope, una longitud de 2 GB hace reservar 2 GB.

En E/S no bloqueante no hay `readFully`. `FrameDecoder` acumula lo recibido por conexión y entrega los mensajes
completos. `anyWayOfSlicingTheStreamGivesTheSameMessages` corta 500 mensajes en pedazos al azar y recupera los
mismos. `ObjectInputStream` sobre la red es mala idea: deserializa clases arbitrarias del classpath con bytes que no
controlas (ejercicio 9).

### 3. Los seis modelos de servidor

| Modelo | Clase | Hilos | Techo |
|---|---|---|---|
| 1. Iterativo | `IterativeServer` | 1 | Un cliente a la vez |
| 2. Hilo por conexión | `ThreadPerConnectionServer` | Uno de plataforma por conexión | Memoria de pilas e hilos del sistema |
| 3. Pool con cola acotada | `BoundedPoolServer` | Fijo (16) + cola (64) | Las conexiones largas lo agotan: rechaza el resto |
| 4. NIO con `Selector` [1.4] | `NioSelectorServer` | 1 (reactor) | Nada puede bloquear en el bucle; código complejo |
| 5. NIO.2 asíncrono [7] | `AsyncServer` | Un pool chico | Callbacks; una escritura pendiente por canal |
| 6. Hilos virtuales [21] | `VirtualThreadServer` | Uno virtual por conexión | Pinning en 21 (`synchronized` alrededor de E/S) |

Los modelos 1, 2, 3 y 6 comparten el mismo código bloqueante (`BlockingEcho.serve`): solo cambia **quién** lo
ejecuta. `everyModelEchoesWhatItReceives` y `aFrameSentByteByByteStillArrivesWhole` prueban el mismo contrato en los
seis.

### 4. NIO: el reactor

`NioSelectorServer` es un **reactor**: un hilo espera eventos de todas las conexiones con `selector.select()` y
reacciona a cada uno sin bloquearse. Cada `SelectionKey` lleva su estado (`FrameDecoder` y una cola de salida). Los
detalles que hacen falta para que funcione:

- `OP_ACCEPT` para conexiones nuevas, `OP_READ` siempre, `OP_WRITE` **solo** mientras haya algo pendiente: el socket
  casi siempre se puede escribir, y pedir `OP_WRITE` sin nada que escribir hace girar el bucle en vacío.
- `read` devuelve lo que haya (puede ser medio mensaje) y `-1` si el cliente cerró.
- `write` puede escribir menos de lo pedido si el búfer del socket está lleno; lo que queda espera el próximo
  `OP_WRITE`.

### 5. NIO.2: el proactor

`AsyncServer` usa `AsynchronousServerSocketChannel` con `CompletionHandler`, el patrón **proactor**. En lugar de "ya
se puede leer" (reactor), el aviso es "ya se leyó en tu búfer", en un hilo del `AsynchronousChannelGroup`. La regla
que más muerde: **una sola escritura pendiente por canal** (si no, `WritePendingException`), por eso cada sesión
encola sus tramas y escribe la siguiente en el `completed` de la anterior. En Linux no hay AIO de sockets real: el JDK
lo emula con epoll y un pool.

### 6. Hilos virtuales: lo bloqueante vuelve a escalar

`VirtualThreadServer` es el modelo 2 con hilos virtuales: el mismo código bloqueante, y cuando un hilo virtual espera
el socket, se desmonta y su carrier atiende a otro. Es posible porque desde 13 `Socket` está reimplementado sobre NIO
(JEP 353) y sabe estacionar al hilo virtual. `virtualThreadsDoNotCostAnOsThreadPerConnection` lo mide: con 300
conexiones abiertas, el modelo 2 suma 300 hilos del sistema y el 6, unos pocos (los carriers).

→ [JEP 353: Reimplement the Legacy Socket API][jep353] · [JEP 444: Virtual Threads][jep444]

### 7. Medido

`load-generator` (`Main`) corre la misma carga contra cada modelo: 200 conexiones simultáneas y 20 ecos cada una.
Medido en la máquina donde se escribió la lección (8 núcleos, Zulu 21.0.12, macOS):

| Modelo | Errores | p50 | p99 | Mensajes/s |
|---|---|---|---|---|
| Hilo por conexión | 0 | 3.3 ms | 11.1 ms | 25,000 |
| Pool acotado (16 + 64) | **120** | 0.3 ms | 22.7 ms | 21,000 |
| NIO con `Selector` | 0 | 2.3 ms | 6.0 ms | 52,000 |
| NIO.2 asíncrono | 0 | 1.1 ms | 34.6 ms | 68,000 |
| Hilos virtuales | 0 | 2.2 ms | 2.7 ms | 75,000 |

El pool acotado rechaza 120 de 200 conexiones: una conexión retiene su hilo mientras esté abierta
(`aBoundedPoolRejectsWhatDoesNotFitInThreadsPlusQueue`). Sirve para peticiones cortas, no para conexiones largas. Los
números cambian con la máquina y la corrida; lo estable es la forma. El iterativo no entra en la tabla: con
conexiones simultáneas solo atiende a una.

### 8. Por debajo y por encima

- **Por debajo**: `select` y `poll` (lineales en el número de sockets), `epoll` en Linux y `kqueue` en macOS
  (escalables), IOCP en Windows. `Selector` elige el del sistema.
- **Por encima**: **Netty** (`EventLoop`, `ChannelPipeline`, `ByteBuf` con conteo de referencias, decodificadores ya
  hechos como `LengthFieldBasedFrameDecoder`) y Apache MINA. Resuelven lo que el JDK deja a cada uno: framing,
  contrapresión, TLS con `SSLEngine` y reactores múltiples (ejercicio 20).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
(cd 09-sockets && ./mvnw verify)                                              # los cuatro módulos (tiene su propio mvnw)
(cd 09-sockets && ./mvnw -q install -DskipTests && ./mvnw -q -pl load-generator exec:java -Dlesson=sockets.loadgenerator)   # la tabla
(cd 09-sockets && ./mvnw -q -pl server exec:java -Dlesson=sockets.server -Dexec.args="NIO_SELECTOR --serve")              # un servidor vivo
(cd 09-sockets && ./mvnw -q -pl client exec:java -Dlesson=sockets.client -Dexec.args="127.0.0.1 <puerto> hola")           # su cliente
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `protocol`: `Frames.java` y `FrameDecoder.java`, con `ProtocolTest`.
2. `server`: `BlockingEcho.java` y los modelos bloqueantes; luego `NioSelectorServer.java` y `AsyncServer.java`.
3. `client`: `EchoClient.java`.
4. `load-generator`: `LoadGenerator.java` y `SocketsTest.java`; luego la tabla con `Main`.

[↑ Volver al índice](#índice)

## Mapa del código

| Módulo / archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `protocol/Frames.java` | Longitud prefijada bloqueante, tope de tamaño | `write`, `read`, `encode`, `MAX_FRAME_BYTES` | `ProtocolTest` |
| `protocol/FrameDecoder.java` | Decodificación incremental para NIO | `feed` | `ProtocolTest` |
| `server/EchoServer.java` | El contrato y los seis modelos | `Model`, `start`, `connectionsServed` | `ServersTest` |
| `server/BlockingEcho.java`, `AbstractBlockingServer.java` | Atención bloqueante y bucle de `accept` | `serve`, `handle` | `ServersTest` |
| `server/IterativeServer.java`, `ThreadPerConnectionServer.java`, `BoundedPoolServer.java`, `VirtualThreadServer.java` | Modelos 1, 2, 3 y 6 | `handle` | `ServersTest`, `SocketsTest` |
| `server/NioSelectorServer.java` | Reactor con `Selector` | `loop`, `read`, `write` | `ServersTest`, `SocketsTest` |
| `server/AsyncServer.java` | Proactor con `CompletionHandler` | `Session`, `readNext`, `writeNext` | `ServersTest`, `SocketsTest` |
| `client/EchoClient.java` | Plazos de conexión y de lectura, cierre parcial | `echo`, `finishWriting`, `serverClosed` | `SocketsTest` |
| `load-generator/LoadGenerator.java` | Carga con N conexiones simultáneas y percentiles | `run`, `Report`, `percentile` | `SocketsTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [JEP 353][jep353] y [JEP 444][jep444] (openjdk.org): `Socket` sobre NIO e hilos virtuales.
- [`java.nio.channels`][nio-channels] (docs.oracle.com, Java SE 21): `Selector`, canales y canales asíncronos.

**Artículos y libros**

- [Dan Kegel, *The C10K problem*][c10k]: el artículo que dio nombre al problema.
- [Netty: guía de usuario][netty]: el framework de referencia sobre NIO.
- W. Richard Stevens, *UNIX Network Programming*, vol. 1: TCP, backlog, `TIME_WAIT` y los modelos de E/S.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código en cuatro módulos y 33 pruebas (`ProtocolTest`, `ServersTest`, `SocketsTest`, estables en tres
  corridas); 25 ejercicios (6 🎤) y su ⚡ (chat en los seis modelos); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[jep353]: https://openjdk.org/jeps/353
[jep444]: https://openjdk.org/jeps/444
[nio-channels]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/channels/package-summary.html
[c10k]: http://www.kegel.com/c10k.html
[netty]: https://netty.io/wiki/user-guide-for-4.x.html
