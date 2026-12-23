# Ejercicios: memoria fuera del heap y código nativo

<!-- toc -->
## Índice

- [Ejercicios: memoria fuera del heap y código nativo](#ejercicios-memoria-fuera-del-heap-y-código-nativo)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `ffm` · **Guía:** [`docs/lessons/26-java25/05-ffm.md`](../../../../../../../../../../../docs/lessons/26-java25/05-ffm.md) ·
> **Dónde se resuelven:** `ffm/src/main/java/.../ffm/practice/ExNN<Nombre>.java` y su prueba en
> `ffm/src/test/java/.../ffm/practice/ExNN<Nombre>Test.java` · **Correr:**
> `JAVA_HOME=~/.sdkman/candidates/java/25.0.4-tem ./mvnw -f 26-java25/pom.xml -pl ffm test -Dtest='**/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[22]` = versión, `[inc N]` = incubadora. Esta lección no es de la ruta corta: no
> tiene 🎯. Las pruebas corren con `--enable-native-access=ALL-UNNAMED`; las clases que llaman métodos restringidos
> llevan `@SuppressWarnings("restricted")`. `jextract` se descarga aparte (jdk.java.net/jextract).

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Por qué la FFM API y no JNI?** Compara llamar `strlen` con FFM y con JNI (`javac -h`, un `.c` y una librería compilada).
- En `NOTAS.md`: la respuesta (sin C de pegamento, seguridad, rendimiento) y los pasos de cada uno.

**02 🟢 Tipos de arena.** Prueba `ofConfined`, `ofShared`, `ofAuto` y `global`: quién la cierra y desde qué hilos se usa.
- Casos: una prueba por tipo; `ofAuto` se libera con el GC (compruébalo con una `WeakReference` al segmento).

**03 🟢 Cadenas de C.** Copia un `String` a memoria nativa con `allocateFrom` y léelo de vuelta con `getString`, con acentos.
- Casos: "café" ocupa 6 bytes (5 + el `'\0'`).

**04 🟢 Un arreglo de structs.** Un arreglo de 10 `point` (`sequenceLayout`) recorrido con un `VarHandle` con índice.
- Casos: la suma de las `x` es la esperada.

**05 🟢 🎤 ¿Qué es un método restringido?** Explica qué hace restringidos a `downcallHandle`, `upcallStub` y `reinterpret`, y el
aviso de `--enable-native-access`.
- Casos: `restrictedMethodsWarnUnlessNativeAccessIsEnabled`. En `NOTAS.md`: la respuesta.

**06 🟢 `getpid` y `time`.** Llama a `getpid()` y `time(NULL)` de libc y compáralos con `ProcessHandle.current().pid()` y el reloj.
- Casos: los dos `pid` coinciden; los tiempos difieren en menos de un segundo.

**07 🟢 Alineación.** Muestra qué pasa con un struct `{char c; int i;}`: el relleno que agrega C y cómo se declara en el layout.
- Casos: el layout con `paddingLayout(3)` mide 8 bytes.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 `printf` con varargs.** Llama a `printf` de libc con argumentos variables (`Linker.Option.firstVariadicArg`).
- Casos: la salida contiene el texto formateado (captúralo en una JVM hija).

**09 🟡 🎤 ¿Por qué FFM es más segura que `Unsafe`?** Compara la misma escritura fuera de límites con `Unsafe` (corrompe memoria) y
con un `MemorySegment` (lanza excepción).
- Casos: el segmento lanza `IndexOutOfBoundsException`. En `NOTAS.md`: la respuesta.

**10 🟡 Un archivo mapeado.** Mapea un archivo grande con `FileChannel.map` a un `MemorySegment` y súmalo sin copiarlo al heap.
- Casos: la suma coincide con la lectura normal; el heap casi no crece.

**11 🟡 `jextract`.** Genera bindings para `string.h` con `jextract` y úsalos en lugar de los descriptores a mano.
- En `NOTAS.md`: el código generado y la comparación.

**12 🟡 Upcalls con estado.** Un `qsort` sobre structs `point` ordenado por distancia al origen, con el comparador en Java.
- Casos: el orden esperado.

**13 🟡 🎤 ¿Cómo se libera la memoria nativa?** Explica arenas frente a `Cleaner` frente al GC, y la fuga de memoria nativa
(lección `memory`).
- En `NOTAS.md`: la respuesta con un ejemplo de fuga con `ofAuto` mal usado.

**14 🟡 Rendimiento: FFM frente a JNI frente a Java.** Mide con JMH `strlen` por FFM, por JNI y `String.length()` en Java.
- En `NOTAS.md`: la tabla y el costo de cruzar la frontera nativa.

**15 🟡 Vector API.** Suma dos arreglos con la Vector API (`--add-modules jdk.incubator.vector`) y compárala con un bucle normal.
- En `NOTAS.md`: la medición y por qué sigue en incubadora.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 zlib.** Comprime y descomprime un texto llamando a `compress` y `uncompress` de zlib.
- Casos: el texto vuelve igual; compáralo con `java.util.zip.Deflater`.

**17 🟠 🎤 ¿Qué pasa con las excepciones en un upcall?** Lanza una excepción desde el comparador de `qsort` y explica por qué la JVM
termina.
- En `NOTAS.md`: la respuesta y cómo manejarlo.

**18 🟠 Memoria compartida entre procesos.** Dos JVMs que comparten memoria con un archivo mapeado y se pasan mensajes.
- Casos: un proceso escribe y el otro lee el mensaje.

**19 🟠 Structs anidados y uniones.** Un struct con otro struct adentro y una unión (`unionLayout`), leídos con `VarHandle`.
- Casos: los valores correctos en cada camino.

**20 🟠 Callbacks desde otro hilo nativo.** Una función de C que llama a Java desde un hilo creado en C (con `pthread`) y lo que hay
que cuidar.
- En `NOTAS.md`: lo que encontraste.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 ¿Cuándo escribir código nativo hoy?** Cuándo vale la pena FFM (bibliotecas existentes, rendimiento, hardware) y cuándo no.
- En `NOTAS.md`: la respuesta.

**22 🔴 Un allocator propio.** Un *arena* de tamaño fijo con `SegmentAllocator` (bump allocator) y su rendimiento frente a
`Arena.ofConfined`.
- Casos: muchas asignaciones pequeñas; el allocator propio no llama al sistema por cada una.

**23 🔴 Leer un formato binario.** Lee la cabecera de un PNG o de un `.class` (lección `bytecode`) mapeado a memoria con layouts.
- Casos: los campos de la cabecera coinciden con un lector en Java puro.

**24 🔴 Binding a una biblioteca de terceros.** Llama a una biblioteca del sistema que no sea libc (por ejemplo, `libcurl` o
`libsqlite3`) con `jextract`.
- Casos: una operación completa funciona.

**25 🔴 `Unsafe` en una librería.** Reemplaza un uso real de `Unsafe` (por ejemplo, un búfer fuera del heap) por FFM y mide.
- En `NOTAS.md`: el antes y el después.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Binding a una librería C (sqlite3 o zlib) sin JNI.** Una envoltura idiomática de Java sobre sqlite3 (o zlib) con la FFM API.
- Requisitos: con sqlite3, abrir una base en memoria, crear la tabla de productos, insertar y consultar con sentencias
  preparadas, y cerrar todo con arenas; con zlib, compresión por flujo con `deflateInit`, `deflate` y `deflateEnd`.
  Errores de C convertidos en excepciones de Java.
- **Se verifica con:** pruebas que hacen el CRUD del catálogo con sqlite3 (o comprimen y descomprimen un archivo grande con
  zlib) y comparan contra la versión en Java puro (JDBC con H2 o `java.util.zip`).

[↑ Volver al índice](#índice)
