# 05 · `xmltext` — XML, texto e i18n

<!-- toc -->
## Índice

- [05 · `xmltext` — XML, texto e i18n](#05--xmltext--xml-texto-e-i18n)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Tres formas de leer XML](#1-tres-formas-de-leer-xml)
    - [2. XXE y la expansión de entidades](#2-xxe-y-la-expansión-de-entidades)
    - [3. Escribir, validar, consultar y transformar](#3-escribir-validar-consultar-y-transformar)
    - [4. Textos en varios idiomas](#4-textos-en-varios-idiomas)
    - [5. Números y moneda](#5-números-y-moneda)
    - [6. ¿Qué es un carácter?](#6-qué-es-un-carácter)
    - [7. Ordenar y comparar](#7-ordenar-y-comparar)
    - [8. Charsets](#8-charsets)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `08-jdk-apis` · **Paquete:** `dev.raul.oskar.learning.java.xmltext` · **Lección:** 44 de 79
**Enlaces:** [temario](../../Temario.md#08--xmltext--xml-texto-e-i18n) · [ejercicios](../../../08-jdk-apis/src/main/java/dev/raul/oskar/learning/java/xmltext/Exercises.md) · [código](../../../08-jdk-apis/src/main/java/dev/raul/oskar/learning/java/xmltext/) · [pruebas](../../../08-jdk-apis/src/test/java/dev/raul/oskar/learning/java/xmltext/XmltextTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Leer, validar, consultar y transformar XML sin quedarse sin memoria ni abrir la puerta a un ataque; y tratar texto, números y fechas
de varios idiomas sin suponer que todos escriben como tú.

[↑ Volver al índice](#índice)

## Teoría

### 1. Tres formas de leer XML

| | Quién lleva el control | Memoria | Para qué |
|---|---|---|---|
| **DOM** | Tú, sobre un árbol completo | Todo el documento | Navegar y modificar documentos pequeños |
| **SAX** | El parser, que te llama | Constante | Una pasada; el estado lo guardas tú |
| **StAX** | Tú, pidiendo el siguiente | Constante | Una pasada, y poder parar |

Medido con `ParserLab`, un millón de productos (84 MB) y JDK 21: SAX y StAX terminan con 24 MB de heap en alrededor de un segundo; DOM
da `OutOfMemoryError` con 512 MB y necesita 768. La prueba `domNeedsTheWholeFileInMemory` lo repite en pequeño.

- En SAX, un mismo texto puede llegar en **varias** llamadas a `characters`: se acumula. `getElementText` de StAX lo hace por ti.
- `staxCanStopEarly`: el cursor no lee lo que no pides.
- DOM ignora los espacios de nombres si no se activa `setNamespaceAware(true)` (`byDefaultDomIgnoresNamespaces`).

→ [`javax.xml.stream`][stax]

### 2. XXE y la expansión de entidades

Un DTD puede declarar una entidad cuyo valor es **un archivo o una URL**. Los parsers del JDK 21 la resuelven de serie, y así un
documento ajeno lee archivos del servidor (`theDefaultParserReadsFilesForTheAttacker`, con DOM y StAX).

`SafeXml` reúne las fábricas cerradas, porque cada API se cierra distinto:

| API | Ajuste |
|---|---|
| DOM y SAX | `disallow-doctype-decl`: se rechaza cualquier DTD |
| StAX | `SUPPORT_DTD` y `IS_SUPPORTING_EXTERNAL_ENTITIES` en `false` |
| XSD y XSLT | `ACCESS_EXTERNAL_DTD`, `…_SCHEMA` y `…_STYLESHEET` vacíos |

El otro ataque son entidades que se multiplican ("billion laughs"). Ese sí lo detiene el JDK, con un límite de 64,000 expansiones
(`entitiesThatMultiplyHitALimitOfTheJdk`). ➡️ La JDK 25 lo baja a 2,500 y aprieta otros en `conf/jaxp.properties`: un XML legítimo con muchas
entidades o más de 100 niveles puede dejar de leerse al migrar.

→ [OWASP: XXE][xxe] · [Guía de seguridad de JAXP][jaxp]

### 3. Escribir, validar, consultar y transformar

- **Escribir** con `XMLStreamWriter`, que escapa `<` y `&`. Pegar textos produce XML roto o inyectado.
- **XSD** es el contrato: tipos, patrones, orden y claves únicas. Sin `ErrorHandler`, el validador para en el primer error; con él,
  se juntan todos (`theSchemaReportsEveryProblemWithItsLine`).
- **XPath** consulta el árbol. El valor va como **variable** (`$sku`), igual que en un `PreparedStatement`
  (`xpathTakesTheValueAsAVariable`).
- **XSLT** transforma con reglas. El JDK implementa la versión 1.0; para 3.0 se usa Saxon.
- `Schema` y `Templates` se compilan una vez y se comparten entre hilos; `Validator`, `Transformer` y `XPath`, no.

→ [`javax.xml.validation`][validation]

### 4. Textos en varios idiomas

`ResourceBundle` busca `Invoice_es_MX`, `Invoice_es` y la base. Desde 9 los `.properties` se leen en UTF-8; en 8, en ISO-8859-1, y de
ahí los `\u00e9` de los archivos viejos.

- **El respaldo es el idioma del servidor**, no la base: quien pide japonés puede recibir español. `Invoices` lo desactiva con
  `getNoFallbackControl` (`aMissingLanguageUsesTheBaseAndNotTheServers`).
- **`MessageFormat` y el apóstrofo**: uno solo abre un texto literal y se traga los argumentos. Se escribe doble
  (`oneApostropheSwallowsTheArguments`).
- Un número en `{0}` sale con separador de miles, también si es un id (`numbersInAMessageGetThousandsSeparators`).

→ [`MessageFormat`][message] · [JEP 226][jep226]

### 5. Números y moneda

**La moneda es del pedido; el formato, de quien lee.** 98,765.50 MXN es `$98,765.50` en México, `MX$98,765.50` en Estados Unidos y
`98 765,50 $MX` en Francia (`theSameInvoiceInThreeLanguages`). Los espacios del francés no son espacios normales (U+202F y U+00A0).

- `NumberFormat.parse` se detiene en el primer carácter raro **y no avisa**: `"120abc"` da 120, y `"120,50"` leído como inglés da
  12050 (`parsingANumberStopsAtTheFirstStrangeCharacter`). `ParsePosition` permite notarlo.
- `CompactNumberFormat` [12] redondea sin decimales por defecto (`compactNumbersRound`).
- Los datos vienen de CLDR, el estándar por defecto desde 9, y pueden cambiar entre versiones o tener huecos. Medido en 21 y 25: con
  `es-MX`, dos millones salen como `2000 k`; con `es`, `2 millones` (`localeDataIsNotAlwaysWhatYouExpect`).

→ [JEP 252: CLDR][jep252]

### 6. ¿Qué es un carácter?

👨‍👩‍👧‍👦 son 11 `char`, 7 code points y un solo **grafema**, lo que cuenta una persona (`oneCharacterCanBeElevenChars`). `BreakIterator` separa
bien los emojis compuestos desde 20.

"é" puede ser un carácter o dos: iguales en pantalla, distintos para `equals`. `Normalizer` los unifica (`equalOnScreenDifferentInMemory`).

→ [`Normalizer`][normalizer]

### 7. Ordenar y comparar

`sorted()` ordena por el valor de cada `char`: `ábaco` queda después de `zorro`. `Collator` usa las reglas del idioma
(`sortedIsNotAlphabetical`). Su **fuerza** decide qué se ignora: con `PRIMARY`, `cafe` y `CAFÉ` son iguales, pero `ano` y `año` no,
porque en español la ñ es otra letra. En inglés sí lo son.

Las mayúsculas también dependen del idioma: en turco, `title` pasa a `TİTLE` (`upperCaseDependsOnTheLanguage`). Para códigos y
protocolos se usa `Locale.ROOT`.

→ [`Collator`][collator]

### 8. Charsets

Un archivo son bytes; sin saber el charset, el texto se adivina. Desde 18 el valor por defecto es siempre UTF-8 (JEP 400); antes
dependía del sistema.

`new String(bytes, UTF_8)` cambia lo que no entiende por `\uFFFD` y sigue; `Files.readString` lanza `MalformedInputException`
(`readingWithTheWrongCharset`). El XML declara su codificación, y por eso se le entregan **bytes**: con un `Reader` la declaración
se ignora (`xmlDeclaresItsOwnEncoding`).

→ [JEP 400][jep400]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 08-jdk-apis/pom.xml compile exec:java -Dlesson=xmltext
./mvnw -f 08-jdk-apis/pom.xml test -Dtest='XmltextTest'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `CatalogXml.java`: el mismo catálogo con los tres parsers; después, `ParserLab.java`.
2. `SafeXml.java` y `XmltextTest.Attacks`.
3. `CatalogTools.java` con `catalog.xsd` y `catalog.xsl`.
4. `Invoices.java` y los tres `Invoice*.properties`.
5. `Unicode.java` y `XmltextTest.Characters`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `CatalogXml.java` | DOM, SAX, StAX y escritura | `write`, `readDom`, `readSax`, `readStax` | `theThreeParsersReadTheSame` |
| `ParserLab.java` | Memoria de cada parser | `generate`, `main` | `domNeedsTheWholeFileInMemory` |
| `SafeXml.java` | Fábricas sin entidades externas | `dom`, `sax`, `stax`, `schema`, `transformer` | `theSafeFactoriesRefuse` |
| `CatalogTools.java` | XSD, XPath y XSLT | `validate`, `nameOf`, `toHtml` | `XmltextTest.Tools` |
| `Invoices.java` | Textos y formatos por idioma | `render` | `XmltextTest.Languages` |
| `Unicode.java` | Grafemas, normalización y orden | `graphemes`, `sameText`, `sort`, `looksEqual` | `XmltextTest.Characters` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [`javax.xml.stream`][stax], [`javax.xml.validation`][validation], [`MessageFormat`][message], [`Collator`][collator] y
  [`Normalizer`][normalizer] (docs.oracle.com, Java SE 21).
- [Guía de seguridad de JAXP][jaxp] (docs.oracle.com, Java SE 21): límites y propiedades de los parsers.
- [JEP 226][jep226] (properties en UTF-8), [JEP 252][jep252] (CLDR) y [JEP 400][jep400] (UTF-8 por defecto) (openjdk.org).

**Lecturas**

- [XXE Prevention Cheat Sheet][xxe] (OWASP): los ajustes de cada parser.
- [UAX #29][uax29] (unicode.org): cómo se separan los grafemas.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 23 pruebas (`XmltextTest`); 25 ejercicios (6 🎤) y su ⚡ (importador de 500 MB y facturas en tres idiomas); 0
  resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[stax]: https://docs.oracle.com/en/java/javase/21/docs/api/java.xml/javax/xml/stream/package-summary.html
[validation]: https://docs.oracle.com/en/java/javase/21/docs/api/java.xml/javax/xml/validation/package-summary.html
[message]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/text/MessageFormat.html
[collator]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/text/Collator.html
[normalizer]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/text/Normalizer.html
[jaxp]: https://docs.oracle.com/en/java/javase/21/security/java-api-xml-processing-jaxp-security-guide.html
[xxe]: https://cheatsheetseries.owasp.org/cheatsheets/XML_External_Entity_Prevention_Cheat_Sheet.html
[uax29]: https://unicode.org/reports/tr29/
[jep226]: https://openjdk.org/jeps/226
[jep252]: https://openjdk.org/jeps/252
[jep400]: https://openjdk.org/jeps/400
