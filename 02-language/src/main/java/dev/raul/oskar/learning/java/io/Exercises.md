# Ejercicios: `java.io`, NIO y NIO.2

<!-- toc -->
## Índice

- [Ejercicios: `java.io`, NIO y NIO.2](#ejercicios-javaio-nio-y-nio2)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `io` · **Guía:** [`docs/lessons/02-language/11-io.md`](../../../../../../../../../../docs/lessons/02-language/11-io.md) ·
> **Dónde se resuelven:** `io/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../io/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 02-language/pom.xml test -Dtest='**/io/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[7]`/`[9]`/`[11]`/`[12]`/`[18]` = versión de Java. Esta lección no es de la
> ruta corta: no tiene 🎯. Las pruebas trabajan en un `@TempDir`; los archivos grandes se generan en la prueba (no se
> versionan) y las mediciones llevan `@Tag("slow")`.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 Bytes frente a caracteres.** Lee un archivo de texto con `FileInputStream` (bytes) y con `Files.newBufferedReader`
(caracteres), y cuenta bytes y caracteres de una línea con tildes y emojis.
- Casos: "café 👋" son 10 bytes en UTF-8, 7 `char` y 6 code points. En un comentario: qué es un decorador en
  `java.io` (`BufferedReader(InputStreamReader(InputStream))`).

**02 🟢 Siempre con codificación.** Encuentra cuatro APIs que usan la codificación por defecto (`FileReader`,
`new String(bytes)`, `getBytes()`, `PrintStream`) y pásales `UTF_8` explícita.
- Casos: con `-Dfile.encoding=ISO-8859-1` en una JVM hija, la versión explícita sigue leyendo bien. En un comentario:
  JEP 400 [18].

**03 🟢 `try-with-resources` con varios recursos.** Copia un archivo línea por línea con un lector y un escritor en el
mismo `try`, y cuenta cuántos recursos se cierran si falla la escritura.
- Casos: los dos se cierran en orden inverso (lección `exceptions`).

**04 🟢 `Files` en una línea.** Lee, filtra y escribe un CSV de productos con `Files.readAllLines`, `Files.lines` y
`Files.write`, y explica cuándo cada uno.
- Casos: `readAllLines` carga todo; `lines` es perezoso y se cierra; un archivo de 10 MB con los dos.

**05 🟢 🎤 `flip`.** Escribe en un `ByteBuffer` y lee sin `flip` y con `flip`; luego usa `compact` para seguir
escribiendo sin perder lo no leído.
- Casos: sin `flip` no se lee nada (o se lee basura); `compact` mueve lo pendiente al principio.

**06 🟢 Árbol de directorios.** Lista los archivos de más de 1 MB de un árbol con `Files.walk` y con `Files.find`.
- Casos: los dos dan lo mismo; el stream se cierra (pruébalo contando descriptores con `lsof` o explicándolo).

**07 🟢 Atributos.** Lee tamaño, fecha de modificación, si es oculto y los permisos POSIX de un archivo, y cámbialos.
- Casos: `Files.getLastModifiedTime` y `setLastModifiedTime`; los permisos solo donde el sistema los soporta
  (`assumeTrue`).

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Leer un archivo grande.** Cuenta las líneas de un archivo de 200 MB con `BufferedReader`, `Files.lines`,
`FileChannel` con búfer directo y `MappedByteBuffer`, y mide.
- Casos: las cuatro dan lo mismo; los tiempos en un comentario con la máquina.

**09 🟡 🎤 Búfer de heap frente a directo.** Lee un archivo con `ByteBuffer.allocate` y con `allocateDirect` y explica la
diferencia (copias, costo de crearlo, dónde vive).
- Casos: los dos leen igual; crear 10,000 búferes directos es mucho más lento que 10,000 de heap (márgenes amplios);
  en un comentario, por qué se reusan los directos (lección `memory`).

**10 🟡 Copiar de cuatro formas.** Copia un archivo de 100 MB con un bucle de `byte[8192]`, con `transferTo` de
`InputStream` [9], con `FileChannel.transferTo` y con `Files.copy`.
- Casos: las cuatro copias son idénticas (`Files.mismatch == -1`); los tiempos en un comentario.

**11 🟡 Escritura atómica.** Un "guardar configuración" que nunca deja un archivo a medias, aunque el proceso muera a la
mitad (simúlalo con una excepción entre escribir y mover).
- Casos: tras la falla, el archivo viejo sigue completo y no queda el temporal.

**12 🟡 `WatchService` real.** Un vigilante que avisa de archivos nuevos en un directorio de pedidos y los procesa una
sola vez, incluso si el archivo todavía se está escribiendo.
- Firma: `final class InboxWatcher implements AutoCloseable`
- Casos: un archivo creado se procesa una vez; uno escrito en dos partes se procesa completo (usa un nombre temporal y
  un `rename`, o espera a que el tamaño se estabilice).

**13 🟡 🎤 ¿Cuándo NIO y cuándo `java.io`?** Escribe la respuesta de entrevista con tres escenarios (leer un CSV, servir
un archivo por la red, procesar un log de 10 GB) y el código de cada uno.
- En `NOTAS.md`: la respuesta; en el código, una prueba por escenario.

**14 🟡 Lectura aleatoria.** Lee el registro número N de un archivo de registros de tamaño fijo con `RandomAccessFile` y
con `FileChannel.position`.
- Firma: `static Order readRecord(Path file, long index)`
- Casos: el primero, el último y uno del medio de un archivo de un millón de registros.

**15 🟡 Comprimir.** Comprime y descomprime un log con `GZIPOutputStream` y un directorio con `ZipOutputStream`, y
lee un `.zip` como sistema de archivos (`FileSystems.newFileSystem`).
- Casos: ida y vuelta idéntica; listar las entradas del zip con `Files.walk` sobre el sistema de archivos del zip.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Líneas en UTF-8 sobre un archivo mapeado.** Recorre un archivo mapeado de 1 GB y entrega líneas en UTF-8 sin
cortar un carácter multibyte a la mitad entre dos regiones mapeadas.
- Firma: `static Stream<String> lines(Path file)`
- Casos: un archivo con "ñ" justo en el borde de una región; el resultado igual a `Files.lines`.

**17 🟠 🎤 Descriptores que no se cierran.** Escribe un método que abre un `Files.lines` sin cerrarlo, llámalo 10,000
veces con `ulimit -n 256` en una JVM hija y muestra el error.
- Casos: `Too many open files` (tutorial `clidebug`); con try-with-resources no falla.

**18 🟠 `AsynchronousFileChannel` con `CompletionHandler`.** Lee un archivo en bloques con `CompletionHandler` (sin
`Future.get`) y cuenta los bytes.
- Casos: el conteo es correcto; ningún hilo se bloquea esperando (los handlers corren en el pool del canal).

**19 🟠 Bloqueo de archivos.** Dos procesos que escriben el mismo archivo de contador con `FileChannel.lock`.
- Casos: dos JVM hijas que incrementan 1,000 veces cada una dejan 2,000; sin lock, menos.

**20 🟠 Consola.** Un programa que pide una contraseña con `System.console().readPassword` (sin eco) y que funciona cuando
no hay consola (redirigido).
- Casos: `System.console()` es `null` con la entrada redirigida en una JVM hija; el programa cae a leer de la entrada
  estándar. En un comentario: los cambios de `Console` en 22.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Procesar un log de 10 GB.** Las ventas por SKU de un log de 10 GB en el menor tiempo posible: un hilo con
`BufferedReader`, varios hilos con regiones del archivo mapeado y el ajuste de bordes de línea.
- Firma: `static Map<String, Long> salesBySku(Path log, int threads)`
- Casos: los dos dan lo mismo en un archivo de prueba de 500 MB (genéralo); los tiempos en `NOTAS.md`. La respuesta de
  entrevista: dónde está el cuello de botella (disco, decodificación, mapa).

**22 🔴 Un `tail` que sigue la rotación.** Un `tail -F` en Java que sigue leyendo cuando el log se rota (renombrado y
recreado) y cuando se trunca.
- Casos: rotación con `rename` + archivo nuevo; truncado a 0; ninguna línea perdida ni duplicada.

**23 🔴 Sistema de archivos en memoria.** Implementa (o usa Jimfs) un `FileSystem` en memoria para probar código que usa
`Path` y `Files` sin tocar el disco.
- Casos: las pruebas de `Paths2` corren contra él sin cambios en el código.

**24 🔴 Formato binario propio.** Escribe y lee un archivo de pedidos en un formato binario propio (cabecera con versión,
registros de longitud fija, índice al final) con `FileChannel` y `ByteBuffer`.
- Casos: un millón de pedidos; leer el registro N por el índice sin recorrer el archivo; un archivo con versión
  desconocida falla con un error claro.

**25 🔴 Liberar un `MappedByteBuffer`.** Muestra que en Windows (o simulándolo) un archivo mapeado no se puede borrar
hasta que el búfer se recolecta, y resuélvelo con FFM (`Arena`, lección `ffm`).
- En `NOTAS.md`: el problema (JDK-4724038) y la solución con FFM.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ `tail -f` y `grep` de los logs de la Tienda en Java puro.** Un `LogTool` que sigue un log (como `tail -f`) y
busca en él (como `grep`), sobre un archivo de 1 GB.
- Firma: `final class LogTool { static Stream<String> grep(Path log, Pattern p); static AutoCloseable follow(Path log, Consumer<String> onLine); }`
- Requisitos: `grep` recorre el archivo con `FileChannel` y `MappedByteBuffer` por regiones, decodificando UTF-8 por
  líneas sin cargarlo entero; `follow` usa `WatchService` para despertar cuando el archivo crece y lee solo lo nuevo
  desde la última posición; los dos manejan líneas largas y caracteres multibyte en los bordes.
- **Se verifica con:** pruebas funcionales (grep encuentra las líneas esperadas; follow entrega las líneas agregadas
  después de arrancar, en orden y sin repetir); y una medición en `NOTAS.md` de `grep` sobre un archivo de 1 GB
  generado, frente a un `BufferedReader` con la misma expresión.

[↑ Volver al índice](#índice)
