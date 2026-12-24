# 01 · `apache` — Apache Commons y librerías casi core

<!-- toc -->
## Índice

- [01 · `apache` — Apache Commons y librerías casi core](#01--apache--apache-commons-y-librerías-casi-core)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Primero, el JDK](#1-primero-el-jdk)
    - [2. commons-lang3 y commons-text](#2-commons-lang3-y-commons-text)
    - [3. CSV, archivos y comprimidos](#3-csv-archivos-y-comprimidos)
    - [4. Colecciones: Commons y Guava](#4-colecciones-commons-y-guava)
    - [5. Estadística](#5-estadística)
    - [6. Pools por dentro](#6-pools-por-dentro)
    - [7. HttpComponents](#7-httpcomponents)
    - [8. Documentos: POI, PDFBox y Tika](#8-documentos-poi-pdfbox-y-tika)
    - [9. Lucene: el índice invertido](#9-lucene-el-índice-invertido)
    - [10. El costo: el árbol de dependencias](#10-el-costo-el-árbol-de-dependencias)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `14-libraries` · **Paquete:** `dev.raul.oskar.learning.java.apache` · **Lección:** 55 de 79
**Enlaces:** [temario](../../Temario.md#14--apache--apache-commons-y-librerías-casi-core) · [ejercicios](../../../14-libraries/src/main/java/dev/raul/oskar/learning/java/apache/Exercises.md) · [código](../../../14-libraries/src/main/java/dev/raul/oskar/learning/java/apache/) · [pruebas](../../../14-libraries/src/test/java/dev/raul/oskar/learning/java/apache/ApacheTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué resuelve cada librería que aparece en casi cualquier proyecto Java, qué parte ya trae el JDK y qué trampa tiene cada una.
Con la Tienda: un catálogo en CSV que acaba en Excel y PDF, un pool de terminales y un buscador en español con Lucene.

[↑ Volver al índice](#índice)

## Teoría

### 1. Primero, el JDK

| Antes se usaba | Hoy en el JDK |
|---|---|
| `StringUtils.isBlank`, `repeat`, `strip` | `String.isBlank`, `repeat`, `strip` [11], salvo con `null` |
| `FileUtils.readFileToString` | `Files.readString` [11] |
| `Hex`, `Base64` de commons-codec | `HexFormat` [17], `java.util.Base64` [8] |
| `ImmutableList.of`, `Optional` de Guava | `List.of` [9], `java.util.Optional` [8] |
| `EqualsBuilder`, `HashCodeBuilder` | records [16], `Objects` [7] |
| HttpClient | `java.net.http.HttpClient` [11] |

Cada dependencia trae sus propias dependencias y sus propios CVE. Conviene agregarla cuando resuelve algo que el JDK no.

### 2. commons-lang3 y commons-text

`StringUtils` acepta `null` en todo (`stringUtilsAcceptsNull`): cómodo, y también una forma de esconder un `null` que no debía
llegar. `Texts` usa `stripAccents`, `normalizeSpace` y `LevenshteinDistance` con umbral (`suggestionsUseEditDistance`).

- `isNumeric` solo mira si hay dígitos: `"99999999999"` pasa y no cabe en un `int` (`isNumericDoesNotMeanParsable`).
- `ToStringBuilder.reflectionToString` imprime **todos** los campos, contraseñas incluidas
  (`reflectionToStringPrintsSecrets`).
- **`StringSubstitutor.createInterpolator()`** no solo rellena variables: también lee archivos y propiedades del sistema
  (`theInterpolatorReadsMoreThanYourVariables`). Hasta la versión 1.9 además ejecutaba scripts: es **Text4Shell**
  (CVE-2022-42889). Con texto de un usuario se usa un `StringSubstitutor` con un mapa propio, como `Texts.fill`.

→ [commons-lang][lang] · [commons-text][text] · [CVE-2022-42889][cve]

### 3. CSV, archivos y comprimidos

- **commons-csv**: un campo puede llevar comas, comillas y saltos de línea, así que `split(",")` no basta
  (`csvSurvivesCommasQuotesAndNewlines`: tres registros en cuatro líneas). El **BOM** que agrega Excel se queda pegado al
  nombre de la primera columna; `BOMInputStream` de commons-io lo quita.
- **commons-compress**: el JDK trae ZIP y GZIP, pero no TAR ni 7z. Al extraer hay dos ataques: una entrada `../../evil.txt` que
  sale del directorio y una que se expande sin límite. `Archives.extract` usa `resolveIn` para el primero y un máximo de bytes
  para el segundo, y rechaza enlaces (`aTarCannotEscapeItsDirectoryNorGrowWithoutLimit`).
- **commons-io**: `Tailer` sigue un archivo que crece (`aTailerFollowsAFileThatGrows`), y `FileAlterationObserver` compara dos
  fotos de un directorio (`anObserverComparesTwoSnapshots`). Los dos **sondean** cada cierto tiempo; `WatchService`, en
  cambio, recibe eventos del sistema en Linux y Windows (en macOS también sondea). En discos de red, sondear suele ser lo que funciona.
- **commons-cli** convierte argumentos en opciones con tipos (`commandLineArgumentsBecomeARecord`).

→ [commons-csv][csv] · [commons-compress][compress] · [commons-io][io]

### 4. Colecciones: Commons y Guava

- commons-collections4: `MultiValuedMap` (una clave, varios valores), `MultiSet` (cuenta repetidos; sustituye a `Bag`, en
  desuso desde 4.6) y `BidiMap`, donde el valor también es único: meter uno repetido **borra** la otra clave
  (`collectionsTheJdkDoesNotHave`).
- **La cadena de gadgets de 2015**: `InvokerTransformer` llama por reflexión al método que le digan. Mientras fue
  `Serializable`, un atacante podía armar un objeto que ejecutaba comandos al deserializarlo. Desde la 4.1 ya no lo es
  (`theGadgetOf2015IsNoLongerSerializable`). El problema de fondo es deserializar datos ajenos (lección `serialization`).
- **Guava**: `ImmutableList` es un tipo, no una envoltura como `Collections.unmodifiableList`
  (`guavaImmutableListIsATypeNotAWrapper`), y `LoadingCache` carga una vez por clave y desaloja por tamaño
  (`aLoadingCacheLoadsOncePerKeyAndEvicts`). Para un caché nuevo, el propio Guava recomienda Caffeine.

→ [commons-collections][collections] · [Guava: caches][guava]

### 5. Estadística

`theAverageHidesTheTail`: con 98 peticiones de 10 ms y dos de 2 segundos, la media ronda los 50 ms, la mediana es 10 y el p99
son 2 segundos. `LongSummaryStatistics` no da percentiles; `DescriptiveStatistics` sí, a cambio de guardar todos los valores.
commons-math 3.6.1 es de 2016 y es la última estable; sus sucesoras son commons-numbers, commons-statistics y commons-rng.

### 6. Pools por dentro

commons-pool2 es el motor de DBCP. `TerminalPool` define su ciclo de vida: `create`, `validateObject` antes de prestar y
`passivateObject` al devolver, que borra el estado del cliente anterior (`objectsAreReusedCleanedAndReplacedWhenBroken`).

Un pool tiene dos ajustes que importan: el máximo y **cuánto se espera** cuando se agota. Sin `maxWait`, la espera es infinita.
Un objeto que no se devuelve es una **fuga**, y el síntoma aparece en otro lado: quien falla es el siguiente que pide
(`anExhaustedPoolFailsAfterMaxWait`, `aConnectionLeakExhaustsDbcp`). Para conexiones JDBC, HikariCP es hoy lo más usado (lección
`dataaccess`).

→ [commons-pool][pool] · [commons-dbcp][dbcp]

### 7. HttpComponents

Los dos clientes reutilizan la conexión: tres peticiones, un solo puerto de origen (`bothClientsReuseTheConnection`). En el de
Apache, el pool se ve y se configura, y una respuesta sin cerrar deja ocupada su conexión: la siguiente petición falla con
`ConnectionRequestTimeoutException`, que habla de **nuestro** pool y no del servidor
(`aResponseLeftOpenKeepsItsConnection`). La forma segura es `execute(request, handler)`, que la libera siempre.

→ [HttpClient 5][http]

### 8. Documentos: POI, PDFBox y Tika

- **POI**: una celda guarda la fórmula y su último valor calculado. Si no se evalúa antes de guardar, quien lea el archivo sin
  recalcular verá un 0 (`aSpreadsheetKeepsNumbersAndFormulas`). `XSSFWorkbook` tiene todo en memoria; para archivos grandes
  está `SXSSFWorkbook`.
- **PDFBox**: un PDF no tiene párrafos, sino texto en coordenadas, con el origen abajo a la izquierda. Las 14 fuentes básicas
  solo cubren alfabetos latinos (`aPdfRoundTripAndTheLimitsOfItsBasicFonts`).
- **Tika**: mira el contenido. Un PDF llamado `foto.jpg` es `application/pdf` para Tika e `image/jpeg` para
  `Files.probeContentType` (`tikaLooksAtTheContentNotTheExtension`). Su trampa: `parseToString` corta en 100,000 caracteres
  **sin avisar** (`parseToStringCutsLongTextsInSilence`).

→ [POI][poi] · [PDFBox][pdfbox] · [Tika][tika]

### 9. Lucene: el índice invertido

Un índice invertido guarda, de cada **término**, los documentos que lo tienen: buscar es leer una lista, no recorrer textos.
`SearchIndex.terms()` lo enseña. Es el motor de Elasticsearch, OpenSearch y Solr.

- **El analyzer decide qué se puede encontrar**: el texto y la búsqueda pasan por el mismo, y solo coinciden términos idénticos
  (`theAnalyzerDecidesWhatCanBeFound`).
- **El de serie no siempre sirve.** Medido con Lucene 10.6.1: `SpanishAnalyzer` deja «café» como `café` y «cafés» como `caf`,
  así que buscar en singular **no encuentra** el plural (`theStockSpanishAnalyzerSplitsSingularAndPlural`).
  `SearchIndex.shopAnalyzer` arma la cadena a mano: minúsculas, palabras vacías, sin acentos y `SpanishPluralStemFilter`.
- **BM25** puntúa: pesan más los términos raros (`idf`), los repetidos cada vez suman menos (`tf`), y a igualdad gana el
  documento corto (`bm25PrefersRareTermsAndShortDocuments`; `explain` lo desarma).
- Se escribe en segmentos que no cambian: lo nuevo se ve después del `commit`, y actualizar es borrar y volver a escribir
  (`writesAreInvisibleUntilTheCommitAndReplaceById`).

→ [Lucene: puntaje][lucene]

### 10. El costo: el árbol de dependencias

Esta sección declara unas veinte librerías y su classpath pasa de setenta JARs. Al armarla hubo un conflicto real: Maven elige
la versión **más cercana a la raíz**, no la más nueva, y dejaba SLF4J en 1.7.36 (la pide HttpClient) aunque Tika pide 2.0. Por
eso el `pom.xml` la fija en `dependencyManagement` (lección `maven`; ejercicio 18).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 14-libraries/pom.xml compile exec:java              # CSV → Excel y PDF → búsqueda
./mvnw -f 14-libraries/pom.xml test -Dtest='ApacheTest'        # las pruebas de la lección
```

En la salida aparecen tres avisos esperados: SLF4J y Log4j API sin proveedor (Tika y POI registran a través de ellos; lección
`logging`), y Lucene, que correría más rápido con el módulo incubador `jdk.incubator.vector`.

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Main.java`: el recorrido completo.
2. `Texts.java`, `Catalog.java` y `Archives.java`.
3. `TerminalPool.java`, y después los pools de conexiones en `ApacheTest.Pools` y `ApacheTest.Http`.
4. `Documents.java` y `SearchIndex.java`.
5. El `pom.xml`: `dependencyManagement`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Texts.java` | lang3 y text | `slug`, `suggest`, `fill` | `ApacheTest.Text` |
| `Catalog.java` | commons-csv y el BOM | `read`, `write` | `csvSurvivesCommasQuotesAndNewlines`, `aBadPriceSaysItsLine` |
| `Archives.java` | `.tar.gz` con límites | `tarGz`, `extract` | `aTarCannotEscapeItsDirectoryNorGrowWithoutLimit` |
| `ReportOptions.java` | commons-cli | `parse`, `printHelp` | `commandLineArgumentsBecomeARecord` |
| `TerminalPool.java` | commons-pool2 | `borrow`, `giveBack` | `ApacheTest.Pools` |
| `Documents.java` | POI, PDFBox y Tika | `spreadsheet`, `pdf`, `type`, `text` | `ApacheTest.DocumentsAndSearch` |
| `SearchIndex.java` | Lucene | `shopAnalyzer`, `put`, `search`, `explain`, `terms` | `ApacheTest.DocumentsAndSearch` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- Commons: [lang][lang], [text][text], [io][io], [csv][csv], [compress][compress], [collections][collections], [pool][pool] y
  [dbcp][dbcp] (commons.apache.org).
- [HttpClient 5][http] (hc.apache.org), [POI][poi], [PDFBox][pdfbox] y [Tika][tika] (apache.org).
- [Lucene: cómo se calcula el puntaje][lucene] (lucene.apache.org, 10.0).
- [Guava: caches][guava] (GitHub).
- [CVE-2022-42889][cve] (nvd.nist.gov): Text4Shell.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 30 pruebas (`ApacheTest`); 25 ejercicios (6 🎤) y su ⚡ (buscador de documentos con Lucene y Tika); 0
  resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[lang]: https://commons.apache.org/proper/commons-lang/
[text]: https://commons.apache.org/proper/commons-text/
[io]: https://commons.apache.org/proper/commons-io/
[csv]: https://commons.apache.org/proper/commons-csv/
[compress]: https://commons.apache.org/proper/commons-compress/examples.html
[collections]: https://commons.apache.org/proper/commons-collections/
[pool]: https://commons.apache.org/proper/commons-pool/
[dbcp]: https://commons.apache.org/proper/commons-dbcp/configuration.html
[http]: https://hc.apache.org/httpcomponents-client-5.6.x/
[poi]: https://poi.apache.org/components/spreadsheet/quick-guide.html
[pdfbox]: https://pdfbox.apache.org/
[tika]: https://tika.apache.org/
[lucene]: https://lucene.apache.org/core/10_0_0/core/org/apache/lucene/search/package-summary.html
[guava]: https://github.com/google/guava/wiki/CachesExplained
[cve]: https://nvd.nist.gov/vuln/detail/CVE-2022-42889
