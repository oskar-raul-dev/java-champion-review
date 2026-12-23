# Ejercicios: cliente-servidor bloqueante frente a I/O asíncrono

<!-- toc -->
## Índice

- [Ejercicios: cliente-servidor bloqueante frente a I/O asíncrono](#ejercicios-cliente-servidor-bloqueante-frente-a-io-asíncrono)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `sockets` · **Guía:** [`docs/lessons/09-sockets/01-sockets.md`](../docs/lessons/09-sockets/01-sockets.md) ·
> **Dónde se resuelven:** en el módulo que corresponda, en un paquete `practice`
> (`protocol/.../sockets/protocol/practice/ExNN<Nombre>.java`, `server/.../sockets/server/practice/…`,
> `client/…`, `load-generator/…`), con su prueba en el espejo de `src/test`. **Correr:**
> `(cd 09-sockets && ./mvnw verify)` o un módulo con `./mvnw -pl server -am test -Dtest='**/practice/*Test'`.
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[1.4]`/`[7]`/`[13]`/`[21]` = versión de Java. Esta lección no es de la ruta
> corta: no tiene 🎯. Las pruebas usan el puerto 0 (uno libre) y plazos en todos los sockets; las mediciones van con
> márgenes amplios y `@Tag("slow")`. Lo que necesita `ss`, `netstat` o `lsof` se anota en `NOTAS.md`.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 TCP no tiene mensajes.** Demuestra que un `write` de 1,000 bytes puede llegar en varios `read` y que dos
`write` pueden llegar en uno, y por qué el framing es obligatorio.
- Firma: `static List<Integer> readSizes(Socket s, int total)` (los tamaños de cada `read`)
- Casos: con un emisor que escribe de a 1 byte con pausas, el receptor ve muchos `read`; con dos `write` seguidos sin
  pausa, a veces uno solo. En un comentario: qué rompe un protocolo que supone "un `read` = un mensaje".

**02 🟢 Framing por delimitador.** Un protocolo de líneas (`\n`) con `BufferedReader`/`PrintWriter`, y el problema de
un mensaje que contiene `\n`.
- Firma: `final class LineProtocol` con `write`/`read`
- Casos: ida y vuelta de mensajes simples; un mensaje con `\n` se parte en dos (la prueba lo muestra); el arreglo con
  escape o con longitud prefijada.

**03 🟢 Opciones del socket.** Lee y cambia `SO_TIMEOUT`, `TCP_NODELAY`, `SO_KEEPALIVE`, `SO_REUSEADDR`, `SO_LINGER` y
los tamaños de búfer, y explica cada uno.
- Casos: una prueba por opción que la cambia y la lee; en un comentario por opción, cuándo la tocarías.

**04 🟢 Backlog.** Un servidor que nunca llama a `accept` con backlog 5: ¿cuántos clientes logran conectar?
- Casos: los primeros conectan (el sistema completa el handshake); los siguientes esperan o fallan según el sistema
  (anota lo que ves en macOS o Linux en un comentario).

**05 🟢 🎤 Timeout de conexión frente a timeout de lectura.** Pruébalos por separado: un host que no responde al
handshake y un servidor que acepta pero no contesta.
- Casos: la conexión con `connect(addr, 500)` falla en ~0.5 s; sin plazo tarda lo que diga el sistema (no lo pruebes,
  anótalo); la lectura con `SO_TIMEOUT` lanza `SocketTimeoutException`.

**06 🟢 Cliente del eco.** Usa `EchoClient` contra cada modelo con `Main --serve` corriendo en otra terminal, y mide
el tiempo de 1,000 ecos seguidos.
- En `NOTAS.md`: los comandos y los tiempos por modelo.

**07 🟢 Cierre parcial.** Un cliente que manda un pedido y cierra su escritura (`shutdownOutput`), y un servidor que
procesa todo lo recibido y responde un resumen antes de cerrar.
- Casos: el servidor lee hasta el fin del flujo y el cliente recibe la respuesta completa; sin el cierre parcial, el
  servidor no sabe cuándo terminó el pedido.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Protocolo versionado.** Agrega al protocolo un byte de versión y un tipo de mensaje (`PING`, `ECHO`, `QUIT`) y
haz que el servidor rechace versiones que no conoce con un error claro.
- Firma: `sealed interface Message` con records por tipo y `encode`/`decode`
- Casos: ida y vuelta de cada tipo; una versión desconocida da un mensaje de error y cierra; `QUIT` cierra limpio.

**09 🟡 🎤 ¿Por qué no `ObjectInputStream` en la red?** Muestra con una prueba qué hace `readObject` con bytes que no
controlas (ejecuta constructores y `readObject` de clases del classpath) y cómo lo limita un `ObjectInputFilter` [9].
- Casos: un filtro que solo admite tus records rechaza otra clase; en un comentario, las vulnerabilidades de
  deserialización (lección `serialization`).

**10 🟡 Servidor con pool y rechazo explícito.** Cambia `BoundedPoolServer` para que, en lugar de cerrar la conexión
sin decir nada, responda una trama `BUSY` antes de cerrar.
- Casos: con más conexiones que hilos + cola, los rechazados reciben `BUSY`; los aceptados reciben su eco.

**11 🟡 El reactor con varios hilos.** Un `NioSelectorServer` con un selector para `accept` y N selectores de trabajo
(reactor principal y subreactores, como el *boss* y los *workers* de Netty).
- Casos: las conexiones se reparten entre los N selectores (cuéntalas); con 500 conexiones, sin errores.

**12 🟡 `CompletionHandler` frente a `Future`.** Reescribe la lectura de `AsyncServer` con `Future<Integer>` y
`get()`, y explica por qué se vuelve bloqueante.
- Casos: la versión con `Future` funciona pero ocupa un hilo por conexión esperando el `get`; con 200 conexiones,
  mide los hilos.

**13 🟡 🎤 Hilos virtuales y `synchronized`.** Introduce un `synchronized` alrededor de la lectura del socket en
`VirtualThreadServer` y mide el efecto en Java 21 (pinning, lección `loom`).
- Casos: con 200 conexiones simultáneas, el throughput cae al número de carriers; con `ReentrantLock`, no. En un
  comentario: por qué en 24+ ya no pasa.

**14 🟡 Heartbeat.** Un cliente que manda un `PING` cada segundo y un servidor que cierra las conexiones que no
mandaron nada en 3 s.
- Casos: un cliente con heartbeat sigue conectado; uno que se calla es desconectado en ~3 s; con `ManualClock` donde
  se pueda.

**15 🟡 Reconexión con backoff.** Un cliente que, si el servidor se cae, reintenta conectar con backoff exponencial y
jitter (lección `resilience`) y reanuda.
- Casos: el servidor se detiene y vuelve 2 s después; el cliente se reconecta y el siguiente eco funciona.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 `TIME_WAIT` y `CLOSE_WAIT`.** Provoca muchas conexiones en `TIME_WAIT` (quien cierra primero) y en
`CLOSE_WAIT` (un servidor que nunca cierra su lado), y obsérvalas con `netstat -an` o `ss -tan`.
- En `NOTAS.md`: los comandos, las cuentas y por qué `CLOSE_WAIT` siempre es un error de tu código (tutorial
  `clidebug`).

**17 🟠 🎤 C10K con un solo modelo.** Lleva `VirtualThreadServer` a 10,000 conexiones simultáneas en tu máquina y anota
qué límite aparece primero (descriptores, puertos efímeros, memoria).
- Casos: el generador abre 10,000 (`ulimit -n` subido en la prueba o documentado); en `NOTAS.md`, los límites y cómo
  se suben. La respuesta de entrevista: "¿hilo por conexión, NIO o hilos virtuales?".

**18 🟠 Escritura lenta en NIO.** Un cliente que no lee nunca y un servidor NIO que le sigue escribiendo: muestra que
`OP_WRITE` evita bloquear el reactor y que la cola de salida debe tener un límite.
- Casos: sin límite, la memoria del servidor crece; con límite, la conexión lenta se cierra y las demás no se afectan.

**19 🟠 Zero-copy.** Sirve un archivo grande con `FileChannel.transferTo` frente a leer y escribir con un búfer, y mide.
- Casos: los dos entregan los mismos bytes (checksum); los tiempos en un comentario (`sendfile` por debajo).

**20 🟠 Netty en el radar.** Escribe el mismo eco con Netty 4.2 (fija la versión en `docs/Versions.md`) y compáralo con
`NioSelectorServer`: `EventLoop`, `ChannelPipeline`, `ByteBuf`, el decodificador de longitud prefijada.
- Casos: el generador de carga funciona igual contra los dos; en `NOTAS.md`, qué resuelve Netty que el JDK no.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Diseña un servidor de chat para 100,000 conexiones.** Arquitectura, modelo de E/S, memoria por conexión,
difusión a una sala de 10,000, contrapresión con clientes lentos y qué pasa con dos instancias.
- En `NOTAS.md`: la respuesta de entrevista con números (memoria por conexión medida con tu servidor).

**22 🔴 UDP.** Un servicio de "precio actual" por `DatagramSocket` y por `DatagramChannel` no bloqueante, con
pérdida y reordenamiento simulados.
- Casos: el cliente tolera paquetes perdidos (reintento con número de secuencia); en un comentario, JEP 373 [15].

**23 🔴 Proxy TCP.** Un proxy que reenvía bytes entre un cliente y un servidor en los dos sentidos, con NIO, sin
interpretar el protocolo.
- Casos: el eco funciona a través del proxy; cerrar un lado cierra el otro; 200 conexiones a la vez.

**24 🔴 TLS.** Agrega TLS al eco con `SSLServerSocket` y un certificado propio generado con `keytool` (tutorial
`climisc`), y a la versión NIO con `SSLEngine`.
- Casos: el cliente TLS funciona; uno sin TLS recibe un error de handshake; en `NOTAS.md`, por qué `SSLEngine` con NIO
  es difícil.

**25 🔴 Medir cada modelo de verdad.** Extiende `LoadGenerator` con conexiones que se mantienen abiertas y mandan un
mensaje cada X ms (carga sostenida), y mide p50, p99, hilos y memoria de cada modelo con 1,000 conexiones.
- En `NOTAS.md`: la tabla con la máquina y la JDK.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Chat con protocolo binario propio en los seis modelos.** Un chat con salas, con un protocolo binario propio
(versión, tipo, longitud), implementado en los seis modelos de servidor, con un generador de carga y la tabla C10K.
- Firma: `sealed interface ChatMessage` (`Join`, `Leave`, `Say`, `Broadcast`, `Error`) en `protocol`; un
  `ChatServer` por modelo en `server`; un `ChatLoad` en `load-generator`.
- Requisitos: framing con longitud prefijada y versión; difusión a todos los de la sala sin que un cliente lento frene
  a los demás (cola de salida acotada por cliente: se descarta o se desconecta); apagado limpio; nada de
  `synchronized` alrededor de E/S.
- **Se verifica con:** pruebas funcionales iguales para los seis modelos (dos clientes se ven, uno que se va no rompe
  la sala, uno lento no frena a otro); y la tabla C10K en `NOTAS.md`: 100, 1,000 y 10,000 clientes por modelo, con
  hilos del sistema (`ThreadMXBean` y `ps -M` o `ps -L`), memoria (RSS) y latencia p99 de difusión. El iterativo y el
  pool acotado no llegan, y la tabla debe mostrarlo.

[↑ Volver al índice](#índice)
