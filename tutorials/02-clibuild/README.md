# Tutorial: compilar, empaquetar y distribuir sin IDE

<!-- toc -->
## Índice

- [Tutorial: compilar, empaquetar y distribuir sin IDE](#tutorial-compilar-empaquetar-y-distribuir-sin-ide)
  - [1. `java`: opciones y archivos de argumentos](#1-java-opciones-y-archivos-de-argumentos)
  - [2. `javac`: `--release`, `-Xlint` y `-parameters`](#2-javac---release--xlint-y--parameters)
  - [3. Un multi-módulo a pelo](#3-un-multi-módulo-a-pelo)
  - [4. `jar`: empaquetar y ejecutar](#4-jar-empaquetar-y-ejecutar)
  - [5. `jdeps`: de qué depende](#5-jdeps-de-qué-depende)
  - [6. `jlink`: un runtime a la medida](#6-jlink-un-runtime-a-la-medida)
  - [7. `jpackage`: una aplicación nativa](#7-jpackage-una-aplicación-nativa)
  - [8. `javadoc`, `jmod` y `jdeprscan`](#8-javadoc-jmod-y-jdeprscan)
  - [9. Lo que Maven hace por ti](#9-lo-que-maven-hace-por-ti)
  - [Chuleta](#chuleta)
  - [Trampas](#trampas)
<!-- /toc -->

Cómo se construye y se distribuye una aplicación Java solo con el `bin/` del JDK: compilar con `javac` (y por qué
`--release` importa), empaquetar con `jar`, averiguar dependencias con `jdeps`, armar un runtime propio con `jlink` y
una aplicación nativa con `jpackage`. El ejemplo es una tienda mínima en dos módulos, para ver lo que Maven hace por
ti en cada `mvn package`.

> **Versión:** JDK **21** (`sdk env` en la raíz); las salidas están medidas con 21.0.12 en macOS y
> [`check.sh`](check.sh) las vuelve a verificar en una copia temporal de `examples/`. Lo que depende del sistema
> (`jpackage`) se indica. La anatomía completa del JAR está en la lección `jar` y la de los módulos en `modules`.
> **Ejercicios:** [`Exercises.md`](Exercises.md), resueltos en `practice/` (scripts y un `NOTAS.md`).

```bash
sdk env install                        # en la raíz del repo: JDK 21
cd tutorials/02-clibuild/examples
```

`examples/` trae dos módulos (`shop.domain`, con un `Cart`, y `shop.app`, que lo usa y además el logging del JDK),
un archivo de argumentos para `javac` y dos programas sueltos en `legacy/`.

[↑ Volver al índice](#índice)

## 1. `java`: opciones y archivos de argumentos

- **Estándar** (`-cp`, `-p`, `-m`, `-jar`, `-D`), **`-X`** (no estándar pero estables: `-Xmx`, `-Xss`) y **`-XX`**
  (avanzadas: `-XX:+UseZGC`, `-XX:+PrintFlagsFinal`). `java -X` lista las `-X`.
- `-XshowSettings` muestra lo que la JVM decidió: `:vm` (heap máximo), `:properties`, `:locale`, `:system` (en Linux,
  los límites del contenedor).
- **Archivos de argumentos** (`@archivo`) [9]: una línea larga de opciones en un archivo. Sirven para el `java` y el
  `javac`, y evitan el límite de longitud de la línea de comandos de Windows.
- **Source launcher** (`java Archivo.java`) [11] y con varios archivos [22]: está en el tutorial `jshell`.

```text
$ java -XshowSettings:vm -version
VM settings:
    Max. Heap Size (Estimated): 8.00G
    Using VM: OpenJDK 64-Bit Server VM
$ printf -- '-p lib\n-m shop.app\n' > run.args && java @run.args
Total: 32500 centavos (Java 21)
```

[↑ Volver al índice](#índice)

## 2. `javac`: `--release`, `-Xlint` y `-parameters`

**`--release N` frente a `-source N -target N`.** `legacy/Blank.java` usa `String.isBlank`, que llegó en 11:

```text
$ javac -d out8 -source 8 -target 8 legacy/Blank.java        # compila, con avisos
warning: [options] bootstrap class path not set in conjunction with -source 8
$ ~/.sdkman/candidates/java/8.0.502.fx-zulu/bin/java -cp out8 Blank
Exception in thread "main" java.lang.NoSuchMethodError: java.lang.String.isBlank()Z
$ javac -d out8 --release 8 legacy/Blank.java                # el error sale al compilar
legacy/Blank.java:4: error: cannot find symbol
        System.out.println("  ".isBlank());
```

`-source/-target` solo cambian la sintaxis aceptada y la versión del bytecode; compilan contra la API del JDK que
corre. **`--release`** (JEP 247, [9]) compila además contra la API de esa versión, y detecta el error al compilar en
lugar de en producción. Maven lo usa con `maven.compiler.release` (el curso: `release 21`).

**`-Xlint:all`** enciende todos los avisos. Compilando el ejemplo, avisa de un constructor por defecto en una clase de
un paquete exportado (`missing-explicit-ctor`); por eso `Cart` declara el suyo. El curso compila todo con
`-Xlint:all` y sin avisos.

**`-parameters`** guarda los nombres de los parámetros en el `.class`. Spring, Jackson y JUnit los leen por reflexión:

```text
$ javac -d p1 legacy/Params.java && java -cp p1 Params
[arg0, arg1]
$ javac -parameters -d p2 legacy/Params.java && java -cp p2 Params
[unitCents, quantity]
```

Otras opciones: `-d` (destino), `-g` (información de depuración; Maven la incluye), `-processor` (procesadores de
anotaciones, lección `annotationprocessing`) y `-h` (cabeceras C para JNI).

[↑ Volver al índice](#índice)

## 3. Un multi-módulo a pelo

`javac.args` compila los dos módulos de una vez con `--module-source-path` (cada módulo en `src/<nombre>/`):

```text
$ cat javac.args
-d out
--module-source-path src
--module shop.domain,shop.app
-Xlint:all
$ javac @javac.args
$ java -p out -m shop.app/dev.raul.oskar.learning.java.tutorials.clibuild.app.Main
Total: 32500 centavos (Java 21)
```

`-p` (`--module-path`) dice dónde están los módulos y `-m` (`--module`), cuál y qué clase correr. `shop.app` declara
`requires shop.domain` y `requires java.logging` en su `module-info.java`; si faltara uno, no compilaría.

[↑ Volver al índice](#índice)

## 4. `jar`: empaquetar y ejecutar

```text
$ jar --create --file lib/shop.domain.jar -C out/shop.domain .
$ jar --create --file lib/shop.app.jar --main-class dev.raul.oskar.learning.java.tutorials.clibuild.app.Main -C out/shop.app .
$ java -p lib -m shop.app
Total: 32500 centavos (Java 21)
$ jar --describe-module --file lib/shop.app.jar
shop.app jar:file:///…/lib/shop.app.jar!/module-info.class
requires java.base mandated
requires java.logging
requires shop.domain
contains dev.raul.oskar.learning.java.tutorials.clibuild.app
main-class dev.raul.oskar.learning.java.tutorials.clibuild.app.Main
```

`--main-class` escribe la clase principal en el JAR (en el `module-info.class` de un JAR modular y en el
`MANIFEST.MF`), y por eso `-m shop.app` no necesita nombrarla. `jar --list` muestra el contenido. El manifiesto, los
JAR ejecutables con `-jar`, los JAR múltiversión y la firma están en la lección `jar`.

[↑ Volver al índice](#índice)

## 5. `jdeps`: de qué depende

```text
$ jdeps --module-path lib -s -m shop.app
shop.app -> java.base
shop.app -> java.logging
shop.app -> shop.domain
$ jdeps --module-path lib --print-module-deps -m shop.app
java.base,java.logging,shop.domain
```

`-s` resume por módulo; `--print-module-deps` da la lista que necesita `jlink`. Otros usos:
`--jdk-internals` encuentra código que usa APIs internas del JDK (lo que rompe al migrar, lección `versions`), y
`--generate-module-info` propone un `module-info.java` para un JAR que no lo tiene.

[↑ Volver al índice](#índice)

## 6. `jlink`: un runtime a la medida

Desde 9, el JDK está partido en módulos, y `jlink` arma un runtime con **solo** los que la aplicación necesita:

```text
$ jlink --module-path lib --add-modules shop.app --output runtime \
        --strip-debug --no-header-files --no-man-pages --launcher shop=shop.app
$ du -sh runtime
 44M	runtime
$ runtime/bin/shop
Total: 32500 centavos (Java 21)
$ runtime/bin/java --list-modules
java.base@21.0.12
java.logging@21.0.12
shop.app
shop.domain
```

Un JDK completo pesa más de 300 MB; este runtime, 44 MB, con la aplicación adentro y un lanzador (`bin/shop`). Es la
base de las imágenes de contenedor chicas. Solo funciona con módulos: una aplicación en el classpath se enlaza con
`--add-modules` de la lista de `jdeps --print-module-deps` y se corre con `runtime/bin/java -cp …`.

[↑ Volver al índice](#índice)

## 7. `jpackage`: una aplicación nativa

`jpackage` [16] envuelve el runtime de `jlink` y la aplicación en un formato del sistema operativo:

```text
$ jpackage --type app-image --name Tienda --module-path lib --module shop.app --dest dist
$ dist/Tienda.app/Contents/MacOS/Tienda          # en Linux: dist/Tienda/bin/Tienda
Total: 32500 centavos (Java 21)
```

`--type app-image` produce la aplicación sin instalador y funciona en cualquier sistema. Los instaladores
(`--type dmg`/`pkg` en macOS, `deb`/`rpm` en Linux, `msi`/`exe` en Windows) necesitan herramientas del sistema (WiX
en Windows, `rpmbuild` o `dpkg` en Linux) y solo se generan para el sistema donde corre `jpackage`.

[↑ Volver al índice](#índice)

## 8. `javadoc`, `jmod` y `jdeprscan`

```text
$ javadoc -quiet -d api --module-source-path src --module shop.domain   # HTML en api/; sin avisos si todo está documentado
$ jmod list $JAVA_HOME/jmods/java.logging.jmod | head -2               # el formato de los módulos del JDK
classes/module-info.class
classes/java/util/logging/ConsoleHandler.class
$ jdeprscan --class-path old Old                                         # uso de APIs deprecadas, en .class
class Old uses deprecated method java/lang/Integer::<init>(I)V (forRemoval=true)
class Old uses deprecated method java/lang/Thread::stop()V (forRemoval=true)
```

`javadoc` avisa de cada elemento público sin comentario (la personalización, doclets y taglets están en la lección
`javadoc`). Los `.jmod` son el formato de los módulos del JDK que lee `jlink`, y pueden llevar binarios nativos.
`jdeprscan` encuentra en los `.class` el uso de APIs deprecadas, con `forRemoval` incluido: es lo que conviene correr
antes de subir de versión.

[↑ Volver al índice](#índice)

## 9. Lo que Maven hace por ti

| Paso | A mano (este tutorial) | En Maven |
|---|---|---|
| Compilar contra una versión | `javac --release 21 -d out …` | `maven.compiler.release` |
| Avisos | `-Xlint:all` | `compilerArgs` del `maven-compiler-plugin` |
| Dependencias | `-p lib` o `-cp …` armado a mano | `<dependencies>` y el repositorio local |
| Empaquetar | `jar --create … -C out .` | `mvn package` (`maven-jar-plugin`) |
| Pruebas | — | `maven-surefire-plugin` |
| Runtime e instalador | `jlink`, `jpackage` | Plugins aparte (`maven-jlink-plugin`, `jpackage-maven-plugin`) |

Saber qué comando corre cada fase ayuda cuando el build falla: casi siempre es un `-cp`, un `--release` o un módulo
que falta.

[↑ Volver al índice](#índice)

## Chuleta

```bash
javac --release 21 -Xlint:all -d out @sources.txt          # compilar contra la API de 21
javac -d out --module-source-path src --module a,b          # varios módulos
java -p out -m mod/paquete.Main                             # correr un módulo
jar --create --file app.jar --main-class paquete.Main -C out .
jar --describe-module --file app.jar
jdeps -s --module-path lib -m mod                           # dependencias por módulo
jdeps --print-module-deps --module-path lib -m mod          # la lista para jlink
jlink --module-path lib --add-modules mod --output runtime --strip-debug --no-header-files --no-man-pages
jpackage --type app-image --name App --module-path lib --module mod --dest dist
java -XshowSettings:vm -version                             # lo que decidió la JVM
java @args.txt                                              # opciones desde un archivo
jdeprscan --class-path clases Clase                         # APIs deprecadas en uso
```

[↑ Volver al índice](#índice)

## Trampas

- **`-source/-target` sin `--release`.** Compila con la API del JDK que corre: el error sale en producción como
  `NoSuchMethodError`.
- **`-p` frente a `-cp`.** En el classpath no hay módulos: `module-info` se ignora y `requires` no se comprueba.
- **`jlink` con un JAR no modular.** No se puede enlazar en el runtime; queda en el classpath o se le genera un
  `module-info` con `jdeps --generate-module-info`.
- **`jpackage` cruzado.** Un instalador de Windows solo se genera en Windows, uno de macOS en macOS.
- **Archivos de argumentos con espacios.** Una ruta con espacios va entre comillas dentro del `@archivo`.
