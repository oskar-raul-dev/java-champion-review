# Ejercicios: plugins, extensiones y el núcleo de Maven

<!-- toc -->
## Índice

- [Ejercicios: plugins, extensiones y el núcleo de Maven](#ejercicios-plugins-extensiones-y-el-núcleo-de-maven)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `mavenadvanced` · **Guía:** [`docs/lessons/18-maven/02-mavenadvanced.md`](../../../../../../../../../../docs/lessons/18-maven/02-mavenadvanced.md) ·
> **Dónde se resuelven:** los mojos y extensiones nuevos, como módulos nuevos de `18-maven/extensions/` (o goals nuevos
> en `stamp-maven-plugin`); sus pruebas, en `18-maven/src/test/java/.../mavenadvanced/practice/` con `MavenRunner` y
> `Consumer` · **Correr:** `./mvnw -f 18-maven/pom.xml test -Dtest='**/mavenadvanced/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Esta lección no es de la ruta corta: no tiene 🎯. La API de Maven va siempre
> `provided` y en la versión del Maven que corre (3.10.0). `maven-invoker-plugin`, `maven-plugin-testing-harness`,
> `maven-archetype-plugin`, la Build Cache Extension y CycloneDX se fijan en `docs/Versions.md` al usarlos.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Plugin, mojo, goal o fase?** Explica los cuatro con `stamp-maven-plugin` y cómo se liga un goal a una fase (por defecto
y en el POM).
- En `NOTAS.md`: la respuesta; el consumidor ligando `stamp` a `process-sources` en lugar de su fase por defecto.

**02 🟢 Un parámetro más.** Agrega a `StampMojo` un parámetro `className` con valor por defecto `BuildInfo` y la propiedad
`stamp.class`.
- Casos: sin configurar, sale `BuildInfo`; con `-Dstamp.class=Version`, `Version.java`.

**03 🟢 El goal `help`.** Genera el goal `help` del plugin con `maven-plugin-plugin` (`helpmojo`) y córrelo en el consumidor.
- Casos: `stamp:help -Ddetail` lista el goal `stamp` con sus parámetros.

**04 🟢 Recursos generados.** Un goal que genere un `build.properties` en `target/generated-resources` y lo agregue con
`project.addResource`.
- Casos: el archivo termina dentro del JAR del consumidor.

**05 🟢 🎤 ¿`MojoFailureException` o `MojoExecutionException`?** Provoca las dos desde `StampMojo` y compara lo que muestra Maven.
- Casos: `aBadParameterIsAFailureNotAnError` más un caso de error de E/S. En `NOTAS.md`: la respuesta (falla de
  configuración del usuario frente a problema inesperado).

**06 🟢 `skip`.** Un parámetro `stamp.skip` que salte el goal, como hacen casi todos los plugins.
- Casos: con `-Dstamp.skip`, el log dice que se saltó y no se genera nada.

**07 🟢 Leer el descriptor.** Lista los goals, fases y parámetros de un plugin real del `~/.m2` (el compiler) leyendo su
`plugin.xml`.
- Casos: el compiler tiene `compile` y `testCompile` con sus fases por defecto.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Dependencias del proyecto.** Un goal que liste las dependencias resueltas del consumidor con su scope y falle si hay más
de N.
- Casos: el conteo coincide con `dependency:list`; con `maxDependencies=0`, falla.

**09 🟡 🎤 ¿Cómo se aíslan los plugins?** Muestra que dos plugins pueden usar versiones distintas de la misma librería (cada uno
en su *realm* de ClassWorlds).
- Casos: dos plugins de prueba con Commons Lang 3 en dos versiones imprimen su versión en el mismo build. En
  `NOTAS.md`: la respuesta.

**10 🟡 Probar con `maven-invoker-plugin`.** Pruebas de integración del plugin con proyectos de ejemplo en `src/it`, y un
`verify.groovy` (o `.bsh`).
- Casos: un proyecto que pasa y otro que falla a propósito, los dos comprobados.

**11 🟡 `EventSpy`.** Una extensión con un `EventSpy` que cuente los artefactos que resuelve la sesión.
- Casos: el consumidor imprime al final cuántos artefactos se resolvieron.

**12 🟡 Un packaging propio.** Una *build extension* (`<extensions>true</extensions>`) con un packaging `tienda` que ligue goals
propios a las fases.
- Casos: un proyecto con `<packaging>tienda</packaging>` corre tus goals en `package`.

**13 🟡 🎤 Sisu y la inyección en Maven.** Explica Plexus frente a Sisu/JSR-330 y por qué `GuardParticipant` necesita
`META-INF/sisu/javax.inject.Named`.
- Casos: sin el índice, la extensión no se carga (anota el comportamiento). En `NOTAS.md`: la respuesta.

**14 🟡 Un arquetipo.** Crea un arquetipo desde el consumidor (`archetype:create-from-project`) y genera un proyecto nuevo con él.
- Casos: el proyecto generado compila y usa el plugin.

**15 🟡 Mojos concurrentes.** Marca `StampMojo` como no `threadSafe` y corre un reactor con `-T 4`: lee el aviso y explica qué
significa.
- En `NOTAS.md`: el aviso y qué hace que un mojo sea seguro en paralelo.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Maven Build Cache Extension.** Configura la caché de builds en el consumidor y mide la segunda corrida.
- Casos: la segunda corrida sin cambios salta los mojos cacheados (se ve en el log).

**17 🟠 🎤 ¿Qué pasa cuando corres `mvn package`?** Recorre el núcleo: lectura de modelos, `afterProjectsRead`, cálculo del plan,
resolución, ejecución de mojos y `afterSessionEnd`, con tu extensión imprimiendo cada paso.
- En `NOTAS.md`: la respuesta con la salida de tu extensión.

**18 🟠 SBOM con CycloneDX.** Genera el SBOM del consumidor y busca en él la versión de cada dependencia.
- Casos: el JSON del SBOM lista las dependencias con sus `purl`.

**19 🟠 La API de plugins de Maven 4.** Reescribe `StampMojo` con la API nueva (`org.apache.maven.api`) y córrelo con Maven 4.
- En `NOTAS.md`: lo que cambió (inmutabilidad, `Session`, `Project`).

**20 🟠 mvnd.** Compara el build del agregador con `mvn` y con mvnd (Maven Daemon), en frío y en caliente.
- En `NOTAS.md`: los tiempos y por qué el daemon ayuda.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Diseña un plugin para tu empresa.** Qué haría (convenciones, verificación, generación), cómo se versiona, cómo se prueba
y cómo se publica, con `stamp-maven-plugin` como base.
- En `NOTAS.md`: la respuesta.

**22 🔴 Un transporte del Resolver.** Un transporte propio (o un *wagon*) para un protocolo de prueba (`tienda://`) que sirva
artefactos desde un mapa en memoria.
- Casos: el consumidor resuelve una dependencia por `tienda://`.

**23 🔴 Verificación de firmas.** Una extensión que verifique la firma PGP de cada artefacto resuelto y falle si falta.
- Casos: con un artefacto sin firma, el build falla antes de compilar.

**24 🔴 Un ciclo de vida completo.** Un ciclo de vida propio (`docs`) con fases y goals, declarado en una extensión.
- Casos: `mvn docs` corre tus fases en orden.

**25 🔴 Polyglot.** Un `ModelReader` que lea el POM desde un formato propio (por ejemplo YAML) con una core extension.
- Casos: un proyecto con `pom.yaml` y sin `pom.xml` compila.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ `champion-maven-plugin` y una core extension.** Un plugin que genera el índice de lecciones y ejercicios del README, más una
core extension que mide el tiempo de cada mojo (es el mismo ⚡ de `maven`, aquí con el foco en cómo funcionan por
dentro).
- Requisitos: un módulo nuevo en `18-maven/extensions` con el mojo `index` (lee `docs/Temario.md` y los
  `Exercises.md`, escribe la tabla del README entre marcadores y falla si el README no está al día con
  `-Dchampion.check`); otro con una extensión (`ExecutionListener` o `EventSpy`) que registre el tiempo de cada mojo y
  los cinco más lentos al final.
- **Se verifica con:** pruebas con `MavenRunner` sobre un repositorio de ejemplo (índice generado igual al esperado; el
  modo `check` falla si alguien cambia un `Exercises.md`), y la extensión sobre el agregador del curso, con su tabla
  de tiempos en `NOTAS.md`.

[↑ Volver al índice](#índice)
