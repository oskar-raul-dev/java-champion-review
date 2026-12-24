# 🐉 Jefe final: un intérprete de bytecode

> **Dónde se resuelve:** aquí mismo, en `ClassFile.parse` e `Interpreter`, con las clases que quieras agregar · **Contrato:** las 58
> pruebas `Milestone1Test` … `Milestone9Test`, en `04-jvm-internals/src/test/java/.../interpreter/` · **Antes conviene:**
> [`bytecode`](../../../../../../../../../../docs/lessons/04-jvm-internals/02-bytecode.md),
> [`classloading`](../../../../../../../../../../docs/lessons/04-jvm-internals/01-classloading.md) y el tutorial
> [`03-decompile`](../../../../../../../../../../tutorials/03-decompile/README.md)
>
> No hay solución en el repo. El contrato sí está comprobado: una implementación de unas 250 líneas muy apretadas pasó las 58 pruebas,
> y las 8 reinas tardaron 140 ms y 1.1 millones de instrucciones. Con código legible, cuenta con el triple de líneas.

Vas a escribir una JVM pequeña dentro de la JVM: lee un `.class` y ejecuta sus métodos instrucción por instrucción, con su pila, sus objetos
y sus excepciones. Al terminar no te queda ninguna duda sobre qué hace `invokevirtual`.

## Las reglas

- **Invitadas y anfitrión.** Las clases del paquete `guest` (en las pruebas) se interpretan. Las del JDK se usan por reflexión: no hace falta
  interpretar `String` ni `HashMap`.
- **Sin atajos:** nada de `Class.forName` sobre una clase invitada, ni ASM, ni la ClassFile API de 25. `ClassFileReader`, de la lección `bytecode`, es
  un buen punto de partida.
- **El oráculo es la JVM de verdad.** Casi todas las pruebas corren el método en las dos y comparan.
- **Fuera de alcance:** hilos y `synchronized`, reflexión sobre clases invitadas, records, enums y clases invitadas que extiendan una del JDK, y el
  `switch` con patrones. Si aparece algo así, falla con un mensaje claro.

## Cómo se corre

```bash
./mvnw -f 04-jvm-internals/pom.xml test -Pboss -Dtest=Milestone1Test    # un hito
./mvnw -f 04-jvm-internals/pom.xml test -Pboss                          # el contrato completo
javap -c -p -v -cp 04-jvm-internals/target/test-classes dev.raul.oskar.learning.java.interpreter.guest.Flow
```

Las pruebas llevan `@Tag("boss")` y `verify` no las corre: así el build sigue en verde. En el IDE basta darles play. Cuando un hito pase, quita la
etiqueta de su clase y `verify` lo cuidará por ti.

## Los hitos

Cada uno deja algo que funciona. Haz `javap -c` de la clase invitada antes de empezar: enseña qué instrucciones te faltan. Conviene que una
instrucción desconocida lance un error con su número y su nombre.

| # | Hito | Clase invitada | Instrucciones nuevas | Pruebas |
|---|---|---|---|---|
| 1 🟡 | Leer el `.class` | Todas | — | 6 |
| 2 🟡 | Pila y variables | `Arithmetic` | Constantes, `load`/`store`, aritmética, conversiones, `iinc`, `dup2`, `return` | 5 |
| 3 🟡 | Saltos | `Flow` | `if…`, `goto`, `lcmp`, `dcmpl`/`dcmpg`, `tableswitch`, `lookupswitch` | 13 |
| 4 🟠 | Llamadas | `Calls` | `invokestatic`, `getstatic`, `putstatic`, `ldc2_w` | 5 |
| 5 🟠 | Objetos | `Shapes` | `new`, `dup`, `getfield`, `putfield`, `invokespecial`, `invokevirtual`, `invokeinterface`, `instanceof`, `checkcast` | 4 |
| 6 🟠 | Arreglos y anfitrión | `Host` | `newarray`, `anewarray`, `multianewarray`, `…aload`, `…astore`, `arraylength` | 4 |
| 7 🔴 | Excepciones | `Failures` | `athrow` y la tabla de excepciones | 13 |
| 8 🔴 | `invokedynamic` | `Lambdas` | `invokedynamic` | 5 |
| 9 🔴 | Programas completos | `Finale` | Las que falten | 3 |

### Hito 1 · Leer el `.class`

`ClassFile.parse` devuelve la clase con los índices ya resueltos.

- `long` y `double` ocupan dos lugares del constant pool.
- Salta los atributos que no conoces: cada uno trae su longitud.
- Algo que no empieza por `0xCAFEBABE` da `IllegalArgumentException`.

### Hito 2 · Pila y variables

`run` crea un *frame* (variables locales, pila y posición) y entra en el bucle: leer, ejecutar, avanzar.

- `boolean`, `byte`, `short` y `char` son `int` dentro del frame. Se convierten **solo** al entrar y al salir, según el descriptor.
- `long` y `double` ocupan dos variables locales. En la pila puedes darles un lugar o dos, pero `dup2` y `pop2` dependen de lo que elijas.

### Hito 3 · Saltos

- Los saltos son relativos al inicio de la instrucción, no a donde ya va tu contador.
- `tableswitch` y `lookupswitch` se rellenan hasta un múltiplo de 4, contado desde el inicio del método.
- `dcmpl` y `dcmpg` solo se distinguen con `NaN`.
- Aquí entra el presupuesto: `BudgetExceededException`.

### Hito 4 · Llamadas

- `<clinit>` corre una vez, antes del primer uso, y las clases padre van primero. Las constantes `static final` de tipo primitivo y `String` pueden venir en el
  atributo `ConstantValue` y no en `<clinit>`: las clases invitadas no lo necesitan, pero las tuyas sí.
- Pasado `maxDepth`, el programa recibe un `StackOverflowError`. Si tu `run` es recursivo, el límite tiene que saltar antes que el de la JVM.

### Hito 5 · Objetos

- `invokevirtual` busca desde la clase **del objeto**; `invokespecial`, desde la que dice la instrucción. Confundirlos hace que `super.area()` no
  termine nunca.
- Busca primero en las clases padre y después en los métodos `default` de las interfaces.
- Los campos sin asignar valen el cero de su tipo.

### Hito 6 · Arreglos y anfitrión

- Usa el descriptor para elegir la sobrecarga: `append(char)` y `append(int)` reciben los dos un `int` de tu pila.
- `new` de una clase del JDK deja una referencia **sin inicializar**, y ya duplicada por `dup`; el objeto existe hasta `<init>`.
- `Class.getMethod` sobre una interfaz no encuentra los métodos de `Object`: `list.toString()` falla si no lo tienes en cuenta.
- `baload` y `bastore` sirven para `byte[]` y para `boolean[]`.

### Hito 7 · Excepciones

- Se recorre la tabla en orden y gana el primer manejador que cubra la instrucción **que falló** y cuyo tipo encaje. La pila se vacía y queda solo la
  excepción.
- Las lanza `athrow`, pero también tu intérprete (dividir entre cero, `null`, un índice malo) y el anfitrión, envueltas en
  `InvocationTargetException`.
- Un error **tuyo** no debe parecer una excepción del programa invitado: sepáralos desde el principio, o depurar será un suplicio.
- El presupuesto agotado no lo atrapa ni un `catch (Throwable)` invitado.

### Hito 8 · `invokedynamic`

Bastan los dos *bootstraps* de todos los días, hechos por ti:

- `StringConcatFactory`: una receta donde `\u0001` es un argumento y `\u0002` una constante.
- `LambdaMetafactory`: guarda el método y lo capturado. Si la interfaz es del JDK, dale un `Proxy`; si es invitada, un objeto tuyo que sepa responder a
  `invokeinterface`.
- El anfitrión llama ahora a tu intérprete. `failing` lanza una excepción que sale de tu código, cruza un `stream` del JDK y vuelve a tu código.

### Hito 9 · Programas completos

Ocho reinas, un informe de ventas con `TreeMap` y `stream`, y un intérprete corriendo dentro del tuyo.

## Más allá

Sin pruebas y sin orden:

- **Depurador:** pausa en una línea (`LineNumberTable`), enseña variables con su nombre (`LocalVariableTable`) y avanza paso a paso.
- **Heap propio:** guarda los objetos invitados en un arreglo y escribe un *mark and sweep* cuyas raíces son tus frames.
- **Más rápido:** resuelve cada referencia una sola vez y agrega *inline caches* en `invokevirtual`. Mide con JMH antes y después.
- **JIT de juguete:** cuenta las llamadas y, a partir de mil, traduce el método con ASM.
- **Interprétate:** haz que tu intérprete ejecute tu intérprete sumando 2 y 3. ¿Cuántas instrucciones cuesta?
- 🎤 **Cuéntalo en cinco minutos:** qué hace la JVM entre `java Main` y la primera línea de salida.

## Fuentes

- [JVMS 21, capítulo 4](https://docs.oracle.com/javase/specs/jvms/se21/html/jvms-4.html): el formato del `.class`.
- [JVMS 21, capítulo 6](https://docs.oracle.com/javase/specs/jvms/se21/html/jvms-6.html): cada instrucción, con su efecto en la pila.
- [Crafting Interpreters](https://craftinginterpreters.com/a-bytecode-virtual-machine.html) (Robert Nystrom): una máquina de pila desde cero, gratis en línea.
