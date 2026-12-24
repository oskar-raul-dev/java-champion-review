# Ejercicios: HTTP desde un socket

<!-- toc -->
## Índice

- [Ejercicios: HTTP desde un socket](#ejercicios-http-desde-un-socket)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `httpraw` · **Guía:** [`docs/lessons/11-web/01-httpraw.md`](../../../../../../../../../../docs/lessons/11-web/01-httpraw.md) ·
> **Dónde se resuelven:** `httpraw/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../httpraw/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 11-web/pom.xml test -Dtest='**/httpraw/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[18]`/`[21]` = versión. Esta lección no es de la ruta corta: no tiene 🎯. Sin
> librerías: `ServerSocket`, NIO y `com.sun.net.httpserver`. Para probar a mano: `curl -v`, `nc` o `telnet` contra el
> puerto que imprima tu servidor. El RFC de HTTP/1.1 es el 9112.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué pasa cuando escribes una URL en el navegador?** Del DNS a la respuesta: TCP, TLS, la petición HTTP, la respuesta y
el keep-alive, con la parte HTTP vista en `RawServer`.
- En `NOTAS.md`: la respuesta de entrevista, con la petición y la respuesta tal como viajan (`curl -v`).

**02 🟢 Parámetros de consulta.** Separa ruta y consulta del destino (`/buscar?sku=CAF%2D0001&n=2`) y decodifica los
parámetros.
- Firma: `static Map<String, List<String>> query(String target)`
- Casos: parámetros repetidos, valores vacíos, `%2D` y `+` decodificados.

**03 🟢 Códigos de estado.** Agrega a `RawServer` 404 para rutas desconocidas, 405 con la cabecera `Allow` y 413 para cuerpos
demasiado grandes.
- Casos: un caso por código, leídos del socket.

**04 🟢 `HEAD` y `OPTIONS`.** Implementa `HEAD` (las mismas cabeceras que `GET`, sin cuerpo) y `OPTIONS` (los métodos permitidos).
- Casos: `HEAD` trae `Content-Length` pero cero bytes de cuerpo.

**05 🟢 🎤 ¿`Content-Length` o `chunked`?** Explica cuándo usa cada uno un servidor y qué pasa si el `Content-Length` miente.
- Casos: un `Content-Length` mayor que el cuerpo deja al servidor esperando (con tiempo de espera: anota el
  comportamiento). En `NOTAS.md`: la respuesta.

**06 🟢 Fecha y servidor.** Agrega las cabeceras `Date` (en el formato de HTTP) y `Server` a cada respuesta.
- Casos: `Date` se puede leer con `DateTimeFormatter.RFC_1123_DATE_TIME`.

**07 🟢 `jwebserver` a mano.** Sirve un directorio con `jwebserver` desde la terminal y compara sus respuestas con las de
`SimpleFileServer` en la prueba.
- En `NOTAS.md`: el comando, la salida de `curl -v` y las cabeceras que agrega.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Tiempo de espera de inactividad.** Cierra una conexión keep-alive inactiva después de N segundos (`setSoTimeout`).
- Casos: una conexión sin peticiones se cierra sola; una activa sigue abierta.

**09 🟡 🎤 ¿Por qué los hilos virtuales cambian el servidor web?** Compara el mismo servidor con un pool de 10 hilos y con hilos
virtuales con 1,000 peticiones lentas, y mide.
- Casos: `virtualThreadsServeSlowRequestsConcurrently` con 1,000 peticiones. En `NOTAS.md`: la respuesta (un hilo por
  petición vuelve a ser viable [21]).

**10 🟡 El mismo servidor con NIO.** Reescribe `RawServer` con un `Selector` (lección `sockets`): un hilo, conexiones no
bloqueantes y un búfer por conexión que acumula hasta tener la petición completa.
- Casos: las pruebas de `OverASocket` pasan contra tu versión NIO.

**11 🟡 Pipelining.** Manda tres peticiones seguidas sin esperar respuesta y comprueba que llegan en orden.
- Casos: tres respuestas en el orden de las peticiones; en un comentario, por qué HTTP/2 lo reemplazó.

**12 🟡 Cuerpos de formulario.** Lee `application/x-www-form-urlencoded` y un `multipart/form-data` simple (un archivo y un
campo).
- Casos: los campos del formulario y el contenido del archivo.

**13 🟡 🎤 Keep-alive y los balanceadores.** Explica qué pasa con conexiones keep-alive detrás de un balanceador y con tiempos de
espera desiguales (el balanceador cierra después que el servidor).
- En `NOTAS.md`: la respuesta y el error intermitente que produce.

**14 🟡 Compresión.** Responde con `Content-Encoding: gzip` cuando el cliente manda `Accept-Encoding: gzip`.
- Casos: el cuerpo comprimido se descomprime igual al original; sin la cabecera, sin compresión.

**15 🟡 Caché HTTP.** `ETag` y `If-None-Match` en el servidor de archivos: la segunda petición recibe 304 sin cuerpo.
- Casos: 200 con `ETag`, luego 304; un archivo cambiado vuelve a dar 200.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Un cliente HTTP/1.1 a mano.** Un cliente sobre `Socket` que reutiliza la conexión, sigue redirecciones (301/302) y lee
respuestas en trozos.
- Casos: dos peticiones por una conexión; una redirección seguida; contra `RawServer` y contra `JdkServers.hello()`.

**17 🟠 🎤 HTTP/2 y HTTP/3 en concepto.** Explica la multiplexación, el bloqueo de cabeza de línea en TCP y por qué HTTP/3 usa
QUIC sobre UDP.
- En `NOTAS.md`: la respuesta; una prueba que pida HTTP/2 con `HttpClient` a un servidor que solo habla 1.1 y muestre
  la negociación.

**18 🟠 TLS.** Sirve `RawServer` sobre `SSLServerSocket` con un certificado propio (`keytool`) y conéctate con un cliente que
confíe en él.
- Casos: la petición por HTTPS funciona; sin confiar en el certificado, falla con el error esperado.

**19 🟠 Ataques simples.** Protege el servidor contra Slowloris (cabeceras muy lentas), cabeceras gigantes y demasiadas
conexiones.
- Casos: cada ataque simulado se corta sin tumbar a los clientes normales.

**20 🟠 Server-Sent Events.** Un endpoint `text/event-stream` que manda eventos cada 100 ms en trozos, y un cliente que los lee.
- Casos: el cliente recibe cinco eventos en orden; al cerrar el cliente, el servidor deja de mandar.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Diseña un servidor web.** Explica las decisiones: modelo de hilos, búferes, límites, keep-alive y tiempos de espera,
con `RawServer` y la versión NIO como ejemplos.
- En `NOTAS.md`: la respuesta y cómo lo resuelven Tomcat (NIO + pool), Netty (event loop) y Jetty.

**22 🔴 WebSocket.** Implementa el *handshake* de WebSocket (`Upgrade`, `Sec-WebSocket-Accept`) y el eco de tramas de texto.
- Casos: el cliente de WebSocket del JDK (`HttpClient.newWebSocketBuilder`) se conecta y recibe el eco.

**23 🔴 Prueba de carga.** Un generador de carga (lección `sockets`) contra `RawServer` con hilos virtuales y con NIO: latencias
p50, p99 y peticiones por segundo.
- En `NOTAS.md`: la tabla y la explicación.

**24 🔴 Un proxy inverso.** Un proxy que reenvía peticiones a dos servidores en round-robin, reutilizando conexiones con cada
uno.
- Casos: las peticiones se reparten; un servidor caído se salta.

**25 🔴 HTTP/1.1 conforme.** Pasa tu servidor por un probador de conformidad (por ejemplo, h2spec no aplica; usa casos del
RFC 9112 a mano) y corrige lo que falle.
- En `NOTAS.md`: los casos probados y los arreglos.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Mini servlet container.** HTTP/1.1, filtros, sesiones y despacho.
- Firma: interfaces propias `Servlet { void service(Request req, Response res); }` y
  `Filter { void doFilter(Request req, Response res, Chain chain); }`, y `final class Container { void mount(String path, Servlet s); void addFilter(String pattern, Filter f); int start(); }`.
- Requisitos: sobre `RawServer` (o tu versión NIO); despacho por prefijo de ruta (el más largo gana); cadena de
  filtros en orden de registro; sesiones con cookie `JSESSIONID`, vencimiento e invalidación; errores convertidos en
  4xx y 5xx; hilos virtuales.
- **Se verifica con:** pruebas con `HttpClient`: despacho a dos servlets, un filtro de autenticación que corta la
  cadena con 401, una sesión que guarda un carrito entre peticiones y vence, y 1,000 peticiones concurrentes sin
  errores. Compáralo en `NOTAS.md` con lo que hace Tomcat en la lección `servlets`.

[↑ Volver al índice](#índice)
