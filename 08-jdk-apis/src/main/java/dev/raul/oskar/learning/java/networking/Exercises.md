# Ejercicios: Redes con el JDK

<!-- toc -->
## Índice

- [Ejercicios: Redes con el JDK](#ejercicios-redes-con-el-jdk)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `networking` · **Guía:** [`docs/lessons/08-jdk-apis/03-networking.md`](../../../../../../../../../../docs/lessons/08-jdk-apis/03-networking.md) ·
> **Dónde se resuelven:** `08-jdk-apis/src/main/java/.../networking/practice/` y sus pruebas en
> `08-jdk-apis/src/test/java/.../networking/practice/` · **Correr:**
> `./mvnw -f 08-jdk-apis/pom.xml test -Dtest='**/networking/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[11]`/`[17]`/`[21]` = versión · `EJ-NN` = ítem de *Effective Java*. Esta lección no es
> de la ruta corta: no tiene 🎯. Todo corre contra `127.0.0.1`: ninguna prueba necesita internet. Los modelos de servidor TCP
> (bloqueante, NIO, hilos virtuales) están en [`sockets`](../../../../../../../../../../docs/lessons/09-sockets/01-sockets.md).

**Entrevista (🎤):** 01, 04, 08, 11, 14, 16, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿TCP o UDP?** Con `StockBeacon` y un `Socket`, muestra dos diferencias que se vean en una prueba.
- Casos: TCP no respeta los límites de los mensajes y UDP sí; mandar a un puerto cerrado falla en TCP y en UDP no siempre. En
  `NOTAS.md`: tres usos de UDP y por qué.

**02 🟢 Partes de una URL.** `Urls.describe(URI)` con esquema, host, puerto efectivo, ruta y parámetros en un `Map`.
- Casos: sin puerto, 80 o 443 según el esquema; `?q=caf%C3%A9` sale como `café`; un parámetro repetido.

**03 🟢 Construir una consulta.** `Urls.query(Map<String, String>)` escapa nombres y valores.
- Casos: `café & té` ida y vuelta; explica por qué `URLEncoder` escribe `+` y la ruta de un `URI` escribe `%20`.

**04 🟢 🎤 ¿Por qué no usar `URL` como clave de un `HashMap`?** Demuéstralo como `urlEqualsComparesResolvedHosts` (`EJ-10`).
- En `NOTAS.md`: qué hace `equals`, cuánto puede tardar y qué se usa en su lugar.

**05 🟢 Interfaces de red.** Lista las interfaces activas con sus direcciones.
- Casos: al menos una es de loopback; ¿por qué `InetAddress.getLocalHost()` no sirve para saber "mi IP"?

**06 🟢 POST con JSON.** Agrega a `PriceClient` un `setPrice(String sku, String price)`.
- Casos: el servidor recibe `Content-Type` y el cuerpo en UTF-8; un 400 llega con el mensaje del servidor.

**07 🟢 Descargar a disco.** `Downloads.save(URI, Path)` con `BodyHandlers.ofFile`, sin cargar el cuerpo en memoria.
- Casos: un 404 no deja en disco la página de error.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 🎤 ¿Qué timeouts tiene una petición HTTP?** Muestra por separado el de conexión y el de la petición.
- Casos: un servidor que acepta y calla; uno que manda un byte por segundo. ¿Cuál no cubre `HttpRequest.timeout`? Mídelo.

**09 🟡 Reintentos con criterio.** Envuelve `PriceClient` con reintentos y espera creciente (lección `resilience`).
- Casos: reintenta 503 y fallos de red; no reintenta 400; respeta `Retry-After`; ¿se puede reintentar un POST?

**10 🟡 Límite de peticiones.** `prices` con 1,000 SKU y no más de 20 a la vez.
- Casos: el servidor mide el máximo simultáneo; el resultado conserva el orden; un fallo no pierde a los demás.

**11 🟡 🎤 ¿Qué es SSRF?** Escribe un `ImageFetcher` que baja la imagen que dice un usuario, con `Addresses.isPublic`.
- Casos: directo a `127.0.0.1`; una redirección de una URL permitida a una interna. En `NOTAS.md`: qué es el *DNS rebinding* y por
  qué `isPublic` sola no lo evita.

**12 🟡 Cookies.** Un `HttpClient` con `CookieManager` que inicia sesión y luego pide un recurso protegido.
- Casos: sin cookie, 401; con cookie, 200; la cookie no va a otro host.

**13 🟡 UDP sin confundir respuestas.** Agrega a `StockBeacon` un número de petición.
- Casos: una respuesta que llega tarde, de un intento anterior, no se toma como la de ahora.

**14 🟡 🎤 ¿Qué pasa en un saludo TLS?** Imprime cada mensaje de `Tls.handshake` y compáralo con `-Djavax.net.debug=ssl:handshake`.
- Casos: el mismo saludo en TLS 1.2 y 1.3: cuenta las idas y vueltas. En `NOTAS.md`: qué demuestra el certificado.

**15 🟡 Leer mensajes partidos.** Un cliente `WebSocket` que junta los fragmentos de un texto hasta `last = true`.
- Casos: un mensaje en tres partes; ¿qué pasa si el `Listener` nunca llama a `request`?

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 🎤 ¿Por qué se atasca un pool HTTP?** Un servidor que tarda 2 segundos y 200 peticiones con `HttpClient` sobre HTTP/1.1.
- Casos: cuenta las conexiones que se abren y las que se reutilizan; ¿qué pasa si no se lee el cuerpo con
  `BodyHandlers.ofInputStream`?

**17 🟠 TLS en los dos sentidos.** Un servidor que exige certificado de cliente (`setNeedClientAuth`).
- Casos: sin certificado, con uno de otra autoridad y con el correcto. El servidor imprime quién se conectó
  (`getPeerPrincipal`).

**18 🟠 Descarga que continúa.** Baja un archivo por partes con `Range` y sigue donde se quedó después de un corte.
- Casos: el servidor cierra a la mitad; si el archivo cambió (`ETag`), se empieza de cero.

**19 🟠 Un cuerpo que no termina.** Un `BodySubscriber` propio que cancela al pasar de `maxBytes`.
- Casos: el servidor manda datos sin fin; el cliente corta y la conexión se cierra, sin llenar el heap.

**20 🟠 Descubrir servicios.** Cada tienda anuncia su nombre y puerto por multicast, y todas mantienen la lista de las activas.
- Casos: tres participantes en la misma máquina; la que se apaga sale de la lista a los pocos segundos.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 ¿Qué pasa al escribir una URL en el navegador?** Escribe un `Trace` que mida DNS, conexión TCP, saludo TLS, primer byte y
cuerpo, con `Socket` y `SSLSocket`.
- Casos: contra un servidor local con retrasos conocidos en cada paso. En `NOTAS.md`: qué se ahorra al reutilizar la conexión.

**22 🔴 Un cliente DNS.** `Dns.query(String name)` por UDP, armando los bytes de la RFC 1035.
- Casos: contra un servidor tuyo en la prueba: registro A, nombre que no existe, punteros de compresión y una respuesta con
  otro id, que se descarta.

**23 🔴 Eco con TLS sobre NIO.** Un servidor con `Selector` y `SSLEngine` para varios clientes en un solo hilo.
- Casos: 50 clientes `SSLSocket` a la vez; un mensaje más grande que un registro TLS; un cliente que se va a medio saludo.

**24 🔴 HTTP/2 contra un servidor real.** Con Tomcat embebido (lección `servlets`) y TLS, compara 100 peticiones pequeñas en
HTTP/1.1 y HTTP/2.
- Casos: cuántas conexiones abre cada uno; repite con un proxy que agregue 50 ms. Es el único ejercicio con dependencias:
  resuélvelo en `11-web`.

**25 🔴 Red mala a propósito.** Un proxy TCP que agrega retraso, corta conexiones y limita el ancho de banda, para probar clientes.
- Casos: `PriceClient` contra cada avería, con semilla fija; qué excepción sale en cada una.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Proxy HTTP con NIO.**
- Requisitos: un proxy con `Selector` y un número fijo de hilos que atiende `GET` y `POST` con URL absoluta, y `CONNECT` para pasar
  HTTPS sin descifrarlo. Reutiliza conexiones, quita los encabezados que son solo del salto (`Connection`, `Proxy-*`) y escribe un
  registro de cada petición con su duración y bytes.
- Lista de hosts bloqueados y protección contra SSRF configurable. Contrapresión: si el cliente lee despacio, el proxy deja de
  leer del servidor.
- **Se verifica con:** el propio `HttpClient` con `ProxySelector` contra servidores locales: 500 peticiones concurrentes con cuerpos
  correctos, un `CONNECT` hacia un servidor TLS, un cuerpo de 1 GB con `-Xmx64m`, un cliente lento que no retrasa a los demás y un
  host bloqueado que recibe 403.

[↑ Volver al índice](#índice)
