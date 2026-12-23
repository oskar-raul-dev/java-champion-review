# Ejercicios: integración continua con Jenkins en un contenedor

<!-- toc -->
## Índice

- [Ejercicios: integración continua con Jenkins en un contenedor](#ejercicios-integración-continua-con-jenkins-en-un-contenedor)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `jenkins` · **Guía:** [`docs/lessons/24-ci/01-jenkins.md`](../docs/lessons/24-ci/01-jenkins.md) ·
> **Dónde se resuelven:** en `24-ci/`: cambios al `Jenkinsfile`, a `jenkins/casc.yaml` y `jenkins/plugins.txt`, o
> archivos nuevos (`practice/Jenkinsfile.exNN`, una *shared library* en `24-ci/library/`), con una comprobación nueva
> por ejercicio en una copia de `check.sh` · **Correr:** `24-ci/check.sh` (Docker)
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Esta lección no es de la ruta corta: no tiene 🎯. El job `champion` clona lo que
> hay **commiteado** en `main`: commitea (o usa una rama y cambia `branch` en `casc.yaml`) antes de correr. Los plugins
> nuevos se agregan fijados a `plugins.txt` y a `docs/Versions.md`.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Pipeline declarativo o scripted?** Reescribe el `Jenkinsfile` en estilo scripted (`node { stage(...) }`) y compara.
- Casos: los dos dan el mismo resultado en el job. En `NOTAS.md`: la respuesta (estructura validable, `post`, `when` y
  `matrix` frente a Groovy libre).

**02 🟢 `when`.** Una etapa que solo corra cuando `SECTIONS` es `all`, y otra solo en la rama `main`.
- Casos: con `SECTIONS=01-unit-testing`, el log dice que la etapa se saltó.

**03 🟢 `post` completo.** Agrega `post` con `success`, `failure`, `unstable`, `changed` y `cleanup`, y provoca cada caso.
- Casos: una prueba que falla deja el build `UNSTABLE` (no `FAILURE`) por `junit`; el log muestra qué bloque corrió.

**04 🟢 Parámetros.** Agrega un `choice` (`perfil`: rápido, completo) y un `booleanParam` (`saltarPruebas`), también en el Job DSL
de `casc.yaml`.
- Casos: los tres parámetros aparecen en la API del job y cambian el comando de Maven.

**05 🟢 🎤 ¿Cómo corres el build en varias versiones de Java a la vez?** Explica `matrix` con un eje `JDK` y cómo se consigue cada
JDK (herramientas de Jenkins, agentes Docker, imágenes por versión).
- En `NOTAS.md`: la respuesta; el `matrix` de la lección con un eje nuevo.

**06 🟢 JCasC: un usuario y un mensaje más.** Agrega un usuario de solo lectura y cambia el mensaje del sistema en `casc.yaml`.
- Casos: el usuario nuevo puede leer pero no lanzar builds (403 al intentarlo).

**07 🟢 Archivar y huellas.** Archiva los JARs con `fingerprint` y encuentra, desde la interfaz o la API, qué build produjo un JAR.
- Casos: la API de huellas (`/fingerprint/<md5>/api/json`) devuelve el build #1.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Una shared library.** Un paso propio `championBuild(sections: ...)` en `vars/championBuild.groovy`, cargado desde una
biblioteca declarada en `casc.yaml`.
- Casos: el `Jenkinsfile` se reduce a una línea y el build sigue verde.

**09 🟡 🎤 ¿Por qué no todo Groovy funciona en un pipeline?** Provoca un `NotSerializableException` (CPS) y un `RejectedAccessException`
(sandbox), y arréglalos (`@NonCPS`, aprobación de scripts).
- Casos: los dos errores y sus arreglos. En `NOTAS.md`: la respuesta (CPS, durabilidad, sandbox).

**10 🟡 Publicar JaCoCo y PIT.** Agrega los plugins (fijados) y publica la cobertura de `17-quality` y el reporte de PIT de
`16-testing`.
- Casos: la API del build expone la cobertura; un umbral de cobertura marca el build `UNSTABLE`.

**11 🟡 Warnings NG.** Publica Checkstyle, PMD y SpotBugs de `17-quality` con Warnings NG y un quality gate.
- Casos: un aviso plantado (en una rama) deja el build `UNSTABLE`.

**12 🟡 Credenciales.** Una credencial de texto secreto en JCasC (leída de una variable de entorno) usada con `withCredentials`.
- Casos: el secreto no aparece en el log (sale como `****`).

**13 🟡 🎤 ¿Socket de Docker o Docker-in-Docker?** Monta el socket de Docker en el contenedor y corre una etapa con un agente
`docker { image ... }`; explica los riesgos de cada opción.
- Casos: la etapa corre dentro de `eclipse-temurin:25`. En `NOTAS.md`: la respuesta (el socket es root en el host).

**14 🟡 Caché de dependencias.** Mide el build con el volumen de `/opt/m2` vacío y lleno.
- En `NOTAS.md`: los dos tiempos y qué se pierde sin el volumen.

**15 🟡 `input` para aprobar.** Una etapa de "despliegue" que espera aprobación con `input` y un tiempo de espera.
- Casos: aprobado por la API, continúa; sin respuesta, se aborta al vencer.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Un agente.** Agrega un agente en otro contenedor (inbound o por SSH) con la etiqueta `jdk25` y manda ahí una etapa.
- Casos: el log muestra que la etapa corrió en el agente, con JDK 25.

**17 🟠 🎤 Multibranch y webhooks.** Convierte el job en multibranch (cada rama con su pipeline) y simula un webhook.
- Casos: una rama nueva aparece como job sin tocar `casc.yaml`. En `NOTAS.md`: cómo funcionan los webhooks y el escaneo.

**18 🟠 El espejo y los linters.** Agrega etapas para `19-gradle/check.sh` (el espejo) y `17-quality` con sus linters.
- Casos: el pipeline completo corre las tres ramas en paralelo y publica sus resultados.

**19 🟠 Labs de CLI.** Una etapa que corra `22-cli-labs` (las víctimas) y los `check.sh` de los tutoriales.
- Casos: el log muestra cada `check.sh` en verde.

**20 🟠 Reproducible de punta a punta.** Haz que todo el Jenkins (incluidos los datos de jobs) salga de archivos: sin estado
manual, recreable desde cero.
- Casos: borrar el contenedor y el volumen y volver a levantarlo deja el mismo Jenkins (mismo job, mismos parámetros).

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Diseña la CI de un monorepo.** Qué construir en cada cambio (solo lo afectado), caché, matriz de JDK, tiempos y costo,
con este repo como ejemplo.
- En `NOTAS.md`: la respuesta y el pipeline propuesto.

**22 🔴 GitHub Actions y GitLab CI.** El mismo pipeline en GitHub Actions (`.github/workflows`) y GitLab CI (`.gitlab-ci.yml`),
probados con `act` o un runner local.
- En `NOTAS.md`: la comparación con Jenkins (modelo, matriz, caché, secretos).

**23 🔴 Solo lo que cambió.** Un paso que calcule las secciones afectadas por el último commit y construya solo esas (`-pl` y
`-am`).
- Casos: un cambio en `21-docs` construye solo esa sección.

**24 🔴 Seguridad del controller.** Saca los builds del controller (`numExecutors: 0`), restringe los scripts y documenta el
modelo de amenazas.
- En `NOTAS.md`: qué protege cada cambio.

**25 🔴 Observabilidad del pipeline.** Exporta métricas de los builds (duración por etapa) a Prometheus y arma un panel.
- En `NOTAS.md`: las métricas y qué etapa conviene optimizar.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Pipeline completo del repo.** Jenkins dockerizado con matriz de JDK 8–25, espejo Gradle verificado, quality gate y labs de
CLI.
- Requisitos: agentes Docker por JDK (8, 11, 17, 21 y 25) para los labs de `23-legacy-jdks`; el agregador completo con
  JDK 21 y `26-java25` con JDK 25; el espejo de `19-gradle`; `17-quality` con su quality gate; los `check.sh` de
  tutoriales, `20-ant` y `22-cli-labs`; todo publicado (JUnit, JaCoCo, PIT, Warnings NG) y configurado por código.
- **Se verifica con:** un `check.sh` ampliado que levanta el Jenkins desde cero, corre el pipeline completo y comprueba
  cada etapa en verde, las celdas de la matriz y los reportes publicados.

[↑ Volver al índice](#índice)
