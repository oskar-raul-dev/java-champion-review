# Ejercicios: el bytecode que genera javac

<!-- toc -->
## Índice

- [Ejercicios: el bytecode que genera javac](#ejercicios-el-bytecode-que-genera-javac)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `bytecode` · **Guía:** [`docs/lessons/04-jvm-internals/02-bytecode.md`](../../../../../../../../../../docs/lessons/04-jvm-internals/02-bytecode.md) ·
> **Dónde se resuelven:** `bytecode/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../bytecode/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 04-jvm-internals/pom.xml test -Dtest='**/bytecode/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[7]`/`[9]`/`[11]` = versión. Esta lección no es de la ruta corta: no tiene 🎯.
> ASM 9.11.1 ya está en `04-jvm-internals`; los helpers `BytecodeTest.javap`, `method` y `OneShot` sirven para mirar y
> cargar bytecode en las pruebas. El tutorial `03-decompile` usa `javap`, Vineflower y CFR desde la terminal.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué es el bytecode y por qué la JVM es una máquina de pila?** Explica con `add` cómo se apilan operandos y qué
significan `stack=2, locals=2`.
- En `NOTAS.md`: la respuesta de entrevista, con el bytecode de un método con tres operaciones.

**02 🟢 Descriptores.** Escribe los descriptores de cinco métodos (con arreglos, genéricos y `void`) y compruébalos con
`ClassFileReader`.
- Casos: `(I[Ljava/lang/String;)V` y compañía coinciden con los leídos.

**03 🟢 El `switch` compilado.** Mira el bytecode de un `switch` de enteros densos (`tableswitch`) y dispersos (`lookupswitch`).
- Casos: cada `switch` usa la instrucción esperada.

**04 🟢 `i++` frente a `++i`.** Compara el bytecode de `x = i++` y `x = ++i` (`iinc` y el orden de `iload`).
- Casos: el orden de las instrucciones difiere como se espera.

**05 🟢 🎤 ¿Para qué sirve `invokedynamic`?** Explica los dos usos que generó javac en `Samples` (concatenación y lambda) y qué
hace el método de arranque.
- Casos: `stringConcatenationAndLambdasUseInvokedynamic` ampliada con una referencia a método. En `NOTAS.md`: la respuesta.

**06 🟢 Las versiones del formato.** Compila la misma clase con `--release 8`, 11, 17 y 21 y lee el `major` de cada una.
- Casos: 52, 55, 61 y 65.

**07 🟢 Constantes en el pool.** Muestra qué constantes van al pool (`String`, `long`, `double`) y cuáles se cargan con
`bipush`/`sipush`/`iconst`.
- Casos: `5` usa `iconst_5`, `100` usa `bipush`, `100000` va al pool como `Integer`.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 try/catch/finally compilado.** Mira la tabla de excepciones y cómo javac **duplica** el bloque `finally` en cada salida.
- Casos: el código del `finally` aparece varias veces en el bytecode.

**09 🟡 🎤 ¿Cómo compila javac un record?** Mira `toString`, `equals` y `hashCode` de un record: `invokedynamic` con
`ObjectMethods.bootstrap`.
- Casos: el bytecode de los tres métodos. En `NOTAS.md`: por qué así y no con código generado.

**10 🟡 Un `switch` sobre strings.** Explica el bytecode de un `switch` de `String`: `hashCode`, `lookupswitch` y `equals`.
- Casos: los dos `switch` del bytecode; en un comentario, qué pasa con dos strings del mismo hash.

**11 🟡 Pattern matching compilado.** Mira el bytecode de un `switch` con patrones (lección `patterns`): `typeSwitch`
con `invokedynamic`.
- Casos: aparece `SwitchBootstraps.typeSwitch`.

**12 🟡 Generar una clase con un bucle.** Con ASM, genera `sum(int n)` con un bucle (etiquetas, saltos) y déjale a ASM calcular los
frames.
- Casos: `sum(100)` da 5050; sin `COMPUTE_FRAMES` y sin frames, el verificador la rechaza.

**13 🟡 🎤 ¿Qué es la `StackMapTable`?** Explica para qué la usa el verificador desde Java 7 y por qué un método sin ramas no la
tiene.
- Casos: `branchesNeedAStackMapTable` explicada. En `NOTAS.md`: la respuesta (verificación por tipos en un pase).

**14 🟡 Leer atributos.** Extiende `ClassFileReader` para leer el atributo `Code` (stack, locals y longitud) y `LineNumberTable`.
- Casos: los valores coinciden con los de `javap -v` para `add`.

**15 🟡 Un `ClassVisitor` que lista.** Un visitor de ASM que liste las llamadas a métodos de cada método (`visitMethodInsn`).
- Casos: `calls` llama a `add`, `toString`, `size`, `Object.<init>` y `length`.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Medir tiempos con ASM.** Un transformador que envuelva cada método en `System.nanoTime()` y registre su duración (con
`try/finally` en bytecode).
- Casos: los tiempos se registran aunque el método lance excepción.

**17 🟠 🎤 ¿Qué cambió con los nestmates?** Compila `Samples.Inner` con `--release 10` y con 11 y compara los métodos `access$`.
- Casos: con 10 aparece `access$000`; con 11, `NestHost`/`NestMembers`. En `NOTAS.md`: la respuesta.

**18 🟠 condy.** Genera con ASM una clase que use `ldc` de una constante dinámica (`ConstantDynamic`, [11]) resuelta por un
método de arranque.
- Casos: la constante se calcula una sola vez, en el primer `ldc`.

**19 🟠 Quitar código.** Un transformador que elimine las llamadas a `System.out.println` de una clase.
- Casos: la clase transformada no imprime nada y sigue funcionando.

**20 🟠 Un decompilador mínimo.** Traduce el bytecode de métodos simples (aritmética, variables y `return`) de vuelta a Java.
- Casos: `add` y un método con tres operaciones se reconstruyen.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Del `.java` al código nativo.** Explica el camino completo: javac, el `.class`, carga y verificación, intérprete y JIT
(lecciones `classloading` y `jit`).
- En `NOTAS.md`: la respuesta con un ejemplo de cada paso para `add`.

**22 🔴 Un verificador de tipos simple.** Simula la pila de tipos de un método sin ramas y detecta *stack underflow* como el
verificador.
- Casos: `Generated.broken()` se detecta; `calculator` pasa.

**23 🔴 Un ensamblador.** Un mini ensamblador de texto a bytecode con ASM (`iload 0`, `iload 1`, `iadd`, `ireturn`).
- Casos: un programa en texto se carga y corre.

**24 🔴 Un generador de proxies.** Genera con ASM una clase que implemente una interfaz delegando en un `InvocationHandler`, como
`java.lang.reflect.Proxy`.
- Casos: tu proxy pasa las pruebas de `Transactions` de la lección `reflection`.

**25 🔴 Bytecode y rendimiento.** Compara el bytecode y el rendimiento (JMH) de un bucle con `for` clásico, `for-each` sobre arreglo
y `IntStream`.
- En `NOTAS.md`: el bytecode de cada uno y por qué el JIT los deja casi iguales.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Ofuscador simple con ASM.** Renombra clases, métodos y campos privados y quita la información de depuración (y su versión con
la ClassFile API en `apis25`).
- Requisitos: un `ClassRemapper` (o un visitor propio) que renombre lo privado a `a`, `b`, `c`…, quite
  `LineNumberTable`, `LocalVariableTable` y `SourceFile`, y mantenga lo público intacto; un mapa de renombres para
  desofuscar stack traces.
- **Se verifica con:** las pruebas de una lección del curso corridas contra sus clases ofuscadas (siguen pasando),
  `javap` sin números de línea ni nombres privados originales, y un stack trace desofuscado con el mapa.

[↑ Volver al índice](#índice)
