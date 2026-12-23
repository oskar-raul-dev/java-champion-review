# 01 · `language25` — El lenguaje después de 21

<!-- toc -->
## Índice

- [01 · `language25` — El lenguaje después de 21](#01--language25--el-lenguaje-después-de-21)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Variables y patrones sin nombre [22]](#1-variables-y-patrones-sin-nombre-22)
    - [2. Flexible constructor bodies [25]](#2-flexible-constructor-bodies-25)
    - [3. Compact source files e instance `main` [25]](#3-compact-source-files-e-instance-main-25)
    - [4. Programas de varios archivos [22]](#4-programas-de-varios-archivos-22)
    - [5. Module import declarations [25]](#5-module-import-declarations-25)
    - [6. Patrones primitivos [pv 25]](#6-patrones-primitivos-pv-25)
    - [7. Javadoc en Markdown [23]](#7-javadoc-en-markdown-23)
    - [8. Lo que se retiró: String Templates](#8-lo-que-se-retiró-string-templates)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `26-java25` (módulo `language`, JDK 25 con `--enable-preview`) · **Paquete:**
`dev.raul.oskar.learning.java.language25` · **Lección:** 75 de 79
**Enlaces:** [temario](../../Temario.md#26--language25--el-lenguaje-después-de-21) · [ejercicios](../../../26-java25/language/src/main/java/dev/raul/oskar/learning/java/language25/Exercises.md) · [código](../../../26-java25/language/src/main/java/dev/raul/oskar/learning/java/language25/) · [pruebas](../../../26-java25/language/src/test/java/dev/raul/oskar/learning/java/language25/Language25Test.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Lo que cambió en el lenguaje entre 21 y 25: `_` para lo que no se usa, sentencias antes de `super(…)`, programas sin
clase ni `static`, `import module`, patrones primitivos (en preview), Javadoc en Markdown, y qué se retiró. Viene de
las lecciones `patterns` y `oop` y del tutorial `jshell`.

[↑ Volver al índice](#índice)

## Teoría

### 1. Variables y patrones sin nombre [22]

`_` (JEP 456) dice "esto no se usa", y el compilador lo garantiza: no se puede leer
(`anUnnamedVariableCannotBeRead`). Sirve en `catch (NumberFormatException _)`, en parámetros de lambdas, en variables
de `for` y en patrones de record, donde más luce. `Unnamed.horizontalLength` deconstruye una línea y solo nombra las
`x`: `case Line(Point(var x1, _), Point(var x2, _))` (`underscoreMarksWhatIsNotUsed`).

→ [JEP 456][jep456]

### 2. Flexible constructor bodies [25]

Antes de 25, `super(…)` tenía que ser la primera sentencia. Validar un argumento obligaba a meter un método estático en
la propia llamada. Desde 25 (JEP 513), el constructor puede **validar, calcular y asignar campos propios** antes de
`super(…)`:

```java
public PricedProduct(String sku, String currency) {
    if (!sku.matches("[A-Z]{3}-\\d{4}")) throw new IllegalArgumentException(...);   // validar
    this.currency = currency;                                                        // asignar un campo propio
    super(sku);
}
```

Lo segundo arregla un error clásico. Si el padre llama a un método sobrescrito desde su constructor, el hijo ahora ve
el campo ya asignado (`aFieldAssignedBeforeSuperIsVisibleToTheParent`: "CAF-0001 (MXN)" en lugar de "CAF-0001
(null)"). Sigue prohibido **usar** `this` antes de `super`, es decir, leer campos o llamar a métodos de instancia: es
el "contexto de construcción temprana" (`usingThisBeforeSuperIsStillForbidden`).

→ [JEP 513][jep513]

### 3. Compact source files e instance `main` [25]

Un archivo puede ser solo métodos (JEP 512), sin clase, sin `static` y sin `String[] args`, y la clase `IO` trae
`println` y `readln`:

```java
void main() {
    IO.println("Hola desde un archivo compacto: " + total(2, 12_000));
}
```

`java Hello.java` lo corre (`aCompactSourceFileRunsWithoutClassOrStatic`). Pensado para aprender y para scripts. El
compilador lo envuelve en una clase implícita.

→ [JEP 512][jep512]

### 4. Programas de varios archivos [22]

Desde 22 (JEP 458), el *source launcher* compila bajo demanda los demás `.java` del directorio. `java Shop.java`
encuentra `Prices.java` sin compilar antes (`theLauncherFindsOtherSourceFiles`). Junto con los archivos compactos,
alcanza para prototipos de varias clases sin build.

→ [JEP 458][jep458]

### 5. Module import declarations [25]

`import module java.base;` (JEP 511) importa todos los paquetes exportados por el módulo. `ModuleImports` usa
`List`, `LocalDate` y `Collectors` sin un import de paquete (`importModuleBringsEveryExportedPackage`). Si dos módulos
exportan un tipo con el mismo nombre, usarlo es ambiguo: con `java.base` y `java.desktop`, `List` existe en
`java.util` y en `java.awt` (`twoModulesExportingTheSameNameMakeItAmbiguous`). Un import explícito del tipo lo
resuelve. Útil en scripts; en producción, los imports explícitos dicen de dónde viene cada tipo.

→ [JEP 511][jep511]

### 6. Patrones primitivos [pv 25]

En preview de 23 a 25 (JEP 507), los patrones aceptan tipos primitivos:

- `switch` sobre `long`, `double` o `boolean`, con guardas (`PrimitivePatterns.sizeClass`, `flag`).
- `instanceof` que pregunta si un valor **cabe** en otro tipo sin perder información: `value instanceof byte b`
  (`PrimitivePatterns.fitsInByte`: 100 sí, 300 no).

Sin `--enable-preview` no compila (`withoutEnablePreviewItDoesNotCompile`). Como toda preview, puede cambiar antes de
ser final.

→ [JEP 507][jep507]

### 7. Javadoc en Markdown [23]

Los comentarios `///` (JEP 467) se escriben en Markdown: `**negrita**`, listas, `` `código` `` y enlaces a tipos entre
corchetes (`[String]`). `javadoc` los convierte en el mismo HTML (`markdownDocCommentsAreRenderedByJavadoc` revisa
`<strong>` y `<code>` en el resultado). El fuente queda mucho más legible que con `<p>`, `<ul>` y `{@code}`.

→ [JEP 467][jep467]

### 8. Lo que se retiró: String Templates

Los *String Templates* (`STR."n = \{n}"`) fueron preview en 21 y 22 (JEP 430 y JEP 459) y se **retiraron en 23**
para rediseñarlos. En 25 no compilan ni con preview (`stringTemplatesWereRemoved`). Es un recordatorio de lo que
significa "preview": no hay garantía de que llegue.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
export JAVA_HOME=~/.sdkman/candidates/java/25.0.4-tem                                   # o: sdk env en 26-java25/
./mvnw -f 26-java25/pom.xml -pl language verify                                           # compila y prueba con preview
MAVEN_OPTS=--enable-preview ./mvnw -q -f 26-java25/pom.xml -pl language exec:java -Dlesson=language25
(cd 26-java25/language/examples && $JAVA_HOME/bin/java Hello.java)                       # un archivo compacto
(cd 26-java25/language/examples/multifile && $JAVA_HOME/bin/java Shop.java)              # varios archivos
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Unnamed.java` y `FlexibleConstructors.java`.
2. `examples/Hello.java` y `examples/multifile/`.
3. `ModuleImports.java` y `PrimitivePatterns.java`.
4. `examples/markdown/Cart.java`.
5. `Language25Test.java`; luego `Main`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Unnamed.java` | `_` en `catch`, patrones de record, lambdas y `for` | `parseOrZero`, `horizontalLength`, `keysByInitial`, `countAll` | `Language25Test.UnnamedVariables` |
| `FlexibleConstructors.java` | Validar y asignar antes de `super` | `Product`, `PricedProduct` | `Language25Test.FlexibleConstructorBodies` |
| `PrimitivePatterns.java` | `switch` sobre `long` y `boolean`, `instanceof byte` | `sizeClass`, `fitsInByte`, `flag` | `Language25Test.PrimitivePatternsInPreview` |
| `ModuleImports.java` | `import module java.base` | `summary` | `Language25Test.SourcesAndImports` |
| `examples/Hello.java`, `examples/multifile/`, `examples/markdown/Cart.java` | Archivo compacto, varios archivos, Javadoc en Markdown | — | `Language25Test.SourcesAndImports` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial** (openjdk.org)

- [JEP 456: Unnamed Variables & Patterns][jep456] · [JEP 458: Multi-File Source-Code Programs][jep458] ·
  [JEP 467: Markdown Documentation Comments][jep467]
- [JEP 511: Module Import Declarations][jep511] · [JEP 512: Compact Source Files and Instance Main Methods][jep512] ·
  [JEP 513: Flexible Constructor Bodies][jep513] · [JEP 507: Primitive Types in Patterns (Third Preview)][jep507]

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código, tres ejemplos de línea de comandos y 14 pruebas (`Language25Test`, con JDK 25); 25 ejercicios (6
  🎤) y su ⚡ (parte 1; la parte 2 es el ⚡ de `apis25`); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[jep456]: https://openjdk.org/jeps/456
[jep458]: https://openjdk.org/jeps/458
[jep467]: https://openjdk.org/jeps/467
[jep507]: https://openjdk.org/jeps/507
[jep511]: https://openjdk.org/jeps/511
[jep512]: https://openjdk.org/jeps/512
[jep513]: https://openjdk.org/jeps/513
