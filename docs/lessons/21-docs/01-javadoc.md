# 01 · `javadoc` — Documentación del código y su HTML

<!-- toc -->
## Índice

- [01 · `javadoc` — Documentación del código y su HTML](#01--javadoc--documentación-del-código-y-su-html)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Comentarios y etiquetas](#1-comentarios-y-etiquetas)
    - [2. Las etiquetas del JDK que no son estándar](#2-las-etiquetas-del-jdk-que-no-son-estándar)
    - [3. `{@snippet}`: ejemplos que no se desactualizan](#3-snippet-ejemplos-que-no-se-desactualizan)
    - [4. Generar el HTML y `-Xdoclint`](#4-generar-el-html-y--xdoclint)
    - [5. Personalizar: estilos, taglets y doclets](#5-personalizar-estilos-taglets-y-doclets)
    - [6. Más allá de Javadoc](#6-más-allá-de-javadoc)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `21-docs` · **Paquete:** `dev.raul.oskar.learning.java.javadoc` · **Lección:** 71 de 79
**Enlaces:** [temario](../../Temario.md#21--javadoc--documentación-del-código-y-su-html) · [ejercicios](../../../21-docs/src/main/java/dev/raul/oskar/learning/java/javadoc/Exercises.md) · [código](../../../21-docs/src/main/java/dev/raul/oskar/learning/java/javadoc/) · [pruebas](../../../21-docs/src/test/java/dev/raul/oskar/learning/java/javadoc/JavadocTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo se documenta una API y cómo se personaliza el HTML que genera Javadoc: las etiquetas (incluidas las del JDK, que
no son estándar), los fragmentos `{@snippet}` que se validan, `-Xdoclint`, los enlaces a la documentación del JDK,
una hoja de estilos propia, un taglet que pinta una insignia y un doclet que reporta la cobertura de documentación.
Todo con la herramienta `javadoc` corrida dentro del mismo proceso.

[↑ Volver al índice](#índice)

## Teoría

### 1. Comentarios y etiquetas

Un comentario `/** ... */` va antes de la declaración. Su **primera oración**, o un **`{@summary}`** [10] al principio,
es el resumen de las tablas. Las etiquetas **en línea** van dentro del texto: `{@code}`, `{@link}`, `{@linkplain}`,
`{@value}`, `{@inheritDoc}`, `{@return}` [16] y `{@snippet}` [18]. Las de **bloque** van al final: `@param` (en un
record, una por componente en el encabezado), `@return`, `@throws`, `@see`, `@since` y `@deprecated`, junto con
`@Deprecated(since, forRemoval)`. `Catalog` y `Price` las usan todas (`tagsBecomeSections`: el `@summary`, los
"Record Components" y el aviso "for removal").

### 2. Las etiquetas del JDK que no son estándar

`@apiNote` (para quien usa la API), `@implSpec` (lo que una subclase debe respetar) y `@implNote` (detalles de esta
implementación) aparecen en todo el JDK, pero **javadoc no las conoce por defecto**: hay que declararlas con
`-tag apiNote:a:"API Note:"`. Sin eso, avisan como etiquetas desconocidas. Es la pregunta 🎤 de la lección.

### 3. `{@snippet}`: ejemplos que no se desactualizan

- **En línea**: el código va dentro del comentario y admite marcas como `// @highlight substring="withVat"`, que en el
  HTML sale en negrita.
- **Externo**: `{@snippet file="CatalogExample.java" region="uso"}` toma una región de
  `snippet-files/CatalogExample.java`, delimitada por `@start region` y `@end`. Las marcas no se publican, y
  `@link` enlaza un nombre del fragmento con su documentación (`snippetsAreHighlightedAndLinked`).
- **Validado**: Maven compila ese archivo como cualquier fuente, así que un cambio de API lo rompe. javadoc falla si la
  región no existe: `region not found` (`aSnippetWithAnUnknownRegionFails`). Es la respuesta a "¿cómo evitas que un
  ejemplo se desactualice?" (JEP 413).

### 4. Generar el HTML y `-Xdoclint`

`JavadocTest` corre `javadoc` con `ToolProvider.findFirst("javadoc")`, sin lanzar otro proceso, con
`--source-path`, `-d`, `-Xdoclint:all`, las tres `-tag`, el taglet, la hoja de estilos y `-linkoffline`. La
documentación de la lección sale **sin un solo aviso**, con búsqueda integrada (`search.html`;
`itGeneratesTheSiteWithoutDoclintWarnings`).

- **`-Xdoclint`** revisa la documentación: `@param` y `@return` faltantes, HTML mal cerrado, referencias rotas
  (`missingParamsAndBadHtmlAreReported`). También funciona en `javac`. Al preparar la lección avisó dos cosas reales:
  un `@summary` que no estaba al principio y constructores por defecto sin comentario.
- **`-link`/`-linkoffline`** enlazan los tipos del JDK con su documentación oficial. `Optional` lleva a
  `docs.oracle.com/.../java/util/Optional.html` (`jdkTypesLinkToTheOfficialDocs`). `-linkoffline` usa una
  `element-list` local, sin red.

→ [La herramienta `javadoc`][javadoc-tool] · [JEP 413: fragmentos de código][jep413]

### 5. Personalizar: estilos, taglets y doclets

- **Estilos**: `--add-stylesheet tienda.css` copia la hoja al sitio (a la raíz en JDK 21, a `resource-files/` en 25) y
  la enlaza en cada página, encima de la de javadoc. `--main-stylesheet` la reemplaza; también existen `-header`, `-bottom` y `-doctitle` (ejercicio 14).
- **Taglets** (`jdk.javadoc.doclet.Taglet`): `JavaVersionTaglet` convierte `@java 21` en una insignia
  `<span class="java-badge">Java 21+</span>` (`theCustomTagletAndStylesheetAreApplied`). Se pasa con `-taglet` y
  `-tagletpath`, y javadoc lo crea por reflexión, así que necesita un constructor público sin argumentos.
- **Doclets** (`jdk.javadoc.doclet.Doclet`): reemplazan al generador de HTML. `CoverageDoclet` recorre el modelo de
  `javax.lang.model` (`DocletEnvironment`), lee los comentarios con `DocTrees` y escribe un reporte de cobertura con su
  propia opción `-out` ("documentados: 3 de 4", `itReportsUndocumentedPublicMembers`). La API vieja
  `com.sun.javadoc` se removió en [13].

### 6. Más allá de Javadoc

`maven-javadoc-plugin` (`javadoc:jar` para Maven Central; ejercicio 11), Maven Site con reportes, AsciiDoc con
Asciidoctor, OpenAPI para APIs REST, comentarios en Markdown [23] (`///`, lección `language25`), los ADRs y el README
como documentación viva.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 21-docs/pom.xml test -Dtest='JavadocTest'          # javadoc en el mismo proceso, menos de 1 s
./mvnw -f 21-docs/pom.xml exec:java -Dlesson=javadoc          # la API documentada en uso
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Catalog.java`, `Price.java` y `package-info.java`: la API documentada.
2. `snippet-files/CatalogExample.java`: el fragmento externo.
3. `JavaVersionTaglet.java` y `CoverageDoclet.java`.
4. `JavadocTest.java`, con las opciones de javadoc en `TheLessonApi.generate`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Catalog.java`, `Price.java`, `package-info.java` | Todas las etiquetas y dos fragmentos | `priceOf`, `withVat`, `totalWithoutVat` | `JavadocTest.TheLessonApi` |
| `snippet-files/CatalogExample.java` | Un fragmento externo que compila | región `uso` | `snippetsAreHighlightedAndLinked` |
| `JavaVersionTaglet.java` | Un taglet de bloque | `toString`, `getName` | `theCustomTagletAndStylesheetAreApplied` |
| `CoverageDoclet.java` | Un doclet con su opción | `run`, `getSupportedOptions` | `JavadocTest.CustomDoclet` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [La herramienta `javadoc`][javadoc-tool] y [la especificación de comentarios][doc-spec] (docs.oracle.com, Java SE 21).
- [JEP 413][jep413] (openjdk.org).
- [`jdk.javadoc.doclet`][doclet-api] (docs.oracle.com, Java SE 21).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 8 pruebas (`JavadocTest`); 25 ejercicios (6 🎤) y su ⚡; 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[javadoc-tool]: https://docs.oracle.com/en/java/javase/21/docs/specs/man/javadoc.html
[doc-spec]: https://docs.oracle.com/en/java/javase/21/docs/specs/javadoc/doc-comment-spec.html
[jep413]: https://openjdk.org/jeps/413
[doclet-api]: https://docs.oracle.com/en/java/javase/21/docs/api/jdk.javadoc/jdk/javadoc/doclet/package-summary.html
