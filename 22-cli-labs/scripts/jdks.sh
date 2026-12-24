# Lo que comparten los scripts: qué JDK hay y una carpeta temporal. Se carga con `source`; no se corre solo.
#
# Para probar otras: JDKS="$HOME/.sdkman/candidates/java/21.0.12-zulu /otra/jdk" 22-cli-labs/scripts/gc/compare.sh
set -euo pipefail

sdkman="$HOME/.sdkman/candidates/java"
JDKS="${JDKS:-$sdkman/8.0.502.fx-zulu $sdkman/11.0.32.fx-zulu $sdkman/17.0.16-zulu $sdkman/21.0.12-zulu $sdkman/25.0.4-tem}"

here="$(cd "$(dirname "$0")" && pwd)"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT

homes=()
newest=""
for home in $JDKS; do
  if [[ -x "$home/bin/javac" ]]; then homes+=("$home"); newest="$home"; else echo "(no está: $home)" >&2; fi
done
[[ -n "$newest" ]] || { echo "No hay ninguna JDK de la lista; instálalas con sdk install java <id>" >&2; exit 1; }

# 8, 11, 17… El primer número de "1.8.0_502" es un 1.
major() { "$1/bin/java" -version 2>&1 | sed -n '1s/[^"]*"\(1\.\)\{0,1\}\([0-9]*\).*/\2/p'; }

# Compila para Java 8 con la JDK más nueva de la lista: el mismo .class corre en todas.
compile8() { "$newest/bin/javac" --release 8 -Xlint:-options -d "$work/classes" "$@"; }
