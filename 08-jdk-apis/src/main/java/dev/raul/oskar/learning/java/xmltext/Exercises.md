# Ejercicios: XML, texto e i18n

<!-- toc -->
## Índice

- [Ejercicios: XML, texto e i18n](#ejercicios-xml-texto-e-i18n)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `xmltext` · **Guía:** [`docs/lessons/08-jdk-apis/05-xmltext.md`](../../../../../../../../../../docs/lessons/08-jdk-apis/05-xmltext.md) ·
> **Dónde se resuelven:** `08-jdk-apis/src/main/java/.../xmltext/practice/` y sus pruebas en
> `08-jdk-apis/src/test/java/.../xmltext/practice/` · **Correr:**
> `./mvnw -f 08-jdk-apis/pom.xml test -Dtest='**/xmltext/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[11]`/`[17]`/`[21]` = versión · `EJ-NN` = ítem de *Effective Java*. Esta lección no es
> de la ruta corta: no tiene 🎯. Todo se resuelve con el JDK, sin dependencias.

**Entrevista (🎤):** 01, 05, 08, 12, 16, 20.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿DOM, SAX o StAX?** Cuenta los productos de un catálogo con los tres.
- Casos: el mismo número. En `NOTAS.md`: una situación en la que elegirías cada uno.

**02 🟢 Modificar un documento.** `Prices.raise(Document catalog, BigDecimal percent)` sube todos los precios con DOM.
- Casos: dos decimales con `HALF_EVEN`; guardar con `Transformer` y volver a leer da lo mismo.

**03 🟢 Contar caracteres.** `Texts.length(String)` como lo contaría una persona, para el límite de 280 de una reseña.
- Casos: `"café"` con la tilde aparte cuenta 4; un emoji de familia, 1; una bandera, 1.

**04 🟢 Precios por país.** `Prices.format(BigDecimal, Currency, Locale)`.
- Casos: MXN en `es-MX`, `en-US` y `fr-FR`; JPY no lleva decimales. ¿Por qué comparar con `"98 765,50"` escrito a mano falla?

**05 🟢 🎤 ¿Qué es XXE?** Explícalo con `theDefaultParserReadsFilesForTheAttacker`.
- En `NOTAS.md`: tres cosas que puede hacer un atacante además de leer archivos, y qué cierra cada ajuste de `SafeXml`.

**06 🟢 Traducir un mensaje más.** Agrega a `Invoices` la clave `thanks` en los tres idiomas, con un apóstrofo en francés.
- Casos: una prueba que recorre los archivos y falla si a un idioma le falta una clave.

**07 🟢 Quitar tildes.** `Slugs.of("Café de Olla")` da `cafe-de-olla` con `Normalizer` y una expresión regular.
- Casos: `"Ñandú"`; ¿qué hace con `ø` y `ß`, que no se descomponen?

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 🎤 ¿Cuánta memoria pide cada parser?** Mide con `ParserLab` el heap mínimo de cada uno para 10, 50 y 100 MB.
- Casos: una tabla en `NOTAS.md`. ¿Por qué DOM ocupa varias veces el tamaño del archivo?

**09 🟡 StAX por eventos.** Reescribe `readStax` con `XMLEventReader` y compáralo con el cursor.
- Casos: mismo resultado; mide tiempo y basura con 500,000 productos.

**10 🟡 Un catálogo como `Stream`.** `Stream<Product> products(InputStream)` perezoso, con `Spliterator`.
- Casos: `limit(1)` no lee el resto (compruébalo con un final roto); cerrar el stream cierra el lector (`EJ-09`).

**11 🟡 Errores para personas.** Convierte los mensajes de `CatalogTools.validate` en frases en español, con SKU y línea.
- Casos: patrón, mínimo, elemento que falta y SKU repetido (`cvc-pattern-valid`, `cvc-identity-constraint`…).

**12 🟡 🎤 ¿Por qué `"I".toLowerCase()` rompe un programa en Turquía?** Corre una JVM con `-Duser.language=tr`.
- Casos: un `switch` sobre `comando.toUpperCase()` que deja de reconocer `list`; se arregla con `Locale.ROOT`.

**13 🟡 Leer números de un usuario.** `Numbers.parse(String, Locale)` estricto.
- Casos: `"1.234,50"` en `de-DE`; `"120abc"` se rechaza; `"1,2,3"` en `en-US`: ¿lo acepta el JDK? Decide tú.

**14 🟡 Buscar sin tildes.** `Search.find(List<String> names, String query, Locale)` con `Collator`.
- Casos: `cafe` encuentra `Café`; `ano` no encuentra `año` en español; compara el tiempo de `Collator.compare` y el de
  `CollationKey` al ordenar 100,000 nombres.

**15 🟡 Espacios de nombres.** Lee un documento con dos vocabularios (`urn:tienda` y `urn:envio`) que usan los dos `<id>`.
- Casos: XPath con `NamespaceContext`; el mismo documento con otros prefijos da el mismo resultado.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 🎤 ¿Cómo se guarda y se compara un texto de varios idiomas?** Un índice de nombres que trata igual formas NFC y NFD, mayúsculas y
espacios raros (NBSP).
- Casos: los cuatro parecen iguales en pantalla. En `NOTAS.md`: por qué se normaliza al entrar y no en cada comparación.

**17 🟠 Reparar mojibake.** `Mojibake.repair("cafÃ©")` devuelve `café`, sin dañar un texto que ya estaba bien.
- Casos: doble codificación; un texto con `Ã` legítima; uno que ya perdió datos (`\uFFFD`) no se puede reparar.

**18 🟠 XSLT con parámetros.** Una hoja que recibe el idioma y la moneda y genera un catálogo HTML por categoría.
- Casos: agrupa con el método de Muenchian (XSLT 1.0 no trae `for-each-group`); un texto con `<script>` sale escapado.

**19 🟠 Plurales que `ChoiceFormat` no alcanza.** En polaco y árabe hay más de dos formas. Diseña `Plurals.select(long, Locale)`.
- Casos: polaco con 1, 2, 5, 12 y 22. En `NOTAS.md`: qué ofrece ICU4J.

**20 🟠 🎤 ¿Qué cambió con UTF-8 por defecto?** `[18]` (JEP 400). Corre el mismo programa con las JDK 8, 17 y 21 y
`-Dfile.encoding=ISO-8859-1`.
- Casos: `new String(bytes)`, `FileReader` y `PrintStream`. En `NOTAS.md`: qué son `native.encoding` y `stdout.encoding`.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 XML a objetos.** Un `XmlMapper` con reflexión que lee records con listas y anidados.
- Casos: ida y vuelta; un elemento desconocido se ignora o falla, según un ajuste; sin XXE.

**22 🔴 Validar mientras se lee.** Conecta StAX a un `ValidatorHandler` para validar y procesar en una sola pasada, sin DOM.
- Casos: los productos anteriores al error ya se entregaron; decide y explica si eso es aceptable.

**23 🔴 Un parser propio.** Un lector de un subconjunto de XML (elementos, atributos, texto, comentarios y las cinco entidades).
- Casos: los mismos eventos que StAX en diez documentos; los errores dicen línea y columna.

**24 🔴 Comparar documentos.** `XmlDiff.compare(Document, Document)` ignora el orden de los atributos, los espacios y los prefijos.
- Casos: devuelve rutas XPath de lo que cambió; un producto movido se informa como movido.

**25 🔴 Firmar una factura.** Firma XML con `java.xml.crypto` y verifica la firma después de reordenar atributos.
- Casos: la canonicalización hace que siga válida; cambiar un precio la rompe; ataque de *signature wrapping*: un producto
  agregado fuera de lo firmado.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Importador de catálogo de 500 MB y facturas en tres idiomas.**
- Requisitos: un comando `import <archivo>` que lee con StAX, valida contra `catalog.xsd` y escribe un CSV, sin pasar de 64 MB de
  heap. Los productos inválidos van a un informe con su línea y no detienen el resto; un XML mal formado sí.
- Protegido contra XXE y expansión de entidades, con pruebas de los dos ataques.
- Un comando `invoice <pedido> <idioma>` genera la factura en español, inglés y francés: textos con `ResourceBundle`, plurales,
  moneda del pedido y líneas ordenadas con `Collator`.
- **Se verifica con:** un archivo generado de 500 MB en una JVM con `-Xmx64m`, midiendo productos por segundo; los errores
  sembrados aparecen todos y con su línea; las tres facturas comparadas con textos esperados.

[↑ Volver al índice](#índice)
