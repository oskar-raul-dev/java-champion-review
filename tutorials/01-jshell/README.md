# Tutorial: jshell, scripts y Java sin build

<!-- toc -->
## Índice

- [Tutorial: jshell, scripts y Java sin build](#tutorial-jshell-scripts-y-java-sin-build)
  - [1. Arrancar y salir](#1-arrancar-y-salir)
  - [2. Snippets](#2-snippets)
  - [3. Comandos](#3-comandos)
  - [4. Retroalimentación y arranque](#4-retroalimentación-y-arranque)
  - [5. El curso desde jshell](#5-el-curso-desde-jshell)
  - [6. Scripts `.jsh`](#6-scripts-jsh)
  - [7. La API de JShell](#7-la-api-de-jshell)
  - [8. Java sin build: el source launcher](#8-java-sin-build-el-source-launcher)
  - [Chuleta](#chuleta)
  - [Trampas](#trampas)
<!-- /toc -->

Cómo probar Java al vuelo sin proyecto ni IDE: `jshell` (el REPL de Java desde la 9), sus comandos y scripts, cómo
cargar las clases del curso para jugar con ellas, la API para evaluar código desde Java, y el *source launcher*
(`java Archivo.java`), que corre un programa sin compilarlo antes.

> **Versión:** JDK **21** (`sdk env` en la raíz); las salidas están medidas con 21.0.12 y [`check.sh`](check.sh) las
> vuelve a verificar. Lo que solo existe en 22 o 25 se marca y se prueba con la JDK 25 si está instalada.
> **Ejercicios:** [`Exercises.md`](Exercises.md), resueltos en `practice/` (código y un `NOTAS.md`).

```bash
sdk env install          # en la raíz del repo: JDK 21
cd tutorials/01-jshell/examples
```

[↑ Volver al índice](#índice)

## 1. Arrancar y salir

```text
$ jshell
|  Welcome to JShell -- Version 21.0.12
|  For an introduction type: /help intro

jshell> /exit
|  Goodbye
```

- `jshell -q` arranca sin el saludo (modo de retroalimentación `concise`, apartado 4). `-q`, `-s`, `-v` y
  `--feedback <modo>` se excluyen entre sí: solo puede ir uno.
- `/exit` acepta un **código de salida** [9]: `/exit 3` termina el proceso con 3, útil en scripts.
- `Ctrl+D` también sale; `Ctrl+C` cancela el snippet que se está ejecutando, no la sesión.

```bash
printf '/exit 3\n' | jshell -q; echo $?     # 3
```

[↑ Volver al índice](#índice)

## 2. Snippets

Lo que escribes en jshell es un **snippet**: una expresión, una sentencia, una declaración (variable, método, clase,
record, interfaz) o un `import`. Las diferencias con un archivo `.java`:

- El `;` final es opcional en una sola línea.
- Una expresión suelta se guarda en una **variable temporal** `$N` que puedes reusar.
- Volver a declarar algo **lo reemplaza** (con otro tipo incluso): jshell es para iterar.
- Las **referencias hacia adelante** se permiten: un método puede usar otro que todavía no existe; queda declarado
  pero no se puede invocar hasta que el otro aparezca.
- Las excepciones verificadas no obligan a `try`/`throws` en el nivel superior.

```text
jshell> int x = 21
x ==> 21

jshell> x * 2
$2 ==> 42

jshell> $2 + 1
$3 ==> 43

jshell> String greet(String n) { return "Hola, " + n + suffix(); }
|  created method greet(String), however, it cannot be invoked until method suffix() is declared

jshell> String suffix() { return "!"; }
|  created method suffix()

jshell> greet("Ana")
$6 ==> "Hola, Ana!"
```

Para probar algo rápido de las lecciones, como una regex o un formato de fecha, no hace falta nada más:

```text
jshell> "ELE-0042".matches("[A-Z]{3}-\\d{4}")
$1 ==> true

jshell> java.time.LocalDate.of(2026, 12, 22).getDayOfWeek()
$2 ==> TUESDAY
```

[↑ Volver al índice](#índice)

## 3. Comandos

Todo lo que empieza con `/` es un comando de jshell, no Java. Se pueden abreviar mientras no sean ambiguos (`/v`
es `/vars`).

| Comando | Qué hace |
|---|---|
| `/help`, `/help intro`, `/help /set` | Ayuda general, introducción, ayuda de un comando |
| `/vars`, `/methods`, `/types` | Variables (con su tipo y valor), métodos y tipos declarados |
| `/imports` | Imports activos (los del arranque `DEFAULT` y los tuyos) |
| `/list`, `/list -all`, `/list -start` | Los snippets de la sesión, con su id; `-all` incluye los fallidos y los de arranque |
| `/edit <id o nombre>` | Abre un snippet en un editor externo (`/set editor vim`) |
| `/drop <id o nombre>` | Borra un snippet (y lo que dependa de él queda pendiente) |
| `/save <archivo>`, `/open <archivo>` | Guarda la sesión en un `.jsh` o carga uno |
| `/reload` | Reinicia y vuelve a ejecutar la sesión (cada snippet se imprime con `-:`) |
| `/reset` | Reinicia sin volver a ejecutar nada |
| `/history` | Todo lo que escribiste, comandos incluidos |
| `/env --class-path <cp>` | Cambia el classpath (o módulos, con `--add-modules`) sin salir; reinicia el estado |
| `/exit [código]` | Sale |

```text
jshell> /vars
|    int x = 21
|    int $2 = 42
|    int $3 = 43
|    String $6 = "Hola, Ana!"

jshell> /methods
|    String greet(String)
|    String suffix()

jshell> /imports
|    import java.io.*
|    import java.math.*
|    import java.net.*
|    import java.nio.file.*
|    import java.util.*
|    import java.util.concurrent.*
|    import java.util.function.*
|    import java.util.prefs.*
|    import java.util.regex.*
|    import java.util.stream.*
```

Esos diez imports son el arranque `DEFAULT`: por eso `BigDecimal`, `Path` o `Pattern` funcionan sin importarlos.

**Atajos en la línea:** `Tab` completa; `Tab` dos veces después de un método muestra su firma y su Javadoc;
`Shift+Tab` y luego `i` agrega el import de lo que escribiste; `Shift+Tab` y luego `v` convierte la expresión en una
variable con su tipo.

[↑ Volver al índice](#índice)

## 4. Retroalimentación y arranque

**Modos de retroalimentación** (`/set feedback <modo>`): cuánto dice jshell después de cada snippet.

| Modo | Qué muestra con `int z = 1` |
|---|---|
| `verbose` | `z ==> 1` y `\|  created variable z : int` |
| `normal` (el de siempre) | `z ==> 1` |
| `concise` (el de `-q`) | Nada para declaraciones; solo el valor de las expresiones |
| `silent` | Nada; el prompt pasa a ser `->` |

`/set feedback -retain normal` lo deja así para las próximas sesiones.

**Arranque** (`/set start` o `--startup` al lanzar): lo que se ejecuta antes del primer snippet.

- `DEFAULT`: los diez imports de arriba.
- `PRINTING`: define `print`, `println` y `printf` sueltos, para no escribir `System.out`.
- `JAVASE`: importa todos los paquetes de Java SE (tarda más en arrancar).
- Un archivo propio: `jshell --startup DEFAULT --startup mi-arranque.jsh`.

```bash
printf 'println("hola")\n/exit\n' | jshell -q --startup PRINTING     # imprime hola
```

[↑ Volver al índice](#índice)

## 5. El curso desde jshell

Cada sección del curso es un proyecto Maven; compilado, su `target/classes` se carga en jshell y todas las clases de
sus lecciones quedan a mano. Desde la raíz del repo:

```bash
./mvnw -q -f 02-language/pom.xml compile
jshell --class-path 02-language/target/classes
```

```text
jshell> import dev.raul.oskar.learning.java.strings.*

jshell> UnicodeText.stripAccents("Canción de José")
$2 ==> "Cancion de Jose"

jshell> Regexes.isSku("ELE-0042")
$3 ==> true
```

`examples/course.jsh` hace ese import y una comprobación; se pasa como script de arranque:
`jshell --class-path ../../02-language/target/classes course.jsh`. Si recompilas la sección, `/reload` (o `/env
--class-path` con la misma ruta) vuelve a cargar las clases.

Opciones de la línea de comandos que sirven aquí:

| Opción | Para qué |
|---|---|
| `--class-path`, `--module-path`, `--add-modules` | Qué clases y módulos ve el código |
| `--enable-preview` | Funciones en preview (las de `26-java25`, con la JDK 25) |
| `-R<opción>` | Opción para la JVM **remota**, donde corre tu código: `-R-Xmx64m`, `-R-Dclave=valor` |
| `-J<opción>` | Opción para la JVM **de jshell** (la herramienta): `-J-Duser.language=en` |

jshell usa **dos JVM**: la de la herramienta (lee y compila) y una remota que ejecuta los snippets. Por eso
`Runtime.getRuntime().maxMemory()` responde 64 MB con `-R-Xmx64m` y no cambia con `-J-Xmx64m`.

[↑ Volver al índice](#índice)

## 6. Scripts `.jsh`

Un `.jsh` es una secuencia de snippets y comandos, como si los escribieras. Termina con `/exit` para que jshell no
se quede esperando:

```bash
jshell -q sum-file.jsh                              # total = 19.75 (lee montos.txt)
jshell -q -R-Damounts=montos.txt sum-file.jsh       # lo mismo, con la ruta por propiedad de sistema
```

**La trampa:** jshell lee **sus comandos** de la entrada estándar, y el `System.in` de los snippets no es la terminal.
`sum-stdin.jsh` intenta leer los montos de la entrada y no ve nada:

```bash
jshell -q sum-stdin.jsh < montos.txt                # total = 0
```

Para un programa que forma parte de un pipeline (lee la entrada, escribe la salida), el source launcher del
apartado 8 es la herramienta correcta: `java Sum.java < montos.txt` da `total = 19.75`. Para pasarle datos a un
`.jsh`, usa archivos o `-R-D`.

[↑ Volver al índice](#índice)

## 7. La API de JShell

El módulo `jdk.jshell` expone el motor de jshell: crear un `JShell`, evaluar código y revisar cada evento. Es lo que
usan los IDE para sus consolas y lo que hace falta para el ⚡ de este tutorial.

```bash
java EvalDemo.java
```

```text
int x = 20; -> valor 20
x + 22 -> valor 42
String s = null; -> valor null
s.length() -> excepción java.lang.NullPointerException
y + 1 -> estado REJECTED
```

- `JShell.create()` arranca la JVM remota; se cierra con `try`-with-resources.
- `eval(String)` devuelve una lista de `SnippetEvent`: el snippet, su `status` (`VALID`, `REJECTED`,
  `RECOVERABLE_DEFINED`…), su valor como texto y la excepción.
- La excepción ocurrió en la JVM remota: llega como `EvalException`, con el nombre de la clase original en
  `getExceptionClassName()`.
- `SourceCodeAnalysis` (de `shell.sourceCodeAnalysis()`) parte texto en snippets completos y da sugerencias de
  completado.

[↑ Volver al índice](#índice)

## 8. Java sin build: el source launcher

Desde Java 11 (JEP 330), `java Archivo.java` compila el archivo **en memoria** y corre su primera clase con `main`.
No deja `.class` en el disco.

```bash
java Sum.java < montos.txt                         # total = 19.75
```

**Shebang.** Un archivo **sin** extensión `.java` puede empezar con `#!` si se lanza con `--source`:

```bash
./sku ELE-0042 ele-42
# ELE-0042 válido
# ele-42 inválido
```

La primera línea de `sku` es `#!/usr/bin/env -S java --source 21` (`-S` deja que `env` parta los argumentos). Sin
`--source`, `java sku` busca una **clase** llamada `sku` y falla con `Could not find or load main class sku`.

**Lo que llegó después de 21:**

| Versión | Qué | En 21 |
|---|---|---|
| 22 (JEP 458) | Programas de **varios archivos**: `java App.java` compila también las clases de los otros `.java` de la carpeta que use | `error: cannot find symbol` |
| 25 (JEP 512) | **Compact source files** e instance `main`: un archivo con solo `void main() { … }` | Preview (JEP 445): `unnamed classes are a preview feature and are disabled by default` |

➡️ Esos dos se practican en [`26-java25` · `language25`](../../docs/Temario.md#26-java25).

[↑ Volver al índice](#índice)

## Chuleta

| Quiero | Cómo |
|---|---|
| Probar una expresión | `jshell`, escribirla sin `;` |
| Ver qué declaré | `/vars`, `/methods`, `/types`, `/list` |
| Guardar lo que hice | `/save sesion.jsh`; retomarlo con `jshell sesion.jsh` o `/open` |
| Usar las clases de una lección | `./mvnw -q -f <sección>/pom.xml compile` y `jshell --class-path <sección>/target/classes` |
| Más memoria para mi código | `jshell -R-Xmx2g` |
| `println` sin `System.out` | `jshell --startup PRINTING` (y `DEFAULT` si quieres los imports) |
| Un script en un pipeline | `java Programa.java < entrada` (no un `.jsh`) |
| Un ejecutable con shebang | Archivo sin `.java`, primera línea `#!/usr/bin/env -S java --source 21` |
| Evaluar Java desde Java | `jdk.jshell.JShell` (`java EvalDemo.java`) |

[↑ Volver al índice](#índice)

## Trampas

- **`System.in` en un `.jsh`** no es la entrada estándar del proceso: `jshell script.jsh < datos` no le da los datos al
  código (apartado 6).
- **Constantes**: una variable `final` de nivel superior en jshell es un campo de una clase sintética, no una
  variable local constante; `final String a = "ja"; (a + "va") == "java"` da `false` en jshell y `true` en una clase
  compilada (lección `strings`).
- **Dos JVM**: `-J` configura la herramienta, `-R` el código. Un `-Xmx` en el lugar equivocado no hace nada.
- **Clases viejas**: después de recompilar una sección, el jshell abierto sigue con las clases anteriores hasta
  `/reload` o `/env`.
- **Sin `--source`, no hay shebang**: un archivo con `#!` y extensión `.java` es un error de compilación (el `#!` no es
  Java), y sin extensión hace falta `--source N`.

[↑ Volver al índice](#índice)
