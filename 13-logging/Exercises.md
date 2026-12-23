# Ejercicios: logging desde el principio y por dentro

<!-- toc -->
## Índice

- [Ejercicios: logging desde el principio y por dentro](#ejercicios-logging-desde-el-principio-y-por-dentro)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `logging` · **Guía:** [`docs/lessons/13-logging/01-logging.md`](../docs/lessons/13-logging/01-logging.md) ·
> **Dónde se resuelven:** en el módulo de cada ejercicio (`jul`, `logback`, `log4j2` o `conflicts`), en
> `<módulo>/src/main/java/.../logging/<módulo>/practice/ExNN<Nombre>.java` y su prueba en el espejo de `src/test` ·
> **Correr:** `./mvnw -f 13-logging/pom.xml -pl <módulo> test -Dtest='**/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[9]`/`[25]` = versión. Esta lección no es de la ruta corta: no tiene 🎯. Ya
> están fijados SLF4J 2.0.20, Logback 1.6.10, Log4j 2.26.1 y Commons Logging 1.4.0. El LMAX Disruptor (async loggers),
> `logstash-logback-encoder`, `JsonTemplateLayout` y JMH se fijan en `docs/Versions.md` al usarlos. El módulo
> `conflicts` arma classpaths rotos en JVMs hijas con los jars que copia a `target/jars`.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Por qué SLF4J y no Log4j directo?** Explica fachada frente a implementación con los cuatro módulos de la lección, y qué
pasa cuando una librería elige su propio backend.
- En `NOTAS.md`: la respuesta de entrevista, con el ejemplo de `conflicts`.

**02 🟢 `logging.properties`.** Configura JUL con un archivo (`-Djava.util.logging.config.file`): un `FileHandler` con rotación y
el formato de una línea con `SimpleFormatter.format`.
- Casos: el archivo rota al superar el tamaño; el formato coincide con `JulLab.OneLine`.

**03 🟢 `logback.xml` de verdad.** Pasa la configuración por código de `Logs` a un `logback.xml` con consola, archivo rotativo por
fecha y tamaño, y un logger con additividad apagada.
- Casos: los mensajes llegan a los dos appenders; el logger sin additividad no duplica.

**04 🟢 `log4j2.xml` de verdad.** La misma configuración del ejercicio 3 en `log4j2.xml`, con `RollingFile` y una política de
tamaño.
- Casos: el mismo comportamiento que Logback.

**05 🟢 🎤 ¿Qué cuesta un log apagado?** Mide un `debug` con concatenación, con `{}`, con `isDebugEnabled()` y con un `Supplier`
cuando DEBUG está apagado.
- Casos: `aSupplierIsNotEvaluatedWhenTheLevelIsOff` extendido a SLF4J (API fluida) y Log4j 2 (lambdas). En `NOTAS.md`:
  la respuesta y qué se evalúa aunque el nivel esté apagado.

**06 🟢 Filtros y marcadores.** Un filtro de Logback que solo deja pasar eventos con el marcador `AUDITORIA`, y su equivalente en
Log4j 2.
- Casos: un evento con marcador pasa; uno sin él, no.

**07 🟢 `-Xlog` de la JVM.** Corre una app con `-Xlog:gc*:file=gc.log` y `-Xlog:class+load` y cambia el nivel en caliente con
`jcmd VM.log`.
- En `NOTAS.md`: los comandos, un fragmento de cada salida y por qué esos logs no son de la app (lección `gc`).

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Correlation id en `CompletableFuture`.** Propaga el MDC por una cadena de `supplyAsync` y `thenApplyAsync` con un executor
decorado (`Logs.withMdc`).
- Casos: todos los pasos registran el mismo id; sin el decorador, los pasos asíncronos lo pierden.

**09 🟡 🎤 ¿Cómo se propaga un correlation id en código asíncrono?** Compara MDC con decorador, MDC con hilos virtuales y
`ScopedValue` [25] (lección `concurrency25`).
- En `NOTAS.md`: la respuesta, con una prueba por enfoque.

**10 🟡 JSON estructurado.** Logs en JSON con `logstash-logback-encoder` (fija la versión), con el MDC y los pares clave-valor de
SLF4J 2 como campos.
- Casos: cada línea es un JSON válido con `level`, `message`, `correlationId` y `unidades`.

**11 🟡 Log4j 2 sin basura.** Activa el modo *garbage-free* y mide con JMH y `-prof gc` las asignaciones por evento frente a
Logback.
- En `NOTAS.md`: la tabla de bytes por evento y qué reutiliza Log4j 2 (`ThreadLocal`, `StringBuilder`).

**12 🟡 Async loggers con el Disruptor.** Configura los async loggers de Log4j 2 (LMAX Disruptor) y compáralos con el
`AsyncAppender` de Logback: latencia, qué pasa al llenarse y qué se pierde si la JVM muere.
- Casos: con la JVM terminada con `halt`, los últimos eventos no llegan al archivo (anota cuántos).

**13 🟡 🎤 Log4Shell paso a paso.** Explica qué hacían los *lookups* en los mensajes, cómo llegaba el JNDI y por qué afectó a
quien "no usaba Log4j" (dependencias transitivas).
- Casos: `messagesNoLongerRunLookupsAfterLog4Shell` explicada; un `mvn dependency:tree` de un proyecto que trae
  log4j-core sin pedirlo. En `NOTAS.md`: la respuesta.

**14 🟡 Inyección en logs.** Muestra cómo un usuario falsifica una línea de log con un `\r\n` en su entrada, y cómo evitarlo
(`%replace`, `%enc{}` de Log4j 2, `encodeCRLF`).
- Casos: la entrada maliciosa produce una sola línea con el arreglo.

**15 🟡 Enmascarar datos.** Un conversor de Logback (o un `RewritePolicy` de Log4j 2) que enmascara números de tarjeta y correos
en los mensajes.
- Casos: `4242 4242 4242 4242` sale como `**** **** **** 4242`.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 El costo de la ubicación.** Mide con JMH un patrón con `%C.%M:%L` (clase, método y línea) frente a uno sin ubicación.
- En `NOTAS.md`: la diferencia y por qué es cara (recorrer la pila; `StackWalker` [9]).

**17 🟠 🎤 "Multiple SLF4J providers".** Diagnostica tres classpaths rotos (dos providers, ninguno, un puente circular) y arregla cada
uno con exclusiones en el `pom.xml`.
- Casos: las pruebas de `ConflictsTest` más un ciclo `log4j-over-slf4j` + `slf4j-reload4j`. En `NOTAS.md`: la
  respuesta.

**18 🟠 `jul-to-slf4j` sin perder rendimiento.** Mide JUL enrutado a Logback con y sin `LevelChangePropagator` para mensajes
apagados.
- En `NOTAS.md`: la medición y por qué JUL arma el `LogRecord` antes de preguntar.

**19 🟠 Un `System.LoggerFinder` propio.** Enruta `System.Logger` [9] a SLF4J con un `LoggerFinder` registrado por `ServiceLoader`.
- Casos: un mensaje de `System.getLogger` llega a Logback.

**20 🟠 Logs de librerías.** Una app con Logback que use Hibernate (JBoss Logging), Tomcat embebido (JUL) y una librería con JCL,
con un solo backend.
- Casos: los tres registran por Logback; en un comentario, cómo encuentra JBoss Logging su backend.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Diseña el logging de un sistema.** Niveles por entorno, formato estructurado, correlación con trazas (OpenTelemetry),
retención, costo y datos personales.
- En `NOTAS.md`: la respuesta de entrevista, con la configuración de ejemplo.

**22 🔴 Trazas en el MDC.** Agrega OpenTelemetry (fija la versión) y pon el `trace_id` y el `span_id` en el MDC de cada log.
- Casos: los logs de una petición comparten `trace_id`; uno de otra petición tiene otro.

**23 🔴 Logs como vector de DoS.** Muestra cómo un error registrado en un bucle llena el disco, y protégelo con un filtro de
duplicados o de tasa.
- Casos: 10,000 errores iguales producen unas pocas líneas con el filtro.

**24 🔴 Un appender de red.** Un appender que manda eventos por TCP a un colector (lección `sockets`) con reconexión y búfer
acotado.
- Casos: con el colector caído no se bloquea la app; al volver, llegan los eventos del búfer.

**25 🔴 Recarga en caliente.** Cambia el nivel de un logger editando `logback.xml` (`scan="true"`) y por JMX, mientras la app
corre.
- Casos: el cambio se nota sin reiniciar; en `NOTAS.md`, el costo de `scan`.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Fachada de logging propia.** Providers por `ServiceLoader`, appender asíncrono con ring buffer, MDC que sobrevive a
pools e hilos virtuales, comparada con Logback y Log4j 2.
- Firma: `interface Log { void info(String msg, Object... args); boolean isDebugEnabled(); ... }`,
  `final class LogFactory { static Log get(String name); }` y `interface LogProvider` descubierto con `ServiceLoader`.
- Requisitos: mensajes con `{}`; jerarquía de nombres con niveles heredados; un provider de consola y otro asíncrono
  con un ring buffer de tamaño fijo (descarta los niveles bajos al llenarse); un MDC con un executor decorado y con
  `ScopedValue` para hilos virtuales; aviso cuando hay dos providers o ninguno.
- **Se verifica con:** pruebas de jerarquía y niveles, el descarte del ring buffer, el MDC a través de un pool y de un
  hilo virtual, y los dos avisos de providers; y un benchmark JMH contra Logback y Log4j 2 en `NOTAS.md`.

[↑ Volver al índice](#índice)
