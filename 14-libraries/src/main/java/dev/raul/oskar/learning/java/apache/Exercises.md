# Ejercicios: Apache Commons y librerías casi core

<!-- toc -->
## Índice

- [Ejercicios: Apache Commons y librerías casi core](#ejercicios-apache-commons-y-librerías-casi-core)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `apache` · **Guía:** [`docs/lessons/14-libraries/01-apache.md`](../../../../../../../../../../docs/lessons/14-libraries/01-apache.md) ·
> **Dónde se resuelven:** `14-libraries/src/main/java/.../apache/practice/` y sus pruebas en
> `14-libraries/src/test/java/.../apache/practice/` · **Correr:**
> `./mvnw -f 14-libraries/pom.xml test -Dtest='**/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[11]`/`[17]`/`[21]` = versión · `EJ-NN` = ítem de *Effective Java*. Esta lección no es
> de la ruta corta: no tiene 🎯. Todas las librerías ya están en el `pom.xml` de la sección.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué de Commons ya trae el JDK?** Busca el equivalente en el JDK 21 de diez métodos de commons-lang3, commons-io,
commons-codec y Guava, con su versión (`EJ-59`).
- Casos: una prueba por par que muestra que dan lo mismo, y el caso con `null` en que no.

**02 🟢 Iniciales.** `Names.initials(String fullName)` con commons-lang3 o commons-text.
- Casos: `"ana maría lópez"` → `AML`; `null` y `"  "` → `""`.

**03 🟢 Leer un CSV ajeno.** Lee un catálogo separado por `;` con coma decimal (`120,50`) con commons-csv.
- Casos: precios correctos como `BigDecimal`; una columna que falta da un error con su nombre.

**04 🟢 Contar ventas.** `Sales.top(List<String> skus, int n)` con `MultiSet`, y la misma con `groupingBy` y `counting`.
- Casos: las dos dan lo mismo; los empates salen en orden alfabético.

**05 🟢 🎤 ¿Por qué un BOM rompe la primera columna?** Quita `BOMInputStream` de una copia de `Catalog.read` y explica el error.
- Casos: el mapa de encabezados contiene `"\uFEFFsku"`. En `NOTAS.md`: de dónde sale el BOM.

**06 🟢 Un comando con ayuda.** Agrega a `ReportOptions` la opción `--format` (`csv` o `xlsx`) y `--help`.
- Casos: un formato desconocido da un error que lista los válidos; `--help` funciona sin `--input`.

**07 🟢 Tamaños legibles.** Lista un directorio con el tamaño de cada archivo (`FileUtils.byteCountToDisplaySize`).
- Casos: 1,048,575 bytes. En `NOTAS.md`: qué hace con el redondeo y si te sirve.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Un `.zip` que no se expande de más.** Agrega a `Archives` un `extractZip` con límite de bytes y de número de entradas.
- Casos: no te fíes de `getSize()`, que puede ser -1 o mentir: cuenta los bytes que lees.

**09 🟡 🎤 ¿Qué pasa si no devuelves un objeto a un pool?** Explícalo con `aConnectionLeakExhaustsDbcp` y
`aResponseLeftOpenKeepsItsConnection`, y di cómo se encuentra la fuga en producción.
- Casos: `setRemoveAbandonedOnBorrow` y `setLogAbandoned` recuperan la conexión y escriben la pila de quien la pidió.

**10 🟡 Plantillas con valores por defecto.** Un `fill` que admite `${name:-cliente}` y anidadas, sin abrir los lookups.
- Casos: el valor por defecto; `${file:UTF-8:/etc/hosts}` sigue siendo una variable desconocida.

**11 🟡 `equals` con builders.** Escribe `equals` y `hashCode` de una clase con `EqualsBuilder` y `HashCodeBuilder`, y con
`Objects` (`EJ-10`, `EJ-11`).
- Casos: el contrato en las dos. En `NOTAS.md`: cuál dejarías, y por qué un record te ahorra las dos.

**12 🟡 Seguir un log que rota.** Un `Tailer` que sobrevive a que el archivo se renombre y nazca otro.
- Casos: ninguna línea se repite ni se pierde al rotar; mide qué pasa si el archivo nuevo ya es más largo que el viejo.

**13 🟡 🎤 ¿Qué fue la cadena de gadgets de commons-collections?** Explícala con `theGadgetOf2015IsNoLongerSerializable` y la
lección `serialization`.
- En `NOTAS.md`: qué hacía `InvokerTransformer`, qué cambió en 3.2.2 y 4.1, y por qué el culpable es `readObject`.

**14 🟡 Hoja con encabezado.** Agrega a `Documents.spreadsheet` una fila de encabezado en negritas, fija al desplazarse, y el
ancho de cada columna.
- Casos: al releerla, la fórmula suma las filas correctas.

**15 🟡 Un caché con estadísticas.** Compara un `LoadingCache` de Guava con expiración con un `LinkedHashMap` LRU (lección
`collections`).
- Casos: expiración con un `Ticker` falso, sin `sleep`; aciertos y fallos con `recordStats()`.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Un Excel de un millón de filas.** Escribe el catálogo repetido con `SXSSFWorkbook` y léelo con el modelo de eventos, en
una JVM con `-Xmx64m`.
- Casos: con `XSSFWorkbook`, `OutOfMemoryError`; con streaming, termina.

**17 🟠 🎤 ¿`HttpClient` del JDK o HttpComponents?** Compáralos en pool, timeouts, reintentos, HTTP/2 e interceptores.
- Casos: el mismo límite de dos conexiones por host con los dos. En `NOTAS.md`: cuál elegirías hoy y por qué.

**18 🟠 Conflicto de versiones.** Quita el `dependencyManagement` de SLF4J y Commons Logging, y explica con
`dependency:tree -Dverbose` qué versión gana cada una.
- En `NOTAS.md`: la regla de Maven, la de Gradle (lección `gradle`), y qué se rompería.

**19 🟠 PDF con cualquier alfabeto.** Usa una fuente TrueType con `PDType0Font` para escribir `日本` y `→`.
- Casos: Tika recupera el texto; compara el tamaño del archivo con la fuente completa y con el subconjunto.

**20 🟠 Archivos subidos por usuarios.** `Uploads.accept(Path file, Set<String> allowed)`: acepta por tipo real, límite de tamaño y
límite de texto.
- Casos: un PDF llamado `foto.jpg`; un `.xlsx` renombrado a `.zip`; un texto de más de 100,000 caracteres no se corta en
  silencio.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 ¿Cómo funciona un índice invertido?** Escribe uno con `Map<String, int[]>` y búsqueda con `AND`, y explica qué agrega
Lucene: segmentos, BM25, saltos en las listas y fusiones.
- Casos: los mismos resultados que `SearchIndex` sobre 1,000 textos sintéticos con semilla fija.

**22 🔴 Resaltar coincidencias.** Agrega a `SearchIndex` un fragmento del texto con las palabras encontradas entre `<b>`.
- Casos: buscar `café` resalta `Cafés` con su forma original; el HTML del texto sale escapado.

**23 🔴 Autocompletar.** Sugerencias mientras se escribe, con n-gramas al indexar (`EdgeNGramTokenFilter`).
- Casos: `caf` encuentra los cafés. En `NOTAS.md`: por qué el analyzer de la búsqueda es distinto, y cuánto crece el índice.

**24 🔴 Percentiles sin guardar todo.** Compara `DescriptiveStatistics` con un estimador de memoria constante
(`PSquarePercentile`) en un millón de latencias.
- Casos: el error del p99 en tres distribuciones con semilla fija; la memoria de cada uno.

**25 🔴 Tu propio pool.** Un `SimplePool<T>` con `Semaphore` y una cola, con límite, espera máxima y validación, y pruébalo contra
commons-pool2 con 16 hilos.
- Casos: nunca hay más de `max` prestados; un objeto roto se reemplaza; devolver dos veces el mismo es un error.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Buscador de documentos con Lucene y Tika.**
- Requisitos: un comando con commons-cli (`index <directorio>` y `search <palabras>`) que recorre un directorio, saca el texto
  de PDF, Excel y texto plano con Tika, y guarda el índice en disco. Los archivos sin cambios (por tamaño y fecha o hash) no
  se vuelven a leer, y los borrados salen del índice. Los resultados traen nombre, tipo, puntaje y un fragmento.
- Un archivo dañado o con contraseña se reporta y no detiene el resto. El texto que pasa del límite se avisa.
- **Se verifica con:** pruebas sobre un directorio temporal con archivos generados por `Documents`: busca en los tres formatos,
  singular y plural con y sin acento, reindexa después de cambiar, agregar y borrar un archivo (contando cuántos se leyeron) y
  sobrevive a un PDF truncado.

[↑ Volver al índice](#índice)
