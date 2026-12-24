# 03 · `networking` — Redes: sockets, NIO y `HttpClient`

<!-- toc -->
## Índice

- [03 · `networking` — Redes: sockets, NIO y `HttpClient`](#03--networking--redes-sockets-nio-y-httpclient)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Direcciones y DNS](#1-direcciones-y-dns)
    - [2. `URI` y `URL`](#2-uri-y-url)
    - [3. UDP](#3-udp)
    - [4. De `HttpURLConnection` a `HttpClient` [11]](#4-de-httpurlconnection-a-httpclient-11)
    - [5. HTTP/2](#5-http2)
    - [6. Proxies](#6-proxies)
    - [7. WebSocket](#7-websocket)
    - [8. TLS](#8-tls)
    - [9. Sockets de dominio Unix [16]](#9-sockets-de-dominio-unix-16)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `08-jdk-apis` · **Paquete:** `dev.raul.oskar.learning.java.networking` · **Lección:** 42 de 79
**Enlaces:** [temario](../../Temario.md#08--networking--redes-sockets-nio-y-httpclient) · [ejercicios](../../../08-jdk-apis/src/main/java/dev/raul/oskar/learning/java/networking/Exercises.md) · [código](../../../08-jdk-apis/src/main/java/dev/raul/oskar/learning/java/networking/) · [pruebas](../../../08-jdk-apis/src/test/java/dev/raul/oskar/learning/java/networking/NetworkingTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué trae el JDK para hablar por red además de TCP: direcciones y DNS, UDP y multicast, `HttpClient`, WebSocket, TLS y sockets de
dominio Unix. Los modelos de servidor sobre TCP están en [`sockets`](../09-sockets/01-sockets.md).

[↑ Volver al índice](#índice)

## Teoría

### 1. Direcciones y DNS

`InetAddress.getAllByName` pregunta al sistema y puede devolver varias direcciones, de IPv4 y de IPv6. La JVM guarda las respuestas
un tiempo (`networkaddress.cache.ttl`): un cambio de DNS tarda en verse.

Una dirección se escribe de muchas formas: `2130706433` es `127.0.0.1` (`aNumberIsAlsoAnAddress`). Por eso una lista de textos
prohibidos no detiene un ataque **SSRF**, en el que un usuario te hace pedir una URL interna. `Addresses.isPublic` resuelve primero y
revisa la dirección (`internalAddressesAreRejectedInAnyDisguise`). Entre la revisión y la conexión el DNS puede cambiar, así que en
producción se combina con un proxy de salida.

→ [`InetAddress`][inet]

### 2. `URI` y `URL`

- `URI` es sintaxis: valida, compara y resuelve sin tocar la red. `URL` es un localizador que sabe abrir conexiones.
- **`URL.equals` consulta el DNS** y da por iguales dos nombres con la misma dirección (`urlEqualsComparesResolvedHosts`).
- Los constructores de `URL` no validan (`urlAcceptsWhatUriRejects`) y están en desuso desde 20: se usa `URI.create(…).toURL()`.
- `resolve` sustituye lo que hay tras la última `/`: sin la barra final se pierde un tramo (`resolveDependsOnTheLastSlash`).

→ [`URI`][uri]

### 3. UDP

Un datagrama llega entero, repetido, desordenado o nunca. No hay conexión: `connect` en un `DatagramSocket` solo filtra remitentes.

- El silencio es ambiguo: ¿se perdió la pregunta, la respuesta, o no existe el producto? `StockBeacon.ask` reintenta, y puede
  hacerlo porque preguntar dos veces no cambia nada (`aDatagramGoesAndAnotherComesBack`).
- Lo que no cabe en el buffer **se descarta sin error** (`aSmallBufferCutsTheDatagramInSilence`).
- **Multicast**: un solo envío llega a todos los que se unieron al grupo (`multicastReachesEveryMemberOfTheGroup`). Funciona en una
  red local; en la nube casi nunca está permitido.

→ [`DatagramChannel`][datagram]

### 4. De `HttpURLConnection` a `HttpClient` [11]

| | `HttpURLConnection` [1.1] | `HttpClient` [11] |
|---|---|---|
| Un 404 | `FileNotFoundException`; el cuerpo, en `getErrorStream` | Una respuesta con código 404 |
| Tiempo máximo | Infinito si no se pone | Infinito si no se pone |
| Redirecciones | Las sigue | **No** las sigue, salvo que se pida |
| Asíncrono, HTTP/2, WebSocket | No | Sí |
| Pool | Global y oculto | Uno por cliente |

Las pruebas: `theOldClientThrowsOn404AndNeverTimesOut`, `theNewClientReturnsTheStatus` y `redirectsAreNotFollowedByDefault`.

- **Un cliente para toda la app**: el pool de conexiones y el hilo del selector viven dentro. Crear uno por petición pierde la
  reutilización. Desde 21 es `AutoCloseable`.
- **El tiempo máximo es obligatorio** en la práctica (`aSilentServerNeedsATimeout`).
- `sendAsync` lanza todas y luego se espera (`asyncRequestsTravelTogether`). En `PriceClient.prices`, el `toList()` intermedio es lo
  que evita hacerlas en serie: un stream es perezoso. Con hilos virtuales, `send` bloqueante es igual de barato y más fácil de leer.

→ [`HttpClient`][client] · [JEP 321][jep321]

### 5. HTTP/2

El cliente lo ofrece por defecto y decide el servidor. Sin TLS lo propone con `Upgrade: h2c`; con TLS se acuerda durante el saludo
(ALPN). `http2IsOfferedAndTheServerDecides` ve llegar la oferta y volver a HTTP/1.1, porque el `HttpServer` del JDK no lo habla. Su
ventaja es multiplexar: muchas peticiones a la vez por una sola conexión.

### 6. Proxies

Con un proxy, el cliente manda la URL **completa** en la primera línea y no resuelve el nombre: lo hace el proxy
(`aProxyReceivesTheWholeUrlAndResolvesTheName`, con un dominio que no existe). Para HTTPS pide un túnel con `CONNECT` y el proxy no ve
el contenido.

### 7. WebSocket

Empieza como HTTP con `Upgrade` y un 101; después, los dos lados mandan mensajes cuando quieren. El JDK trae solo el cliente, así
que `EchoWebSocket` implementa el mínimo del servidor: la respuesta firmada con SHA-1 y una constante del RFC, y las tramas. Lo que
manda el cliente va enmascarado.

El `Listener` tiene contrapresión: sin `request(1)` no llega el siguiente mensaje (`aWebSocketStartsAsHttpAndThenBothSidesTalk`).

→ [RFC 6455][ws]

### 8. TLS

TLS da tres cosas: nadie lee, nadie cambia y el servidor es quien dice ser. Usa las piezas de [`security`](04-security.md).

- `SSLContext` une un **KeyManager** (mi identidad) y un **TrustManager** (en quién confío). `PKIX path building failed` quiere decir que
  ninguna autoridad conocida firmó ese certificado (`anUnknownCertificateIsRejected`). Se arregla agregando la autoridad al almacén
  de confianza, no con un TrustManager que acepta todo.
- **`SSLSocket` no comprueba el nombre del host** si no se le pide con `setEndpointIdentificationAlgorithm("HTTPS")`
  (`aPlainSslSocketDoesNotCheckTheName`): valida el certificado, pero no que sea de ese sitio. `HttpClient` sí lo hace.
- `SSLEngine` es el protocolo sin red: recibe bytes y dice cuáles mandar. `Tls.handshake` hace un saludo de TLS 1.3 completo en
  memoria (`aHandshakeNeedsNoNetwork`), y es lo que usa un servidor NIO.

→ [JSSE Reference Guide][jsse] · [JEP 332: TLS 1.3][jep332]

### 9. Sockets de dominio Unix [16]

Dos procesos de la misma máquina hablan por un archivo, sin puerto y con los permisos del sistema de archivos
(`aUnixSocketIsAFileWithoutAPort`). Así se habla, por ejemplo, con Docker. El archivo no se borra solo al cerrar: si queda, el
siguiente `bind` falla. Y la ruta tiene un máximo de alrededor de 100 bytes.

→ [JEP 380][jep380]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 08-jdk-apis/pom.xml compile exec:java -Dlesson=networking
./mvnw -f 08-jdk-apis/pom.xml test -Dtest='NetworkingTest'
```

Todo ocurre en `127.0.0.1`; no hace falta internet.

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Addresses.java` y `NetworkingTest.AddressesAndUrls`.
2. `StockBeacon.java`: qué hay que resolver a mano cuando no hay TCP.
3. `PriceClient.java` y `NetworkingTest.Http`.
4. `EchoWebSocket.java`: el saludo y las tramas.
5. `Tls.java`, con la lista de mensajes que imprime `Main`.
6. `LocalChannel.java`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Addresses.java` | Direcciones internas y SSRF | `isPublic` | `internalAddressesAreRejectedInAnyDisguise` |
| `StockBeacon.java` | UDP con reintentos | `ask`, `address` | `aDatagramGoesAndAnotherComesBack` |
| `PriceClient.java` | `HttpClient` síncrono y asíncrono | `price`, `prices` | `NetworkingTest.Http` |
| `EchoWebSocket.java` | Servidor WebSocket mínimo | `uri` | `aWebSocketStartsAsHttpAndThenBothSidesTalk` |
| `Tls.java` | Certificado, contexto y saludo en memoria | `selfSigned`, `context`, `handshake` | `NetworkingTest.SecureSockets` |
| `LocalChannel.java` | Socket de dominio Unix | `serveOne`, `call` | `aUnixSocketIsAFileWithoutAPort` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [`HttpClient`][client], [`URI`][uri], [`InetAddress`][inet] y [`DatagramChannel`][datagram] (docs.oracle.com, Java SE 21).
- [JSSE Reference Guide][jsse] (docs.oracle.com, Java SE 21): TLS en Java, con `SSLEngine` y cómo depurarlo.
- [JEP 321][jep321] (HTTP Client), [JEP 332][jep332] (TLS 1.3) y [JEP 380][jep380] (dominio Unix) (openjdk.org).

**Lecturas**

- [RFC 6455][ws] (rfc-editor.org): el protocolo WebSocket.
- [SSRF Prevention Cheat Sheet][ssrf] (OWASP): qué defensas se combinan.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 20 pruebas (`NetworkingTest`); 25 ejercicios (7 🎤) y su ⚡ (proxy HTTP con NIO); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[inet]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/net/InetAddress.html
[uri]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/net/URI.html
[datagram]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/channels/DatagramChannel.html
[client]: https://docs.oracle.com/en/java/javase/21/docs/api/java.net.http/java/net/http/HttpClient.html
[jsse]: https://docs.oracle.com/en/java/javase/21/security/java-secure-socket-extension-jsse-reference-guide.html
[ws]: https://www.rfc-editor.org/rfc/rfc6455
[ssrf]: https://cheatsheetseries.owasp.org/cheatsheets/Server_Side_Request_Forgery_Prevention_Cheat_Sheet.html
[jep321]: https://openjdk.org/jeps/321
[jep332]: https://openjdk.org/jeps/332
[jep380]: https://openjdk.org/jeps/380
