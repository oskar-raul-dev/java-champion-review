#!/usr/bin/env bash
# Un mismo JAR en cada JDK: qué clase elige un multi-release, qué pasa con la reflexión sobre el JDK y con un .class más nuevo.
#
#   22-cli-labs/scripts/jar/compare.sh         (~10 s)
source "$(dirname "$0")/../jdks.sh"
(( $(major "$newest") >= 21 )) || { echo "Hace falta una JDK 21 o posterior para compilar" >&2; exit 1; }

"$newest/bin/javac" --release 8 -Xlint:-options -d "$work/base" "$here"/base/*.java
"$newest/bin/javac" --release 11 -d "$work/v11" "$here/v11/Greeter.java"
"$newest/bin/javac" --release 21 -d "$work/v21" "$here/v21/Greeter.java"

pack() { # nombre y manifiesto adicional
  printf 'Multi-Release: true\n%s' "$2" >"$work/manifest"
  "$newest/bin/jar" --create --file "$work/$1" --main-class App --manifest "$work/manifest" \
    -C "$work/base" . --release 11 -C "$work/v11" . --release 21 -C "$work/v21" .
}
pack app.jar ""
pack opens.jar $'Add-Opens: java.base/java.lang\n'

for home in "${homes[@]}"; do
  echo "== JDK $(major "$home")"
  "$home/bin/java" -jar "$work/app.jar" >"$work/out" 2>"$work/err"
  echo "   multi-release:   $(sed -n 1p "$work/out")"
  warned=""; grep -q 'illegal reflective' "$work/err" && warned=" (con aviso)"
  echo "   reflexión:       $(sed -n 2p "$work/out")$warned"
  echo "   con Add-Opens:   $("$home/bin/java" -jar "$work/opens.jar" 2>/dev/null | sed -n 2p)"
  echo "   clase de Java 21: $("$home/bin/java" -cp "$work/v21:$work/base" App 2>&1 \
    | grep -oE 'UnsupportedClassVersionError|class file version [0-9.]+|META-INF.*' | sort -u | tr '\n' ' ')"
done
