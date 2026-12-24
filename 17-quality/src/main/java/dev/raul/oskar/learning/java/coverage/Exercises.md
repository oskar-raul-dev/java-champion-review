# Ejercicios: cobertura de código con JaCoCo

<!-- toc -->
## Índice

- [Ejercicios: cobertura de código con JaCoCo](#ejercicios-cobertura-de-código-con-jacoco)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `coverage` · **Guía:** [`docs/lessons/17-quality/01-coverage.md`](../../../../../../../../../../docs/lessons/17-quality/01-coverage.md) ·
> **Dónde se resuelven:** `coverage/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../coverage/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 17-quality/pom.xml verify` (reporte en `17-quality/target/site/jacoco/index.html`)
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Esta lección no es de la ruta corta: no tiene 🎯. JaCoCo 0.8.16 ya está en
> `17-quality` (agente en Surefire, `report` y `check` en `verify`) y `org.jacoco.core` en las pruebas: `CoverageLab`
> instrumenta y analiza en memoria. Ojo: la regla `check` del paquete `coverage` también mide tu `practice/`.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué mide cada métrica?** Para una clase con un `if`, un `for` y un `switch`, calcula a mano instrucciones, ramas,
líneas, métodos y complejidad, y compáralo con el reporte.
- Casos: tus cálculos coinciden con `CoverageLab`. En `NOTAS.md`: por qué la de ramas es la que importa.

**02 🟢 Lee los diamantes.** Quita un caso de `DiscountsTest` y encuentra en el reporte HTML la línea amarilla y el diamante que
lo delata.
- En `NOTAS.md`: la captura en texto (línea, ramas cubiertas/total) y el caso que la vuelve verde.

**03 🟢 De amarillo a verde.** Para cada rama parcial de una clase nueva (con tres `&&` en una línea), escribe el caso que la
cubre.
- Casos: el reporte queda en 100 % de ramas; en un comentario, cuántos casos mínimos hacen falta y por qué.

**04 🟢 100 % de ramas sin aserciones.** Escribe una suite sin aserciones que deje `Discounts` en 100 % de ramas.
- Casos: JaCoCo dice 100 %; una mutación obvia (lección `pitest`) sobrevive. En un comentario: la moraleja.

**05 🟢 🎤 ¿Cómo obtiene JaCoCo la cobertura?** Explica el agente, las sondas y el archivo `jacoco.exec` con
`theInstrumentedClassCarriesAProbeArrayInAConstant` y `runningCodeTurnsProbesOn`.
- En `NOTAS.md`: la respuesta de entrevista; por qué el `.class` en disco no cambia.

**06 🟢 Umbrales por clase.** Agrega una regla `check` por clase (`CLASS`, `LINE`, 80 %) y haz que falle con una clase sin
pruebas.
- Casos: el build falla nombrando la clase; con sus pruebas, pasa.

**07 🟢 Excluir sin trampa.** Excluye `Main` del reporte con `<excludes>` y explica qué no se debe excluir.
- Casos: `Main` desaparece del CSV; en `NOTAS.md`, la diferencia entre excluir código sin lógica y esconder deuda.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Filtros de JaCoCo.** Para cada filtro (records, enums, `switch` de strings, try-with-resources, `synchronized`,
lambdas, `@Generated`), escribe una clase que lo muestre y una prueba con `CoverageLab`.
- Casos: sin llamar al código generado, sus ramas o métodos no cuentan.

**09 🟡 🎤 ¿Por qué 100 % de cobertura no significa probado?** Prepara tres contraejemplos: sin aserciones, aserciones débiles y
un caso límite que nadie probó con 100 % de líneas.
- En `NOTAS.md`: la respuesta y los tres ejemplos.

**10 🟡 Volcado desde una JVM viva.** Arranca una aplicación con el agente en modo `tcpserver` y vuelca la cobertura sin
detenerla (`jacococli dump`).
- Casos: dos volcados en momentos distintos muestran cobertura creciente.

**11 🟡 Instrumentación offline.** Instrumenta las clases con `jacoco:instrument` (o `Instrumenter` a disco) y córrelas sin
agente.
- Casos: la cobertura sale igual que con el agente; en un comentario, cuándo hace falta (Android, entornos sin
  `-javaagent`).

**12 🟡 Cobertura de las pruebas de integración.** Configura Failsafe con su propio `prepare-agent-integration` y un `merge` de
los dos `.exec`.
- Casos: el reporte unido cubre más que cada uno por separado.

**13 🟡 🎤 ¿Qué umbral pondrías en un equipo?** Diseña una regla que suba con el tiempo (*ratchet*) y otra solo para código
nuevo.
- En `NOTAS.md`: la respuesta (por qué un umbral global fijo invita a pruebas sin aserciones) y la configuración.

**14 🟡 Multi-módulo.** Un `report-aggregate` para `16-testing` que junte la cobertura de sus tres módulos.
- Casos: un reporte con los tres módulos; en un comentario, el módulo extra que hace falta.

**15 🟡 Cobertura en IntelliJ.** Compara el reporte de JaCoCo con el corredor de cobertura de IntelliJ (motor propio y motor
JaCoCo).
- En `NOTAS.md`: las diferencias en ramas y en filtros.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Sesiones y `session id`.** Corre dos suites con el mismo `destfile` y `append=true`, y lee las sesiones del `.exec`
con `ExecutionDataReader`.
- Casos: dos sesiones con ids distintos; los datos de cada clase se unen por su id (CRC64 del bytecode).

**17 🟠 🎤 Clases que cambian.** Recompila una clase entre la corrida y el reporte y explica el aviso "Execution data for class
does not match".
- En `NOTAS.md`: por qué JaCoCo identifica las clases por el CRC64 de su bytecode y qué consecuencia tiene en el CI.

**18 🟠 OpenClover.** Mide la misma sección con OpenClover y compara el reporte (instrumenta el código fuente, no el bytecode).
- En `NOTAS.md`: diferencias de métricas y de filtros; qué ventajas tiene instrumentar fuente.

**19 🟠 Cobertura por prueba.** Con `CoverageLab`, calcula qué líneas cubre cada prueba de `DiscountsTest` por separado (una
corrida por prueba).
- Casos: la unión de las coberturas por prueba es la cobertura total; una prueba que no agrega nada se detecta.

**20 🟠 Un reporte propio.** Escribe un reporte en Markdown con la API de análisis (`CoverageBuilder`, `IClassCoverage`):
paquete, clase, ramas y líneas faltantes.
- Casos: el reporte coincide con el CSV de JaCoCo.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Cuéntame un quality gate.** Diseña el gate de un proyecto real: cobertura de ramas de código nuevo, mutación en lo
crítico y análisis estático, con sus umbrales y su costo en tiempo.
- En `NOTAS.md`: la respuesta con la configuración de este repo como ejemplo.

**22 🔴 Un agente de cobertura mínimo.** Escribe un `java.lang.instrument` agent que, con ASM o la Class-File API de 25, inserte
una sonda por método y vuelque al salir qué métodos se ejecutaron.
- Casos: corrido sobre `DiscountsTest`, reporta los cuatro métodos de `Discounts`.

**23 🔴 Cobertura de código generado.** Mide una clase con código de Lombok (`@Data`) y comprueba el filtro de `@Generated`
con `lombok.addLombokGeneratedAnnotation`.
- Casos: sin la anotación, los métodos generados bajan la cobertura; con ella, se filtran.

**24 🔴 Ramas de `switch` con patrones.** Mide un `switch` con patrones y sellados (lección `patterns`) y analiza qué ramas
sintéticas genera `javac` y cuáles filtra JaCoCo.
- En `NOTAS.md`: el bytecode (`javap -c`) y el resultado del análisis.

**25 🔴 Cobertura y JIT.** Mide el costo del agente: una carga de `jmh` con y sin JaCoCo.
- En `NOTAS.md`: la diferencia y por qué las sondas apenas cuestan (un `boolean[]` local y escrituras sin
  sincronizar).

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ La regla del `BigDecimal` y un quality gate.** La regla "prohibido `new BigDecimal(double)`" escrita en
Checkstyle, PMD, SpotBugs y Error Prone, y un quality gate en Maven con JaCoCo, PIT y SpotBugs.
- Requisitos: la misma regla en las cuatro herramientas (lección `codequality`); un perfil `gate` en `17-quality` que
  exige ramas de JaCoCo por paquete, un puntaje mínimo de PIT y cero hallazgos de SpotBugs; código de prueba con la
  violación plantada.
- **Se verifica con:** la violación detectada por las cuatro herramientas (con el mensaje de cada una), `./mvnw -P gate
  verify` que falla con cada umbral roto y pasa sin ellos, y un `NOTAS.md` con lo que encontró cada herramienta y cuál
  conviene.

[↑ Volver al índice](#índice)
