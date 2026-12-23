# 02 · `annotations` — Definir y leer anotaciones

<!-- toc -->
## Índice

- [02 · `annotations` — Definir y leer anotaciones](#02--annotations--definir-y-leer-anotaciones)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Declarar: elementos y valores por defecto](#1-declarar-elementos-y-valores-por-defecto)
    - [2. Retención: SOURCE, CLASS y RUNTIME](#2-retención-source-class-y-runtime)
    - [3. Destino, herencia y repetición](#3-destino-herencia-y-repetición)
    - [4. Anotaciones de tipo y records](#4-anotaciones-de-tipo-y-records)
    - [5. Cómo las usan los frameworks](#5-cómo-las-usan-los-frameworks)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `05-metaprogramming` · **Paquete:** `dev.raul.oskar.learning.java.annotations` (módulo `core`) · **Lección:** 33 de 79
**Enlaces:** [temario](../../Temario.md#05--annotations--definir-y-leer-anotaciones) · [ejercicios](../../../05-metaprogramming/core/src/main/java/dev/raul/oskar/learning/java/annotations/Exercises.md) · [código](../../../05-metaprogramming/core/src/main/java/dev/raul/oskar/learning/java/annotations/) · [pruebas](../../../05-metaprogramming/core/src/test/java/dev/raul/oskar/learning/java/annotations/AnnotationsTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo se definen las anotaciones (elementos, valores por defecto y meta-anotaciones), qué retención llega a dónde, cómo
funcionan `@Inherited`, `@Repeatable` [8] y las anotaciones de tipo [8], y cómo las leen los frameworks: un validador
al estilo Jakarta Validation, estereotipos compuestos como los de Spring y anotaciones compuestas de JUnit.

[↑ Volver al índice](#índice)

## Teoría

### 1. Declarar: elementos y valores por defecto

Una anotación es una interfaz especial (`@interface`). Sus **elementos** son métodos sin parámetros que pueden tener
un `default`. Los tipos permitidos son primitivos, `String`, `Class`, enums, otras anotaciones y arreglos de esos
tipos. En runtime, la JVM implementa la interfaz con un **proxy**: `name.getClass()` es una clase proxy, y
`annotationType()` da la interfaz (`elementsDefaultsAndAnnotationInstances`). Un único elemento llamado `value`
permite escribir `@Audited("compras")`.

### 2. Retención: SOURCE, CLASS y RUNTIME

| Retención | Dónde existe | Ejemplo |
|---|---|---|
| `SOURCE` | Solo en el fuente: la usan el compilador y los procesadores | `@Override`, `@SuppressWarnings` |
| `CLASS` (por defecto) | En el `.class`, como `RuntimeInvisibleAnnotations`; la reflexión no la ve | Herramientas de bytecode |
| `RUNTIME` | En el `.class`, como `RuntimeVisibleAnnotations`; la reflexión la ve | `@Test`, `@Entity`, `@Autowired` |

`onlyRuntimeRetentionIsVisibleByReflection` lo comprueba leyendo los bytes del `.class`: `@ClassOnly` está en el
bytecode pero `getAnnotation` devuelve `null`, y de `@SourceOnly` no queda ni el nombre. Olvidar `@Retention(RUNTIME)`
es el error más común al definir una anotación para un framework: por defecto es `CLASS`.

### 3. Destino, herencia y repetición

- **`@Target`** limita dónde se puede poner una anotación. Ponerla en otro lugar es un **error de compilación**
  ("not applicable to this kind of declaration", `aWrongTargetIsACompileError`).
- **`@Inherited`** hace que la subclase "vea" la anotación de la superclase con `getAnnotation`, pero no con
  `getDeclaredAnnotation`. Solo vale para **clases**: no se hereda de interfaces ni en métodos
  (`inheritedWorksForSubclassesButNotForInterfaces`).
- **`@Repeatable`** [8]: con dos `@Role`, el compilador las guarda en el contenedor `@Roles`, y
  `getAnnotation(Role.class)` devuelve **`null`**. Hay que usar `getAnnotationsByType`, que mira dentro del contenedor
  (`repeatedAnnotationsLiveInTheirContainer`).
- `@Documented` hace que la anotación aparezca en el Javadoc.

### 4. Anotaciones de tipo y records

- **Anotaciones de tipo** [8] (`@Target(TYPE_USE)`) anotan un **uso** de un tipo, no una declaración:
  `List<@NonEmpty String>`. No están en `getAnnotations` del campo, sino en su `AnnotatedType`
  (`typeAnnotationsAreReadFromAnnotatedTypes`). Las usan los checkers de nulidad (JSpecify, lección `codequality`).
- **Records**: una anotación en un componente se copia a los elementos que permita su `@Target`: el componente, el
  campo, el accesor y el parámetro del constructor canónico. `@Column` (FIELD y RECORD_COMPONENT) queda en el
  componente y en el campo, no en el accesor (`recordComponentAnnotationsPropagateByTarget`).

### 5. Cómo las usan los frameworks

- **Validación**: `Validation.validate` lee `@NotBlank` y `@Range` de los componentes de un record y arma los mensajes
  (`aValidatorReadsTheConstraints`). La anotación solo **declara**; el framework **hace**. Así trabajan Jakarta
  Validation, JPA y Jackson.
- **Meta-anotaciones**: `@Service` lleva `@Component` encima. Una clase con `@Service` no tiene `@Component` directo,
  pero sí a través de la anotación (`metaAnnotationsComposeLikeSpringStereotypes`). Así funcionan los estereotipos de
  Spring (ejercicio 9 a cualquier profundidad).
- **JUnit**: `QuickTest` junta `@Test` y `@Tag("rapida")`, y Jupiter la reconoce como prueba con su etiqueta
  (`aComposedAnnotationRunsAsATestWithItsTag`).

→ [Tutorial de anotaciones][tutorial] · [JLS §9.6][jls]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 05-metaprogramming/pom.xml -pl core exec:java -Dlesson=annotations      # el validador
./mvnw -f 05-metaprogramming/pom.xml -pl core test -Dtest='AnnotationsTest'        # las pruebas de la lección
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Markers.java`: una anotación por concepto.
2. `Validation.java` y `Main.java`.
3. `AnnotationsTest.java`, por grupos.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Markers.java` | Retenciones, `@Inherited`, `@Repeatable`, `TYPE_USE` y meta-anotaciones | `SourceOnly`, `ClassOnly`, `Column`, `Audited`, `Role`, `NonEmpty`, `Component`, `Service` | `AnnotationsTest` |
| `Validation.java` | Un validador que lee restricciones | `validate`, `NotBlank`, `Range` | `aValidatorReadsTheConstraints` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Tutorial de anotaciones de Oracle][tutorial] (docs.oracle.com).
- [JLS §9.6: interfaces de anotación][jls] (docs.oracle.com, Java SE 21).
- [Jakarta Validation][validation] (jakarta.ee).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 10 pruebas (`AnnotationsTest`); 25 ejercicios (6 🎤) y su ⚡ (el mini contenedor de DI configurado con
  anotaciones); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[tutorial]: https://docs.oracle.com/javase/tutorial/java/annotations/
[jls]: https://docs.oracle.com/javase/specs/jls/se21/html/jls-9.html#jls-9.6
[validation]: https://jakarta.ee/specifications/bean-validation/3.1/
