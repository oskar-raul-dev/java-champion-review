# Ejercicios: generadores de código

<!-- toc -->
## Índice

- [Ejercicios: generadores de código](#ejercicios-generadores-de-código)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `codegen` · **Guía:** [`docs/lessons/05-metaprogramming/05-codegen.md`](../../../../../../../../../../../docs/lessons/05-metaprogramming/05-codegen.md) ·
> **Dónde se resuelven:** `core/src/main/java/.../codegen/practice/` y sus pruebas en
> `core/src/test/java/.../codegen/practice/` · **Correr:**
> `./mvnw -f 05-metaprogramming/pom.xml -pl core test -Dtest='**/codegen/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[21]`/`[24]` = versión · `EJ-NN` = ítem de *Effective Java*. Esta lección no es de la
> ruta corta: no tiene 🎯. JavaPoet, ByteBuddy, FreeMarker y Velocity ya están en el módulo `core`; OpenAPI Generator y xjc
> se fijan en `docs/Versions.md` al usarlos. Una prueba de un generador **compila y usa** lo generado con
> `RuntimeCompiler`; comparar solo el texto no basta.

**Entrevista (🎤):** 01, 05, 09, 14, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Fuente o bytecode?** Compara generar `.java` y generar `.class` con `everyGeneratorCompilesToTheSameRecord` y
`byteBuddyImplementsAnInterface`: cuándo se genera, cómo se depura y quién hace cada cosa.
- En `NOTAS.md`: la respuesta, con una librería conocida de cada tipo.

**02 🟢 Un enum desde un CSV.** `EnumGenerator.generate(String packageName, String name, List<String> values)` con un text block.
- Casos: `["café", "té frío"]` → `CAFE`, `TE_FRIO`; dos valores que dan el mismo nombre → `IllegalArgumentException`.

**03 🟢 Hola, JavaPoet.** Genera una clase `Greeter` con un método `greet(String name)` que devuelve `"Hola, " + name`.
- Casos: compila y responde; `name` es `final` en la firma.

**04 🟢 Un `import` que choca.** Con JavaPoet, genera una clase que use `java.util.Date` y `java.sql.Date`.
- Casos: compila; una se importa y la otra sale con su nombre completo.

**05 🟢 🎤 ¿Qué se necesita para compilar en runtime?** Explica `ToolProvider.getSystemJavaCompiler()`, cuándo devuelve `null` y
qué cambia en una imagen hecha con `jlink` (tutorial `clibuild`).
- En `NOTAS.md`: la respuesta, con la salida de una imagen sin `jdk.compiler`.

**06 🟢 Evaluar con JShell.** `Formula.eval(String expression, Map<String, Long> variables)` con la API de JShell.
- Casos: `"quantity * cents"` con 3 y 12,000 → 36,000; una expresión inválida → excepción con el mensaje del compilador.

**07 🟢 Una plantilla con condiciones.** Una plantilla de FreeMarker que agrega un constructor compacto con
`Objects.requireNonNull` solo para los campos que no son primitivos.
- Casos: un record solo con primitivos no tiene constructor compacto.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Inyección de código.** Quita la validación de `RecordSpec` en una copia y escribe el nombre de campo que hace que la clase
generada corra código al cargarse.
- Casos: con la copia, el código corre; con `RecordSpec`, `Nombre inválido`. En `NOTAS.md`: con qué se parece a una inyección SQL.

**09 🟡 🎤 ¿Por qué Mockito y Hibernate generan subclases?** Explícalo con `aSubclassCanInterceptAClassNotOnlyAnInterface`:
diferencia con `java.lang.reflect.Proxy`, y qué pasa con clases y métodos `final`.
- Casos: el mismo registro de llamadas con `Proxy` sobre `PriceRule`, y el error al intentarlo con `Cart`.

**10 🟡 Una clase por tipo, no por llamada.** Agrega un caché a `BytecodeRules.recording` para no generar una clase cada vez.
- Casos: dos llamadas con el mismo tipo devuelven instancias de la misma clase; el caché no impide descargar el classloader
  (`ClassValue` o claves débiles).

**11 🟡 Compilar varias clases.** Extiende `RuntimeCompiler` para compilar varios fuentes que se usan entre sí.
- Casos: dos clases con dependencia circular; el error de una menciona su archivo.

**12 🟡 Getters al estilo JavaBean.** Genera con JavaPoet una clase mutable con campos, getters, setters, `equals` y `hashCode`
desde un `RecordSpec`.
- Casos: un campo `boolean` usa `isX`; `equals` cumple el contrato (`EJ-10`).

**13 🟡 Una plantilla que se rompe en silencio.** Encuentra tres entradas para las que `record.vm` sin modo estricto genera algo que
no compila, y mira qué hace FreeMarker con cada una.
- Casos: las tres, con los dos motores.

**14 🟡 🎤 ¿Qué ve un plugin de javac que no ve un procesador?** Explícalo con `aJavacPluginSeesInsideTheMethods` y di cómo se
engancha Error Prone (lección `codequality`).
- En `NOTAS.md`: la respuesta y qué APIs son públicas (`com.sun.source`) y cuáles internas.

**15 🟡 Otra regla para `MoneyPlugin`.** Rechaza también `==` entre dos `BigDecimal` y sugiere `compareTo`.
- Casos: `a == b` da error; `a == null` no.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 La regla con nombre completo.** `MoneyPlugin` no ve `new java.math.BigDecimal(0.1)` ni distingue una clase `BigDecimal`
propia. Arréglalo comparando el tipo y no el texto.
- Casos: los dos casos anteriores y `new BigDecimal(1.5f)`.

**17 🟠 🎤 ¿Generar en el build o guardar lo generado en git?** Compara las dos formas para un cliente OpenAPI: revisiones,
reproducibilidad, tiempo de build y versiones del generador.
- En `NOTAS.md`: la respuesta con tu recomendación.

**18 🟠 Clases desde un XSD.** Genera con xjc las clases del catálogo de la Tienda desde un XSD pequeño y lee un XML con ellas.
- Casos: ida y vuelta de un producto. En `NOTAS.md`: qué dependencias hacen falta desde que JAXB salió del JDK [11].

**19 🟠 Un cliente desde OpenAPI.** Genera con OpenAPI Generator el cliente de un contrato de dos operaciones y llámalo contra un
`HttpServer` del JDK.
- Casos: `GET` y `POST` funcionan; un cambio incompatible en el contrato rompe la compilación de tu código.

**20 🟠 Un mapper sin reflexión en el camino caliente.** Genera en runtime, con `RuntimeCompiler`, un mapper entre dos records y
compáralo con uno por reflexión.
- Casos: mismo resultado. En `NOTAS.md`: los tiempos y cuántas llamadas hacen falta para recuperar el costo de compilar.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Diseña un motor de reglas.** Los usuarios escriben descuentos como expresiones. Compara interpretar, compilar a Java con
`RuntimeCompiler` y emitir bytecode: velocidad, metaspace y, sobre todo, seguridad.
- En `NOTAS.md`: el diseño. Compilar texto de un usuario es ejecutar su código.

**22 🔴 La misma regla con ASM.** Genera `PriceRule` con ASM (lección `bytecode`) y compárala con la de ByteBuddy, instrucción por
instrucción, con `javap -c`.
- Casos: las dos dan lo mismo; el verificador acepta tu clase.

**23 🔴 `@Transactional` por subclase.** Reescribe el de `reflection` con ByteBuddy, para una clase sin interfaz.
- Casos: commit y rollback; la autoinvocación **sí** pasa por la transacción. En `NOTAS.md`: por qué, y qué hace Spring.

**24 🔴 Un generador que se prueba solo.** Con generación aleatoria y semilla fija, crea 500 `RecordSpec` válidos y comprueba que
los cuatro generadores compilan y dan records iguales.
- Casos: la semilla se imprime al fallar; compila por lotes para que la prueba tarde pocos segundos.

**25 🔴 Fuga de metaspace.** Genera clases sin parar con `BytecodeRules.fixed` en una JVM hija con `-XX:MaxMetaspaceSize=64m`, mira
cómo cae, y arréglalo.
- Casos: la versión original termina en `OutOfMemoryError: Metaspace` si guardas las instancias; la corregida, no.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ DTOs y mappers de la Tienda desde un esquema.**
- Requisitos: un esquema JSON propio y mínimo (tipos `string`, `integer`, `boolean`, listas, objetos anidados y campos
  obligatorios) para `Order`, `Customer` y `Product`. Dos generadores con la misma entrada: uno emite fuentes con JavaPoet
  (records y mappers a `Map<String, Object>`) y otro emite bytecode con la ClassFile API. Los nombres se validan antes de
  generar.
- La ClassFile API es final desde [24]: esa versión va en `26-java25/apis`, y la de JavaPoet en `core`. Comparten el esquema
  como archivo, no como código (cada sección es independiente).
- **Se verifica con:** pruebas que compilan en memoria (o definen) lo generado y hacen ida y vuelta de un pedido completo en
  las dos versiones con el mismo resultado; un esquema inválido da un error con la ruta del campo; y agregar un campo al
  esquema cambia las dos salidas sin tocar los generadores.

[↑ Volver al índice](#índice)
