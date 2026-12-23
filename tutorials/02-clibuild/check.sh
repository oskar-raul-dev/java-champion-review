#!/usr/bin/env bash
# Verifica que los comandos del tutorial clibuild (README.md) hagan lo que el texto dice.
# Trabaja en una carpeta temporal con una copia de examples/.
#
#   tutorials/02-clibuild/check.sh         (con la JDK 21 en el PATH: `sdk env` en la raíz del repo)
set -euo pipefail

here="$(cd "$(dirname "$0")" && pwd)"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
cp -R "$here"/examples/. "$work"/
cd "$work"

pass=0
ok()   { pass=$((pass + 1)); echo "  ✓ $1"; }
fail() { echo "  ✗ $1"; echo "    esperado: $2"; echo "    obtenido: $3"; exit 1; }
expect() {
  local desc="$1" want="$2"; shift 2
  local out
  out="$("$@" 2>&1)" || fail "$desc" "$want (y salida 0)" "$out"
  [[ "$out" == *"$want"* ]] && ok "$desc" || fail "$desc" "$want" "$out"
}
expect_fail() {
  local desc="$1" want="$2"; shift 2
  local out
  if out="$("$@" 2>&1)"; then fail "$desc" "un error con: $want" "$out"; fi
  [[ "$out" == *"$want"* ]] && ok "$desc" || fail "$desc" "$want" "$out"
}

version="$(java -version 2>&1 | head -1)"
echo "$version"
[[ "$version" == *'"21.'* ]] || { echo "Este tutorial está escrito para la JDK 21 (sdk env en la raíz)"; exit 1; }
MAIN=dev.raul.oskar.learning.java.tutorials.clibuild.app.Main

echo "1. java"
expect "-XshowSettings:vm" "Max. Heap Size (Estimated)" java -XshowSettings:vm -version
expect "-XshowSettings:properties" "java.home = " java -XshowSettings:properties -version

echo "2. javac"
expect "-source/-target 8 compila con aviso" "bootstrap class path not set" javac -d out8 -source 8 -target 8 legacy/Blank.java
J8="$HOME/.sdkman/candidates/java/8.0.502.fx-zulu/bin/java"
if [[ -x "$J8" ]]; then
  expect_fail "y en una JVM 8 explota" "NoSuchMethodError: java.lang.String.isBlank()Z" "$J8" -cp out8 Blank
else
  echo "  - JDK 8 no instalada: se salta la corrida en 8"
fi
expect_fail "--release 8 lo detecta al compilar" "error: cannot find symbol" javac -d out8r --release 8 legacy/Blank.java
javac -d p1 legacy/Params.java; javac -parameters -d p2 legacy/Params.java
expect "sin -parameters" "[arg0, arg1]" java -cp p1 Params
expect "con -parameters" "[unitCents, quantity]" java -cp p2 Params

echo "3. Multi-módulo"
out="$(javac @javac.args 2>&1)"; [[ -z "$out" ]] && ok "javac @javac.args sin avisos con -Xlint:all" || fail "javac" "sin salida" "$out"
expect "correr el módulo" "Total: 32500 centavos (Java 21)" java -p out -m shop.app/$MAIN

echo "4. jar"
mkdir -p lib
jar --create --file lib/shop.domain.jar -C out/shop.domain .
jar --create --file lib/shop.app.jar --main-class $MAIN -C out/shop.app .
expect "java -p lib -m shop.app (sin nombrar la clase)" "Total: 32500 centavos" java -p lib -m shop.app
expect "--describe-module" "requires java.logging" jar --describe-module --file lib/shop.app.jar
expect "main-class en el módulo" "main-class $MAIN" jar --describe-module --file lib/shop.app.jar
printf -- '-p lib\n-m shop.app\n' > run.args
expect "java @run.args" "Total: 32500 centavos" java @run.args

echo "5. jdeps"
expect "jdeps -s" "shop.app -> java.logging" jdeps --module-path lib -s -m shop.app
expect "--print-module-deps" "java.base,java.logging,shop.domain" jdeps --module-path lib --print-module-deps -m shop.app

echo "6. jlink"
jlink --module-path lib --add-modules shop.app --output runtime --strip-debug --no-header-files --no-man-pages --launcher shop=shop.app
expect "el lanzador del runtime" "Total: 32500 centavos" runtime/bin/shop
mods="$(runtime/bin/java --list-modules)"
[[ "$(wc -l <<<"$mods" | tr -d ' ')" -eq 4 ]] && ok "solo 4 módulos en el runtime" || fail "módulos" "4" "$mods"
mb="$(du -sm runtime | cut -f1)"
(( mb < 60 )) && ok "el runtime pesa ${mb} MB (menos de 60)" || fail "tamaño" "< 60 MB" "$mb"

echo "7. jpackage"
jpackage --type app-image --name Tienda --module-path lib --module shop.app --dest dist
if [[ -x dist/Tienda.app/Contents/MacOS/Tienda ]]; then launcher=dist/Tienda.app/Contents/MacOS/Tienda; else launcher=dist/Tienda/bin/Tienda; fi
expect "la aplicación nativa arranca" "Total: 32500 centavos" "$launcher"

echo "8. javadoc, jmod, jdeprscan"
out="$(javadoc -quiet -d api --module-source-path src --module shop.domain 2>&1)"; [[ -z "$out" ]] && ok "javadoc sin avisos" || fail "javadoc" "sin salida" "$out"
[[ -f api/index.html ]] && ok "api/index.html generado" || fail "javadoc" "api/index.html" "$(ls api)"
JH="$(dirname "$(dirname "$(readlink -f "$(command -v java)" 2>/dev/null || command -v java)")")"
if [[ -d "$JH/jmods" ]]; then
  expect "jmod list" "classes/java/util/logging/ConsoleHandler.class" jmod list "$JH/jmods/java.logging.jmod"
else
  echo "  - esta JDK no trae jmods/: se salta jmod"
fi
printf 'public class Old { public static void main(String[] a){ new Integer(5); Thread.currentThread().stop(); } }\n' > Old.java
javac -d old -Xlint:-removal -Xlint:-deprecation Old.java 2>/dev/null
expect "jdeprscan" "java/lang/Thread::stop()V (forRemoval=true)" jdeprscan --class-path old Old

echo "Todo en verde: $pass comprobaciones"
