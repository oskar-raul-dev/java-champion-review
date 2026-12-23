# Ejercicios: procesadores de anotaciones

<!-- toc -->
## Índice

- [Ejercicios: procesadores de anotaciones](#ejercicios-procesadores-de-anotaciones)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `annotationprocessing` · **Guía:** [`docs/lessons/05-metaprogramming/03-annotationprocessing.md`](../../../../../../../../../../../../docs/lessons/05-metaprogramming/03-annotationprocessing.md) ·
> **Dónde se resuelven:** los procesadores en `processor/src/main/java/.../annotationprocessing/processor/practice/` y sus
> pruebas en el `practice/` de `src/test`, con `MemoryCompilation.compile(fuentes, procesadores, opciones)`; el código que
> usa lo generado, en `processor-usage` · **Correr:**
> `./mvnw -f 05-metaprogramming/pom.xml -pl processor test -Dtest='**/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[21]` = versión · `EJ-NN` = ítem de *Effective Java*. Esta lección no es de la ruta
> corta: no tiene 🎯. Una prueba le pasa sus procesadores a `MemoryCompilation`: no hace falta registrarlos en
> `META-INF/services` hasta que los use otro módulo.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué puede y qué no puede hacer un procesador de anotaciones?** Explícalo con `theFilerOnlyCreatesNewTypes` y
`aClassIsRejectedOnItsOwnLine`: crea archivos y reporta diagnósticos; no cambia las clases que existen.
- En `NOTAS.md`: la respuesta, con un ejemplo de librería para cada cosa.

**02 🟢 Listar lo anotado.** `ListingProcessor`: reporta con `Kind.NOTE` el nombre completo de cada elemento con `@Deprecated`.
- Casos: una clase, un método y un campo anotados → tres notas; ninguno → ninguna.

**03 🟢 Un aviso en lugar de un error.** `TodoProcessor`: una anotación `@Todo("texto")` que emite un `WARNING` con el texto y el
elemento.
- Casos: la compilación sigue (`success`), el aviso trae la línea; con `-Werror`, falla.

**04 🟢 Ver las rondas.** Corre `javac` a mano sobre un record con `@GenerateBuilder` y las flags `-XprintRounds` y
`-XprintProcessorInfo`.
- En `NOTAS.md`: la salida, y por qué hay tres rondas (compárala con `generatedSourcesGoThroughAnotherRound`).

**05 🟢 🎤 ¿Por qué Lombok no es un procesador normal?** Explica la diferencia entre crear un archivo con `Filer` y modificar el
árbol (AST) de javac, y qué riesgo trae con cada JDK nuevo.
- En `NOTAS.md`: la respuesta (enlaza con `mapping` y `versions`).

**06 🟢 Un índice de clases.** `IndexProcessor`: escribe el recurso `META-INF/shop-index.txt` con los nombres de las clases con
`@Indexed`, ordenados.
- Casos: dos clases en desorden → el archivo ordenado; ninguna → no se crea el archivo.

**07 🟢 La versión soportada.** Quita `getSupportedSourceVersion` de una copia de `BuilderProcessor` y mira qué avisa javac.
- Casos: el aviso menciona `RELEASE_6`; con `latestSupported()` desaparece.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Un método `from`.** Agrega al builder generado un `static OrderBuilder from(Order original)` que copia todos los
componentes (`EJ-02`).
- Casos: `from(o).build()` es igual a `o`; `from(o).customer("luis").build()` cambia solo eso.

**09 🟡 🎤 ¿Qué es una ronda y por qué hay más de una?** Explica cuándo termina el proceso, qué trae `processingOver()` y por
qué `ServiceProcessor` escribe al final y `BuilderProcessor` no.
- Casos: un procesador que genera una clase anotada con su propia anotación recibe una ronda más.

**10 🟡 Records genéricos.** Haz que `@GenerateBuilder` admita `record Box<T extends Number>(T value)`.
- Casos: el builder es `BoxBuilder<T extends Number>`; con dos parámetros de tipo también compila.

**11 🟡 Validar un nombre de método.** `@Getter` solo en métodos sin parámetros, que no devuelvan `void` y empiecen con `get`.
- Casos: cada regla rota da su propio error; un método con dos problemas da los dos.

**12 🟡 Constantes de los campos.** `FieldNamesProcessor`: para `@FieldNames record Product(String sku, long cents)` genera
`ProductFields` con `SKU = "sku"` y `CENTS = "cents"`.
- Casos: `unitCents` → `UNIT_CENTS`; dos componentes que darían la misma constante → error.

**13 🟡 🎤 ¿Por qué falla `getAnnotation(X.class).value()` con un `Class`?** Explica `MirroredTypeException` con
`aClassValueCannotBeReadAsAClass` y las dos formas de leer el valor.
- Casos: lee un elemento `Class<?>[]` con `AnnotationMirror` (y con `MirroredTypesException`).

**14 🟡 Una opción por línea de comandos.** Agrega a `BuilderProcessor` la opción `shop.builder.prefix` (`with` → `withSku(...)`).
- Casos: sin la opción, igual que hoy; con `-Ashop.builder.prefix=with`, los métodos cambian; un prefijo inválido da error.

**15 🟡 Anotaciones de tipo en los componentes.** Genera el builder de un record con un componente `@NonEmpty String` (con una
anotación propia `TYPE_USE`) y mira qué escribe `TypeMirror.toString()`.
- Casos: el builder compila. En `NOTAS.md`: qué salía antes de tu cambio y cómo quitaste la anotación del tipo.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Un visitor del modelo.** Con `ElementScanner14`, cuenta los métodos públicos de cada tipo de la compilación, anidados
incluidos.
- Casos: una clase con dos anidadas; los métodos heredados no cuentan.

**17 🟠 🎤 ¿Procesador o reflexión?** Compara `BuilderProcessor` con un builder hecho por reflexión: cuándo sale el error, costo al
arrancar, native image de GraalVM y depuración (`EJ-65`).
- En `NOTAS.md`: la tabla y qué eligieron Dagger, Micronaut y Spring, y por qué.

**18 🟠 Métodos heredados.** `@Delegate(PriceRule.class)`: genera una clase abstracta que implementa la interfaz delegando en un
campo, con los métodos de sus superinterfaces.
- Casos: una interfaz que extiende otra genérica: los tipos salen resueltos con `Types.asMemberOf`.

**19 🟠 Incremental en Gradle.** Arma un proyecto Gradle mínimo con los procesadores en `annotationProcessor` y mira con `--info`
qué recompila al tocar un record.
- En `NOTAS.md`: la diferencia entre `isolating`, `aggregating` y sin declarar, medida en archivos recompilados.

**20 🟠 Depurar un procesador.** Detén `BuilderProcessor` en un breakpoint mientras compila `processor-usage`: con
`./mvnwDebug` (o `MAVEN_OPTS` con `jdwp`) y desde una prueba con `MemoryCompilation`.
- En `NOTAS.md`: los pasos de cada forma y cuál usarías a diario.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Diseña un Dagger mínimo.** Explica cómo un procesador arma el grafo de dependencias al compilar, detecta ciclos y genera
las fábricas, y qué errores daría.
- En `NOTAS.md`: el diseño, comparado con el mini contenedor de DI de `annotations`.

**22 🔴 `@Exhaustive` para eventos.** Un procesador que exige un método `on(X)` por cada subtipo permitido de una interfaz
`sealed` (`getPermittedSubclasses`).
- Casos: al agregar un evento sin su método, la compilación falla y nombra el que falta.

**23 🔴 `equals` comprobado.** Un procesador que revisa que las clases con `@ValueType` sean finales, con campos finales y con
`equals` y `hashCode` propios (`EJ-10`, `EJ-11`, `EJ-17`).
- Casos: cada regla con su error en el campo o la clase que la rompe; un record pasa sin más.

**24 🔴 Dos procesadores que cooperan.** Haz que un mapper generado use el builder que genera `BuilderProcessor` en la misma
compilación, sin importar el orden de los procesadores.
- Casos: los dos órdenes dan lo mismo. Pista: `TypeKind.ERROR`, y dejar el elemento para la ronda siguiente.

**25 🔴 Salida reproducible.** Demuestra que `ServiceProcessor` escribe lo mismo con los fuentes en cualquier orden, y busca un
caso en que otro procesador tuyo no lo cumpla.
- Casos: todas las permutaciones de cuatro fuentes → los mismos bytes.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Generador de builders y mappers con errores propios.**
- Requisitos: `@GenerateMapper` sobre una interfaz con métodos `Destino map(Origen o)` genera su implementación entre records
  de la Tienda (`Order` → `OrderDto`): empareja por nombre, usa los builders de `@GenerateBuilder`, mapea listas y records
  anidados con otro método de la misma interfaz, y admite `@From("origen")` para renombrar. Sin reflexión en runtime.
- Errores propios, cada uno en su elemento: componente sin origen, tipos incompatibles, `@From` a un nombre que no existe
  (con sugerencia del más parecido) y ciclo entre records.
- **Se verifica con:** pruebas con `MemoryCompilation`: un caso que mapea `Order` completo, uno por cada error con su mensaje y
  su línea, y una compilación con tres errores que los reporta todos; y `processor-usage` usando el mapper con sus pruebas en
  verde.

[↑ Volver al índice](#índice)
