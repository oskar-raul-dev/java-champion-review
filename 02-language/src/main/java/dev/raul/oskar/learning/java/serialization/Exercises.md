# Ejercicios: serialización nativa y sus riesgos

<!-- toc -->
## Índice

- [Ejercicios: serialización nativa y sus riesgos](#ejercicios-serialización-nativa-y-sus-riesgos)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `serialization` · **Guía:** [`docs/lessons/02-language/12-serialization.md`](../../../../../../../../../../docs/lessons/02-language/12-serialization.md) ·
> **Dónde se resuelven:** `serialization/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../serialization/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 02-language/pom.xml test -Dtest='**/serialization/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[9]`/`[16]`/`[17]` = versión de Java · `EJ-NN` = ítem de *Effective Java*.
> Esta lección no es de la ruta corta: no tiene 🎯. Los "ataques" de los ejercicios son de juguete y corren solo en tus
> pruebas: nada ejecuta comandos reales. Usa `Streams.forgeInt`/`forgeLong` para manipular flujos. Si un ejercicio
> necesita JSON, fija la versión de Jackson en `docs/Versions.md` al resolverlo.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué hace `serialVersionUID`?** Una clase sin `serialVersionUID` explícito: serialízala, agrégale un método y
muestra que ya no lee los datos viejos; luego con UID explícito.
- Casos: con UID calculado, `InvalidClassException` tras el cambio (compila dos versiones con `javac` en memoria o con
  `forgeLong`); con UID explícito, los datos viejos se leen. En un comentario: `serialver` desde la línea de comandos.

**02 🟢 `transient`.** Un carrito con un total calculado `transient`: después de deserializar, recalcúlalo en
`readObject`.
- Casos: el total queda en 0 sin `readObject`; con él, correcto.

**03 🟢 Lo no serializable.** Un pedido con un campo `Logger` o un `Thread` adentro: el error al serializar y dos
arreglos (`transient` o sacarlo del objeto).
- Casos: `NotSerializableException` con el nombre de la clase culpable; los dos arreglos funcionan.

**04 🟢 Herencia.** Una subclase serializable de una clase base no serializable: qué pasa con los campos de la base y por
qué la base necesita un constructor sin argumentos accesible.
- Casos: los campos de la base vuelven con lo que deje su constructor sin argumentos; sin ese constructor,
  `InvalidClassException` al leer.

**05 🟢 🎤 Singletons y `readResolve`.** Reproduce la pérdida del singleton al deserializar y arréglala de dos formas.
- Casos: `readResolve` y `enum`; en un comentario, EJ-3 y EJ-89.

**06 🟢 Records serializables.** Un `record` con validación en su constructor compacto: muestra que un flujo forjado no
puede saltarla, a diferencia de una clase.
- Casos: la clase acepta el flujo forjado; el record lo rechaza con `InvalidObjectException`.

**07 🟢 Filtro por propiedad.** Configura un filtro global con `-Djdk.serialFilter=...` en una JVM hija y muestra que
rechaza una clase no listada.
- Casos: la JVM hija imprime `REJECTED` en la excepción; sin la propiedad, deserializa.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Copias defensivas al leer.** Un `Period` con dos `Date` mutables (el ejemplo de EJ-88): un flujo forjado que
guarda referencias a sus fechas internas y las cambia después.
- Casos: sin copia defensiva en `readObject`, el atacante cambia el período después de leerlo; con copia, no.

**09 🟡 🎤 Constructor escondido.** Explica con tres ejemplos por qué la deserialización es "un constructor que se salta
tus reglas": validaciones, copias defensivas e invariantes entre campos.
- Casos: un flujo forjado por ejemplo que viola cada regla con la versión ingenua y la defensa de cada uno.

**10 🟡 *Serialization proxy*.** Implementa el patrón *serialization proxy* (EJ-90) para un `Money`: el objeto escribe un
proxy con `writeReplace` y el proxy reconstruye con `readResolve` usando el constructor público.
- Casos: ida y vuelta correcta; un flujo forjado del objeto real (sin proxy) se rechaza en `readObject`.

**11 🟡 `Externalizable`.** Escribe un `Order` `Externalizable` con `writeExternal`/`readExternal` y compara el tamaño del
flujo con la versión `Serializable`.
- Casos: los dos se leen igual; el externalizable es más chico; en un comentario, el constructor público sin argumentos
  que exige.

**12 🟡 Filtro con límites.** Un filtro que limita la profundidad del grafo, el número de referencias y el tamaño de los
arreglos, contra un flujo "bomba" (un `HashSet` anidado que tarda años en deserializar).
- Casos: el flujo bomba se rechaza rápido con `maxdepth`; uno normal pasa.

**13 🟡 🎤 ¿Por qué no `ObjectInputStream` en la red?** Un servidor de juguete que recibe objetos por socket y los
deserializa; muestra cómo un cliente le hace correr el `readObject` de `DangerousReadObject`.
- Casos: el servidor ejecuta el "comando" antes de saber qué recibió; con un filtro de lista blanca, no (lección
  `sockets`).

**14 🟡 Versionado compatible.** Agrega un campo a una clase con UID explícito y lee datos de la versión anterior; quita un
campo y lee datos de la nueva con la vieja.
- Casos: el campo nuevo queda en su valor por defecto; el campo quitado se ignora. En un comentario: qué cambios son
  compatibles según la especificación.

**15 🟡 Clonado profundo por serialización.** Copia profunda de un grafo de objetos serializándolo y deserializándolo, y
compara con un constructor de copia.
- Casos: la copia es independiente; mide el costo de las dos formas.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Filtro por contexto (JEP 415).** Un *filter factory* que aplica un filtro distinto según qué parte del código
deserializa (por ejemplo, un `ThreadLocal` o un `ScopedValue` que indica el contexto), en una JVM hija.
- Casos: el mismo flujo se acepta en un contexto y se rechaza en otro. En un comentario: por qué el factory solo se puede
  fijar una vez por JVM.

**17 🟠 🎤 Gadget chains en una frase.** Explica cómo una cadena de gadgets llega de `readObject` a `Runtime.exec` sin que tu
código tenga nada que ver (el caso commons-collections de 2015) y por qué tener la librería en el classpath alcanza.
- En `NOTAS.md`: la respuesta de entrevista con el diagrama de la cadena.

**18 🟠 Migrar a JSON.** El mismo `Order` serializado a JSON a mano (sin librerías), con versión de esquema, y el lector
que entiende la versión 1 y la 2.
- Firma: `static String toJson(Order o)` y `static Order fromJson(String json)`
- Casos: ida y vuelta; un JSON de la versión 1 se lee con valores por defecto para los campos nuevos; un JSON con una
  clave desconocida no rompe el lector.

**19 🟠 Tamaño y velocidad.** Compara serialización nativa, `Externalizable`, JSON a mano y un formato binario propio
(`DataOutputStream`) para un millón de pedidos: tamaño y tiempo de ida y vuelta.
- En `NOTAS.md`: la tabla con la máquina.

**20 🟠 Encontrar clases serializables peligrosas.** Recorre con reflexión las clases de un JAR y reporta las que son
`Serializable` y tienen `readObject`, `readResolve` o `finalize` con lógica.
- Firma: `static List<String> suspicious(Path jar)`
- Casos: `DangerousReadObject` aparece en la lista; `Order` no.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 "¿Qué harías con la serialización de Java?"** La respuesta de entrevista: por qué Brian Goetz la llama un error,
qué propone ("Towards Better Serialization"), y qué usarías hoy para cada caso (red, caché, archivos, mensajes).
- En `NOTAS.md`: la respuesta con un ejemplo de cada alternativa.

**22 🔴 Leer el formato a mano.** Un lector del formato de serialización de Java que, sin `ObjectInputStream`, muestra
las clases y los campos de un flujo (`TC_OBJECT`, `TC_CLASSDESC`, …).
- Firma: `static String dump(byte[] stream)`
- Casos: el flujo de un `Order` muestra la clase, el UID y los dos campos con sus valores.

**23 🔴 Protobuf.** El `Order` con Protobuf (fija la versión): definición `.proto`, generación de código y evolución de
esquema con campos opcionales.
- Casos: un mensaje de la versión 1 se lee con el código de la versión 2 y al revés.

**24 🔴 Deserialización en un framework.** Muestra cómo un framework de RPC o de caché (por ejemplo, una caché que guarda
objetos serializados) hereda el riesgo, y cómo cambiarlo por JSON con tipos explícitos.
- En `NOTAS.md`: el análisis y el cambio.

**25 🔴 Serialización y módulos.** Serializa un objeto de un módulo y deserialízalo desde otro que no lo exporta: qué
pasa con la reflexión que usa `ObjectInputStream`.
- En `NOTAS.md`: el error y cómo lo resuelven `opens` o un proxy de serialización (lección `modules`).

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Explotar y blindar.** Una cadena de gadgets de juguete que ejecuta código al deserializar, el filtro (JEP 290 y
JEP 415) que la bloquea y la migración del mismo `Order` a JSON con versionado de esquema.
- Firma: tres o más clases "de librería" serializables que se encadenan (por ejemplo, un `HashMap` cuya clave tiene un
  `hashCode` que llama a un transformador que llama a un "ejecutor"), un `Order` y un `OrderJson` con versiones.
- Requisitos: la cadena arranca desde un `readObject` del JDK (como el de `HashMap`) y termina en una acción visible
  pero inofensiva (escribir un archivo en un `@TempDir`); un filtro por lista blanca y un *filter factory* de JEP 415 la
  bloquean; el `Order` migra a JSON con un campo `schemaVersion` y un lector que entiende las versiones 1 y 2.
- **Se verifica con:** una prueba que demuestra la ejecución sin filtro (el archivo aparece), otra que demuestra el
  bloqueo con cada filtro (el archivo no aparece y la excepción dice `REJECTED`), y pruebas de ida y vuelta y de
  compatibilidad del JSON.

[↑ Volver al índice](#índice)
