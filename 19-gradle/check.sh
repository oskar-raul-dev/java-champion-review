#!/usr/bin/env bash
# Verifica lo que dice la guía de la lección gradle sobre 19-gradle/mirror (DSL de Kotlin) y 19-gradle/groovy.
# Trabaja en una copia temporal (con 01-unit-testing al lado, para el espejo).
#
#   19-gradle/check.sh        (con la JDK 21; usa los wrappers de cada proyecto y el de Maven de la raíz)
set -euo pipefail

here="$(cd "$(dirname "$0")" && pwd)"
repo="$(cd "$here/.." && pwd)"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
mkdir -p "$work/19-gradle" "$work/01-unit-testing"
for p in mirror groovy; do
  rsync -a --exclude build --exclude .gradle "$here/$p" "$work/19-gradle/"
done
cp -R "$repo/01-unit-testing/src" "$repo/01-unit-testing/pom.xml" "$work/01-unit-testing/"

pass=0
ok()   { pass=$((pass + 1)); echo "  ✓ $1"; }
fail() { echo "  ✗ $1"; echo "    esperado: $2"; echo "    obtenido: $3"; exit 1; }
has()  { [[ "$3" == *"$2"* ]] && ok "$1" || fail "$1" "$2" "$3"; }
hasnt() { [[ "$3" != *"$2"* ]] && ok "$1" || fail "$1" "sin: $2" "$3"; }

cd "$work/19-gradle/mirror"
g() { ./gradlew -q "$@" 2>&1; }

echo "1. Gradle y toolchain"
has "Gradle 9.9.0 del wrapper" "Gradle 9.9.0" "$(./gradlew --version)"
has "toolchain de Java 21" "Language Version:   21" "$(g javaToolchains)"

echo "2. Fases"
help="$(g help)"
has "el cuerpo del script corre en cada build" "[configuración] el cuerpo del script corre en cada build" "$help"
hasnt "register es perezoso: lazyTask no se configuró" "[configuración perezosa]" "$help"
lazy="$(g lazyTask)"
has "al pedir lazyTask se configura…" "[configuración perezosa] solo si alguien pide lazyTask" "$lazy"
has "…y se ejecuta" "[ejecución] lazyTask" "$lazy"

echo "3. Multiproyecto y catálogo"
has "cuatro proyectos" "Project ':rounding'" "$(g projects)"
has "el catálogo da la versión de AssertJ" "org.assertj:assertj-core:3.27.7" "$(g :money:dependencies --configuration testCompileClasspath)"
g build >/dev/null && ok "build completo (pruebas incluidas)" || fail "build" "BUILD SUCCESSFUL" "falló"

echo "4. Conflictos: highest wins y strictly"
has "gana la más alta" "SLF4J en el classpath: 2.0.20" "$(g :checkout:run)"
has "dependencyInsight explica por qué" "By conflict resolution: between versions 2.0.20 and 1.7.36" \
  "$(g :checkout:dependencyInsight --dependency org.slf4j:slf4j-api --configuration runtimeClasspath)"
has "el árbol marca la sustitución" "org.slf4j:slf4j-api:1.7.36 -> 2.0.20" "$(g :checkout:dependencies --configuration runtimeClasspath)"
has "strictly baja a 1.7.36" "SLF4J en el classpath: 1.7.36" "$(g :checkout:run -PpinSlf4j=true)"

echo "5. api frente a implementation"
direct="$(./gradlew :checkout:compileDirectJava 2>&1 || true)"
has "con implementation, rounding no se ve desde checkout" "package dev.raul.oskar.learning.java.gradle.rounding does not exist" "$direct"
g :checkout:compileDirectJava -PmoneyApi=true >/dev/null && ok "con api, sí" || fail "api" "compila" "falló"

echo "6. El espejo de 01-unit-testing"
"$repo/mvnw" -q -f "$work/01-unit-testing/pom.xml" test >/dev/null
has "Maven y Gradle corren las mismas pruebas" "Espejo verificado: Maven y Gradle corrieron 27 pruebas de unittesting" "$(g :lesson:verifyMirror)"

echo "7. DSL de Groovy"
cd "$work/19-gradle/groovy"
has "run con argumentos desde el build" "Con IVA: 37700 centavos" "$(g run)"
has "una tarea propia en su grupo" "receipt - Imprime un recibo de prueba" "$(g tasks --group tienda)"
has "y su doLast" "Recibo: 37700 centavos (IVA 16 %)" "$(g receipt)"
g test >/dev/null && ok "las pruebas reciben la propiedad del build" || fail "test" "pasa" "falló"

echo "Listo: $pass comprobaciones."
