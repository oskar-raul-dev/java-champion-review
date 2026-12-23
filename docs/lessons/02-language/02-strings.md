# 02 · `strings` — Inmutabilidad, pool, intern y regex

<!-- toc -->
## Índice

- [02 · `strings` — Inmutabilidad, pool, intern y regex](#02--strings--inmutabilidad-pool-intern-y-regex)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Inmutable a propósito](#1-inmutable-a-propósito)
    - [2. El pool: identidad frente a igualdad](#2-el-pool-identidad-frente-a-igualdad)
    - [3. `intern()` y la deduplicación de G1](#3-intern-y-la-deduplicación-de-g1)
    - [4. Compact Strings](#4-compact-strings)
    - [5. Concatenación: de `StringBuilder` a `invokedynamic`](#5-concatenación-de-stringbuilder-a-invokedynamic)
    - [6. La API nueva: de 11 a 15](#6-la-api-nueva-de-11-a-15)
    - [7. Regex: compilar una vez y entender los cuantificadores](#7-regex-compilar-una-vez-y-entender-los-cuantificadores)
    - [8. Backtracking catastrófico (ReDoS)](#8-backtracking-catastrófico-redos)
    - [9. Las trampas de `split`](#9-las-trampas-de-split)
    - [10. Unicode: normalización, NBSP, locale y code points](#10-unicode-normalización-nbsp-locale-y-code-points)
    - [11. String Templates: preview en 21, retirados en 23](#11-string-templates-preview-en-21-retirados-en-23)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `02-language` · **Paquete:** `dev.raul.oskar.learning.java.strings` · **Lección:** 9 de 79 · 🎯
**Enlaces:** [temario](../../Temario.md#02--strings--inmutabilidad-pool-intern-y-regex) · [ejercicios](../../../02-language/src/main/java/dev/raul/oskar/learning/java/strings/Exercises.md) · [código](../../../02-language/src/main/java/dev/raul/oskar/learning/java/strings/) · [pruebas](../../../02-language/src/test/java/dev/raul/oskar/learning/java/strings/StringsTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-22.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Por qué `String` es como es (inmutable, compartida en un pool, compacta en memoria), qué genera javac cuando
concatenas, y cómo usar `java.util.regex` y Unicode sin caer en las trampas que salen en revisiones de código y en
entrevistas: `==`, `split`, la i turca, el NBSP y el backtracking catastrófico.

[↑ Volver al índice](#índice)

## Teoría

### 1. Inmutable a propósito

Un `String` no cambia después de construirse: todo método que "modifica" devuelve otra instancia. Eso permite tres
cosas que no serían seguras con un objeto mutable:

- **Llave de un `HashMap`**: el hash se calcula una vez y se guarda en el campo `hash`; si la cadena pudiera cambiar,
  la entrada quedaría en el cubo equivocado.
- **Seguridad**: un nombre de archivo o una URL validados no pueden cambiar entre la validación y el uso.
- **Compartir sin copiar**: el pool (apartado 2) y los literales solo son posibles porque nadie puede modificar la
  instancia compartida. Es el caso de libro de *Effective Java*, ítem 17 (minimizar la mutabilidad).

→ [`String` (Java SE 21)][string]

### 2. El pool: identidad frente a igualdad

Los literales de cadena se **internan**: dos literales iguales en cualquier clase son la misma instancia (JLS
§3.10.5). Lo mismo pasa con las **expresiones constantes** (JLS §15.29): `"ja" + "va"`, o una variable `final`
inicializada con un literal más otro literal, se pliegan al compilar en un solo `ldc "java"`. En cambio, una
concatenación con un valor que solo se conoce en ejecución crea un objeto nuevo, fuera del pool, y `new String("java")`
crea siempre otro objeto.

Por eso `==` entre cadenas "a veces funciona": funciona con literales y constantes, y falla con lo que viene de un
archivo, de la red o de una concatenación. Comparar contenido es siempre `equals` (o `equalsIgnoreCase`,
`contentEquals`). Lo muestra `StringPool` (`literalsShareInstance`, `constantConcatenationIsFolded`,
`runtimeConcatenationIsNotPooled`) y lo prueba `StringsTest.Pool`.

Ojo en jshell: allí una variable `final` de nivel superior es un campo de una clase sintética, no una variable local
constante, y la concatenación **no** se pliega. Pruébalo en una clase compilada.

→ [JLS §3.10.5][jls3] · [JLS §15.29][jls15]

### 3. `intern()` y la deduplicación de G1

`s.intern()` devuelve la instancia canónica del pool: la que ya existía, o `s` misma si era la primera. La tabla del
pool (`StringTable`) es una tabla hash nativa de tamaño fijo (`-XX:StringTableSize`) que se inspecciona con
`jcmd <pid> VM.stringtable`.

- **Hasta Java 6** las cadenas internadas vivían en la PermGen, de tamaño fijo: internar sin control terminaba en
  `OutOfMemoryError: PermGen space`. **Desde Java 7** viven en el heap y el GC las recoge cuando nadie las referencia.
- `intern()` sirve cuando hay **muchas copias de pocos valores** (códigos de moneda, categorías) y controlas el punto
  de entrada. El costo: una búsqueda en una tabla nativa en cada llamada.
- La **deduplicación de G1** (`-XX:+UseStringDeduplication`, JEP 192) hace algo parecido sin tocar el código: el GC
  encuentra cadenas con el mismo contenido y hace que compartan el arreglo de bytes. No las vuelve `==` (son objetos
  distintos), pero ahorra la mayor parte de la memoria.

→ [JVM Anatomy Quark #10: `String.intern()`][shipilev-intern] · [JEP 192][jep192]

### 4. Compact Strings

Hasta Java 8, un `String` guardaba un `char[]`: dos bytes por carácter aunque el texto fuera ASCII. **Desde Java 9**
(JEP 254) guarda un `byte[]` y un campo `coder`: `LATIN1` (un byte por carácter) si todo el texto cabe en Latin-1, o
`UTF16` (dos bytes) si no. En texto mayoritariamente ASCII, el heap de cadenas se reduce casi a la mitad.

La decisión se toma por cadena: un solo `"€"` la pasa entera a `UTF16`. Se desactiva con `-XX:-CompactStrings` (el
ejercicio 23 lo mide). La API pública no cambió: `charAt`, `length` y compañía siguen hablando de unidades UTF-16.

→ [JEP 254][jep254]

### 5. Concatenación: de `StringBuilder` a `invokedynamic`

Con `--release 8`, javac traduce `a + b + c` a `new StringBuilder().append(a).append(b).append(c).toString()`.
**Desde Java 9** (JEP 280), con `--release 9` o más, la traduce a un solo `invokedynamic` a
`StringConcatFactory.makeConcatWithConstants`: la JVM elige la estrategia en ejecución, precalcula el tamaño exacto y
evita copias. Es una decisión del compilador: un `.class` compilado con `--release 8` sigue usando `StringBuilder`
aunque corra en una JVM 21. Se ve con `javap -c` (ejercicio 24).

Lo que **no** cambió: `+=` dentro de un bucle crea una cadena nueva en cada vuelta y copia todo lo acumulado, así que
el costo es cuadrático. Fuera de los bucles, `+` es lo más legible y ya es óptimo; dentro, un solo `StringBuilder`,
o `String.join`, `StringJoiner` y `Collectors.joining` cuando hay separadores (*Effective Java*, ítem 63). Lo muestra
`Concatenation` (`joinNaive` frente a `joinWithBuilder`) y lo prueba `StringsTest.Concatenating`.

→ [JEP 280][jep280] · [`StringConcatFactory`][concat]

### 6. La API nueva: de 11 a 15

| Versión | Métodos | Qué resuelven |
|---|---|---|
| 11 | `strip`, `stripLeading`, `stripTrailing`, `isBlank`, `lines`, `repeat` | `trim` solo quita `<= U+0020`; `strip` usa `Character.isWhitespace` |
| 12 | `indent`, `transform` | Sangría por línea (normaliza el fin de línea a `\n`) y encadenar funciones |
| 15 | Text blocks (`"""`), `formatted`, `stripIndent`, `translateEscapes` | Texto de varias líneas sin concatenar ni escapar; el margen común se quita al compilar |

Una trampa que muchos no conocen: **ni `trim` ni `strip` quitan el NBSP** (`U+00A0`), porque
`Character.isWhitespace` lo excluye a propósito (es un espacio "que no separa"). Para limpiarlo hay que usar una regex
con `(?U)\s` o tratarlo a mano (apartado 10). Lo muestra `ModernStringApi` y lo prueba `StringsTest.ModernApi`
(`neitherTrimNorStripRemovesNbsp`).

→ [Guía de text blocks (Java SE 21)][textblocks] · [JEP 378][jep378]

### 7. Regex: compilar una vez y entender los cuantificadores

`String.matches`, `replaceAll` y `split` (salvo con separadores de un carácter que no son metacaracteres) compilan
el patrón **en cada llamada**. En un bucle o en un método caliente, eso es el costo escondido: compila una vez en un
`static final Pattern` y reusa el `Matcher` (*Effective Java*, ítem 6). Lo muestra `Regexes.SKU`.

- `matches` exige que el texto entero encaje; `find` busca en cualquier parte; `lookingAt`, desde el inicio.
- **Grupos con nombre** `[7]`: `(?<number>\d{8})` y `m.group("number")`, más legibles y más robustos que los índices.
- **Cuantificadores**: codicioso (`.+`, se come todo y devuelve de a poco), perezoso (`.+?`, come lo mínimo) y
  posesivo (`.++`, se come todo y **nunca** devuelve). `a*+a` no encaja con `aaa`: el posesivo no deja una `a` para
  el final.
- En los reemplazos, `$` y `\` son especiales: un valor que viene del usuario se pasa por
  `Matcher.quoteReplacement`.

→ [`Pattern` (Java SE 21)][pattern]

### 8. Backtracking catastrófico (ReDoS)

El motor de `java.util.regex` es de **backtracking**: cuando una alternativa falla, vuelve atrás y prueba otra. Con
cuantificadores anidados sobre lo mismo, el número de caminos crece de forma exponencial con la longitud del texto, y
una entrada de 30 caracteres puede tardar minutos: es un ataque de denegación de servicio (ReDoS).

Desde el JDK 9, el motor recuerda dónde falló un `+` o `*` sobre un grupo, así que el ejemplo clásico `(a+)+$` ya no
explota. Pero un cuantificador **acotado** sí: medido en el JDK 21 con `find()`, `(a+){1,100}$` contra
`"a".repeat(n) + "!"` tarda unos 6 ms con n = 16, 53 ms con n = 20 y 600 ms con n = 24. Las defensas: cuantificadores
posesivos o grupos atómicos (`(?>…)`), patrones sin ambigüedad, límites al largo de la entrada, y no aceptar regex del
usuario. Los motores sin backtracking (Thompson, RE2) no tienen el problema, a cambio de no soportar referencias hacia
atrás.

→ [*Regular Expression Matching Can Be Simple And Fast*][rsc] (Russ Cox)

### 9. Las trampas de `split`

`split(regex)` equivale a `split(regex, 0)`, y el 0 significa "quita las cadenas vacías del final". Las tres trampas:

| Expresión | Resultado | Por qué |
|---|---|---|
| `"a,b,,".split(",")` | `[a, b]` | Límite 0: las vacías del final desaparecen |
| `"a,b,,".split(",", -1)` | `[a, b, "", ""]` | Límite negativo: se conservan |
| `",a".split(",")` | `["", a]` | La vacía del **inicio** sí se queda |
| `"1.5".split(".")` | `[]` | El argumento es una regex: `.` es cualquier carácter |
| `"".split(",")` | `[""]` | Un elemento, no cero |

Para separadores literales: `Pattern.quote(".")` o `"\\."`. Desde Java 8, una coincidencia de **ancho cero** al
inicio no produce la cadena vacía inicial (`"ab".split("")` da `[a, b]`). Lo muestra `Regexes.splitTraps`.

### 10. Unicode: normalización, NBSP, locale y code points

- **Normalización**: "é" puede ser un code point (`U+00E9`, forma NFC) o dos (`e` + `U+0301`, forma NFD). Se ven
  iguales y **no** son `equals`. `Normalizer.normalize(s, NFC)` antes de comparar o guardar; `NFD` y luego borrar
  `\p{M}` para quitar tildes (`UnicodeText.stripAccents`).
- **Clases de caracteres**: sin flags, `\s`, `\w` y `\d` son solo ASCII. `(?U)` (`UNICODE_CHARACTER_CLASS`) las
  vuelve Unicode: `\s` atrapa el NBSP y `\w` la "é". `\p{L}` (letra), `\p{N}` (número) y `\p{M}` (marca) funcionan
  siempre.
- **Locale**: `toLowerCase()` y `toUpperCase()` sin argumento usan el locale por defecto de la JVM. En turco,
  `"TITLE".toLowerCase()` da `"tıtle"` (i sin punto) y un `equals` contra `"title"` falla. Para identificadores,
  llaves y protocolos: `Locale.ROOT`. Además, `"ß".toUpperCase()` es `"SS"`: la longitud cambia.
- **Code points**: un `char` es una unidad UTF-16, no un carácter. Un emoji fuera del BMP (`👍`) son dos `char`
  (un par sustituto): `length()` da 2 y `codePoints().count()` da 1. `StringBuilder.reverse` respeta los pares, pero
  no las marcas combinantes: para "caracteres percibidos" hace falta `BreakIterator` o `\X`.

→ [`Normalizer` (Java SE 21)][normalizer]

### 11. String Templates: preview en 21, retirados en 23

`STR."\{x} + \{y} = \{x + y}"` llegó como preview en Java 21 (JEP 430) y 22 (JEP 459). En 2024 el equipo de Amber
concluyó que el diseño no era el correcto y **la preview se retiró en el JDK 23**: la JEP 465, que la proponía
para 23, quedó retirada y la función salió del JDK, sin reemplazo por ahora. Hoy, lo mismo se escribe con `formatted`, `String.format`, `MessageFormat` o concatenación. Es una buena
pregunta de entrevista justamente porque mucha gente cree que ya existen. ➡️ Lo que sí llegó después de 21 está en
`26-java25`.

→ [JEP 430][jep430] · [JEP 465][jep465] · [*Update on String Templates*][amber-st] (Gavin Bierman, amber-spec-experts)

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 02-language/pom.xml exec:java -Dlesson=strings        # el recorrido de Main
./mvnw -f 02-language/pom.xml test -Dtest='StringsTest'          # las pruebas de la lección
./mvnw -f 02-language/pom.xml test -Dtest='**/strings/**/*Test'  # la lección y tus ejercicios de practice/
```

Para ver el plegado de constantes y la concatenación con `invokedynamic`:

```bash
./mvnw -q -f 02-language/pom.xml compile
javap -c -p -cp 02-language/target/classes dev.raul.oskar.learning.java.strings.StringPool
javap -c -p -cp 02-language/target/classes dev.raul.oskar.learning.java.strings.Concatenation
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `StringPool.java`: identidad e igualdad; compara `constantConcatenationIsFolded` con
   `runtimeConcatenationIsNotPooled` y mira las dos en `javap`.
2. `Concatenation.java`: `joinNaive` frente a `joinWithBuilder`; en `javap`, busca el `invokedynamic` dentro del
   bucle de `joinNaive`.
3. `ModernStringApi.java`: `trimVersusStrip` con EM SPACE y con NBSP, y el text block de `receipt`.
4. `Regexes.java`: los patrones `static final`, el grupo con nombre de `orderNumber`, los cuantificadores y
   `splitTraps`.
5. `UnicodeText.java`: `stripAccents`, `normalizeName` con datos sucios, la i turca y los emojis.
6. `StringsTest.java`: una clase `@Nested` por archivo, cada trampa con su prueba.
7. `Main.java`: el recorrido corto que imprime todo junto.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `StringPool.java` | Pool de literales, constantes plegadas, `intern` | `literalsShareInstance`, `newStringIsDistinct`, `constantConcatenationIsFolded`, `runtimeConcatenationIsNotPooled`, `internReturnsCanonical` | `StringsTest.Pool` |
| `Concatenation.java` | `+=` en bucle frente a `StringBuilder`, `StringJoiner`, `String.join`, `Collectors.joining` | `joinNaive`, `joinWithBuilder`, `joinWithJoiner`, `joinIdiomatic`, `joinStream` | `StringsTest.Concatenating` |
| `ModernStringApi.java` | API de 11 a 15 y text blocks | `trimVersusStrip`, `isBlank`, `lines`, `receipt`, `indent`, `rule` | `StringsTest.ModernApi` |
| `Regexes.java` | `Pattern` compilado, `matches`/`find`, grupos con nombre, cuantificadores, `split` | `isSku`, `matchesVersusFind`, `orderNumber`, `greedyVersusLazy`, `greedyVersusPossessive`, `splitTraps` | `StringsTest.Regex` |
| `UnicodeText.java` | NFD/NFC, NBSP, `(?U)`, locale, code points | `stripAccents`, `normalizeName`, `nbspMatchesSpace`, `lowerCaseByLocale`, `lengthVersusCodePoints`, `words` | `StringsTest.Unicode` |
| `Main.java` | Recorrido corto | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [`String`][string] (docs.oracle.com, Java SE 21): los métodos de 11, 12 y 15, y la nota sobre `intern`.
- [`Pattern`][pattern] (docs.oracle.com, Java SE 21): la tabla de construcciones, los flags y la comparación con Perl.
- [Guía de text blocks][textblocks] (docs.oracle.com, Java SE 21): espacios finales, `\s`, `\<línea>` y la sangría.
- [JLS §3.10.5 (literales de cadena)][jls3] y [§15.29 (expresiones constantes)][jls15]: qué se interna y qué se
  pliega al compilar.
- [JEP 254: Compact Strings][jep254], [JEP 280: Indify String Concatenation][jep280], [JEP 192: String Deduplication
  in G1][jep192], [JEP 378: Text Blocks][jep378] (openjdk.org): el porqué de cada cambio, con sus mediciones.
- [JEP 430][jep430] y [JEP 465][jep465] (openjdk.org): String Templates y su retirada.

**Lecturas**

- [JVM Anatomy Quark #10: `String.intern()`][shipilev-intern] (Aleksey Shipilëv): cuánto cuesta `intern` de verdad y
  por qué no conviene como deduplicador casero.
- [*Regular Expression Matching Can Be Simple And Fast*][rsc] (Russ Cox): backtracking frente a autómatas, con el
  ejemplo que explota; la base del ejercicio 29.
- [*Update on String Templates*][amber-st] (Gavin Bierman, lista amber-spec-experts, abril de 2024): por qué se
  retiraron.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 36 pruebas (`StringsTest`); 30 ejercicios (6 🎯, 7 🎤) y su ⚡; 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios; JMH se fija en `docs/Versions.md` al resolver el ⚡.

[↑ Volver al índice](#índice)

[string]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/String.html
[pattern]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/regex/Pattern.html
[normalizer]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/text/Normalizer.html
[concat]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/invoke/StringConcatFactory.html
[textblocks]: https://docs.oracle.com/en/java/javase/21/text-blocks/index.html
[jls3]: https://docs.oracle.com/javase/specs/jls/se21/html/jls-3.html#jls-3.10.5
[jls15]: https://docs.oracle.com/javase/specs/jls/se21/html/jls-15.html#jls-15.29
[jep192]: https://openjdk.org/jeps/192
[jep254]: https://openjdk.org/jeps/254
[jep280]: https://openjdk.org/jeps/280
[jep378]: https://openjdk.org/jeps/378
[jep430]: https://openjdk.org/jeps/430
[jep465]: https://openjdk.org/jeps/465
[shipilev-intern]: https://shipilev.net/jvm/anatomy-quarks/10-string-intern/
[rsc]: https://swtch.com/~rsc/regexp/regexp1.html
[amber-st]: https://mail.openjdk.org/pipermail/amber-spec-experts/2024-April/004106.html
