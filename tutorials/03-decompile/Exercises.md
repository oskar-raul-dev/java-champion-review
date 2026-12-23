# Ejercicios: `javap`, decompiladores y lectura de bytecode

<!-- toc -->
## Índice

- [Ejercicios: `javap`, decompiladores y lectura de bytecode](#ejercicios-javap-decompiladores-y-lectura-de-bytecode)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Tutorial:** [`decompile`](README.md) · **Dónde se resuelven:** `tutorials/03-decompile/practice/` (archivos `.java`
> de ejemplo, scripts y un `NOTAS.md` con las salidas de `javap` anotadas) · **Verificar:** cada ejercicio dice qué
> debe verse en el bytecode; los scripts siguen el estilo de [`check.sh`](check.sh). El ⚡ trae pruebas propias.
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista ·
> `[7]`/`[9]`/`[11]`/`[14]`/`[16]`/`[21]` = versión de Java. Este tutorial no es de la ruta corta: no tiene 🎯.

**Entrevista (🎤):** 01, 05, 09, 14, 18.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué genera javac para un `switch` sobre `String`?** Compila un `switch` con tres casos, uno con dos
cadenas que tengan el mismo `hashCode` (`"Aa"` y `"BB"`), y anota el bytecode.
- En `NOTAS.md`: el `lookupswitch` sobre `hashCode`, el `equals` que desempata la colisión y la variable temporal.

**02 🟢 `+=` en un bucle.** Compila una concatenación dentro de un bucle con `--release 8` y con `--release 21`, y
compara.
- En `NOTAS.md`: `StringBuilder` en 8 frente a `makeConcatWithConstants` en 21; por qué en un bucle sigue conviniendo un
  `StringBuilder` explícito (lección `strings`).

**03 🟢 Boxing escondido.** Encuentra con `javap` las cuatro conversiones de boxing de un método que suma un
`List<Integer>` con un `for` mejorado.
- En `NOTAS.md`: cada `valueOf`/`intValue` con la línea del fuente que lo provoca.

**04 🟢 Descriptores.** Escribe la firma Java de cinco descriptores dados (`(I[JLjava/lang/String;)V`, …) y al revés.
- Verificar: compila una clase con esas firmas y compara con `javap -s`.

**05 🟢 🎤 ¿Qué es una lambda en el bytecode?** Compila una lambda que captura una variable y una que no, y una
referencia a método.
- En `NOTAS.md`: el `invokedynamic`, el método `lambda$…$0` (estático o de instancia según capture `this`) y por qué
  la referencia a método no tiene método sintético.

**06 🟢 `-g` o no `-g`.** Compila la misma clase con `-g` y con `-g:none` y decompílala con Vineflower.
- Verificar: con `-g` aparecen los nombres de las variables; sin él, `var1`, `var2`.

**07 🟢 Clases del JDK.** Con `javap -c -p`, encuentra cómo `Integer.valueOf` usa el caché y qué hace
`ArrayList.add` cuando el arreglo está lleno.
- En `NOTAS.md`: los fragmentos anotados.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Nestmates antes y después.** Compila una clase interna que lee un campo privado de la externa con
`--release 8` y con `--release 11`.
- En `NOTAS.md`: el método `access$000` en 8 y el atributo `NestHost`/`NestMembers` en 11 (JEP 181).

**09 🟡 🎤 try-with-resources por dentro.** Anota el bytecode completo de un try-with-resources con dos recursos, incluida
la tabla de excepciones.
- En `NOTAS.md`: el orden de cierre (inverso), `addSuppressed` y qué pasa si el `close` lanza (lección `exceptions`).

**10 🟡 Records por dentro.** Decompila un record con CFR y con Vineflower, y mira con `javap -v` el `ObjectMethods`.
- En `NOTAS.md`: por qué `toString`/`equals`/`hashCode` usan `invokedynamic` en lugar de código generado.

**11 🟡 Enums por dentro.** Mira con `javap -c -p` el bloque `static {}` de un enum: `values()`, el arreglo `$VALUES` y
el constructor privado con nombre y ordinal.
- En `NOTAS.md`: el bytecode anotado y por qué `values()` devuelve una copia.

**12 🟡 Bridge methods.** Compila una clase que implementa `Comparable<Sku>` y encuentra el método puente (lección
`generics`).
- Verificar: `javap -p` muestra dos `compareTo`; el puente tiene la marca `ACC_BRIDGE, ACC_SYNTHETIC` en `-v`.

**13 🟡 Switch moderno en tres decompiladores.** Decompila un `switch` expresión con `yield` y un `switch` con patrones
de record anidados con Vineflower, CFR y Procyon (o el decompilador de IntelliJ).
- En `NOTAS.md`: una tabla de qué recupera cada uno.

**14 🟡 🎤 "¿Cómo verificas qué hace tu código compilado?"** Un bug que solo se entiende mirando el bytecode (por ejemplo,
`final` constante plegada en otra clase que no se recompiló).
- Verificar: la constante cambiada en una clase y la otra, sin recompilar, sigue imprimiendo el valor viejo; `javap`
  muestra el `ldc` con el valor plegado.

**15 🟡 Inicialización de clases.** Mira con `javap -c` el `<clinit>` de una clase con campos estáticos y un bloque
`static`, y el orden en que se ejecutan (lección `oop`).
- En `NOTAS.md`: el orden según el bytecode y una prueba que lo confirma.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 `jimage extract`.** Extrae `java.base` del archivo `modules` y decompila `java.util.HashMap` con Vineflower.
- Verificar: el decompilado compila (o explica por qué no); compáralo con `src.zip`.

**17 🟠 Ofuscación.** Ofusca la tienda del tutorial `clibuild` con ProGuard (fija la versión) y decompila el resultado.
- En `NOTAS.md`: qué se pierde (nombres, estructura) y qué no (cadenas, lógica); por qué no es seguridad.

**18 🟠 🎤 `invokedynamic` en una frase.** Explica con el bytecode de la concatenación y de una lambda qué es un call site
dinámico, qué hace el bootstrap method y qué se cachea.
- En `NOTAS.md`: la respuesta de entrevista y el fragmento de `BootstrapMethods` de `javap -v`.

**19 🟠 Pattern matching por dentro.** Escribe a mano, en Java, el equivalente del bytecode de un `switch` con patrones y
guardas (como lo muestra CFR) y prueba que se comporta igual.
- Verificar: 20 entradas con el mismo resultado en las dos versiones.

**20 🟠 Lo que optimiza javac (y lo que no).** Encuentra tres cosas que javac pliega (constantes, concatenación de
literales, `if (false)`) y tres que no (llamadas a métodos `final`, bucles, inlining).
- En `NOTAS.md`: el bytecode de cada caso; por qué la optimización real la hace el JIT (lección `jit`).

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 Un mini `javap`.** Lee un `.class` con `DataInputStream` y muestra: versión, constant pool, clase, superclase,
interfaces, campos y métodos con sus descriptores.
- Firma: `static String dump(Path classFile)`
- Casos: la salida coincide con `javap -p` en los nombres de campos y métodos de `Constructs` (la base de la lección
  `bytecode`).

**22 🔴 Diff de bytecode.** Un script que compila dos versiones de una clase y muestra solo los métodos cuyo bytecode
cambió (normalizando los índices del constant pool).
- Verificar: un cambio en un comentario no aparece; un cambio en una constante, sí.

**23 🔴 Recaf.** Con Recaf, cambia una constante en un `.class` compilado (sin el fuente) y ejecútalo.
- En `NOTAS.md`: los pasos y por qué la verificación del bytecode puede rechazar ediciones mal hechas.

**24 🔴 Decompilar código de 8 en 21.** Decompila un JAR compilado para Java 8 (de `~/.m2`) con Vineflower y recompílalo
con `--release 21`: ¿qué hay que arreglar?
- En `NOTAS.md`: los errores y sus arreglos.

**25 🔴 Bytecode de Kotlin.** Compila con `kotlinc` una `data class` y una función con lambda, y compara su bytecode con
el record y la lambda de Java.
- En `NOTAS.md`: las diferencias (métodos `componentN`, `copy`, clases para lambdas o `invokedynamic`).

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Catálogo "qué genera javac".** Veinte construcciones del lenguaje, cada una con su bytecode y su decompilación
en tres decompiladores, verificado con pruebas.
- Firma: `practice/catalog/` con un `.java` por construcción y una prueba de JUnit (o un `check.sh`) que compila cada
  una, corre `javap -c -p` y comprueba la instrucción o el atributo característico.
- Requisitos: al menos estas veinte: boxing, unboxing de `null`, concatenación (8 frente a 21), lambda que captura,
  lambda que no, referencia a método, `switch` sobre `String`, sobre enum (mismo archivo y otro archivo), `switch`
  expresión con `yield`, patrones con guarda, patrones de record, try-with-resources, clase interna (8 frente a 11),
  clase anónima, record, enum con cuerpo, bridge method, varargs, `assert`, `synchronized` (monitores); y para cada
  una, la decompilación con Vineflower, CFR y un tercero, anotando qué recupera cada uno.
- **Se verifica con:** las veinte pruebas en verde (cada una falla si la instrucción esperada no aparece) y un
  `NOTAS.md` con la tabla construcción × decompilador.

[↑ Volver al índice](#índice)
