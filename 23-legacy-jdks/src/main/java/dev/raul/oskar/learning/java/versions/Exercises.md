# Ejercicios: versiones de 6 a 25 y migraciones

<!-- toc -->
## Índice

- [Ejercicios: versiones de 6 a 25 y migraciones](#ejercicios-versiones-de-6-a-25-y-migraciones)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `versions` · **Guía:** [`docs/lessons/23-legacy-jdks/01-versions.md`](../../../../../../../../../../docs/lessons/23-legacy-jdks/01-versions.md) ·
> **Dónde se resuelven:** `versions/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../versions/practice/ExNN<Nombre>Test.java`, con los programas de prueba como fuentes (como
> `Probes`) · **Correr:** `./mvnw -f 23-legacy-jdks/pom.xml test -Dtest='**/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[N]`/`[dep N]`/`[rm N]` = versión en que llegó, se deprecó o se removió. Esta
> lección no es de la ruta corta: no tiene 🎯. Usa `Migration.run` para correr un programa en cada JDK de SDKMAN (8,
> 11, 17, 21 y 25); las pruebas que necesitan una JDK que falta se saltan. La matriz de cada LTS está en
> [`docs/LegacyJdks.md`](../../../../../../../../../../docs/LegacyJdks.md).

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué flags rompen el arranque en 17?** Arma la lista de flags de un `JAVA_OPTS` de 8 que hacen que la JVM 17 no
arranque, con la lección `gc` como base, y su reemplazo.
- Casos: cada flag con `Migration.exec` contra la JDK 17 (`Unrecognized VM option`); el `JAVA_OPTS` corregido arranca.
  En `NOTAS.md`: la respuesta de entrevista.

**02 🟢 Un probe nuevo.** Agrega un programa que use `java.util.Date.getYear()` (deprecado desde 1.1) y otro con
`new Integer(5)` [dep 9, forRemoval 16], y mira qué avisa cada JDK al compilar sin `-nowarn`.
- Casos: los avisos de `javac` cambian de versión en versión (anota cuáles); ninguno rompe.

**03 🟢 `java.util.Base64`.** Migra `Base64Old` a `java.util.Base64` [8] y comprueba que la salida es la misma.
- Casos: el programa nuevo corre en las cinco JDK con la misma salida.

**04 🟢 JAXB como dependencia.** Haz que `Jaxb` compile en 11+ agregando JAXB de Jakarta (fija la versión en
`docs/Versions.md`), con el cambio de paquete que haga falta.
- Casos: compila y corre en 21; en un comentario, la diferencia entre `javax.xml.bind` (Java EE) y `jakarta.xml.bind`.

**05 🟢 🎤 ¿Qué trajo cada LTS?** Una tabla con tres novedades de lenguaje y tres de JVM por LTS (8, 11, 17, 21, 25), con un
ejemplo ejecutable de cada una.
- En `NOTAS.md`: la tabla; un probe por LTS que solo compila desde esa versión.

**06 🟢 Distribuciones.** Compara `java -version` y `release` de las JDK instaladas (Zulu, Temurin) y explica qué cambia
entre distribuciones de OpenJDK.
- En `NOTAS.md`: proveedor, licencia y soporte de cada una; qué es "LTS" para un proveedor.

**07 🟢 `--release` para no equivocarse.** Compila los seis probes con la JDK 21 y `--release 8` y compáralos con compilarlos
con la JDK 8.
- Casos: con `--release 8`, la JDK 21 rechaza lo mismo que la 8 rechazaría (y acepta JAXB, que en la API de 8 existe).

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 De 6/7 a 8.** Tres trampas del salto a 8: PermGen → Metaspace (flags), `String.substring` que ya no comparte el
arreglo (7u6) y el orden de `HashMap` que cambió.
- Casos: el flag de PermGen avisa en 8; un programa que dependía del orden de iteración de un `HashMap` da otro orden
  en 8 que en 7 (simúlalo o explícalo con la implementación).

**09 🟡 🎤 ¿Cómo pruebas una migración?** Diseña la "prueba de humo en cada LTS": qué corre, en qué JDK y cómo se reporta.
- En `NOTAS.md`: la respuesta y un script (o prueba) que corre la suite de una sección en 17, 21 y 25 con toolchains o
  `JAVA_HOME`.

**10 🟡 Agentes dinámicos [21].** Carga un agente en caliente con la Attach API y mira el aviso de 21 (JEP 451); actívalo con
`-XX:+EnableDynamicAgentLoading`.
- Casos: el aviso aparece sin la opción y no con ella. En un comentario: qué herramientas se afectan (Mockito, perfiles).

**11 🟡 `Unsafe` en camino de salida.** Usa `sun.misc.Unsafe` para leer memoria en 21 y en 25, y mira los avisos (JEP 471, JEP 498).
- Casos: en 25 avisa al usar los métodos de memoria; el reemplazo es `VarHandle` y FFM.

**12 🟡 Locale y CLDR.** Formatea una fecha y un número con `Locale.of("es", "MX")` en 8 y en 11+ (CLDR por defecto desde 9) y
compara.
- Casos: algún formato cambia entre 8 y 11 (anota cuál); la opción `-Djava.locale.providers=COMPAT` lo devuelve.

**13 🟡 🎤 `javax` → `jakarta` y lo que sigue en el JDK.** Clasifica veinte paquetes `javax.*` en "del JDK" (`javax.sql`,
`javax.crypto`, `javax.net.ssl`…) y "de Jakarta" (`javax.servlet`, `javax.persistence`…).
- Casos: los del JDK existen en 21 (`Class.forName`); los de Jakarta no. En `NOTAS.md`: el impacto en una migración de
  Spring Boot 2 a 3.

**14 🟡 JavaFX fuera del JDK.** Una aplicación JavaFX mínima que corre en la JDK 8 de Zulu con FX y que en 11+ necesita OpenJFX
aparte.
- En `NOTAS.md`: qué cambia y las opciones (JDK con FX, OpenJFX por Maven, `jlink`).

**15 🟡 `finalize` y `Thread` deprecados.** Busca en las secciones del curso cualquier uso de `finalize`, `Thread.stop`,
`Runtime.runFinalization` o `SecurityManager` con `jdeprscan` sobre los `.class`.
- Casos: el reporte vacío (o los usos encontrados, a propósito, como en `Probes`).

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Toolchains de Maven.** Configura `maven-toolchains-plugin` para compilar una sección con `--release 17` y correr sus
pruebas en la JDK 17 real (no en la 21 con `--release`).
- Casos: una prueba que imprime `Runtime.version()` muestra 17; en un comentario, por qué `--release` no basta para
  probar el comportamiento en tiempo de ejecución.

**17 🟠 🎤 Migrar Spring Boot 2.7 a 3.** El orden recomendado (Boot 2.7 → JDK 17 → Boot 3), qué rompe en cada paso y cómo ayuda
OpenRewrite.
- En `NOTAS.md`: la respuesta de entrevista con los cambios (`jakarta`, `SecurityFilterChain`, springfox → springdoc,
  HttpClient 4 → 5).

**18 🟠 Lombok, Mockito y JaCoCo al subir de JDK.** Muestra con una versión vieja de cada uno el error al usarlos con 21 o 25 y la
versión mínima que funciona.
- En `NOTAS.md`: la tabla herramienta → versión mínima por JDK; por qué estas herramientas se enganchan al JDK.

**19 🟠 Multi-release para convivir.** Una librería que usa una API nueva en 21 y un respaldo en 8, empaquetada como JAR
multiversión, probada en las dos JDK.
- Casos: en 8 usa el respaldo; en 21, la API nueva (imprímelo).

**20 🟠 El informe de rupturas.** Genera automáticamente un informe en Markdown con la matriz de `Migration.matrix`, el
reporte de `jdeps --jdk-internals` y el de `jdeprscan` para un JAR.
- Casos: el informe tiene una fila por probe y una sección por herramienta; se regenera igual dos veces.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 "Cuéntame una migración".** Escribe en cinco partes (tutorial `clidebug`) una migración de 8 a 21 de un servicio:
inventario, plan, rupturas encontradas, arreglos y verificación.
- En `NOTAS.md`: el relato, con la evidencia de los ejercicios anteriores.

**22 🔴 Java 6 y 7.** Consigue una JDK 7 (o usa `--release 7` si tu JDK lo acepta) y documenta qué no compila del código de 8
(lambdas, streams, `java.time`) y cómo se escribía antes.
- En `NOTAS.md`: tres ejemplos antes y después.

**23 🔴 OpenRewrite en serio.** Corre las recetas de migración a 17 y a 21 de OpenRewrite sobre un proyecto de prueba de Java 8
y revisa el diff.
- En `NOTAS.md`: qué hizo sola, qué no, y el tiempo ahorrado.

**24 🔴 Rendimiento entre versiones.** La misma carga (el `GarbageWorkload` de `gc` como archivo único) en 8, 11, 17, 21 y 25,
con el recolector por defecto de cada una.
- En `NOTAS.md`: tiempo, pausas y memoria por versión, y la conclusión ("subir de versión acelera").

**25 🔴 Encontrar la versión mínima.** Para un JAR cualquiera, determina la versión mínima de Java que necesita (versión de
bytecode, APIs usadas) sin correrlo.
- Firma: `static int minimumJava(Path jar)`
- Casos: un JAR de 8 da 8; uno que usa `List.of` aunque compile con target 8 se detecta.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Migrar una app de pedidos de Java 8 a 21.** Una app de pedidos escrita en Java 8 (con JAXB para exportar XML,
`javax.annotation`, un script en Nashorn para reglas de descuento y un `JAVA_OPTS` con flags de CMS), migrada de punta
a punta.
- Requisitos: inventario inicial con `jdeps --jdk-internals` y `jdeprscan --for-removal`; una prueba de humo que la
  corre en 8, 11, 17 y 21 y muestra dónde rompe; los arreglos (JAXB de Jakarta, reglas de descuento en Java en lugar
  de Nashorn, flags de G1/unified logging, `jakarta.annotation`); y un informe de rupturas.
- **Se verifica con:** la prueba de humo en verde en 21 (y en 25), la misma salida que la versión original corrida en
  8, y el informe en `NOTAS.md` con cada ruptura, el salto en que apareció y su arreglo.

[↑ Volver al índice](#índice)
