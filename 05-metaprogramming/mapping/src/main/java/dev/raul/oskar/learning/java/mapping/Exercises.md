# Ejercicios: Lombok, MapStruct y librerías de mapeo

<!-- toc -->
## Índice

- [Ejercicios: Lombok, MapStruct y librerías de mapeo](#ejercicios-lombok-mapstruct-y-librerías-de-mapeo)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `mapping` · **Guía:** [`docs/lessons/05-metaprogramming/04-mapping.md`](../../../../../../../../../../../docs/lessons/05-metaprogramming/04-mapping.md) ·
> **Dónde se resuelven:** `mapping/src/main/java/.../mapping/practice/ExNN<Nombre>.java` y su prueba en
> `mapping/src/test/java/.../mapping/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 05-metaprogramming/pom.xml -pl mapping test -Dtest='**/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[16]` = versión. Esta lección no es de la ruta corta: no tiene 🎯. Ya están en
> el módulo `mapping`: Lombok 1.18.48, MapStruct 1.6.3 (con `lombok-mapstruct-binding`), ModelMapper 3.2.8 y Jackson
> 3.3.1. Las pruebas compilan con `<proc>none</proc>`: los ejercicios que usen Lombok o MapStruct van en
> `src/main/java/.../practice/`. Immutables, AutoValue o Hibernate Validator se fijan en `docs/Versions.md` al usarlos.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 `@Value` frente a `record`.** Qué reemplaza un record [16] de Lombok y qué no (builder, `@With`, herencia, campos no
finales, `toString` personalizado).
- Casos: el mismo valor con `@Value` y con record; una prueba por diferencia. En `NOTAS.md`: la respuesta.

**02 🟢 `delombok`.** Corre `delombok` sobre `ProductEntity` y `OrderValue` (plugin de Maven o el jar de Lombok) y lee el código
real.
- En `NOTAS.md`: cuántas líneas genera cada anotación y qué hace el `@Singular` por dentro.

**03 🟢 `lombok.config`.** Configura `lombok.accessors.fluent`, `lombok.addLombokGeneratedAnnotation` y `lombok.log.fieldName`
para el paquete de `practice/`.
- Casos: los getters fluidos (`sku()`) en una clase con `@Getter`; el `@Generated` aparece en el bytecode.

**04 🟢 `@Builder` con valores por defecto.** Un builder con `@Builder.Default` y la trampa de inicializar un campo sin él.
- Casos: sin `@Builder.Default`, el valor inicial se pierde al usar el builder; con él, se conserva.

**05 🟢 🎤 ¿Cómo funciona Lombok por dentro?** Explica por qué no es un procesador de anotaciones normal (modifica el AST de
javac con APIs internas) y qué consecuencias tiene al subir de JDK.
- En `NOTAS.md`: la respuesta, con el ejemplo de `--add-opens` y versiones mínimas por JDK (lección `versions`).

**06 🟢 Mapeo a mano.** Escribe el mapeo de `ProductEntity` a `ProductDto` y de regreso con fábricas estáticas, y compáralo en
líneas con el mapper de MapStruct.
- Casos: los dos mapeos dan lo mismo que `ProductMapper`.

**07 🟢 `@RequiredArgsConstructor` para inyección.** Un servicio con dependencias `final` y `@RequiredArgsConstructor`, como se
usa en Spring.
- Casos: el constructor generado recibe solo los campos `final`; uno no final queda fuera.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 MapStruct anidado.** Un `OrderEntity` con cliente y líneas mapeado a un `OrderDto` con `customerName` (aplanado) y líneas
como records.
- Casos: el aplanado con `@Mapping(source = "customer.name", target = "customerName")`; las líneas mapeadas con su
  propio método.

**09 🟡 🎤 ¿MapStruct o ModelMapper?** Compara los dos con el mismo mapeo: errores (compilación frente a runtime), rendimiento,
depuración y JPMS.
- Casos: un campo renombrado rompe la compilación con MapStruct y pasa en silencio con ModelMapper. En `NOTAS.md`: la
  respuesta.

**10 🟡 `@AfterMapping` y `@Context`.** Un mapper que calcula un total después de mapear y recibe la moneda por `@Context`.
- Casos: el total coincide con la suma de líneas; la moneda llega sin ser parte del origen.

**11 🟡 `@Data` en una entidad JPA.** Reproduce los dos problemas de `@Data` en entidades: `hashCode` que cambia al persistir (id
nulo → asignado) y `toString` con ciclo en una relación bidireccional.
- Casos: un `HashSet` pierde la entidad al asignarle id; `toString` lanza `StackOverflowError` con el ciclo.

**12 🟡 `@SuperBuilder`.** Un builder para una jerarquía (`Product` → `Physical`, `Digital`) con `@SuperBuilder`, y por qué
`@Builder` no sirve.
- Casos: `Physical.builder().sku("x").weightGrams(500).build()` con los campos de la superclase.

**13 🟡 🎤 ¿Dónde mapear en una arquitectura hexagonal?** Ubica los mapeos entidad ↔ dominio ↔ DTO en el ejemplo de
`architecture` y justifica cada uno.
- En `NOTAS.md`: el diagrama y la respuesta (los adaptadores mapean, el dominio no conoce DTOs).

**14 🟡 El *sneaky throw* con genéricos.** Implementa a mano lo que hace `@SneakyThrows` con el truco del genérico
(`<E extends Throwable> void sneaky(Throwable t) throws E`).
- Casos: una `IOException` sale de un método sin `throws`; en un comentario, por qué compila.

**15 🟡 Validación de DTOs.** Agrega Hibernate Validator (fija la versión) y valida records de entrada con `@NotBlank`, `@Positive`
y `@Valid` anidado.
- Casos: un DTO inválido da las violaciones por campo; uno válido, ninguna.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Immutables o AutoValue.** El mismo valor inmutable con Immutables (o AutoValue), Lombok `@Value` y un record, y el código
que genera cada uno.
- En `NOTAS.md`: la comparación (archivos generados frente a AST modificado, builders, `with`).

**17 🟠 🎤 ¿Por qué los errores de ModelMapper aparecen en producción?** Reproduce tres errores silenciosos de la estrategia
`STANDARD` y cómo los detecta `validate()` en una prueba.
- Casos: los tres casos y la prueba que los atrapa en el build. En `NOTAS.md`: la respuesta.

**18 🟠 Jackson como mapper.** Usa `convertValue` para mapear entidad → DTO con `@JsonProperty` y un `MixIn`, sin tocar la
entidad.
- Casos: el `MixIn` renombra y oculta campos; en un comentario, el costo (pasa por un árbol intermedio).

**19 🟠 Procesadores en orden.** Quita `lombok-mapstruct-binding` y muestra qué falla (MapStruct no ve los getters de Lombok).
- En `NOTAS.md`: el error y la explicación de las rondas de procesamiento.

**20 🟠 Mapeo de colecciones y nulos.** Configura `nullValuePropertyMappingStrategy`, `nullValueCheckStrategy` y el mapeo de
`Map` y `Optional` en MapStruct.
- Casos: un `update` con campos nulos no pisa los valores existentes; un `Map` se mapea clave por clave.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Lombok en un equipo.** Prepara la postura de un equipo sobre Lombok: qué anotaciones permitir, cuáles prohibir y cómo
migrar a records.
- En `NOTAS.md`: la política y la respuesta de entrevista ("¿usarías Lombok en 2026?").

**22 🔴 Migrar de Lombok a records.** Migra cinco clases `@Value` y `@Data` del ejercicio a records (o clases a mano) con
OpenRewrite o a mano, conservando las pruebas.
- Casos: las mismas pruebas pasan antes y después.

**23 🔴 Un mapper con `MethodHandle`.** Un mapeador genérico por nombre de propiedad hecho con `MethodHandles` cacheados (lección
`reflection`), con conversión de tipos simple.
- Firma: `static <S, T> Function<S, T> mapper(Class<S> source, Class<T> target)`
- Casos: entidad → record; un tipo incompatible falla al crear el mapper, no al mapear.

**24 🔴 Orika y el bytecode.** Explica cómo generaba bytecode Orika con Javassist y por qué se abandonó (JDK nuevos, JPMS).
- En `NOTAS.md`: la respuesta; un mapeo equivalente con ByteBuddy si quieres ir más lejos (lección `agents`).

**25 🔴 Rendimiento de mapeo.** Mide con JMH el mapeo a mano, MapStruct, ModelMapper y Jackson `convertValue` con 1 y 1,000
elementos.
- En `NOTAS.md`: la tabla y la conclusión.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Mapper propio en tres sabores.** Reflexión, `MethodHandle` y generado al compilar, medidos con JMH contra MapStruct y
ModelMapper.
- Requisitos: el mismo contrato (`Mapper<S, T>`) implementado por reflexión, con `MethodHandle` cacheados y generado
  por un procesador de anotaciones propio (lección `annotationprocessing`), mapeando por nombre con conversiones
  básicas; un benchmark JMH (fija la versión) con los tres, MapStruct, ModelMapper y el mapeo a mano.
- **Se verifica con:** las mismas pruebas de contrato contra los tres sabores (incluido un campo faltante: error al
  compilar en el generado, al crear en los otros), y un `NOTAS.md` con la tabla de JMH y la explicación de las
  diferencias.

[↑ Volver al índice](#índice)
