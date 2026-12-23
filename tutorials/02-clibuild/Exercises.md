# Ejercicios: compilar, empaquetar y distribuir sin IDE

<!-- toc -->
## Índice

- [Ejercicios: compilar, empaquetar y distribuir sin IDE](#ejercicios-compilar-empaquetar-y-distribuir-sin-ide)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Tutorial:** [`clibuild`](README.md) · **Dónde se resuelven:** `tutorials/02-clibuild/practice/` (scripts de shell,
> archivos de argumentos, fuentes de ejemplo y un `NOTAS.md` con los comandos y las salidas) · **Verificar:** cada
> ejercicio dice qué debe salir; los scripts siguen el estilo de [`check.sh`](check.sh) (fallan si la salida no es la
> esperada). No hay pruebas de Maven: el tutorial es de nivel 0 (sin build), salvo el ⚡.
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista ·
> `[9]`/`[11]`/`[16]`/`[22]` = versión de Java. Este tutorial no es de la ruta corta: no tiene 🎯.

**Entrevista (🎤):** 02, 06, 10, 15, 19.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 Las tres familias de opciones.** Lista con `java -help`, `java -X` y `java -XX:+PrintFlagsFinal -version` las
opciones estándar, las `-X` y cuántas `-XX` hay en tu JDK.
- En `NOTAS.md`: las cuentas y tres opciones de cada familia que usarías en producción.

**02 🟢 🎤 `--release` en una frase.** Reproduce el ejemplo de `Blank.java` con otra API (`List.of` [9] o
`String.repeat` [11]) y explica la diferencia con `-source/-target`.
- Verificar: `--release 8` falla al compilar; `-source 8 -target 8` compila y la JVM 8 lanza `NoSuchMethodError`.

**03 🟢 `-XshowSettings`.** Corre `java -XshowSettings:all -version` con `-Xmx256m` y sin él, y encuentra el heap máximo,
la codificación y la zona horaria.
- En `NOTAS.md`: las tres líneas de cada corrida.

**04 🟢 Archivos de argumentos.** Mueve todas las opciones de compilación del ejemplo y la lista de fuentes a
`@options.txt` y `@sources.txt` (generado con `find`).
- Verificar: `javac @options.txt @sources.txt` compila igual que `javac.args`.

**05 🟢 Un JAR ejecutable en el classpath.** Empaqueta el ejemplo como JAR no modular (sin `module-info`) con
`Main-Class` y córrelo con `java -jar`.
- Verificar: `java -jar tienda.jar` imprime el total; `unzip -p tienda.jar META-INF/MANIFEST.MF` muestra la clase.

**06 🟢 🎤 Classpath frente a module path.** Corre la tienda con `-cp` (los dos JAR) y con `-p`, y rompe cada versión
quitando `shop.domain`.
- En `NOTAS.md`: el error de cada una (`NoClassDefFoundError` en runtime frente a "module not found" al arrancar) y
  por qué el module path falla antes.

**07 🟢 Documentación.** Genera el javadoc de los dos módulos y quita un comentario para ver el aviso.
- Verificar: con todo documentado, `javadoc -quiet` no imprime nada; sin el comentario, avisa con el archivo y la
  línea.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 `jdeps` sobre un JAR real.** Corre `jdeps -s` y `--jdk-internals` sobre un JAR de tu `~/.m2` (por ejemplo,
`assertj-core` o una versión vieja de una librería) y encuentra qué módulos del JDK usa.
- En `NOTAS.md`: la salida resumida y qué significaría para `jlink`.

**09 🟡 `--generate-module-info`.** Genera un `module-info.java` para un JAR sin módulo y compílalo.
- Verificar: el `module-info.java` generado declara los `requires` que `jdeps` encontró; el JAR queda modular.

**10 🟡 🎤 Imagen de contenedor chica.** Escribe un `Dockerfile` multi-etapa que compile la tienda, arme un runtime con
`jlink` y lo copie a una imagen base mínima (sin JDK).
- En `NOTAS.md`: el tamaño de la imagen frente a una con JDK completo. Si no tienes Docker, el script con los
  comandos y el tamaño del runtime.

**11 🟡 Runtime de una app en el classpath.** Arma con `jlink` un runtime para la versión no modular del ejercicio 5,
usando la lista de `jdeps --print-module-deps`.
- Verificar: `runtime/bin/java -jar tienda.jar` funciona y el runtime no trae `java.desktop`.

**12 🟡 Comprimir el runtime.** Prueba `jlink --compress zip-6` (o `--compress=2` en versiones viejas), `--strip-debug`
y `--no-header-files`, y mide cada uno.
- En `NOTAS.md`: la tabla de tamaños y qué se pierde con cada opción (por ejemplo, números de línea en los stack
  traces con `--strip-debug`).

**13 🟡 `jpackage` con opciones.** Agrega a la aplicación un ícono, una versión, opciones de JVM (`--java-options
-Xmx128m`) y argumentos por defecto.
- Verificar: la aplicación arranca con `-Xmx128m` (imprímelo desde `Main` con `Runtime.maxMemory`).

**14 🟡 `jdeprscan` antes de migrar.** Corre `jdeprscan --for-removal --release 21` sobre los `.class` de una sección del
curso y sobre un JAR viejo de `~/.m2`.
- En `NOTAS.md`: lo que encontraste y qué reemplaza cada API.

**15 🟡 🎤 ¿Qué hace `mvn package`?** Corre `./mvnw -X -f 02-language/pom.xml package` y encuentra en la salida la línea
de comandos exacta de `javac` y la de `jar`.
- En `NOTAS.md`: las dos líneas resumidas y la equivalencia con los comandos del tutorial.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 JAR múltiversión.** Un JAR con una clase `Platform` distinta para 21 y 25 (`META-INF/versions/25/`), armado a
mano con `jar --release`.
- Verificar: con JDK 21 se usa la versión base y con JDK 25, la otra (imprime cuál). La teoría completa está en la
  lección `jar`.

**17 🟠 JNI mínimo con `javac -h`.** Una clase con un método `native`, su cabecera generada con `javac -h`, una
implementación en C compilada con `cc` y la carga con `System.loadLibrary`.
- Verificar: el método nativo devuelve lo esperado. En `NOTAS.md`: por qué FFM [22] lo reemplaza (lección `ffm`).

**18 🟠 Reproducibilidad.** Construye el mismo JAR dos veces y compara sus checksums; luego hazlo reproducible
(`jar --date`, orden de los archivos).
- Verificar: dos construcciones dan el mismo SHA-256.

**19 🟠 🎤 Compilar para 17 con una JDK 21.** Compila la tienda con `--release 17` y córrela en la JDK 17; luego usa algo
de 21 (`List.reversed()`) y muestra el error.
- Verificar: con `--release 17`, el uso de `reversed()` falla al compilar; sin él, corre en 17. En `NOTAS.md`: la
  respuesta a "¿cómo garantizas que tu librería funciona en 17?".

**20 🟠 Cross-compilar varias versiones.** Un script que compila un archivo con `--release 8, 11, 17, 21` y corre cada
resultado en su JDK de SDKMAN.
- Verificar: la tabla versión × JDK donde corre; un `UnsupportedClassVersionError` al correr bytecode nuevo en una
  JDK vieja.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 Un "Maven" en shell.** Un script que lee una lista de dependencias (coordenadas), las busca en `~/.m2`, arma el
classpath, compila, corre las pruebas con el *console launcher* de JUnit y empaqueta.
- Verificar: construye la sección `01-unit-testing` sin Maven y las pruebas pasan.

**22 🔴 `jlink` con plugins.** Explora `jlink --list-plugins` y usa tres (`--include-locales`, `--exclude-files`,
`--generate-cds-archive`).
- En `NOTAS.md`: qué hace cada uno y el efecto en tamaño o arranque.

**23 🔴 Arranque rápido.** Mide el tiempo de arranque de la tienda con el JDK completo, con el runtime de `jlink`, con
CDS (`-XX:ArchiveClassesAtExit`) y con la caché AOT de JDK 25.
- En `NOTAS.md`: la tabla de tiempos (promedio de 10 corridas).

**24 🔴 Firmar el JAR.** Firma `shop.app.jar` con `jarsigner` y una clave propia de `keytool`, verifícalo, modifica un
byte y vuelve a verificar.
- Verificar: `jarsigner -verify` pasa con el original y falla con el modificado (tutorial `climisc`).

**25 🔴 Instalador real.** Genera el instalador nativo de tu sistema (`dmg`, `deb` o `msi`), instálalo y desinstálalo.
- En `NOTAS.md`: los requisitos del sistema que necesitó y el tamaño del instalador.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Construir y distribuir la tienda sin Maven.** Un script `build.sh` que construye una tienda de tres módulos
(`domain`, `persistence` en memoria, `app`) de punta a punta sin Maven.
- Requisitos: compila con `javac --release 21 -Xlint:all -Werror` y `@argfiles`; empaqueta un JAR modular por módulo y
  un JAR ejecutable; arma un runtime con `jlink` a partir de `jdeps --print-module-deps`; y genera una aplicación con
  `jpackage --type app-image` (y el instalador nativo si tu sistema lo permite).
- **Se verifica con:** un `check.sh` propio que corre `build.sh` en una carpeta limpia y comprueba que el runtime pesa
  menos de 60 MB, que la aplicación arranca e imprime el total esperado, que `jar --describe-module` muestra los
  `requires` correctos y que una segunda corrida produce los mismos JAR (checksums).

[↑ Volver al índice](#índice)
