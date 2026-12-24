# Ejercicios: APIs nuevas de 22 a 25

<!-- toc -->
## Índice

- [Ejercicios: APIs nuevas de 22 a 25](#ejercicios-apis-nuevas-de-22-a-25)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `apis25` · **Guía:** [`docs/lessons/26-java25/02-apis25.md`](../../../../../../../../../../../docs/lessons/26-java25/02-apis25.md) ·
> **Dónde se resuelven:** `apis25/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../apis25/practice/ExNN<Nombre>Test.java` · **Correr:**
> `JAVA_HOME=~/.sdkman/candidates/java/25.0.4-tem ./mvnw -f 26-java25/pom.xml -pl apis test -Dtest='**/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección (compartido con `language25`: aquí la parte 2) · `[24]`/`[25]` = versión de Java ·
> `[pv N]`/`[inc N]` = preview/incubadora. Esta lección no es de la ruta corta: no tiene 🎯. Todo corre con JDK 25 y
> `--enable-preview`. Los ejercicios de criptografía son para entender la API: no inventes protocolos para producción.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué es un Gatherer?** Explica con tres ejemplos qué resuelve `Stream.gather` que no resolvían `map`,
`filter` y `collect`: lotes, ventanas y estado entre elementos.
- Casos: los tres con los gatherers incluidos; en `NOTAS.md`, la respuesta de entrevista con el paralelo con
  `Collector`.

**02 🟢 Los gatherers incluidos.** Usa `windowFixed`, `windowSliding`, `fold`, `scan` y `mapConcurrent` sobre ventas
diarias de la Tienda.
- Casos: uno por gatherer, con listas vacías y de un solo elemento.

**03 🟢 `fold` frente a `reduce`.** Suma importes con `Gatherers.fold` y con `reduce`, y muestra qué cambia (el resultado es
un elemento del stream, que puede seguir).
- Casos: los dos dan lo mismo; `fold` permite seguir encadenando operaciones.

**04 🟢 Clase generada.** Genera con la ClassFile API una clase con un método que suma dos `long` y llámalo.
- Casos: la suma correcta; `javap` sobre los bytes generados (escríbelos a un archivo) muestra `ladd`.

**05 🟢 🎤 ¿Por qué una ClassFile API en el JDK?** Explica el problema de ASM con cada versión nueva del formato y qué
cambia con una API que viaja con el JDK.
- En `NOTAS.md`: la respuesta; una prueba que lee un `.class` de versión 69 (Java 25) con la API.

**06 🟢 Valor estable.** Reemplaza un singleton perezoso con *holder* por un `StableValue.supplier`.
- Casos: se calcula una vez con 100 hilos; el valor es el mismo para todos.

**07 🟢 HKDF.** Deriva tres claves distintas (cifrado, autenticación, tokens) de un mismo secreto con contextos distintos.
- Casos: el mismo contexto da la misma clave; contextos distintos, claves distintas.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Un gatherer propio con combinador.** Un gatherer `distinctBy(key)` que funcione en paralelo (con combinador) y su
versión secuencial.
- Casos: los mismos resultados en `parallel()`; con un millón de elementos, mide la diferencia.

**09 🟡 🎤 Portar el ⚡ de `functional`.** El ⚡ de `functional` se construye en 21 con un `Spliterator`; reescribe la misma
operación como `Gatherer`.
- Casos: las pruebas del ⚡ pasan con la versión nueva; en `NOTAS.md`, líneas antes y después.

**10 🟡 `mapConcurrent` con límite.** Consulta 100 precios a una pasarela simulada lenta con como mucho 10 a la vez, y
mide el tiempo y el máximo de llamadas simultáneas.
- Casos: nunca más de 10 en vuelo (cuéntalo); el orden de salida es el de entrada; un error en una llamada se propaga.

**11 🟡 Transformar una clase.** Con la ClassFile API, toma una clase compilada y agrega una línea de log al inicio de
cada método (instrumentación, como un agente de la lección `agents`).
- Casos: la clase transformada imprime el nombre de cada método llamado; el resto del comportamiento no cambia.

**12 🟡 Listar dependencias de una clase.** Con la ClassFile API, extrae todas las clases referenciadas desde el constant
pool de un `.class` (un mini `jdeps`).
- Casos: para una clase del curso, aparecen `java.util.List` y las clases del propio paquete.

**13 🟡 🎤 Post-cuántica en una frase.** Explica qué problema resuelven ML-KEM y ML-DSA y por qué se agregan ya ("guardar
ahora, descifrar después").
- En `NOTAS.md`: la respuesta; una prueba que mide el tamaño de las claves y firmas de ML-DSA frente a EC.

**14 🟡 Firmar pedidos.** Firma un pedido serializado con ML-DSA y verifica la firma; cambia un byte y muestra que falla.
- Casos: firma válida; un byte alterado invalida; una clave pública distinta invalida.

**15 🟡 PEM ida y vuelta.** Codifica una clave pública y una privada (cifrada con contraseña) en PEM y decodifícalas con
`PEMDecoder` [pv 25].
- Casos: ida y vuelta de las dos; una contraseña equivocada falla.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Gatherers que cortan.** Un `takeWhileInclusive` y un `limitByTotal(maxCents)` que dejan de pedir elementos en cuanto
pueden.
- Casos: sobre un stream infinito terminan; cuenta cuántos elementos se generaron (no más de los necesarios).

**17 🟠 🎤 ClassFile API frente a ASM.** El mismo generador (una clase con un método y un campo) con ASM (fija la versión)
y con la ClassFile API, y la comparación.
- En `NOTAS.md`: código lado a lado, qué se gana y qué se pierde (madurez, comunidad, compatibilidad).

**18 🟠 Valores estables y el JIT.** Mide un método que lee un valor `static final` calculado en un bloque `static`, uno con
`StableValue` y uno con un campo `volatile` perezoso.
- En `NOTAS.md`: los tiempos (JMH si lo tienes) y por qué el estable se pliega como constante.

**19 🟠 Vector API.** Suma dos arreglos de un millón de `float` con un bucle y con la Vector API [inc 25] (con
`--add-modules jdk.incubator.vector`), y mide.
- En `NOTAS.md`: los tiempos y por qué sigue en incubadora (espera a Valhalla).

**20 🟠 Intercambio de claves completo.** Dos partes que acuerdan una clave con ML-KEM, derivan claves de cifrado con HKDF y
cifran un mensaje con AES-GCM.
- Casos: el mensaje descifrado coincide; una alteración del texto cifrado falla al descifrar (GCM autentica).

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 "¿Qué API de 22 a 25 usarías mañana?"** Escribe la respuesta de entrevista eligiendo tres APIs finales con un caso
real cada una, y una preview que esperarías.
- En `NOTAS.md`: la respuesta con código.

**22 🔴 Un mini `javap` con la ClassFile API.** Imprime clase, campos, métodos e instrucciones de un `.class`, como
`javap -c -p`, usando la API.
- Casos: la salida contiene las mismas instrucciones que `javap -c` para tres métodos de `Constructs` (tutorial
  `decompile`).

**23 🔴 Gatherer de sesiones.** Agrupa eventos de un usuario en sesiones (una sesión termina tras 30 minutos sin eventos)
con un gatherer con estado.
- Casos: eventos ordenados por tiempo; sesiones que cruzan medianoche; un usuario con una sola sesión.

**24 🔴 Generar un record.** Con la ClassFile API, genera un record completo (componentes, accesores, `equals`/`hashCode`/
`toString` con `ObjectMethods`) a partir de una lista de nombres y tipos.
- Casos: el record generado se comporta como uno escrito a mano (pruébalo con reflexión: `isRecord`, componentes).

**25 🔴 Migrar de una librería criptográfica.** Toma código que usa Bouncy Castle para HKDF o PEM (descríbelo o escríbelo) y
migralo a las APIs del JDK 25.
- En `NOTAS.md`: qué se reemplaza, qué falta todavía y la versión mínima de JDK.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Reescribir tres lecciones del núcleo con lo nuevo de 22–25 (parte 2: las APIs).** Continúa el ⚡ de `language25`:
reescribe el ⚡ de `functional` con Gatherers, el generador de clases de la lección `bytecode` con la ClassFile API y
un singleton perezoso del curso con `StableValue`, y mide qué se gana.
- Firma: `practice/rewrite/` con las versiones nuevas junto a las originales
- Requisitos: las versiones nuevas pasan las mismas pruebas que las originales; cada reemplazo justificado en
  `NOTAS.md`; al menos una medición por reemplazo (líneas de código, y tiempo o asignación donde aplique).
- **Se verifica con:** las pruebas originales contra las versiones nuevas y una tabla en `NOTAS.md` con antes y
  después.

[↑ Volver al índice](#índice)
