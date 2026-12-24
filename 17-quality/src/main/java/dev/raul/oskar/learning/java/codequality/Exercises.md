# Ejercicios: análisis estático y estilo

<!-- toc -->
## Índice

- [Ejercicios: análisis estático y estilo](#ejercicios-análisis-estático-y-estilo)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `codequality` · **Guía:** [`docs/lessons/17-quality/02-codequality.md`](../../../../../../../../../../docs/lessons/17-quality/02-codequality.md) ·
> **Dónde se resuelven:** `codequality/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../codequality/practice/ExNN<Nombre>Test.java`; los archivos con olores, en
> `src/test/resources/codequality/practice/` · **Correr:** `./mvnw -f 17-quality/pom.xml verify`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Esta lección no es de la ruta corta: no tiene 🎯. Ya están en `17-quality`:
> Checkstyle 14.5.0, PMD 7.30.0 (con CPD), SpotBugs 4.10.5, Error Prone 2.54.0, NullAway 0.14.4 y JSpecify 1.0.1, en el
> build (`verify`) y como librerías en las pruebas (`CodequalityTest` tiene los helpers `checkstyle`, `pmd`,
> `errorProne` y `spotbugs`). Ojo: tu código de `practice/` pasa por los mismos `check` del build; los ejemplos con olores
> van en `src/test/resources`.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué diferencia hay entre analizar código fuente y bytecode?** Explica con `OneSmellFourTools` qué ve cada herramienta
y por qué cada una encuentra cosas distintas.
- En `NOTAS.md`: la respuesta de entrevista con la tabla texto / AST / AST de javac / bytecode y un ejemplo de cada una.

**02 🟢 Arregla `Smelly`.** Copia `Smelly.java` a `practice/` y arréglalo hasta que las cuatro herramientas no reporten nada.
- Casos: los cuatro helpers devuelven listas vacías sobre tu versión.

**03 🟢 Supresiones.** Suprime un hallazgo de cada herramienta de la manera correcta: `// NOPMD`, `@SuppressWarnings` de Error
Prone, `@SuppressFBWarnings` y `SuppressWarningsHolder` de Checkstyle.
- Casos: cada hallazgo desaparece solo para esa línea; en un comentario, por qué cada supresión lleva una razón.

**04 🟢 Formato con Spotless.** Agrega Spotless con google-java-format (fija las versiones) y compara `spotless:check` con
Checkstyle.
- Casos: `spotless:apply` arregla el formato de un archivo desordenado; en `NOTAS.md`, qué reglas de Checkstyle sobran
  con un formateador.

**05 🟢 🎤 ¿Cuándo cada herramienta?** Arma una tabla "problema → herramienta que lo encuentra antes" con diez problemas reales.
- En `NOTAS.md`: la tabla y la respuesta de entrevista.

**06 🟢 Find Security Bugs.** Agrega el plugin de SpotBugs para seguridad y encuentra una inyección SQL y un `Random` usado
para tokens.
- Casos: los dos hallazgos (`SQL_INJECTION_JDBC`, `PREDICTABLE_RANDOM`) en un archivo de ejemplo.

**07 🟢 CPD en el curso.** Corre CPD sobre `02-language` y `03-concurrency` y revisa los duplicados que encuentre.
- En `NOTAS.md`: los tres duplicados más grandes y si vale la pena quitarlos.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Una regla de PMD en XPath.** Escribe una regla XPath "prohibido `System.exit` fuera de `Main`" y pruébala con PMD
Designer o con el helper.
- Casos: la regla marca `System.exit` en una clase cualquiera y no en `Main`.

**09 🟡 🎤 ¿Cómo introducirías calidad en un legado con 10,000 avisos?** Diseña la estrategia (baseline, solo código nuevo,
reglas por fases) y pruébala con una *baseline* de SpotBugs o de Checkstyle.
- Casos: con la baseline, un aviso viejo no rompe el build y uno nuevo sí. En `NOTAS.md`: la respuesta.

**10 🟡 NullAway en serio.** Lleva `@NullMarked` a una lección completa del curso y arregla lo que reporte NullAway.
- Casos: la lección compila con NullAway en `ERROR`; en un comentario, los tres arreglos más interesantes.

**11 🟡 Error Prone con parches.** Usa `-XepPatchChecks` y `-XepPatchLocation` para que Error Prone corrija solo un problema.
- Casos: el parche aplicado arregla el hallazgo; en un comentario, qué checks ofrecen arreglo.

**12 🟡 Complejidad.** Encuentra con PMD (`CyclomaticComplexity`, `CognitiveComplexity`) los tres métodos más complejos del
curso y simplifica uno.
- Casos: el método simplificado baja de complejidad y sus pruebas siguen pasando.

**13 🟡 🎤 Falsos positivos.** Encuentra un falso positivo en cada herramienta y decide cómo tratarlo (suprimir, ajustar la regla,
cambiar el código).
- En `NOTAS.md`: los cuatro casos y la respuesta de entrevista sobre ruido.

**14 🟡 Modernizer.** Corre Modernizer sobre un proyecto de Java 8 (lección `versions`) y migra lo que reporte.
- Casos: `Vector`, `new Integer`, Guava `Optional` y `Charsets` reemplazados por sus equivalentes del JDK.

**15 🟡 OWASP Dependency-Check.** Corre Dependency-Check sobre `11-web` y explica un CVE encontrado (o por qué no hay).
- En `NOTAS.md`: el reporte resumido y cómo se configura un umbral de CVSS.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Un check de Checkstyle.** Escribe un `AbstractCheck` que prohíba `new BigDecimal(double)` sobre los tokens (no con regex),
y compáralo con la regla de texto.
- Casos: tu check no marca el comentario que sí marca la regla `BigDecimalDouble`.

**17 🟠 🎤 SonarQube.** Levanta SonarQube en Docker, analiza `17-quality` con `sonar-maven-plugin` importando JaCoCo, y explica el
quality gate de código nuevo.
- En `NOTAS.md`: el resultado y la respuesta de entrevista sobre deuda técnica y código nuevo.

**18 🟠 OpenRewrite.** Corre las recetas de JUnit 4 a JUnit 5 sobre `junit-legacy` (en una copia) y revisa el diff.
- En `NOTAS.md`: qué migró sola y qué no.

**19 🟠 Una regla de PMD en Java.** La misma regla del ejercicio 8 escrita en Java (`AbstractJavaRule` de PMD 7), y la diferencia
con XPath.
- Casos: las dos reglas dan los mismos hallazgos; en un comentario, cuándo conviene cada una.

**20 🟠 Spotless y Checkstyle juntos.** Configura los dos sin que se contradigan (orden de imports, longitud, llaves) y
documenta las reglas que apagaste.
- Casos: un archivo formateado por Spotless pasa Checkstyle.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Cuéntame cómo funciona Error Prone.** Escribe un `BugChecker` mínimo (por ejemplo, "prohibido `Optional.get()` sin
`isPresent`") y explica cómo se engancha a javac.
- En `NOTAS.md`: el recorrido (plugin de javac, `TaskListener`, `com.sun.source`, matchers) y la respuesta de
  entrevista.

**22 🔴 Un detector de SpotBugs.** Escribe un detector (`OpcodeStackDetector`) que encuentre `new BigDecimal(D)V` en el
bytecode con cualquier argumento double, no solo constantes.
- Casos: tu detector marca `fromVariable` de `Smelly`, que `DMI_BIGDECIMAL_CONSTRUCTED_FROM_DOUBLE` no marca.

**23 🔴 Análisis incremental en el CI.** Mide `verify` de `17-quality` con y sin caché de PMD, y con Error Prone solo en los
módulos cambiados.
- En `NOTAS.md`: los tiempos y la configuración recomendada.

**24 🔴 Las lecciones del curso pasan por los linters.** Un script (o un target de Ant, lección `ant`) que copie el código de tres
lecciones a `17-quality` y los analice, con un reporte unido.
- Casos: el reporte unido lista los hallazgos por lección; en `NOTAS.md`, qué arreglarías primero.

**25 🔴 NullAway frente al checker de nulidad de JSpecify.** Compara NullAway con el Checker Framework (Nullness Checker) sobre el
mismo código anotado.
- En `NOTAS.md`: qué encuentra cada uno, cuánto tarda y cuál meterías en un proyecto.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ La regla del `BigDecimal` en las cuatro herramientas y un quality gate.** La regla "prohibido
`new BigDecimal(double)`" escrita en Checkstyle, PMD, SpotBugs y Error Prone, y un quality gate en Maven con JaCoCo, PIT
y SpotBugs.
- Requisitos: un check de Checkstyle sobre tokens, una regla de PMD (XPath o Java), un detector de SpotBugs y un
  `BugChecker` de Error Prone, todos para la misma regla; un perfil `gate` con ramas de JaCoCo por paquete, puntaje de
  PIT y cero hallazgos de SpotBugs (es el mismo ⚡ de `coverage`).
- **Se verifica con:** pruebas que pasan `Smelly.java` por tus cuatro reglas y comparan qué líneas marca cada una (el
  literal, el comentario, la variable), `./mvnw -P gate verify` que falla con cada umbral roto, y un `NOTAS.md` con la
  comparación texto / AST / bytecode.

[↑ Volver al índice](#índice)
