# 02 · `servlets` — Contenedores de servlets

<!-- toc -->
## Índice

- [02 · `servlets` — Contenedores de servlets](#02--servlets--contenedores-de-servlets)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Un contenedor por dentro](#1-un-contenedor-por-dentro)
    - [2. Ciclo de vida y un hilo por petición](#2-ciclo-de-vida-y-un-hilo-por-petición)
    - [3. Registrar sin `web.xml`](#3-registrar-sin-webxml)
    - [4. Filtros](#4-filtros)
    - [5. Sesiones](#5-sesiones)
    - [6. Despacho y páginas de error](#6-despacho-y-páginas-de-error)
    - [7. Async y E/S no bloqueante](#7-async-y-es-no-bloqueante)
    - [8. `javax` → `jakarta`](#8-javax--jakarta)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `11-web` · **Paquete:** `dev.raul.oskar.learning.java.servlets` · **Lección:** 51 de 79
**Enlaces:** [temario](../../Temario.md#11--servlets--contenedores-de-servlets) · [ejercicios](../../../11-web/src/main/java/dev/raul/oskar/learning/java/servlets/Exercises.md) · [código](../../../11-web/src/main/java/dev/raul/oskar/learning/java/servlets/) · [pruebas](../../../11-web/src/test/java/dev/raul/oskar/learning/java/servlets/ServletsTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué hace un contenedor de servlets, que es lo que está debajo de Spring MVC: el ciclo de vida de un servlet, por qué
su estado es compartido entre peticiones, cómo se registra una aplicación sin `web.xml` (como Spring Boot), filtros,
sesiones con `JSESSIONID`, despacho, páginas de error, servlets asíncronos y la migración de `javax` a `jakarta`.
Todo sobre Tomcat 11 embebido (Servlet 6.1).

[↑ Volver al índice](#índice)

## Teoría

### 1. Un contenedor por dentro

Tomcat procesa una petición en cadena: el **Connector** (HTTP en un puerto, con su pool de hilos `http-nio-…`), el
**Engine**, el **Host** (por nombre de dominio), el **Context** (la aplicación), el **Wrapper** (un servlet), y entre
cada uno las **Valves**, los "filtros" de Tomcat. `EmbeddedTomcat` arma lo mínimo, como Spring Boot: un conector en un
puerto libre, un contexto y un inicializador. Jetty y Undertow implementan la misma especificación con otra
arquitectura (ejercicio 18).

→ [Arquitectura de Tomcat][tomcat-arch]

### 2. Ciclo de vida y un hilo por petición

`init` corre una vez (al arrancar con `loadOnStartup`, o en la primera petición), `service` una vez por petición y
`destroy` al detener (`initRunsOnceAtStartupAndServiceOncePerRequest`). Hay **una sola instancia** de cada servlet y
**muchos hilos** que la usan a la vez. Un campo mutable en un servlet es, entonces, estado compartido entre
peticiones concurrentes. `VisitsServlet` cuenta visitas con un `int` y con un `AtomicInteger`: con 200 peticiones
concurrentes, el `int` pierde incrementos y el atómico cuenta 200 (`aFieldInAServletIsSharedByConcurrentRequests`).
Es el check-then-act de `concurrencyproblems`, en un servlet. Lo mismo pasa con los `@Controller` de Spring, que
también son singletons.

### 3. Registrar sin `web.xml`

La aplicación se registraba en `WEB-INF/web.xml`; desde Servlet 3.0, también con anotaciones (`@WebServlet`) o por
código. `ShopInitializer` implementa `ServletContainerInitializer`: el contenedor llama a su `onStartup` al arrancar,
y ahí se dan de alta servlets, filtros y sus mapeos. **Así arranca Spring Boot en un Tomcat**: un
`ServletContainerInitializer` que registra el `DispatcherServlet`. En un WAR, el inicializador se descubre por
`META-INF/services` (ejercicio 13).

### 4. Filtros

Un filtro envuelve al servlet: puede actuar antes, cortar la cadena o actuar después (Chain of Responsibility, lección
`gof`). Se ejecutan **en el orden de registro**. En `/admin/*`, `TraceFilter` va primero y `AuthFilter` después. Sin
token, `AuthFilter` responde 401 y no llama a `chain.doFilter`, así que el servlet nunca se entera
(`filtersRunInRegistrationOrderAndCanCutTheChain`: la cabecera `X-Trace` muestra hasta dónde llegó la petición). La
seguridad de Spring (Spring Security) es una cadena de filtros.

### 5. Sesiones

`req.getSession()` crea una sesión y el contenedor manda una cookie `JSESSIONID` (con `HttpOnly`). En las siguientes
peticiones, la cookie identifica la sesión y su estado, como el carrito de `CartServlet`. Un cliente que guarda cookies
acumula productos; uno que no, empieza una sesión nueva cada vez
(`theSessionRemembersTheCartThroughTheJsessionidCookie`). La sesión vive en la memoria **de ese nodo**. Con varias
réplicas hace falta afinidad (*sticky sessions*) o un almacén compartido (ejercicio 22). Por eso las APIs REST
prefieren tokens sin estado.

### 6. Despacho y páginas de error

- `forward` entrega la petición a otro recurso, que escribe la respuesta. `include` incrusta la salida del otro recurso
  en la propia: "[antes]{fragmento}[después]" (`forwardReplacesTheResponseAndIncludeEmbedsIt`). Los dos son una sola
  petición del cliente; `sendRedirect` son dos (ejercicio 9).
- Una excepción que escapa del servlet va a la **página de error** configurada, que recibe la excepción en el atributo
  `jakarta.servlet.error.exception` (`anExceptionGoesToTheErrorPage`: 500 con "Lo sentimos: inventario no
  disponible").

### 7. Async y E/S no bloqueante

Un servlet asíncrono [3.0] llama a `startAsync()`, devuelve el hilo del contenedor y responde más tarde desde otro hilo
(`AsyncQuoteServlet`: la respuesta dice qué hilo del contenedor la pidió, aunque la escribe otro,
`anAsyncServletFreesTheContainerThread`). Servía para no agotar el pool de 200 hilos mientras se espera una pasarela
lenta. Servlet 3.1 agregó E/S no bloqueante con `ReadListener` y `WriteListener` (ejercicio 16). Con hilos virtuales
en el conector, el modelo bloqueante vuelve a escalar y async deja de ser necesario para eso (ejercicio 20).

### 8. `javax` → `jakarta`

Java EE pasó a la fundación Eclipse como **Jakarta EE**, y en Jakarta EE 9 (2020) todos los paquetes `javax.*` de la
plataforma pasaron a `jakarta.*` por un tema de marcas. Tomcat 10+ usa `jakarta.servlet`, y `javax.servlet` ya no
existe (`javaxIsGoneJakartaIsTheNamespace`). Migrar una aplicación (y todas sus librerías) fue el gran costo de pasar
de Spring Boot 2 a 3. Los paquetes `javax` que siguen siendo del JDK (`javax.sql`, `javax.crypto`, `javax.net.ssl`) no
cambiaron.

→ [Jakarta Servlet 6.1][servlet-spec]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 11-web/pom.xml exec:java -Dlesson=servlets             # arranca Tomcat, dos peticiones y lo detiene
./mvnw -f 11-web/pom.xml test -Dtest='ServletsTest'               # las pruebas de la lección
./mvnw -f 11-web/pom.xml test -Dtest='**/servlets/**/*Test'       # la lección y tus ejercicios de practice/
```

`EmbeddedTomcat` baja los logs de Tomcat a avisos y apaga los detectores de fugas que necesitan `--add-opens` (lección
`modules`).

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `EmbeddedTomcat.java`: el contenedor mínimo.
2. `ShopInitializer.java`: el registro por código.
3. `ShopServlets.java`: ciclo de vida, estado compartido, sesión, despacho, async y error.
4. `ShopFilters.java`: la cadena.
5. `ServletsTest.java`; luego `Main`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `EmbeddedTomcat.java` | Tomcat embebido: conector, contexto, inicializador, página de error | `start`, `close` | todas |
| `ShopInitializer.java` | Registro sin `web.xml` (como Spring Boot) | `onStartup` | todas |
| `ShopServlets.java` | Ciclo de vida, estado compartido, sesión, `forward`/`include`, async, error | `LifecycleServlet`, `VisitsServlet`, `CartServlet`, `DispatchServlet`, `AsyncQuoteServlet`, `ErrorPageServlet` | `ServletsTest` |
| `ShopFilters.java` | Cadena de filtros que puede cortarse | `TraceFilter`, `AuthFilter` | `ServletsTest.filtersRunInRegistrationOrderAndCanCutTheChain` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Jakarta Servlet 6.1][servlet-spec] (jakarta.ee): la especificación.
- [Arquitectura de Tomcat][tomcat-arch] (tomcat.apache.org): conectores, contenedores y valves.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 8 pruebas (`ServletsTest`, sobre Tomcat 11.0.30 embebido); 25 ejercicios (6 🎤) y su ⚡ (mini
  servlet container); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[servlet-spec]: https://jakarta.ee/specifications/servlet/6.1/
[tomcat-arch]: https://tomcat.apache.org/tomcat-11.0-doc/architecture/overview.html
