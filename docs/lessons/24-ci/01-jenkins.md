# 01 · `jenkins` — Integración continua con Jenkins en un contenedor

<!-- toc -->
## Índice

- [01 · `jenkins` — Integración continua con Jenkins en un contenedor](#01--jenkins--integración-continua-con-jenkins-en-un-contenedor)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Un Jenkins reproducible](#1-un-jenkins-reproducible)
    - [2. Configuration as Code y Job DSL](#2-configuration-as-code-y-job-dsl)
    - [3. El Jenkinsfile declarativo](#3-el-jenkinsfile-declarativo)
    - [4. Correrlo y comprobarlo desde afuera](#4-correrlo-y-comprobarlo-desde-afuera)
    - [5. Lo que falta para producción](#5-lo-que-falta-para-producción)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `24-ci` · **Lección:** 73 de 79
**Enlaces:** [temario](../../Temario.md#24--jenkins--integración-continua-con-jenkins-en-un-contenedor) · [ejercicios](../../../24-ci/Exercises.md) · [Jenkinsfile](../../../24-ci/Jenkinsfile) · [imagen](../../../24-ci/jenkins/) · [comprobaciones](../../../24-ci/check.sh)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo se arma un pipeline de CI reproducible para un repo Java: un Jenkins en Docker sin pasos manuales (plugins
fijados en un archivo, configuración como código y el job creado con Job DSL) que construye **este mismo repo** con un
`Jenkinsfile` declarativo. `check.sh` lo levanta desde cero, valida el Jenkinsfile con el linter de Jenkins, corre el
pipeline y comprueba sus resultados por la API REST.

[↑ Volver al índice](#índice)

## Teoría

### 1. Un Jenkins reproducible

El `Dockerfile` parte de `jenkins/jenkins:2.580.3-lts-jdk21` (versión fija) y agrega:

- **`plugins.txt`** con los plugins y sus versiones **fijadas**, instalados con `jenkins-plugin-cli`, que resuelve
  las dependencias (unas 70 en total a partir de 7);
- `runSetupWizard=false`: sin asistente, porque lo que se haría a mano está en archivos;
- `ALLOW_LOCAL_CHECKOUT=true` para clonar el repo montado (`file:///repo`). Por seguridad, el plugin de git lo prohíbe
  por defecto;
- la caché de Maven en `/opt/m2`, un directorio del usuario `jenkins` donde se monta un volumen. Sobre un directorio
  que no existe en la imagen, el volumen sería de root y Maven no podría escribir: fue el primer error real al armar
  la lección;
- `git config safe.directory '*'`, porque el repo montado es de otro usuario y git lo rechazaría por "dubious
  ownership".

Los builds corren en el propio controller (`numExecutors: 2`), lo más simple para un laboratorio. En producción van en
agentes (ejercicios 16 y 24).

### 2. Configuration as Code y Job DSL

`casc.yaml` (plugin **configuration-as-code**, JCasC) define el Jenkins completo: el usuario `admin` con la contraseña
de una variable de entorno (`${ADMIN_PASSWORD}`), sin registro, **sin acceso anónimo** (403) y el mensaje del sistema.
En `jobs:`, un script de **Job DSL** crea el job `champion`: un `pipelineJob` con el parámetro `SECTIONS` que lee
`24-ci/Jenkinsfile` de la rama `main` del repo montado. Borrar el contenedor y volver a levantarlo da el mismo Jenkins.

→ [Configuration as Code][jcasc]

### 3. El Jenkinsfile declarativo

```text
pipeline → agent, options, parameters, environment, stages, post
```

- **`options`**: `timeout`, `timestamps`, `buildDiscarder` y `disableConcurrentBuilds`.
- **`parameters`**: `SECTIONS` (por defecto `01-unit-testing`, o `all` para el agregador completo), que la etapa
  `Build` convierte en `./mvnw -pl ...`. La caché de Maven sale de `MAVEN_USER_HOME` si existe, así que el mismo
  Jenkinsfile sirve dentro y fuera del contenedor.
- **`post { always { junit ... } }`** publica los resultados de las pruebas aunque fallen.
- **`matrix`**: las mismas etapas en paralelo para cada valor de los ejes. Aquí son dos revisiones rápidas; con un eje
  `JDK` es como se corre el build en varias versiones de Java (ejercicio 5 y el ⚡).
- **Declarativo frente a scripted**: el declarativo tiene estructura fija, por eso se puede **validar** antes de correr
  y trae `post`, `when` y `matrix`. El scripted es Groovy libre (`node { ... }`), con CPS y sandbox (ejercicios 1 y 9).

→ [Sintaxis del pipeline][syntax]

### 4. Correrlo y comprobarlo desde afuera

`check.sh` hace lo que haría alguien en la interfaz, por la API REST:

1. Construye la imagen y levanta el contenedor con un puerto libre, una contraseña al azar, el repo en `/repo` (solo
   lectura) y el volumen de Maven.
2. Comprueba la configuración: 403 sin usuario, el mensaje de `casc.yaml`, el job y su parámetro.
3. Valida el Jenkinsfile con el **linter declarativo** (`/pipeline-model-converter/validate`), que acepta el bueno y
   rechaza uno con una etapa vacía.
4. Lanza `buildWithParameters` con el *crumb* (protección CSRF) y espera el resultado: `SUCCESS`, con la JDK 21 del
   contenedor, las dos celdas de la matriz y **27 pruebas** publicadas por JUnit, las mismas de `01-unit-testing`.

Dos detalles de la API: los corchetes de `tree=jobs[name]` necesitan `curl -g` (si no, curl los toma como un patrón),
y el reporte de pruebas expone `passCount` y `failCount`, no `totalCount`.

### 5. Lo que falta para producción

Agentes por JDK (Docker o SSH), shared libraries (`vars/`), credenciales con `withCredentials`, multibranch con
webhooks, Warnings NG, JaCoCo y PIT publicados, y GitHub Actions o GitLab CI como contraste: son los ejercicios.
Montar el socket de Docker en el contenedor equivale a dar root sobre el host (ejercicio 13).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
24-ci/check.sh                                   # todo, de punta a punta (unos 30 s con la imagen ya bajada)
docker build -t champion-jenkins:local 24-ci/jenkins
docker run --rm -p 8080:8080 -e ADMIN_PASSWORD=admin -v "$PWD:/repo:ro" -v champion-jenkins-m2:/opt/m2 champion-jenkins:local
# luego abre localhost:8080 en el navegador (admin/admin) → champion → Build with Parameters
```

El job clona lo **commiteado** en `main`, no la copia de trabajo.

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `24-ci/jenkins/Dockerfile` y `plugins.txt`.
2. `24-ci/jenkins/casc.yaml`.
3. `24-ci/Jenkinsfile`.
4. `24-ci/check.sh`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Lo prueba |
|---|---|---|
| `jenkins/Dockerfile` | Imagen reproducible: versión fija, sin asistente, caché de Maven | `check.sh` §1 |
| `jenkins/plugins.txt` | Plugins fijados | `check.sh` §1 |
| `jenkins/casc.yaml` | Usuario, permisos, mensaje y el job con Job DSL | `check.sh` §2 |
| `Jenkinsfile` | Pipeline declarativo con parámetros, `post`, `junit` y `matrix` | `check.sh` §3 y §4 |
| `check.sh` | Levantar, validar, correr y comprobar por la API REST | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Sintaxis del pipeline][syntax] y [Jenkins en Docker][docker] (jenkins.io).
- [Configuration as Code][jcasc] (plugins.jenkins.io).
- [Linter del Jenkinsfile][linter] (jenkins.io).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** imagen, JCasC, Jenkinsfile y `check.sh` con 13 comprobaciones; 25 ejercicios (6 🎤) y su ⚡; 0 resueltos.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[syntax]: https://www.jenkins.io/doc/book/pipeline/syntax/
[docker]: https://www.jenkins.io/doc/book/installing/docker/
[jcasc]: https://plugins.jenkins.io/configuration-as-code/
[linter]: https://www.jenkins.io/doc/book/pipeline/development/#linter
