# Ejercicios: la JVM de 22 a 25

<!-- toc -->
## Índice

- [Ejercicios: la JVM de 22 a 25](#ejercicios-la-jvm-de-22-a-25)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `jvm25` · **Guía:** [`docs/lessons/26-java25/04-jvm25.md`](../../../../../../../../../../../docs/lessons/26-java25/04-jvm25.md) ·
> **Dónde se resuelven:** `jvm/src/main/java/.../jvm25/practice/` (programas que se corren en JVMs hijas) y sus pruebas en
> `jvm/src/test/java/.../jvm25/practice/` con el helper `Jvm25Test.java` · **Correr:**
> `JAVA_HOME=~/.sdkman/candidates/java/25.0.4-tem ./mvnw -f 26-java25/pom.xml -pl jvm test -Dtest='**/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[24]`/`[25]` = versión, `[exp]` = experimental. Esta lección no es de la ruta
> corta: no tiene 🎯. Para comparar con 21 usa la JDK 21 de SDKMAN en una JVM hija (`~/.sdkman/candidates/java/21.0.12-zulu`
> o la que tengas).

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué cambió en la JVM de 21 a 25?** Resume los cambios que se miden en la lección (cabeceras, AOT, GC, JFR, `Unsafe`,
SecurityManager) y cuál importa más en producción.
- En `NOTAS.md`: la respuesta de entrevista.

**02 🟢 Compact headers con JOL.** Mide con JOL (lección `memory`) la disposición de `Small` y `Wide` con y sin
`-XX:+UseCompactObjectHeaders`.
- Casos: la cabecera pasa de 12 a 8 bytes en el reporte de JOL.

**03 🟢 El ahorro en un mapa.** Mide la memoria de un `HashMap` de un millón de entradas con y sin compact headers.
- En `NOTAS.md`: el porcentaje ahorrado y por qué depende del tamaño de los objetos.

**04 🟢 AOT en dos pasos.** Crea la caché AOT con el flujo de dos pasos (`-XX:AOTMode=record` y `-XX:AOTMode=create`) de JEP 483.
- Casos: el mismo resultado que el flujo de un paso de JEP 514.

**05 🟢 🎤 ¿Qué es Leyden?** Explica el proyecto, la caché AOT y su relación con CDS (lección `classloading`) y con GraalVM Native
Image.
- En `NOTAS.md`: la respuesta.

**06 🟢 Los GC de 25.** Corre la misma carga con G1, Parallel, ZGC y Shenandoah generacional en 25 y anota las pausas.
- En `NOTAS.md`: la tabla (lección `gc`).

**07 🟢 `-XX:-ZGenerational` en 21 y en 25.** Muestra que en 21 la bandera elige el ZGC viejo y en 25 se ignora.
- Casos: el aviso de 25 y el comportamiento de 21.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 El arranque medido.** Mide el tiempo de arranque de `AotDemo` sin caché, con CDS dinámico y con la caché AOT.
- En `NOTAS.md`: los tres tiempos (promedio de varias corridas).

**09 🟡 🎤 ¿Cuándo usar compact headers?** Explica qué se gana (memoria, caché del procesador) y qué riesgos tiene (código que
supone el tamaño de la cabecera, `Unsafe`).
- En `NOTAS.md`: la respuesta.

**10 🟡 Perfiles de métodos en la caché.** Muestra con JEP 515 que la caché AOT también guarda perfiles y la JIT llega antes a C2.
- En `NOTAS.md`: el tiempo hasta la primera compilación C2 con y sin caché (`PrintCompilation`, lección `jit`).

**11 🟡 JFR: traza de métodos.** Usa `method-trace` (JEP 520) para trazar las llamadas de un método y lee el resultado con `jfr view`.
- Casos: la vista muestra cada llamada con su pila.

**12 🟡 JFR: CPU-time profiling.** Graba con el perfilador por tiempo de CPU experimental (JEP 509) en Linux y compáralo con el
muestreo normal.
- En `NOTAS.md`: las diferencias (en macOS no está disponible: anótalo).

**13 🟡 🎤 ¿Por qué se está cerrando `sun.misc.Unsafe`?** Explica JEP 471 y 498, el camino de avisos a la remoción y los
reemplazos (`VarHandle`, FFM).
- Casos: `unsafeMemoryAccessWarnsAndCanBeDenied` con los cuatro valores de `--sun-misc-unsafe-memory-access`. En
  `NOTAS.md`: la respuesta.

**14 🟡 Librerías que usan `Unsafe`.** Encuentra qué librerías del curso disparan el aviso de JEP 498 al correr con 25.
- En `NOTAS.md`: la lista (por ejemplo, ByteBuddy) y qué versión lo arregla.

**15 🟡 Integridad por defecto.** Reúne en una tabla las restricciones nuevas: agentes dinámicos (451), acceso nativo (472),
`Unsafe` (498) y encapsulamiento (403), con la bandera que relaja cada una.
- En `NOTAS.md`: la tabla.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Caché AOT en una app real.** Crea la caché AOT para la app de `architecture` (HTTP y JDBC) y mide el arranque.
- En `NOTAS.md`: el antes y el después y qué clases no entraron.

**17 🟠 🎤 Diseña el arranque rápido de un microservicio.** Compara CDS, caché AOT, CRaC y Native Image para un servicio Java.
- En `NOTAS.md`: la respuesta con sus límites.

**18 🟠 Shenandoah generacional frente a ZGC.** La misma carga de asignación con los dos y JFR para comparar pausas.
- En `NOTAS.md`: la comparación.

**19 🟠 Muestreo cooperativo.** Explica con JFR el muestreo cooperativo (JEP 518) y si cambia el perfil de un programa con
bucles largos.
- En `NOTAS.md`: lo que encontraste.

**20 🟠 Compact headers y bloqueo.** Mide el costo de `synchronized` con y sin compact headers (las cabeceras guardan el estado del
lock).
- En `NOTAS.md`: la medición con JMH.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Migrar de 21 a 25 a nivel JVM.** Las banderas que cambian, los avisos nuevos y cómo probar la migración (lección
`versions`).
- En `NOTAS.md`: la respuesta paso a paso.

**22 🔴 Una caché AOT en el CI.** Genera la caché AOT en el pipeline de `24-ci` y publícala como artefacto junto al JAR.
- En `NOTAS.md`: el pipeline y las condiciones para reutilizarla (misma JDK, mismo classpath).

**23 🔴 La memoria de un objeto en tres versiones.** El mismo objeto medido en 8, 21 y 25 (con y sin compact headers).
- En `NOTAS.md`: la tabla y la explicación.

**24 🔴 Eventos de JFR propios en 25.** Un evento propio con las anotaciones nuevas y su vista en `jfr view`.
- Casos: la vista muestra el evento.

**25 🔴 Fin del x86 de 32 bits.** Explica qué implicó JEP 503 para quienes corren Java en hardware viejo.
- En `NOTAS.md`: la respuesta.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ El servidor de chat en 21 y en 25.** El servidor de chat de `sockets` con scoped values y structured concurrency, corrido en
21 y en 25 con compact headers y caché AOT: tabla de memoria, arranque y pinning.
- Requisitos: la versión 25 usa `ScopedValue` y `StructuredTaskScope` (lección `concurrency25`); las dos corren con el
  mismo generador de carga; se miden memoria (NMT y heap), arranque (con y sin caché AOT) y pinning (JFR
  `jdk.VirtualThreadPinned`).
- **Se verifica con:** un script que corre las cuatro combinaciones y escribe la tabla en `NOTAS.md`, y pruebas que
  comprueban que la versión 25 no tiene eventos de pinning y la de 21 sí (con `synchronized`).

[↑ Volver al índice](#índice)
