# Ejercicios: Maven a fondo

<!-- toc -->
## Índice

- [Ejercicios: Maven a fondo](#ejercicios-maven-a-fondo)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `maven` · **Guía:** [`docs/lessons/18-maven/01-maven.md`](../../../../../../../../../../docs/lessons/18-maven/01-maven.md) ·
> **Dónde se resuelven:** `maven/practice/ExNN<Nombre>Test.java` en `src/test/java/.../maven/practice/` (la mayoría son
> pruebas que corren Maven con `MavenRunner` sobre proyectos armados con `FakeRepo` y `Poms`) · **Correr:**
> `./mvnw -f 18-maven/pom.xml test -Dtest='**/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Esta lección no es de la ruta corta: no tiene 🎯. `MavenRunner` usa el Maven
> 3.10.0 del wrapper con un repositorio local temporal y el `~/.m2` como mirror: un plugin que no esté en tu `~/.m2`
> hay que bajarlo una vez con `./mvnw` (o quitar el mirror para ese ejercicio). Maven 4 se prueba aparte, sin tocar
> el wrapper del repo.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 Dos librerías traen versiones distintas de Jackson: ¿cuál gana?** Reproduce el caso con `FakeRepo` y explica "nearest
wins", el orden de declaración y cómo tomar el control.
- Casos: las dos pruebas de `Mediation` más una con `dependencyManagement`. En `NOTAS.md`: la respuesta.

**02 🟢 Coordenadas y SNAPSHOT.** Publica `fake:s:1.0-SNAPSHOT` dos veces con contenido distinto y muestra cuándo se vuelve a bajar
(`-U`, `updatePolicy`).
- Casos: sin `-U` se usa la copia local; con `-U`, la nueva.

**03 🟢 `dependency:analyze`.** Un proyecto con una dependencia declarada y no usada y otra usada y no declarada (llega
transitiva).
- Casos: el reporte de `analyze` lista las dos en su sección correcta.

**04 🟢 Filtrado de recursos.** Un `application.properties` con `${project.version}` filtrado por `maven-resources-plugin`.
- Casos: en `target/classes`, el archivo tiene la versión real; uno binario no se filtra (`nonFilteredFileExtensions`).

**05 🟢 🎤 ¿`dependencyManagement` o `dependencies`?** Muestra que `dependencyManagement` no agrega dependencias, solo fija versiones,
y qué pasa en un hijo que la declara sin versión.
- Casos: un padre con `dependencyManagement` y un hijo con y sin la dependencia. En `NOTAS.md`: la respuesta.

**06 🟢 Surefire frente a Failsafe.** Un proyecto con `*Test` y `*IT`, y qué corre en `test`, en `verify` y con `-DskipITs`.
- Casos: el log de cada corrida lista las clases que se ejecutaron.

**07 🟢 El wrapper.** Genera un wrapper para un proyecto nuevo (`wrapper:wrapper`) con una versión fija y explica qué hay en
`.mvn/wrapper/`.
- En `NOTAS.md`: los archivos y qué hace `mvnw` la primera vez.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 `optional` y `provided`.** Muestra la diferencia entre una dependencia `optional` y una `provided` para quien te usa.
- Casos: el árbol de un consumidor no incluye ninguna de las dos; en un comentario, cuándo usar cada una.

**09 🟡 🎤 ¿Qué es un BOM y cómo se hace uno?** Publica un BOM con tres librerías y úsalo en dos proyectos, y compáralo con un
parent.
- Casos: `aBomIsADependencyManagementYouImport` con tres librerías. En `NOTAS.md`: la respuesta (BOM: versiones;
  parent: todo lo demás, y solo se tiene uno).

**10 🟡 Versiones *CI-friendly*.** Un multi-módulo con `${revision}` y `flatten-maven-plugin`, construido con `-Drevision=2.0`.
- Casos: los POMs instalados en el repositorio local tienen `2.0`, no `${revision}`.

**11 🟡 Toolchains.** Compila con `--release 17` y prueba en la JDK 17 real con `maven-toolchains-plugin` (lección `versions`).
- Casos: una prueba que imprime `Runtime.version()` muestra 17.

**12 🟡 Builds en paralelo.** Mide el agregador del curso con `-T 1C` y sin él, y encuentra qué módulos no se pueden paralelizar.
- En `NOTAS.md`: los tiempos y el grafo del reactor.

**13 🟡 🎤 Rangos de versiones.** Muestra un rango (`[1.0,2.0)`) que cambia de resolución cuando se publica una versión nueva, y por
qué rompe builds reproducibles.
- Casos: el mismo proyecto resuelve 1.0 y luego 1.5 sin cambiar el POM. En `NOTAS.md`: la respuesta.

**14 🟡 `settings.xml` y mirrors.** Configura un mirror, un perfil con un repositorio y credenciales cifradas (`--encrypt-password`).
- Casos: la resolución pasa por el mirror (se ve en el log); la contraseña no aparece en claro.

**15 🟡 `requireUpperBoundDeps`.** Un caso donde "nearest wins" elige una versión **menor** que la que pide una librería, y la
regla del enforcer que lo detecta.
- Casos: la regla falla nombrando la librería y la versión que pedía.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Publicar en un repositorio.** Configura `distributionManagement` hacia un repositorio en disco y publica con `deploy`, con
fuentes y Javadoc.
- Casos: en el repositorio quedan el JAR, el POM, `-sources.jar`, `-javadoc.jar` y los checksums.

**17 🟠 🎤 Diagnostica un `NoSuchMethodError`.** Arma un proyecto donde la mediación elige una versión vieja y una clase llama a un
método nuevo, y encuéntralo con `dependency:tree -Dverbose`.
- Casos: el error en runtime y el arreglo con `dependencyManagement`. En `NOTAS.md`: la respuesta paso a paso.

**18 🟠 Perfiles por JDK y SO.** Perfiles que se activan por JDK (`[21,)`) y por sistema operativo, y el olor de abusar de ellos.
- Casos: `help:active-profiles` con dos JDK distintas.

**19 🟠 Firmar con GPG.** Firma los artefactos con `maven-gpg-plugin` (una llave de prueba) y verifica las firmas.
- Casos: cada artefacto tiene su `.asc` y la verificación pasa.

**20 🟠 Maven 4.** Corre una sección del curso con Maven 4 (descargado aparte) y prueba `<subprojects>`, la inferencia del parent y
el POM de consumidor.
- En `NOTAS.md`: lo que cambió, lo que se rompió y lo que hace `mvnup`.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Diseña el build de un monorepo.** Parent frente a agregador, BOM interno, versiones, perfiles y CI, con este repo como
ejemplo (sin parent común a propósito).
- En `NOTAS.md`: la respuesta y por qué este curso eligió agregación sin herencia.

**22 🔴 Resolver sin Maven.** Usa Maven Resolver como librería para resolver el grafo de un POM de `FakeRepo` y compara con
`dependency:tree`.
- Casos: los dos grafos coinciden, incluido lo omitido por conflicto.

**23 🔴 Reproducibilidad completa.** Haz que una sección del curso dé JARs idénticos en dos máquinas (lección `jar`) y verifícalo con
`artifact:compare`.
- En `NOTAS.md`: lo que hubo que fijar.

**24 🔴 Un repositorio con Nexus.** Levanta Nexus (o Reposilite) en Docker, publica ahí y consume desde otro proyecto con
credenciales.
- Casos: publicar y consumir funcionan; un SNAPSHOT nuevo se resuelve con `-U`.

**25 🔴 El costo del build.** Perfila el build del agregador (`-Dmaven.build.cache` o un log con tiempos por mojo) y propone tres
mejoras medidas.
- En `NOTAS.md`: los tiempos antes y después.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ `champion-maven-plugin` y una core extension.** Un plugin que genera el índice de lecciones y ejercicios del README, más una
core extension que mide el tiempo de cada mojo.
- Requisitos: un mojo `index` que recorre las secciones, cuenta ejercicios de cada `Exercises.md` y escribe la tabla del
  README entre marcadores; una extensión (`AbstractMavenLifecycleParticipant` o `EventSpy`) que registra la duración de
  cada mojo y la imprime al final; los dos en `18-maven` (la lección `mavenadvanced` va por dentro).
- **Se verifica con:** pruebas con `maven-invoker-plugin` o con `MavenRunner` sobre un proyecto de ejemplo: el índice
  generado coincide con el esperado, y la extensión imprime una línea por mojo con su tiempo.

[↑ Volver al índice](#índice)
