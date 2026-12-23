# 02 · `bytecode` — El bytecode que genera javac

<!-- toc -->
## Índice

- [02 · `bytecode` — El bytecode que genera javac](#02--bytecode--el-bytecode-que-genera-javac)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. El formato `.class`](#1-el-formato-class)
    - [2. Una máquina de pila](#2-una-máquina-de-pila)
    - [3. Los cinco invoke](#3-los-cinco-invoke)
    - [4. `StackMapTable` y verificación](#4-stackmaptable-y-verificación)
    - [5. Nestmates](#5-nestmates)
    - [6. Generar y transformar con ASM](#6-generar-y-transformar-con-asm)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `04-jvm-internals` · **Paquete:** `dev.raul.oskar.learning.java.bytecode` · **Lección:** 28 de 79
**Enlaces:** [temario](../../Temario.md#04--bytecode--el-bytecode-que-genera-javac) · [ejercicios](../../../04-jvm-internals/src/main/java/dev/raul/oskar/learning/java/bytecode/Exercises.md) · [código](../../../04-jvm-internals/src/main/java/dev/raul/oskar/learning/java/bytecode/) · [pruebas](../../../04-jvm-internals/src/test/java/dev/raul/oskar/learning/java/bytecode/BytecodeTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué compila javac exactamente: el formato `.class` leído con un parser propio, la máquina de pila, los cinco
`invoke` (con `invokedynamic` para concatenar y para las lambdas), la `StackMapTable` que usa el verificador, los
nestmates que acabaron con los accesores sintéticos, y cómo generar y transformar clases con ASM. `javap` corre en el
mismo proceso para que las pruebas puedan leer su salida.

[↑ Volver al índice](#índice)

## Teoría

### 1. El formato `.class`

Un `.class` es: número mágico `0xCAFEBABE`, versión (`major` 65 = Java 21), el **constant pool** (cadenas, clases,
referencias a métodos y campos, *method handles*, entradas de `invokedynamic`), los *flags*, la clase y su
superclase, interfaces, campos y métodos con sus **descriptores** (`add(II)I`) y atributos (`Code`, `StackMapTable`,
`NestMembers`, `BootstrapMethods`, `InnerClasses`). `ClassFileReader` lo lee con `DataInputStream`
(`aHandWrittenReaderFollowsTheFormat`), y su constant pool coincide con el de `javap -v`
(`theConstantPoolMatchesJavap`). Los `long` y `double` ocupan dos lugares del pool: una rareza histórica del formato.

### 2. Una máquina de pila

La JVM no tiene registros: las instrucciones apilan y desapilan. `add(a, b)` es `iload_0`, `iload_1`, `iadd` e
`ireturn`, con `stack=2, locals=2`: la pila llega a tener dos valores y hay dos variables locales (los parámetros)
(`aStackMachine`). El prefijo de cada instrucción dice el tipo: `i` entero, `l` long, `a` referencia.

### 3. Los cinco invoke

| Instrucción | Para | En `Samples.calls` |
|---|---|---|
| `invokestatic` | Métodos estáticos | `add(1, 2)` |
| `invokevirtual` | Métodos de instancia de una clase (despacho dinámico) | `toString()` |
| `invokeinterface` | Métodos de una interfaz | `skus.size()` |
| `invokespecial` | Constructores, `super.` y privados (antes) | `new Object()` |
| `invokedynamic` [7] | El sitio de llamada lo decide un método de arranque, una vez | concatenar, lambdas |

(`theFourClassicInvokes`). Desde Java 9 (JEP 280), `sku + " × " + qty` no usa `StringBuilder`: es un
`invokedynamic` a `StringConcatFactory.makeConcatWithConstants`, y la JVM elige la estrategia. Una lambda es un
`invokedynamic` a `LambdaMetafactory`, con el cuerpo en un método privado sintético (`lambda$lazy$0`)
(`stringConcatenationAndLambdasUseInvokedynamic`). Las constantes dinámicas (*condy*, [11]) son el equivalente para
`ldc` (ejercicio 18).

### 4. `StackMapTable` y verificación

Antes de ejecutar, el **verificador** comprueba que el bytecode respete los tipos: que no se desapile de más ni se use
un entero como referencia. Desde Java 7 lo hace en un solo pase con la ayuda de la **`StackMapTable`**, que describe
los tipos de la pila y de las variables en cada destino de salto. Un método con una rama la tiene; uno sin ramas, no
(`branchesNeedAStackMapTable`). Un `iadd` con un solo entero en la pila se rechaza al cargar: `VerifyError: Operand
stack underflow` (`theVerifierRejectsBadBytecode`).

### 5. Nestmates

Antes de Java 11, una clase anidada que leía un campo privado de la externa obligaba a javac a generar métodos
sintéticos `access$000`, porque para la JVM eran dos clases distintas. Con los **nestmates** [11] (JEP 181), los
atributos `NestHost` y `NestMembers` dicen que forman un "nido" y la JVM les permite el acceso privado directo:
`Inner` hace `getfield Samples.stock` sin accesores (`nestmatesRemovedTheSyntheticAccessors`).

→ [JEP 181: nestmates][jep181] · [JEP 280: concatenación con indy][jep280]

### 6. Generar y transformar con ASM

ASM es la librería de bytecode que usan JaCoCo, ByteBuddy (y con él Mockito), Spring y los agentes:

- **Generar**: `Generated.calculator` escribe `tienda.Calculator.add` instrucción por instrucción con un
  `ClassWriter`. Con `COMPUTE_FRAMES`, ASM calcula la pila, las locales y los frames
  (`aClassWrittenInstructionByInstruction`).
- **Transformar**: `Generated.countCalls` pasa una clase existente por un `ClassVisitor` que inserta
  `Counter.hit(nombre)` al principio de cada método. La copia transformada se carga como clase oculta, y cuenta sus
  llamadas (`aTransformationInsertsCodeIntoExistingMethods`). Así trabajan un perfilador o una herramienta de
  cobertura (lección `coverage`).

En Java 24, la ClassFile API (JEP 484) es la API oficial del JDK para esto (lección `apis25`).

→ [Guía de usuario de ASM][asm] · [JVMS, cap. 4: el formato class][jvms4]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 04-jvm-internals/pom.xml exec:java -Dlesson=bytecode                 # el .class de Samples leído a mano
./mvnw -f 04-jvm-internals/pom.xml test -Dtest='BytecodeTest'                   # las pruebas
javap -c -v -p -cp 04-jvm-internals/target/classes dev.raul.oskar.learning.java.bytecode.Samples
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Samples.java` y su `javap -c -v -p`.
2. `ClassFileReader.java`.
3. `Generated.java` y `Counter.java`.
4. `BytecodeTest.java`: `TheClassFile`, `WhatJavacEmits` y `Asm`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `ClassFileReader.java` | El formato `.class` a mano | `read`, `ClassInfo` | `BytecodeTest.TheClassFile` |
| `Samples.java` | Construcciones de Java para mirar en `javap` | `add`, `calls`, `label`, `lazy`, `kind`, `Inner` | `BytecodeTest.WhatJavacEmits` |
| `Generated.java`, `Counter.java` | Generar, romper y transformar con ASM | `calculator`, `broken`, `countCalls`, `hit` | `BytecodeTest.Asm` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [JVMS, capítulo 4][jvms4] y [capítulo 6 (instrucciones)][jvms6] (docs.oracle.com, Java SE 21).
- [JEP 181][jep181] y [JEP 280][jep280] (openjdk.org).
- [Guía de usuario de ASM][asm] (asm.ow2.io).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 10 pruebas (`BytecodeTest`); ASM 9.11.1 fijado; 25 ejercicios (6 🎤) y su ⚡ (ofuscador con ASM); 0
  resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[jvms4]: https://docs.oracle.com/javase/specs/jvms/se21/html/jvms-4.html
[jvms6]: https://docs.oracle.com/javase/specs/jvms/se21/html/jvms-6.html
[jep181]: https://openjdk.org/jeps/181
[jep280]: https://openjdk.org/jeps/280
[asm]: https://asm.ow2.io/asm4-guide.pdf
