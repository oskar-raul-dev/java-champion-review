# 01 · `httpraw` — HTTP desde un socket

<!-- toc -->
## Índice

- [01 · `httpraw` — HTTP desde un socket](#01--httpraw--http-desde-un-socket)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. HTTP/1.1 es texto sobre TCP](#1-http11-es-texto-sobre-tcp)
    - [2. El cuerpo: `Content-Length` o `chunked`](#2-el-cuerpo-content-length-o-chunked)
    - [3. Keep-alive y cierre](#3-keep-alive-y-cierre)
    - [4. El modelo de hilos](#4-el-modelo-de-hilos)
    - [5. Los servidores del JDK](#5-los-servidores-del-jdk)
    - [6. HTTP/2 y HTTP/3 en concepto](#6-http2-y-http3-en-concepto)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `11-web` · **Paquete:** `dev.raul.oskar.learning.java.httpraw` · **Lección:** 50 de 79
**Enlaces:** [temario](../../Temario.md#11--httpraw--http-desde-un-socket) · [ejercicios](../../../11-web/src/main/java/dev/raul/oskar/learning/java/httpraw/Exercises.md) · [código](../../../11-web/src/main/java/dev/raul/oskar/learning/java/httpraw/) · [pruebas](../../../11-web/src/test/java/dev/raul/oskar/learning/java/httpraw/HttprawTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué es HTTP visto desde un socket: un servidor HTTP/1.1 escrito a mano sobre `ServerSocket` que lee la línea de
petición, las cabeceras y el cuerpo (`Content-Length` o en trozos), responde y mantiene la conexión viva. Con el mismo
servidor sobre un pool de hilos y sobre hilos virtuales, los servidores que trae el JDK (`HttpServer` y el
`SimpleFileServer` de `jwebserver`) y una mirada a HTTP/2 y HTTP/3. Es la base de `servlets`: lo que Tomcat hace
antes de llamar a tu servlet.

[↑ Volver al índice](#índice)

## Teoría

### 1. HTTP/1.1 es texto sobre TCP

Una petición es una **línea de petición** (`POST /pedidos HTTP/1.1`), **cabeceras** (`Nombre: valor`, una por línea),
una **línea vacía** y el **cuerpo**. Las líneas terminan en CRLF (`\r\n`), y la cabecera va en ISO-8859-1. Los nombres
de cabecera no distinguen mayúsculas (`HttpRequest` usa un `TreeMap` con `CASE_INSENSITIVE_ORDER`). `HttpParser.read`
lo hace byte por byte (`requestLineHeadersAndAContentLengthBody`). La respuesta tiene la misma forma, con una **línea
de estado** (`HTTP/1.1 200 OK`). Una petición que no se entiende es un **400**, y una excepción del manejador, un
**500** (`errorsBecomeStatusCodes`).

### 2. El cuerpo: `Content-Length` o `chunked`

- **`Content-Length: 8`**: el receptor lee exactamente 8 bytes. Hay que saber el tamaño antes de empezar a mandar.
- **`Transfer-Encoding: chunked`**: el cuerpo va en trozos, cada uno con su tamaño en **hexadecimal**, y un trozo de
  tamaño 0 lo termina. Puede haber extensiones (`4;ext=1`) y cabeceras finales (`aChunkedBodyIsReassembled`). Sirve
  cuando no se sabe el tamaño: una respuesta que se genera mientras se manda.
  `aChunkedResponseOnTheWireAndThroughHttpClient` muestra los trozos tal como viajan (`4\r\nuno \r\n`… `0\r\n\r\n`), y
  cómo el `HttpClient` del JDK los junta.

### 3. Keep-alive y cierre

En **HTTP/1.1**, la conexión queda abierta por defecto para la siguiente petición (**keep-alive**). Se cierra con
`Connection: close`. En **HTTP/1.0** es al revés: se cierra salvo `Connection: keep-alive`
(`http10ClosesUnlessAskedAndGarbageIsABadRequest`). `RawServer.serve` repite petición y respuesta en la misma conexión
hasta que alguna pide cerrar; después, el cliente lee `-1`
(`keepAliveServesSeveralRequestsOnOneConnection`). Por eso los delimitadores del cuerpo son obligatorios: sin ellos no
se sabría dónde empieza la siguiente petición.

### 4. El modelo de hilos

`RawServer` recibe el `ExecutorService` que atiende las conexiones: un hilo por conexión mientras dure.
`virtualThreadsServeSlowRequestsConcurrently` manda 100 peticiones que tardan 200 ms cada una:

| Executor | Tiempo | Por qué |
|---|---|---|
| Pool de 10 hilos de plataforma | ≥ 1.8 s | 10 tandas de 200 ms: los hilos esperan bloqueados |
| Hilos virtuales | < 1.5 s (unos 0.3 s) | Las 100 esperan a la vez; un hilo bloqueado no ocupa un hilo del sistema |

Con hilos virtuales [21], el modelo simple de "un hilo por petición" vuelve a escalar sin pasar a NIO con selectores.
NIO (un hilo, muchas conexiones no bloqueantes) es el modelo de Netty y del conector de Tomcat: el `Selector` está en
la lección `sockets`, y el mismo servidor HTTP con NIO es el ejercicio 10.

### 5. Los servidores del JDK

- **`com.sun.net.httpserver.HttpServer`** (módulo `jdk.httpserver`, desde Java 6) hace el HTTP por ti: registras un
  manejador por contexto y le pones el executor que quieras (`theBuiltInHttpServer`, con hilos virtuales).
- **`SimpleFileServer`** [18] sirve archivos estáticos de un directorio, con `Content-Type` y 404. Es la API detrás de
  la herramienta **`jwebserver`** (JEP 408, `theSimpleFileServerBehindJwebserver`).

→ [JEP 408: Simple Web Server][jep408]

### 6. HTTP/2 y HTTP/3 en concepto

- **HTTP/2** es binario y **multiplexa** muchas peticiones en una sola conexión TCP, con cabeceras comprimidas (HPACK).
  Ya no hace falta abrir varias conexiones ni hay bloqueo de cabeza de línea a nivel HTTP. Cambia el modelo del
  servidor: una conexión ya no es una petición. El `HttpClient` del JDK lo habla y negocia la versión (ejercicio 17).
- **HTTP/3** va sobre **QUIC** (UDP), para evitar el bloqueo de cabeza de línea que TCP sigue teniendo: un paquete
  perdido frena todos los flujos de una conexión HTTP/2.

→ [RFC 9112: HTTP/1.1][rfc9112]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 11-web/pom.xml exec:java -Dlesson=httpraw              # una petición a mano y la respuesta en bruto
./mvnw -f 11-web/pom.xml test -Dtest='HttprawTest'                # las pruebas (unos 3 s)
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `HttpRequest.java` y `HttpParser.java`: leer HTTP.
2. `HttpResponse.java`: escribirlo, completo o en trozos.
3. `RawServer.java`: el bucle de keep-alive y el executor.
4. `JdkServers.java`; luego `HttprawTest.java`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `HttpRequest.java`, `HttpParser.java` | Leer petición, cabeceras y cuerpo | `read`, `chunked`, `line`, `keepAlive` | `HttprawTest.Parsing` |
| `HttpResponse.java` | Escribir con `Content-Length` o en trozos | `text`, `streamed`, `writeTo` | `HttprawTest.OverASocket` |
| `RawServer.java` | Servidor sobre `ServerSocket` con keep-alive | `serve`, `port` | `HttprawTest.OverASocket` |
| `JdkServers.java` | `HttpServer` y `SimpleFileServer` | `hello`, `files` | `HttprawTest.JdkHttpServers` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [RFC 9112: HTTP/1.1][rfc9112] y [RFC 9110: semántica de HTTP][rfc9110] (rfc-editor.org).
- [JEP 408][jep408] (openjdk.org) y [`com.sun.net.httpserver`][httpserver] (docs.oracle.com, Java SE 21).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 9 pruebas (`HttprawTest`); 25 ejercicios (6 🎤) y su ⚡ (mini servlet container); 0 resueltos en
  `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[rfc9112]: https://www.rfc-editor.org/rfc/rfc9112
[rfc9110]: https://www.rfc-editor.org/rfc/rfc9110
[jep408]: https://openjdk.org/jeps/408
[httpserver]: https://docs.oracle.com/en/java/javase/21/docs/api/jdk.httpserver/com/sun/net/httpserver/package-summary.html
