# Ejercicios: definir y leer anotaciones

<!-- toc -->
## Índice

- [Ejercicios: definir y leer anotaciones](#ejercicios-definir-y-leer-anotaciones)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `annotations` · **Guía:** [`docs/lessons/05-metaprogramming/02-annotations.md`](../../../../../../../../../../../docs/lessons/05-metaprogramming/02-annotations.md) ·
> **Dónde se resuelven:** `core/src/main/java/.../annotations/practice/ExNN<Nombre>.java` y su prueba en
> `core/src/test/java/.../annotations/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 05-metaprogramming/pom.xml -pl core test -Dtest='**/annotations/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[5]`/`[8]` = versión. Esta lección no es de la ruta corta: no tiene 🎯. El ⚡
> es el mismo de `reflection` (el mini contenedor de DI), aquí con el foco en las anotaciones que lo configuran. Los
> procesadores en tiempo de compilación están en `annotationprocessing`.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué es la retención de una anotación?** Explica `SOURCE`, `CLASS` y `RUNTIME` con un ejemplo real de cada una
(`@Override`, anotaciones de herramientas de bytecode, `@Test`).
- Casos: `onlyRuntimeRetentionIsVisibleByReflection` ampliada con `@Override` y `@FunctionalInterface`. En `NOTAS.md`:
  la respuesta.

**02 🟢 Una anotación con todos los tipos de elementos.** Elementos `String`, primitivos, `Class<?>`, enum, otra anotación y
arreglos de cada uno, con valores por defecto.
- Casos: cada valor se lee bien; en un comentario, qué tipos no se permiten (por ejemplo, `Object` o `List`) y por qué.

**03 🟢 `value` como atajo.** Una anotación con un elemento `value` y otros con valor por defecto, usada con y sin el nombre.
- Casos: `@Tag("x")` y `@Tag(value = "x", priority = 2)` se leen igual en lo común.

**04 🟢 Igualdad de anotaciones.** Comprueba cuándo dos instancias de anotación son `equals` y qué devuelve su `hashCode`.
- Casos: la misma anotación en dos campos con los mismos valores es `equals`; con valores distintos, no. En un
  comentario: el contrato de `Annotation.equals`.

**05 🟢 🎤 ¿Cómo encuentra JUnit tus pruebas?** Explica cómo el motor de Jupiter descubre `@Test`, `@BeforeEach` y las
anotaciones compuestas como `QuickTest`.
- Casos: una anotación compuesta propia con `@ParameterizedTest` y `@ValueSource` funciona como prueba. En `NOTAS.md`:
  la respuesta.

**06 🟢 `@Inherited` y sus límites.** Muestra los tres casos donde `@Inherited` no aplica: interfaces, métodos sobrescritos y
anotaciones sin `@Inherited`.
- Casos: una prueba por caso.

**07 🟢 Anotaciones en parámetros.** Lee las anotaciones de los parámetros de un método (`getParameterAnnotations`) y sus nombres
(con `-parameters`).
- Casos: un método `place(@NotBlank String sku, @Range(min = 1) int qty)` da sus dos restricciones por nombre.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Validador completo.** Extiende `Validation` con `@Email`, `@Size(min, max)` para textos y colecciones, y validación
anidada con `@Valid`.
- Casos: un pedido con una línea inválida reporta `lines[0].quantity: ...`.

**09 🟡 🎤 ¿Cómo funciona una anotación como `@Service`?** Implementa la búsqueda de meta-anotaciones a cualquier profundidad
(`@Service` → `@Component`), evitando los ciclos de `@Retention` y `@Target`.
- Firma: `static boolean isAnnotated(Class<?> type, Class<? extends Annotation> meta)`
- Casos: tres niveles de composición; `@Documented` no causa un bucle infinito. En `NOTAS.md`: la respuesta sobre
  estereotipos de Spring.

**10 🟡 Alias de atributos.** Una anotación compuesta que pasa un valor a su meta-anotación (como `@AliasFor` de Spring),
resuelto por tu código.
- Casos: `@Endpoint("/pedidos")` se lee como `@Route(path = "/pedidos")`.

**11 🟡 Un mini router.** Métodos anotados con `@Get("/ruta")` y `@Post("/ruta")` en un controlador, despachados por un
enrutador que lee las anotaciones.
- Firma: `static Object dispatch(Object controller, String method, String path)`
- Casos: GET y POST a rutas distintas; una ruta inexistente da 404 (un valor claro).

**12 🟡 Anotaciones de tipo en la práctica.** Lee `@NonEmpty` en `Map<@NonEmpty String, List<@NonEmpty String>>` a cualquier
profundidad.
- Casos: los dos usos del `String` anotados se encuentran; el `List` sin anotar, no.

**13 🟡 🎤 Anotaciones y records.** Explica a dónde se propaga una anotación puesta en un componente de record según su `@Target`
(campo, accesor, parámetro del constructor, componente).
- Casos: una anotación por combinación de destinos. En `NOTAS.md`: la tabla.

**14 🟡 Configuración por anotaciones.** Lee `@Config(key = "tienda.iva", defaultValue = "0.16")` en los campos de una clase y
los llena desde un `Properties`.
- Casos: un valor presente y otro por defecto; un tipo numérico se convierte.

**15 🟡 Paquetes anotados.** Una anotación en `package-info.java` que todas las clases del paquete heredan por tu código (como
`@NullMarked`).
- Casos: una clase del paquete se considera marcada; una de otro paquete, no.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Anotaciones en runtime a mano.** Crea una instancia de una anotación sin anotar nada (con un `Proxy` que respete su
contrato de `equals`, `hashCode`, `toString` y `annotationType`).
- Casos: tu instancia es `equals` a la que lee la reflexión con los mismos valores.

**17 🟠 🎤 ¿Por qué Lombok no es un procesador de anotaciones normal?** Compara lo que puede hacer un procesador (generar
archivos nuevos) con lo que hace Lombok (modificar el AST).
- En `NOTAS.md`: la respuesta; enlaza con `annotationprocessing`.

**18 🟠 Rendimiento de leer anotaciones.** Mide `getAnnotation` en frío y en caliente y diseña una caché por clase.
- En `NOTAS.md`: la medición y por qué los frameworks cachean los metadatos.

**19 🟠 Anotaciones de JPA leídas a mano.** Con `@Entity`, `@Table`, `@Id` y `@Column` propias, genera el `CREATE TABLE` de una
clase.
- Firma: `static String ddl(Class<?> entity)`
- Casos: tipos Java → SQL, longitud y nulabilidad desde `@Column`, clave primaria desde `@Id`.

**20 🟠 Anotaciones sobre lambdas.** Muestra qué pasa con las anotaciones de los parámetros de una lambda y de un método
referenciado.
- En `NOTAS.md`: lo que se conserva y lo que no; por qué.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Diseña la configuración de un framework.** Compara configurar con anotaciones, con XML y con código (DSL), con un mismo
ejemplo de las tres.
- En `NOTAS.md`: la respuesta con ventajas y desventajas (descubrimiento, tipado, separación, escaneo en el arranque).

**22 🔴 Leer anotaciones `CLASS` del bytecode.** Lee una anotación con retención `CLASS` directamente del `.class` (con la
Class-File API de 25 en `26-java25`, o con ASM).
- Casos: `@ClassOnly` de `Supplier` se encuentra en el bytecode aunque la reflexión no la vea.

**23 🔴 Anotaciones repetibles a mano.** Escribe sin `@Repeatable` lo que hace el compilador (el contenedor) y muestra por qué
`getAnnotationsByType` es necesario.
- Casos: tu versión manual se lee igual que la del compilador.

**24 🔴 Un mini Bean Validation con grupos.** Agrega grupos de validación (`groups = Crear.class`) y validación en cascada con
detección de ciclos.
- Casos: un objeto se valida distinto según el grupo; un ciclo no cuelga el validador.

**25 🔴 Escaneo del classpath por anotación.** Encuentra todas las clases anotadas con `@Service` en el classpath sin cargar cada
clase (leyendo el bytecode).
- Casos: el escaneo encuentra tres servicios de prueba sin inicializar sus clases (comprueba que su bloque `static`
  no corrió).

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Mini contenedor de DI.** Scopes, detección de ciclos y proxies, configurado con anotaciones.
- Firma: anotaciones `@Component`, `@Service` (compuesta), `@Inject`, `@Scope(PROTOTYPE)`, `@Qualifier("nombre")` y
  `@PostConstruct`; `final class Container { static Container scan(String pkg); <T> T get(Class<T> type); }`.
- Requisitos: los componentes se descubren por la meta-anotación `@Component` (también a través de `@Service`); el
  scope sale de `@Scope`; `@Qualifier` desempata dos implementaciones; `@PostConstruct` se llama después de inyectar;
  ciclos y proxies como en el ⚡ de `reflection`.
- **Se verifica con:** pruebas sobre un paquete de componentes de prueba: descubrimiento, scopes, calificadores, el
  orden de `@PostConstruct`, un ciclo con su camino en el mensaje y el proxy transaccional.

[↑ Volver al índice](#índice)
