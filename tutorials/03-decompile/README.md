# Tutorial: `javap`, decompiladores y lectura de bytecode

<!-- toc -->
## Índice

- [Tutorial: `javap`, decompiladores y lectura de bytecode](#tutorial-javap-decompiladores-y-lectura-de-bytecode)
  - [1. `javap` y sus opciones](#1-javap-y-sus-opciones)
  - [2. Leer bytecode en cinco minutos](#2-leer-bytecode-en-cinco-minutos)
  - [3. Qué genera javac](#3-qué-genera-javac)
  - [4. Decompiladores: Vineflower y CFR](#4-decompiladores-vineflower-y-cfr)
  - [5. Las clases del propio JDK](#5-las-clases-del-propio-jdk)
  - [6. Herramientas visuales, ofuscación y lo legal](#6-herramientas-visuales-ofuscación-y-lo-legal)
  - [Chuleta](#chuleta)
  - [Trampas](#trampas)
<!-- /toc -->

Cómo ver qué generó javac de verdad: `javap` para leer un `.class`, lo mínimo de bytecode para entenderlo, un catálogo
de construcciones del lenguaje con lo que compilan (boxing, concatenación, lambdas, `switch`, try-with-resources,
records, patrones) y dos decompiladores que reconstruyen el código fuente con distinta suerte.

> **Versión:** JDK **21** (`sdk env` en la raíz); salidas medidas con 21.0.12 y verificadas por [`check.sh`](check.sh).
> Decompiladores fijados en [`docs/Versions.md`](../../docs/Versions.md): **Vineflower 1.12.0** y **CFR 0.152**, como
> JAR de Maven Central (`check.sh` los baja a `~/.m2` con el wrapper si no están). La JVM por dentro (el formato del
> `.class`, ASM, el verificador) está en la lección `bytecode`.
> **Ejercicios:** [`Exercises.md`](Exercises.md), resueltos en `practice/` (código y un `NOTAS.md`).

```bash
sdk env install                                             # en la raíz del repo: JDK 21
./mvnw -q dependency:get -Dartifact=org.vineflower:vineflower:1.12.0
./mvnw -q dependency:get -Dartifact=org.benf:cfr:0.152
VF=~/.m2/repository/org/vineflower/vineflower/1.12.0/vineflower-1.12.0.jar
CFR=~/.m2/repository/org/benf/cfr/0.152/cfr-0.152.jar
cd tutorials/03-decompile/examples && javac -g -d out Constructs.java Size.java
```

[↑ Volver al índice](#índice)

## 1. `javap` y sus opciones

| Opción | Qué muestra |
|---|---|
| (ninguna) | Las firmas públicas, como un "javadoc" del `.class` |
| `-p` | También lo privado (incluidos los métodos sintéticos de las lambdas) |
| `-c` | Las instrucciones de cada método |
| `-s` | Los descriptores internos (`(Ljava/lang/String;I)Ljava/lang/String;`) |
| `-l` | La tabla de números de línea y la de variables locales (si se compiló con `-g`) |
| `-v` | Todo: constant pool, flags, atributos (`BootstrapMethods`, `NestHost`, `Signature`…) |

Funciona sobre un `.class`, una clase de un JAR (`javap -cp app.jar paquete.Clase`) o una del JDK
(`javap java.lang.Integer`). Con `-l` se ven los nombres de las variables gracias a `-g`:

```text
$ javap -l -p out/Constructs.class        # fragmento
  static java.lang.String concat(java.lang.String, int);
    LineNumberTable:
      line 24: 0
    LocalVariableTable:
      Start  Length  Slot  Name   Signature
          0       8     0   sku   Ljava/lang/String;
          0       8     1   qty   I
```

[↑ Volver al índice](#índice)

## 2. Leer bytecode en cinco minutos

La JVM es una **máquina de pila**: las instrucciones apilan valores, operan sobre la cima y desapilan. Las variables
locales están en *slots* numerados (en un método estático, el 0 es el primer parámetro; en uno de instancia, el 0 es
`this`). Las familias de instrucciones que más se ven:

| Familia | Ejemplos | Qué hace |
|---|---|---|
| Cargar y guardar | `iload_1`, `aload_0`, `istore_2`, `astore` | Variable local ↔ pila (`i` = int, `a` = referencia, `l` = long…) |
| Constantes | `iconst_1`, `bipush 42`, `ldc "texto"` | Apila una constante |
| Aritmética | `iadd`, `imul`, `lcmp` | Opera sobre la cima |
| Llamadas | `invokevirtual`, `invokestatic`, `invokeinterface`, `invokespecial`, `invokedynamic` | Llama a un método (o a un *call site* dinámico) |
| Objetos | `new`, `getfield`, `putstatic`, `checkcast`, `instanceof` | Crear, leer, escribir, convertir |
| Control | `ifeq`, `goto`, `tableswitch`, `lookupswitch` | Saltos |
| Retorno | `ireturn`, `areturn`, `return`, `athrow` | Salir del método |

Los comentarios de `javap -c` (`// Method java/lang/Integer.valueOf:(I)Ljava/lang/Integer;`) traducen el índice del
constant pool: casi siempre basta con leer esos comentarios.

[↑ Volver al índice](#índice)

## 3. Qué genera javac

`examples/Constructs.java` tiene un método por construcción. Lo que muestra `javap -c -p` en cada una:

| Construcción | Lo que se ve en el bytecode |
|---|---|
| **Autoboxing** (`boxing`) | `Integer.valueOf` al envolver e `intValue` al desenvolver (por eso `null` da NPE al desenvolver) |
| **Concatenación** (`concat`) | `invokedynamic … makeConcatWithConstants` (JEP 280, [9]); hasta 8 era un `StringBuilder` |
| **Lambda** (`lambdas`) | `invokedynamic … apply` con `LambdaMetafactory` y un método privado sintético `lambda$lambdas$0` con el cuerpo |
| **Referencia a método** (`String::length`) | Otro `invokedynamic`, sin método sintético |
| **`switch` sobre `String`** | `hashCode()` + `lookupswitch`, y `equals` para confirmar (por las colisiones de hash) |
| **`switch` sobre un enum de otro archivo** | `ordinal()` traducido por `Constructs$1.$SwitchMap$Size`, una clase sintética |
| **try-with-resources** | `close()` en el camino normal y en el de excepción, y `Throwable.addSuppressed` |
| **Record** (`Price`) | `toString`, `equals` y `hashCode` con `invokedynamic` a `ObjectMethods.bootstrap` |
| **Clase interna** (`Inner`) | Atributo `NestHost`: desde 11 (JEP 181) lee lo privado de la externa sin métodos `access$000` |
| **Patrones en `switch`** [21] | `invokedynamic … typeSwitch` (`SwitchBootstraps`) y un bucle que reintenta cuando una guarda falla |

```text
$ javap -c -p out/Constructs.class        # concat
  static java.lang.String concat(java.lang.String, int);
    Code:
       0: aload_0
       1: iload_1
       2: invokedynamic #33,  0   // InvokeDynamic #0:makeConcatWithConstants:(Ljava/lang/String;I)Ljava/lang/String;
       7: areturn
$ javap -c -p 'out/Constructs$1.class'    # la tabla del switch sobre el enum
class Constructs$1 {
  static final int[] $SwitchMap$Size;
```

¿Por qué `$SwitchMap$`? Si `Size` se recompila aparte y cambia el orden de sus constantes, un `switch` sobre
`ordinal()` fijo se rompería. La tabla se calcula al cargar la clase con el orden real. Cuando el enum está en el
mismo archivo que el `switch` (no puede cambiar por separado), javac 21 hace el `switch` directo sobre `ordinal()`,
sin tabla.

[↑ Volver al índice](#índice)

## 4. Decompiladores: Vineflower y CFR

Un decompilador reconstruye código fuente a partir del bytecode:

- **Vineflower** (fork vivo de Fernflower, el decompilador de IntelliJ): `java -jar $VF out vf` escribe un `.java` por
  clase.
- **CFR**: `java -jar $CFR out/Constructs.class` imprime en la salida.
- Procyon y JD-GUI son históricos.

Con construcciones nuevas se ve la diferencia. Vineflower 1.12 recupera el `switch` con patrones tal cual estaba:

```java
static String patterns(Object o) {
   return switch (o) {
      case Integer i when i > 0 -> "positivo";
      case Integer i -> "entero";
      case String s -> "texto " + s.length();
      default -> "otro";
   };
}
```

CFR 0.152, de 2021, es anterior a los patrones en `switch`, así que muestra **lo que generó javac**: la llamada a
`SwitchBootstraps.typeSwitch` dentro de un bucle que reintenta cuando falla la guarda:

```java
block5: while (true) {
    switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{Integer.class, Integer.class, String.class}, (Object)object3, n)) {
        case 0: {
            Integer i = (Integer)object3;
            if (i <= 0) {
                n = 1;
                continue block5;
            }
            ...
```

Las dos cosas sirven. Un decompilador al día devuelve código legible, y uno que no entiende la construcción enseña qué
hay debajo. Los decompiladores también fallan con código ofuscado y, a veces, con lambdas anidadas y genéricos
complejos.

→ [Vineflower][vineflower] · [CFR][cfr]

[↑ Volver al índice](#índice)

## 5. Las clases del propio JDK

- `javap java.lang.String` o `javap -c -p java.util.ArrayList` leen las clases del JDK directamente.
- `jimage list $JAVA_HOME/lib/modules` lista las más de 30,000 clases del archivo `modules`, el formato en que vienen
  desde 9. `jimage extract` las saca a disco.
- `$JAVA_HOME/lib/src.zip` trae el código fuente del JDK, el que muestra el IDE al navegar a una clase del JDK.

[↑ Volver al índice](#índice)

## 6. Herramientas visuales, ofuscación y lo legal

- **Visuales**: el *Bytecode Viewer* de IntelliJ (View → Show Bytecode), *Bytecode Viewer* (varios decompiladores
  lado a lado) y **Recaf** (editar bytecode).
- **Ofuscación** (ProGuard, R8 en Android): renombra clases y miembros, quita metadatos y reordena el control.
  Dificulta leer, pero **no es seguridad**: el bytecode sigue ahí y se puede ejecutar y analizar. Los secretos no van
  en el código del cliente.
- **Lo legal**: decompilar código ajeno puede estar prohibido por su licencia; en muchos países se permite para
  interoperabilidad o para depurar lo que uno usa. Para aprender, decompila tu propio código y el del JDK
  (GPL con excepción de classpath).

[↑ Volver al índice](#índice)

## Chuleta

```bash
javac -g -d out Archivo.java                 # -g: tabla de variables locales para -l y para los decompiladores
javap -c -p out/Clase.class                  # instrucciones, con privados
javap -v out/Clase.class                     # constant pool y atributos
javap -s -p out/Clase.class                  # descriptores
javap -c -p java.util.ArrayList              # una clase del JDK
javap -cp app.jar -c paquete.Clase           # una clase de un JAR
java -jar vineflower-1.12.0.jar out vf       # decompilar un directorio
java -jar cfr-0.152.jar out/Clase.class      # decompilar una clase
jimage list $JAVA_HOME/lib/modules | grep java/lang/String
```

[↑ Volver al índice](#índice)

## Trampas

- **Sin `-g`, no hay nombres de variables.** `javap -l` y los decompiladores muestran `var1`, `var2`. Maven compila con
  `-g` por defecto.
- **Leer el `.java` en lugar del `.class`.** Para saber qué hace de verdad una construcción, el `.class` manda.
- **Confiar ciegamente en un decompilador.** Puede producir código que no compila o que hace otra cosa; compáralo con
  `javap -c`.
- **Las clases `$1`, `$Inner`, `lambda$…`.** No son errores: son las clases y los métodos sintéticos que genera javac.
