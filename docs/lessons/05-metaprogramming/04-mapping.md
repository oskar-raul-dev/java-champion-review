# 04 · `mapping` — Lombok, MapStruct y librerías de mapeo

<!-- toc -->
## Índice

- [04 · `mapping` — Lombok, MapStruct y librerías de mapeo](#04--mapping--lombok-mapstruct-y-librerías-de-mapeo)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Lombok: qué genera y cómo](#1-lombok-qué-genera-y-cómo)
    - [2. Las trampas de Lombok](#2-las-trampas-de-lombok)
    - [3. `@Value` frente a `record`](#3-value-frente-a-record)
    - [4. MapStruct: un mapper generado al compilar](#4-mapstruct-un-mapper-generado-al-compilar)
    - [5. ModelMapper: adivinar en runtime](#5-modelmapper-adivinar-en-runtime)
    - [6. Jackson, el mapeo a mano y cómo elegir](#6-jackson-el-mapeo-a-mano-y-cómo-elegir)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `05-metaprogramming` · **Paquete:** `dev.raul.oskar.learning.java.mapping` (módulo `mapping`) · **Lección:** 35 de 79
**Enlaces:** [temario](../../Temario.md#05--mapping--lombok-mapstruct-y-librerías-de-mapeo) · [ejercicios](../../../05-metaprogramming/mapping/src/main/java/dev/raul/oskar/learning/java/mapping/Exercises.md) · [código](../../../05-metaprogramming/mapping/src/main/java/dev/raul/oskar/learning/java/mapping/) · [pruebas](../../../05-metaprogramming/mapping/src/test/java/dev/raul/oskar/learning/java/mapping/MappingTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué generan Lombok y MapStruct, cómo lo hacen y qué alternativa elegir. Lombok modifica el AST de javac. MapStruct
genera Java normal al compilar. ModelMapper adivina por nombres en runtime, y Jackson convierte entre formas. Con
las trampas de cada uno medidas en pruebas: `@Data` que pierde un elemento de un `HashSet`, una `IOException` que sale
sin `throws`, centavos copiados como pesos y un campo sin mapear que rompe la compilación.

[↑ Volver al índice](#índice)

## Teoría

### 1. Lombok: qué genera y cómo

Las anotaciones de Lombok generan código **dentro de la misma clase**: los métodos existen en el bytecode aunque no
estén en el fuente (`gettersSettersAndConstructorsAreGeneratedIntoTheClass`). Lombok no es un procesador de
anotaciones normal: un procesador solo puede crear archivos nuevos, y Lombok **modifica el AST de javac** con APIs
internas. Por eso cada JDK nuevo puede romperlo y pide una versión mínima de Lombok (lección `versions`), y por eso
existe `delombok` para ver el código real. Es `provided` en el `pom.xml`: solo hace falta al compilar.

- `ProductEntity`: `@Getter`, `@Setter`, constructores, `@ToString(exclude = "tags")` y
  `@EqualsAndHashCode(onlyExplicitlyIncluded = true)` solo por el id, como conviene en una entidad JPA
  (`equalsByIdOnlyIsWhatJpaEntitiesNeed`).
- `OrderValue`: `@Value`, `@Builder(toBuilder = true)` con `@Singular` y `@With`
  (`valueIsAnImmutableClassWithBuilderAndWithers`). `@Singular` no sabe singularizar "skus": hay que darle el nombre.
- `Sneaky`: `@SneakyThrows`, `@Cleanup` y `@Log`.

### 2. Las trampas de Lombok

- **`@Data` usa todos los campos** en `equals` y `hashCode`, y es mutable. Si un objeto está en un `HashSet` y cambias
  un campo, su hash cambia y `contains` ya no lo encuentra, aunque siga adentro
  (`dataUsesEveryFieldSoMutatingAKeyLosesIt`). En una entidad JPA es peor: el id pasa de `null` a un valor al
  persistir, y un `toString` con relaciones bidireccionales entra en un ciclo (ejercicio 11).
- **`@SneakyThrows`** lanza una excepción comprobada sin declararla: la firma no dice `throws IOException`, pero sale
  una `IOException` (`sneakyThrowsHidesACheckedException`). El compilador no se entera; la JVM no distingue
  comprobadas de no comprobadas. El truco con genéricos está en el ejercicio 14.
- `@Builder` con herencia necesita `@SuperBuilder`. Un campo inicializado sin `@Builder.Default` pierde su valor al
  usar el builder.

### 3. `@Value` frente a `record`

Un record [16] reemplaza a `@Value` en lo esencial: clase final, campos finales, `equals`, `hashCode` y `toString`.
Lo que **no** trae es builder, `with...` ni herencia (`aRecordReplacesValueButNotItsBuilder`). Es la pregunta 🎤 de la
lección. Para los builders hay alternativas sin Lombok: RecordBuilder, Immutables o un builder a mano.

### 4. MapStruct: un mapper generado al compilar

`ProductMapper` es una interfaz con `@Mapper`. Su procesador escribe `ProductMapperImpl` en
`target/generated-sources/annotations`: **Java normal**, con `new ProductDto(...)` y llamadas a getters, sin
reflexión (`theMapperIsAGeneratedClass`, `theGeneratedSourceIsPlainJava`).

- `@Mapping(target = "price", source = "priceCents", qualifiedByName = "centsToPesos")` cambia nombre y unidad con un
  método `@Named`.
- `@MappingTarget` **actualiza** un objeto existente (`mappingTargetUpdatesAnExistingObject`). Las colecciones se
  actualizan en su lugar (`clear` y `addAll` sobre el getter), así que una lista inmutable lanza
  `UnsupportedOperationException`.
- Con `unmappedTargetPolicy = ERROR`, un campo destino sin origen es un **error de compilación**:
  "Unmapped target property: "name"" (`anUnmappedTargetIsACompileError`). Ese error temprano es la razón principal
  para elegir MapStruct.
- Con Lombok, el orden de los procesadores importa: `lombok-mapstruct-binding` le avisa a MapStruct que espere a que
  Lombok genere los getters (ejercicio 19).

→ [Guía de referencia de MapStruct][mapstruct]

### 5. ModelMapper: adivinar en runtime

ModelMapper mapea por reflexión, emparejando nombres por *tokens*. Con la estrategia `STANDARD`, el destino `price`
se empareja con el origen `priceCents` (el token "price" coincide), y copia **centavos como si fueran pesos**, sin
error (`theStandardStrategyGuessesWrongInSilence`). Con `STRICT`, no lo empareja, y `validate()` lanza
`ValidationException` por la propiedad sin mapear (`theStrictStrategyAndValidateFailAtRuntime`), pero en runtime. Si
se usa ModelMapper, `validate()` tiene que estar en una prueba.

→ [ModelMapper: configuración][modelmapper]

### 6. Jackson, el mapeo a mano y cómo elegir

- **Jackson** `convertValue` mapea entre formas pasando por un árbol intermedio: `Map` → record y record → `Map`
  (`jacksonConvertsBetweenShapes`). Es útil y lento.
- **A mano**, con una fábrica estática (`ProductDto.from`), suele ser lo más claro cuando son pocos campos
  (`byHandIsOftenEnough`).
- **Otras**: Dozer (legado, XML), Orika (generaba bytecode; abandonado), Immutables, AutoValue y RecordBuilder.

| Criterio | A mano | MapStruct | ModelMapper | Jackson |
|---|---|---|---|---|
| Errores | Al compilar | **Al compilar** | En runtime | En runtime |
| Rendimiento | Máximo | Igual que a mano | Reflexión | Árbol intermedio |
| Depuración | Directa | Código generado legible | Difícil | Media |

En una arquitectura hexagonal, mapean los **adaptadores**: el dominio no conoce DTOs ni entidades (lección
`architecture`, ejercicio 13).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 05-metaprogramming/pom.xml -pl mapping exec:java -Dlesson=mapping       # entidad con Lombok y DTO con MapStruct
./mvnw -f 05-metaprogramming/pom.xml -pl mapping test -Dtest='MappingTest'         # las pruebas de la lección
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `ProductEntity.java`, `OrderValue.java`, `CustomerData.java` y `Sneaky.java`: Lombok.
2. `ProductDto.java` y `ProductMapper.java`; luego el `ProductMapperImpl.java` generado.
3. `MappingTest.java`: `Lombok`, `MapStruct` y `ModelMapperAndJackson`.
4. El `pom.xml` del módulo: los procesadores y su orden.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `ProductEntity.java` | Entidad con Lombok, segura para JPA | `@EqualsAndHashCode(onlyExplicitlyIncluded)` | `MappingTest.Lombok` |
| `OrderValue.java` | `@Value`, `@Builder`, `@Singular`, `@With` | `builder`, `withCustomer`, `toBuilder` | `valueIsAnImmutableClassWithBuilderAndWithers` |
| `CustomerData.java` | La trampa de `@Data` | — | `dataUsesEveryFieldSoMutatingAKeyLosesIt` |
| `Sneaky.java` | `@SneakyThrows`, `@Cleanup`, `@Log` | `firstLine` | `sneakyThrowsHidesACheckedException` |
| `ProductDto.java`, `ProductMapper.java` | DTO record, mapeo a mano y MapStruct | `from`, `toDto`, `update` | `MappingTest.MapStruct` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Lombok: características][lombok] (projectlombok.org).
- [Guía de referencia de MapStruct][mapstruct] (mapstruct.org).
- [ModelMapper: configuración][modelmapper] (modelmapper.org).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 14 pruebas (`MappingTest`); Lombok, MapStruct, ModelMapper y Jackson fijados en `mapping`; 25 ejercicios
  (6 🎤) y su ⚡ (mapper propio en tres sabores medido con JMH); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[lombok]: https://projectlombok.org/features/
[mapstruct]: https://mapstruct.org/documentation/stable/reference/html/
[modelmapper]: https://modelmapper.org/user-manual/configuration/
