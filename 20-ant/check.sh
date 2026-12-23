#!/usr/bin/env bash
# Verifica que los comandos del README de 20-ant hagan lo que el texto dice. Trabaja en una copia temporal.
#
#   20-ant/check.sh         (con la JDK 21 en el PATH y Ant 1.10.18 de SDKMAN)
set -euo pipefail

here="$(cd "$(dirname "$0")" && pwd)"
repo="$(cd "$here/.." && pwd)"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
mkdir -p "$work/20-ant"
cp -R "$here"/build.xml "$here"/src "$here"/resources "$work/20-ant/"
ANT="${ANT:-$HOME/.sdkman/candidates/ant/1.10.18/bin/ant}"
[[ -x "$ANT" ]] || ANT="$(command -v ant || true)"
[[ -n "$ANT" ]] || { echo "Falta Ant: sdk install ant 1.10.18"; exit 1; }
cd "$work/20-ant"

pass=0
ok()   { pass=$((pass + 1)); echo "  ✓ $1"; }
fail() { echo "  ✗ $1"; echo "    esperado: $2"; echo "    obtenido: $3"; exit 1; }
has()  { [[ "$3" == *"$2"* ]] && ok "$1" || fail "$1" "$2" "$3"; }

has "Ant 1.10.18" "Apache Ant(TM) version 1.10.18" "$("$ANT" -version)"
has "Java 21" '"21.' "$(java -version 2>&1 | head -1)"

echo "2. Targets"
targets="$("$ANT" -p)"
has "ant -p lista los públicos" "dist      Empaqueta un JAR ejecutable con su checksum" "$targets"
[[ "$targets" != *" init "* ]] && ok "init no aparece (sin descripción)" || fail "init" "oculto" "$targets"

echo "3. Propiedades inmutables"
has "la primera asignación gana" "Versión: 1.0 (la segunda asignación, 9.9, se ignoró)" "$("$ANT" -q info)"
has "-D gana a todas" "Versión: 2.0" "$("$ANT" -q -Dversion=2.0 info)"

echo "4. Filesets"
# el fileset cuenta los pom.xml del repo real (repo.dir apunta a la copia; se pasa el repo de verdad)
count="$("$ANT" -q -Drepo.dir="$repo" poms | sed -nE 's/.*26-java25\): ([0-9]+).*/\1/p')"
real="$(cd "$repo" && find . -name pom.xml -not -path '*/target/*' -not -path './26-java25/*' | wc -l | tr -d ' ')"
[[ "$count" == "$real" ]] && ok "el fileset cuenta $count pom.xml, igual que find" || fail "poms" "$real" "$count"

echo "5. Compilar, empaquetar y correr"
out="$("$ANT" clean run)"
has "javac" "Compiling 1 source file" "$out"
has "jar" "Building jar:" "$out"
has "java con la versión del manifiesto" "Recibo de la tienda, versión 1.0: total 24000 centavos" "$out"
[[ -f build/dist/tienda-1.0.jar.sha256 ]] && ok "checksum escrito" || fail "checksum" "tienda-1.0.jar.sha256" "$(ls build/dist)"
sum="$(cut -d' ' -f1 build/dist/tienda-1.0.jar.sha256)"
real_sum="$(shasum -a 256 build/dist/tienda-1.0.jar | cut -d' ' -f1)"
[[ "$sum" == "$real_sum" ]] && ok "el checksum coincide con shasum" || fail "sha256" "$real_sum" "$sum"
has "Main-Class en el manifiesto" "Main-Class: dev.raul.oskar.learning.java.ant.Receipt" "$(unzip -p build/dist/tienda-1.0.jar META-INF/MANIFEST.MF)"

echo "6. Condiciones y macrodef"
has "if=jdk21" "Corriendo con Java 21" "$("$ANT" -q jdk-info)"
has "macrodef" "==== Tienda 1.0 ====" "$("$ANT" -q macro)"

echo "Todo en verde: $pass comprobaciones"
