# Ejercicios: el lenguaje después de 21

<!-- toc -->
## Índice

- [Ejercicios: el lenguaje después de 21](#ejercicios-el-lenguaje-después-de-21)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `language25` · **Guía:** [`docs/lessons/26-java25/01-language25.md`](../../../../../../../../../../../docs/lessons/26-java25/01-language25.md) ·
> **Dónde se resuelven:** `language25/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../language25/practice/ExNN<Nombre>Test.java` · **Correr:**
> `JAVA_HOME=~/.sdkman/candidates/java/25.0.4-tem ./mvnw -f 26-java25/pom.xml -pl language test -Dtest='**/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección (compartido con `apis25`: aquí la parte 1) · `[22]`/`[23]`/`[25]` = versión de
> Java · `[pv N]` = preview. Esta lección no es de la ruta corta: no tiene 🎯. Todo corre con JDK 25 y
> `--enable-preview`. Para probar que algo no compila, usa `Language25Test.compile`; para correr un archivo suelto,
> `Language25Test.run`.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué cambió en el lenguaje de 21 a 25?** Un ejemplo ejecutable de cada característica final: `_` [22],
programas de varios archivos [22], Markdown en Javadoc [23], *module imports*, *compact source files* y *flexible
constructor bodies* [25].
- Casos: un ejemplo por característica, con su prueba. En `NOTAS.md`: la respuesta de dos minutos.

**02 🟢 `_` en todos lados.** Reemplaza nombres inventados (`ignored`, `unused`, `e`) por `_` en un fragmento dado: en
`catch`, en lambdas, en `for`, en patrones de record y en try-with-resources.
- Casos: el fragmento compila y se comporta igual; un `_` que se intenta leer no compila.

**03 🟢 Un script con `void main()`.** Reescribe un `Main` clásico del curso como *compact source file* y córrelo con
`java Archivo.java`.
- Casos: la salida es la misma; usa `IO.println` y `IO.readln`.

**04 🟢 Validar antes de `super`.** Una jerarquía `Account` → `SavingsAccount` donde el hijo valida la tasa antes de
llamar al constructor del padre, sin método estático auxiliar.
- Casos: una tasa negativa lanza antes de construir nada del padre (pruébalo con un contador en el constructor del
  padre).

**05 🟢 🎤 ¿Qué sigue prohibido antes de `super`?** Escribe cinco cuerpos de constructor y anota cuáles compilan: leer un
campo, asignar un campo, llamar a un método de instancia, usar `this` en una lambda, llamar a un método estático.
- Casos: los cinco con `compile`; en un comentario, la regla del "contexto de construcción temprana".

**06 🟢 `import module`.** Escribe un prototipo con `import module java.base;` y otro con imports explícitos, y provoca y
resuelve una ambigüedad (`java.awt.List` frente a `java.util.List`).
- Casos: la ambigüedad no compila; un `import java.util.List;` explícito la resuelve.

**07 🟢 Javadoc en Markdown.** Documenta una clase del curso con comentarios `///` (listas, código, enlaces a otros tipos)
y genera el HTML.
- Casos: el HTML tiene la lista, el código y el enlace; `javadoc -quiet` no avisa nada.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Patrones primitivos.** Reescribe un `if/else` de rangos de peso y una conversión `int` → `byte` con chequeo manual
usando patrones primitivos [pv 25].
- Casos: los mismos resultados; los bordes (0, 127, 128, -129).

**09 🟡 🎤 Flexible constructors y el método sobrescrito.** Muestra el error clásico (el padre llama a un método
sobrescrito que lee un campo del hijo todavía en `null`) en 21 y cómo lo resuelve JEP 513 en 25.
- Casos: compila el mismo código con `--release 21` (el campo se lee en `null`) y con 25 (asignado antes de `super`).
  En un comentario: por qué igual es mala idea llamar métodos sobrescribibles desde un constructor (EJ-19).

**10 🟡 Programa de varios archivos.** Un programa de cuatro archivos en un directorio, corrido con `java Main.java`, con
una dependencia en un JAR (`--class-path`).
- Casos: corre sin compilar antes; un error en un archivo secundario se reporta al usarlo.

**11 🟡 Records con `_`.** Un `switch` sobre un AST con patrones de record anidados donde la mitad de los componentes no
importan, antes y después de `_`.
- Casos: los mismos resultados; cuenta cuántos nombres desaparecieron.

**12 🟡 Ambigüedades de `import module`.** Encuentra tres pares de módulos del JDK que exportan tipos con el mismo nombre
y cómo se resuelve cada uno.
- Casos: cada ambigüedad con `compile` y su arreglo. En un comentario: la regla de precedencia (import de tipo único
  frente a import de paquete frente a import de módulo).

**13 🟡 🎤 ¿Por qué se retiraron los String Templates?** Lee los JEP 430 y 459 y la nota del retiro en 23, y explica qué
problema resolvían y por qué se volvieron a diseñar.
- En `NOTAS.md`: la respuesta; un ejemplo de inyección (SQL) que los templates querían evitar y cómo se hace hoy
  (`PreparedStatement`).

**14 🟡 `IO` y la consola.** Un programa compacto que pide datos con `IO.readln` y los procesa, probado con la entrada
redirigida.
- Casos: la prueba manda la entrada por el `stdin` de la JVM hija y verifica la salida.

**15 🟡 Patrones primitivos y `instanceof` seguro.** Una función que convierte un `double` a `int` solo si no pierde
información, con `instanceof int i`.
- Casos: `3.0` cabe, `3.5` no, `1e10` no, `NaN` no.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Migrar `oop` a 25.** Toma tres clases de la lección `oop` y reescríbelas con lo de 22 a 25 donde mejore la
lectura (no por usarlo).
- En `NOTAS.md`: antes y después de cada una y por qué el cambio vale (o no).

**17 🟠 🎤 "¿Usarías preview en producción?"** Escribe la respuesta: qué garantiza una preview, qué pasa al subir de versión,
cómo se compila y se distribuye (`--enable-preview` en todo el camino).
- Casos: un `.class` compilado con preview en 25 no corre sin `--enable-preview`; anota el error.

**18 🟠 Constructores con cálculo previo.** Un `record` que no puede usar flexible constructors (los records ya los tienen
compactos) frente a una clase que sí: compara las dos formas de normalizar argumentos.
- Casos: los dos normalizan igual; en un comentario, por qué el constructor compacto de un record ya resolvía esto.

**19 🟠 Herramientas que se rompen.** Encuentra qué herramienta de tu cadena (un plugin, el IDE, una librería de
análisis) no entiende `_`, `import module` o los archivos compactos, y documenta la versión mínima que sí.
- En `NOTAS.md`: la tabla herramienta → versión.

**20 🟠 Javadoc en Markdown frente a HTML.** Convierte el Javadoc de una clase del curso de HTML a Markdown y compara el
resultado generado.
- Casos: el HTML generado es equivalente; en un comentario, qué se gana en legibilidad del fuente.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 El lenguaje en 5 años.** Sigue los proyectos Amber y Valhalla y escribe qué está en camino (value classes,
*with* para records, patrones de deconstrucción en métodos) y cómo cambiaría el código del curso.
- En `NOTAS.md`: la respuesta con los JEP en borrador y un ejemplo de cada uno.

**22 🔴 Un procesador que exige `_`.** Un chequeo (con la Compiler Tree API o un procesador de anotaciones) que avisa
cuando una variable `catch` o un parámetro de lambda no se usa y no se llama `_`.
- Casos: un archivo con una variable sin usar produce el aviso; con `_`, no.

**23 🔴 Patrones primitivos por dentro.** Mira con `javap -c` qué genera javac para un `switch` sobre `long` con patrones y
guardas.
- En `NOTAS.md`: el bytecode anotado (`SwitchBootstraps`, conversiones) y el costo frente a un `if/else`.

**24 🔴 Compact source files para scripts reales.** Reescribe tres scripts de shell del curso (por ejemplo, partes de un
`check.sh`) como archivos compactos de Java y compara longitud y robustez.
- En `NOTAS.md`: la comparación y cuándo conviene cada uno.

**25 🔴 Compatibilidad hacia atrás.** Compila una librería con `--release 21` desde JDK 25 y úsala desde un proyecto 21; luego
mete por error una característica de 25 y muestra cómo lo detecta el build.
- Casos: `--release 21` rechaza `_` en una variable local y el `import module`.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Reescribir tres lecciones del núcleo con lo nuevo de 22–25 (parte 1: el lenguaje).** Toma tres lecciones del
núcleo (`oop`, `patterns` y el tutorial `jshell`) y reescribe sus ejemplos con `_`, flexible constructor bodies,
patrones primitivos, *compact source files* e `import module`; la parte 2 (Gatherers y ClassFile API) es el ⚡ de
`apis25`.
- Firma: `practice/rewrite/` con las versiones nuevas, que pasan las mismas pruebas que las originales
- Requisitos: cada cambio justificado en `NOTAS.md` (qué se gana en líneas, legibilidad o seguridad); al menos un caso
  donde lo nuevo **no** mejora y se deja como estaba; los scripts del tutorial `jshell` reescritos como archivos
  compactos.
- **Se verifica con:** las pruebas originales de cada lección, adaptadas solo en los nombres de paquete, pasan contra
  las versiones nuevas; una tabla en `NOTAS.md` con líneas antes y después por archivo.

[↑ Volver al índice](#índice)
