# Ejercicios: jshell, scripts y Java sin build

<!-- toc -->
## Índice

- [Ejercicios: jshell, scripts y Java sin build](#ejercicios-jshell-scripts-y-java-sin-build)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Tutorial:** [`jshell`](README.md) · **Dónde se resuelven:** `tutorials/01-jshell/practice/` (scripts `.jsh`,
> programas `.java` para el source launcher y un `NOTAS.md` con los comandos y las respuestas) · **Verificar:** cada
> ejercicio trae el comando y lo que debe salir. No hay pruebas de Maven: el tutorial es de nivel 0 (sin build), salvo
> el ⚡, que trae las suyas.
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · 🎤 pregunta típica de entrevista ·
> **🎯 = prioritario** (ruta corta: "hasta abrir el curso en jshell") · `[11]` = versión de Java.

**Prioritarios (🎯):** 01, 07. **Entrevista (🎤):** 10, 18, 23.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎯 Primer contacto.** Abre `jshell`, declara `var prices = List.of(new BigDecimal("12.50"), new
BigDecimal("7.25"))` y súmalos con un stream. Luego `/vars`, `/list` y `/exit 0`.
- En `NOTAS.md`: la salida de cada comando y por qué `BigDecimal` no necesitó import.
- Casos: la suma es `19.75`; `/vars` muestra el tipo inferido de `prices` (`List<BigDecimal>`).

**02 🟢 Temporales.** Evalúa tres expresiones sueltas y usa `$1 + $2` en la cuarta. Después redeclara `$1` como un
`String`.
- En `NOTAS.md`: qué pasa con `$4` (que dependía de `$1`) y qué dice `/list -all`.

**03 🟢 Reemplazo de declaraciones.** Declara `int total(int a, int b)` y luego `long total(int a, int b)`. Repite
con `record Money(BigDecimal amount)` y después con un campo más.
- En `NOTAS.md`: el mensaje de jshell en cada caso (`modified`, `replaced`) y qué les pasa a las variables que usaban
  la versión anterior.

**04 🟢 Referencias hacia adelante.** Escribe `double withTax(double x) { return x * (1 + rate()); }` antes de
`rate()`. Invoca `withTax(100)` antes y después de declarar `rate()`.
- Casos: el primer intento da un error que nombra a `rate()`; el segundo, `116.0` con `rate() = 0.16`.

**05 🟢 Modos de retroalimentación.** La misma secuencia (una declaración, una expresión, un método) en los cuatro
modos.
- En `NOTAS.md`: una tabla con lo que imprime cada modo; cuál usarías para un script y cuál para enseñar.

**06 🟢 Ayuda y Javadoc.** Escribe `"hola".strip` y presiona `Tab` dos veces; luego `Pattern.compile(` y `Tab`.
- En `NOTAS.md`: qué muestra cada uno (firma, Javadoc) y en qué versión llegó `strip` según ese Javadoc.

**07 🟢 🎯 El curso en jshell.** Compila `02-language` y abre jshell con su `target/classes`. Usa
`UnicodeText.normalizeName`, `Regexes.orderNumber` y `ModernStringApi.receipt` de la lección `strings`.
- Comando: `./mvnw -q -f 02-language/pom.xml compile && jshell --class-path 02-language/target/classes`
- Casos: `normalizeName("  Jose\u0301\u00A0Pe\u0301rez ")` da `"José Pérez"`; `orderNumber("ORD-00000042")` da
  `Optional[42]`; el recibo sale en tres líneas.

**08 🟢 `/save` y `/open`.** Guarda la sesión del 07 en `practice/strings-session.jsh`, sal, y vuelve a cargarla con
`jshell --class-path … practice/strings-session.jsh`.
- Casos: todo vuelve a funcionar sin reescribir nada; en `NOTAS.md`, qué guarda `/save -all` además.

[↑ Volver al índice](#índice)

## 🟡 Medios

**09 🟡 Arranque propio.** Escribe `practice/course-startup.jsh` con los imports de la lección `strings` y un
`println` de bienvenida, y úsalo junto a `DEFAULT` y `PRINTING`.
- Comando: `jshell --class-path 02-language/target/classes --startup DEFAULT --startup PRINTING --startup practice/course-startup.jsh`
- Casos: `println(Regexes.isSku("ELE-0042"))` imprime `true` sin `System.out`; `/list -start` muestra los tres
  arranques.

**10 🟡 🎤 ¿Cuándo jshell?** En `NOTAS.md`, una respuesta de entrevista (5–8 líneas): cuándo usas jshell en el trabajo
diario, con tres ejemplos concretos (una regex, un formato de fecha con `DateTimeFormatter`, el comportamiento de una
API que no recuerdas) y cuándo **no** lo usas (y qué usas en su lugar).

**11 🟡 Probar una regex de verdad.** En jshell, construye paso a paso la regex de la línea de log del ejercicio 14
de `strings` (`2026-12-22T10:15:30Z INFO  [ORD-00000042] …`): empieza por la fecha, luego el nivel, luego el id.
- En `NOTAS.md`: cada versión intermedia de la regex y qué devolvió `matcher(...).results().toList()`.

**12 🟡 Dos JVM.** Demuestra con `-R` y `-J` que hay dos JVM: imprime `ProcessHandle.current().pid()` en jshell y
compáralo con los procesos de `jps -l`.
- Casos: `jps` muestra dos procesos (la herramienta y la remota); el pid del snippet es el de la remota. Explica en
  `NOTAS.md` por qué `-R-Xmx64m` cambia `maxMemory()` y `-J-Xmx64m` no.

**13 🟡 Clases recompiladas.** Con jshell abierto sobre `02-language/target/classes`, cambia el texto de
`ModernStringApi.receipt`, recompila en otra terminal y vuelve a llamar al método antes y después de `/reload`.
- Casos: antes de `/reload` sale el texto viejo; después, el nuevo. En `NOTAS.md`, por qué (el classloader de la JVM
  remota).

**14 🟡 Excepciones verificadas.** Llama a `Files.readString(Path.of("no-existe.txt"))` en jshell y luego en un método
declarado en jshell sin `throws`.
- En `NOTAS.md`: qué pasa en cada caso y por qué el nivel superior de jshell no obliga a manejar `IOException`.

**15 🟡 `.jsh` con parámetros.** `practice/sku-report.jsh` lee un archivo de SKUs (uno por línea, ruta en
`-R-Dskus=…`) y escribe cuántos son válidos e inválidos, y los inválidos ordenados.
- Comando: `jshell -q -R-Dskus=practice/skus.txt practice/sku-report.jsh`
- Casos: un archivo de 10 SKUs con 3 inválidos; sin la propiedad, un mensaje de uso y `/exit 2`; archivo inexistente,
  `/exit 1` con el mensaje.

**16 🟡 La trampa de `System.in`.** Demuestra que `jshell script.jsh < datos` no le pasa los datos al código y
reescribe el script como `java Programa.java < datos`.
- Casos: el `.jsh` imprime `0` líneas leídas; el `.java`, las 5 líneas de un archivo de prueba. En `NOTAS.md`, dónde
  van a parar las líneas de `datos` en el caso de jshell (pista: termina sin `/exit` y mira qué ejecuta).

**17 🟡 Source launcher `[11]`.** `practice/TopCategories.java` lee un CSV de ventas (`sku,categoria,monto`) por la
entrada estándar e imprime las 3 categorías con más ventas.
- Comando: `java practice/TopCategories.java < practice/ventas.csv`
- Casos: un CSV de 20 líneas con 5 categorías; encabezado ignorado; una línea mal formada se reporta en `stderr` y no
  detiene el programa; sin entrada, `sin datos`.

**18 🟡 🎤 Shebang.** Convierte el 17 en un ejecutable `practice/top-categories` con shebang y córrelo en un pipeline:
`grep -v ',devolucion,' practice/ventas.csv | practice/top-categories`.
- En `NOTAS.md`: por qué el archivo no puede terminar en `.java`, qué hace el `-S` de `env`, y en qué casos lo
  preferirías a un script de bash.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**19 🟠 API de JShell: un evaluador.** `practice/Evaluate.java` recibe código Java en los argumentos, lo evalúa con
`JShell` y escribe por cada snippet su estado y su valor, o el diagnóstico del compilador con la posición del error.
- Comando: `java practice/Evaluate.java 'int x = 1;' 'x +' 'x + 1'`
- Casos: un snippet válido, uno incompleto (`SourceCodeAnalysis.analyzeCompletion` dice que falta algo), uno con
  error de tipos (el diagnóstico de `shell.diagnostics(snippet)` con su posición), una excepción en tiempo de
  ejecución (el nombre de la clase original con `EvalException`).

**20 🟠 Partir en snippets.** Con `SourceCodeAnalysis.analyzeCompletion`, parte un texto con varias declaraciones y
sentencias (sin separar por líneas) en snippets completos y evalúalos en orden.
- Firma: `static List<String> split(JShell shell, String source)`
- Casos: tres declaraciones en una línea; un método de varias líneas; un snippet incompleto al final (se reporta, no
  se evalúa); un comentario suelto.

**21 🟠 Medir en jshell (y por qué no).** Mide en jshell cuánto tarda concatenar 50,000 cadenas con `+=` y con
`StringBuilder` (ejercicio 10 de `strings`) y compáralo con la misma medición en una clase compilada.
- En `NOTAS.md`: los tiempos de las dos, y por qué jshell no sirve para medir (cada snippet se compila como una clase
  aparte, sin calentamiento, con el agente de ejecución en medio).

**22 🟠 Preview y radar.** Con la JDK 25, abre `jshell --enable-preview` y prueba una función en preview de 25 y una
final de 22–25 (por ejemplo, patrones primitivos o `Stream.gather`). Luego intenta lo mismo con la JDK 21.
- En `NOTAS.md`: el comando, la salida en 25 y el error en 21 de cada una; enlaza la lección de `26-java25` que la
  trata.

**23 🟠 🎤 jshell en un incidente.** Te piden revisar rápido en un servidor (sin IDE) cómo formatea `Instant` un
`DateTimeFormatter` con zona, y si una regex de validación acepta un caso que llegó en un log. En `NOTAS.md`, la
sesión de jshell completa que usarías, y cómo la repetirías con `/save` para el reporte del incidente.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**24 🔴 Un `/time` casero.** Con la API de JShell, un REPL mínimo que lee líneas de la terminal, las evalúa y, cuando
la línea empieza con `/time`, evalúa el resto N veces (después de unas de calentamiento) e informa la media y el
percentil 95.
- Firma: `final class TimingRepl { void run(BufferedReader in, PrintStream out); }`
- Casos: `/time "a".repeat(1000).length()`; una línea inválida no rompe el REPL; `/exit` termina; pruebas con un
  `StringReader` como entrada.

**25 🔴 jshell como servicio.** Un servidor HTTP mínimo (`com.sun.net.httpserver.HttpServer`) que recibe código Java
por POST, lo evalúa con un `JShell` por sesión (cookie) con un límite de tiempo por snippet (`shell.stop()`), y
responde JSON con los eventos.
- Casos: dos sesiones no comparten variables; un `while (true) {}` se corta al segundo; un `System.exit(0)` no tumba el
  servidor (explica en `NOTAS.md` por qué, gracias a la JVM remota).

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ REPL del curso.** Un REPL propio, construido con la API de JShell, que carga las clases de una sección del
curso y trae comandos propios.
- Firma: `final class CourseRepl` con `main(String[] args)` (`args[0]`: la sección, por ejemplo `02-language`), en
  `practice/` como proyecto de un archivo o pocos, corrido con el source launcher.
- Comandos: `/lesson strings` (importa el paquete de la lección y lista sus clases públicas con sus métodos
  estáticos), `/run strings` (ejecuta su `Main`), `/test strings` (corre `./mvnw -q -f <sección>/pom.xml test
  -Dtest='StringsTest'` y resume el resultado), `/rebuild` (recompila la sección y recarga las clases sin perder las
  variables que no dependan de ellas), `/exit`. Lo demás se evalúa como Java.
- **Se verifica con:** un `check.sh` propio en `practice/` que maneja el REPL por su entrada estándar y comprueba:
  `/lesson strings` lista `Regexes` y `isSku`; `Regexes.isSku("ELE-0042")` da `true` sin import manual; `/run strings`
  imprime `== Pool e identidad ==`; un comando desconocido da un mensaje y no termina la sesión; `/rebuild` después de
  cambiar un texto en `ModernStringApi` hace que la llamada siguiente devuelva el texto nuevo.

[↑ Volver al índice](#índice)
