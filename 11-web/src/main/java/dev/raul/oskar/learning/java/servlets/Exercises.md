# Ejercicios: contenedores de servlets

<!-- toc -->
## Índice

- [Ejercicios: contenedores de servlets](#ejercicios-contenedores-de-servlets)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `servlets` · **Guía:** [`docs/lessons/11-web/02-servlets.md`](../../../../../../../../../../docs/lessons/11-web/02-servlets.md) ·
> **Dónde se resuelven:** `servlets/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../servlets/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 11-web/pom.xml test -Dtest='**/servlets/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[3.0]`/`[3.1]`/`[6.1]` = versión de la especificación de Servlet. Esta
> lección no es de la ruta corta: no tiene 🎯. Usa `EmbeddedTomcat` (o tu propio `ServletContainerInitializer`) y
> `HttpClient` en las pruebas; los ejercicios con Jetty fijan su versión en `docs/Versions.md`.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 El ciclo de vida.** Un servlet que cuenta `init`, `service` y `destroy`, con `loadOnStartup` y sin él.
- Casos: sin `loadOnStartup`, `init` corre en la primera petición; con él, al arrancar; `destroy` al detener. En un
  comentario: por qué hay una sola instancia y muchos hilos.

**02 🟢 Parámetros y cabeceras.** Un servlet de búsqueda de productos que lee parámetros, cabeceras (`Accept-Language`) y
el cuerpo de un POST en JSON.
- Casos: parámetros repetidos (`?sku=A&sku=B`), cabecera ausente, cuerpo vacío; la codificación del cuerpo en UTF-8.

**03 🟢 Códigos de estado.** Un servlet REST de pedidos que responde 200, 201 con `Location`, 400, 404 y 405 según el caso.
- Casos: un caso por código, con `HttpClient`.

**04 🟢 `ServletContext` y `ServletConfig`.** Parámetros de configuración por servlet y por aplicación, y un atributo de
contexto compartido.
- Casos: cada servlet lee su `init-param`; el atributo de contexto lo ven todos.

**05 🟢 🎤 Estado en un servlet.** Arregla el `VisitsServlet` de tres formas: `AtomicInteger`, `synchronized` y moviendo el
estado fuera del servlet.
- Casos: con 200 peticiones concurrentes, las tres cuentan 200. En un comentario: por qué un servlet no debe tener
  estado mutable de petición en campos.

**06 🟢 Filtro de log.** Un filtro que registra método, ruta, estado y duración de cada petición.
- Casos: el estado se lee **después** de `chain.doFilter`; una petición que lanza también se registra.

**07 🟢 Páginas de error.** Una página de error por código (404) y otra por tipo de excepción.
- Casos: una ruta inexistente da la página 404; una excepción de dominio da su página con el mensaje.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Sesiones.** Un login simple con sesión: crear la sesión al entrar, invalidarla al salir y expirarla tras un
tiempo.
- Casos: después de `invalidate`, la cookie vieja no sirve; con `setMaxInactiveInterval(1)` expira; cambiar el id de
  sesión al hacer login (`changeSessionId`) contra la fijación de sesión.

**09 🟡 🎤 `forward` frente a `include` frente a `sendRedirect`.** Implementa las tres y muestra qué ve el cliente (URL,
número de peticiones, cuerpo).
- Casos: `forward` y `include` son una petición; `sendRedirect` son dos (302 y la siguiente). En `NOTAS.md`: cuándo
  cada uno (post-redirect-get).

**10 🟡 Listeners.** Un `HttpSessionListener` que cuenta sesiones activas y un `ServletRequestListener` que mide la duración
de cada petición.
- Casos: el contador sube al crear sesiones y baja al invalidarlas; la duración se registra para cada petición.

**11 🟡 Multipart.** Un servlet que recibe la subida de una imagen de producto (`@MultipartConfig` o su registro
dinámico) con límite de tamaño.
- Casos: un archivo chico se guarda; uno que pasa el límite da 413 (o el error que corresponda).

**12 🟡 Async con plazo.** Un servlet asíncrono con `AsyncListener` y timeout: si la pasarela no responde en 500 ms, responde
504.
- Casos: la respuesta normal; el timeout da 504; el hilo del contenedor se libera en los dos casos.

**13 🟡 🎤 ¿Cómo arranca Spring Boot sin `web.xml`?** Explica con tu propio `ServletContainerInitializer` registrado por
`META-INF/services` (no por código) cómo se descubre la aplicación.
- Casos: un WAR (o un contexto con escaneo de SCI) registra los servlets sin que el contenedor sepa nada de ellos. En
  `NOTAS.md`: la cadena hasta el `DispatcherServlet`.

**14 🟡 Filtros por despacho.** Un filtro que solo corre en `REQUEST` y otro también en `FORWARD` y `ERROR`
(`DispatcherType`).
- Casos: el primero no corre en un forward; el segundo sí; el filtro de error corre al ir a la página de error.

**15 🟡 Compresión y caché.** Un filtro que comprime con gzip las respuestas de texto si el cliente lo acepta, y agrega
`ETag` y `Cache-Control`.
- Casos: con `Accept-Encoding: gzip`, la respuesta viene comprimida; un `If-None-Match` con el ETag da 304.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 E/S no bloqueante [3.1].** Un servlet que lee un cuerpo grande con `ReadListener` y escribe con `WriteListener`, sin
bloquear el hilo.
- Casos: un cuerpo de 10 MB llega completo; mientras tanto, otras peticiones se atienden con un pool chico.

**17 🟠 🎤 `javax` → `jakarta`.** Migra un servlet escrito para `javax.servlet` (Tomcat 9) a `jakarta.servlet` (Tomcat 10+), a
mano y con la herramienta de migración de Tomcat o OpenRewrite.
- En `NOTAS.md`: qué cambia (paquetes, descriptores, librerías), por qué pasó (Jakarta EE 9) y el impacto en una
  aplicación grande.

**18 🟠 El mismo servlet en Jetty.** Corre `ShopInitializer` en Jetty 12 embebido y compara configuración, arranque y
memoria con Tomcat.
- Casos: las pruebas de la lección pasan contra los dos contenedores (parametrizadas).

**19 🟠 Valves de Tomcat.** Una `Valve` propia que mide la duración en el `Host` (antes de llegar a la aplicación) y la
diferencia con un filtro.
- Casos: la valve ve peticiones que ningún filtro ve (por ejemplo, a un contexto inexistente).

**20 🟠 Hilos virtuales en Tomcat.** Configura el conector de Tomcat para atender con hilos virtuales y compara con el pool de
plataforma bajo una carga de 1,000 peticiones lentas.
- Casos: con el pool de 200 hilos, las peticiones esperan; con hilos virtuales, no (lección `loom`).

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 "¿Qué pasa entre el socket y tu servlet?"** Describe con el código de Tomcat (Connector, Http11Processor, Adapter,
Engine, Host, Context, Wrapper y las valves) el camino de una petición.
- En `NOTAS.md`: el recorrido con nombres de clases, y una prueba que muestra el nombre del hilo y la pila en el
  servlet.

**22 🔴 Sesiones replicadas.** Dos Tomcat embebidos detrás de un balanceador de juguete, con sesiones guardadas en un almacén
compartido (un mapa en memoria o una base H2) en lugar de en cada nodo.
- Casos: un carrito creado en el nodo 1 se ve en el nodo 2; en un comentario, *sticky sessions* frente a replicación.

**23 🔴 JSP por dentro.** Agrega Jasper, compila una JSP simple y lee el `.java` generado.
- En `NOTAS.md`: el servlet generado, `_jspService` y por qué JSP es "un servlet con plantilla".

**24 🔴 WebSocket.** Un chat con Jakarta WebSocket en el Tomcat embebido.
- Casos: dos clientes (`HttpClient.newWebSocketBuilder`) se ven; uno que se va no rompe al otro.

**25 🔴 Server-Sent Events.** Un servlet asíncrono que manda el estado de un pedido como SSE cada vez que cambia.
- Casos: el cliente recibe los eventos en orden; al cerrarse el cliente, el servidor deja de escribir.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Mini servlet container.** Un contenedor propio sobre sockets: HTTP/1.1, filtros, sesiones y despacho, que ejecute
servlets de verdad (`jakarta.servlet.http.HttpServlet`).
- Firma: `final class MiniContainer implements AutoCloseable { void addServlet(String path, HttpServlet s); void addFilter(String pattern, Filter f); int start(); }`
- Requisitos: parseo de HTTP/1.1 (línea, cabeceras, cuerpo con `Content-Length`, *keep-alive*); implementaciones
  mínimas de `HttpServletRequest`, `HttpServletResponse`, `FilterChain`, `HttpSession` (con cookie `JSESSIONID`) y
  `RequestDispatcher` (`forward`); un hilo virtual por conexión.
- **Se verifica con:** las pruebas de la lección (salvo async y páginas de error) corriendo contra `MiniContainer` en
  lugar de Tomcat, con los mismos servlets y filtros.

[↑ Volver al índice](#índice)
