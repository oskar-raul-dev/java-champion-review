#!/usr/bin/env bash
# Verifica que los comandos del tutorial jshell (README.md) hagan lo que el texto dice.
# Trabaja en una carpeta temporal con una copia de examples/. La sección 5 compila 02-language con el wrapper.
#
#   tutorials/01-jshell/check.sh         (con la JDK 21 en el PATH: `sdk env` en la raíz del repo)
set -euo pipefail

here="$(cd "$(dirname "$0")" && pwd)"
repo="$(cd "$here/../.." && pwd)"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
cp -p "$here"/examples/* "$work"/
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
js() { printf '%b' "$1" | jshell -q "${@:2}" 2>&1; }

version="$(java -version 2>&1 | head -1)"
echo "$version"
[[ "$version" == *'"21.'* ]] || { echo "Este tutorial está escrito para la JDK 21 (sdk env en la raíz)"; exit 1; }

echo "1. Arrancar y salir"
expect "el saludo" "Welcome to JShell -- Version 21." bash -c "printf '/exit\n' | jshell"
set +e; printf '/exit 3\n' | jshell -q >/dev/null 2>&1; code=$?; set -e
[[ $code -eq 3 ]] && ok "/exit 3 sale con 3" || fail "/exit 3" "3" "$code"

echo "2. Snippets"
out="$(js 'int x = 21\nx * 2\n$2 + 1\nString greet(String n) { return "Hola, " + n + suffix(); }\nString suffix() { return "!"; }\ngreet("Ana")\n/exit\n')"
[[ "$out" == *'$2 ==> 42'* && "$out" == *'$3 ==> 43'* ]] && ok "variables temporales \$2 y \$3" || fail "temporales" '$2 ==> 42' "$out"
[[ "$out" == *"cannot be invoked until method suffix() is declared"* ]] && ok "referencia hacia adelante" || fail "forward" "cannot be invoked" "$out"
[[ "$out" == *'"Hola, Ana!"'* ]] && ok "greet(\"Ana\") después de declarar suffix" || fail "greet" '"Hola, Ana!"' "$out"
expect "regex al vuelo" '$1 ==> true' js '"ELE-0042".matches("[A-Z]{3}-\\\\d{4}")\n/exit\n'
expect "trampa: final de nivel superior no se pliega" '$3 ==> false' js 'final String a = "ja"\nString b = a + "va"\nb == "java"\n/exit\n'
expect "fecha al vuelo" 'TUESDAY' js 'java.time.LocalDate.of(2026, 12, 22).getDayOfWeek()\n/exit\n'

echo "3. Comandos"
out="$(js 'int x = 21\nx * 2\nString greet(String n) { return n; }\n/vars\n/methods\n/imports\n/exit\n')"
[[ "$out" == *"|    int x = 21"* && "$out" == *"|    int \$2 = 42"* ]] && ok "/vars" || fail "/vars" "int x = 21" "$out"
[[ "$out" == *"|    String greet(String)"* ]] && ok "/methods" || fail "/methods" "String greet(String)" "$out"
[[ "$out" == *"import java.math.*"* && "$out" == *"import java.util.stream.*"* ]] && ok "/imports: el arranque DEFAULT" || fail "/imports" "import java.math.*" "$out"
[[ "$(echo "$out" | grep -c '|    import ')" -eq 10 ]] && ok "/imports: diez imports" || fail "/imports" "10" "$(echo "$out" | grep -c '|    import ')"
js 'int a = 1\nint b = 2\n/save hist.jsh\n/exit\n' >/dev/null
expect "/save y /open" '$3 ==> 3' js '/open hist.jsh\na + b\n/exit\n'
expect "/reload vuelve a ejecutar con -:" '-: int a = 1;' js 'int a = 1\n/reload\n/exit\n'

echo "4. Retroalimentación y arranque"
expect "verbose" "created variable z : int" js '/set feedback verbose\nint z = 1\n/exit\n'
out="$(printf 'int z = 1\n/exit\n' | jshell --feedback normal 2>&1)"
[[ "$out" == *"z ==> 1"* && "$out" != *"created variable"* ]] && ok "normal" || fail "normal" "z ==> 1" "$out"
out="$(js 'int z = 1\n/exit\n')"
[[ "$out" != *"z ==> 1"* ]] && ok "concise (-q) no muestra declaraciones" || fail "concise" "sin z ==> 1" "$out"
expect "silent: prompt ->" "->" js '/set feedback silent\nint z = 1\n/exit\n'
expect "--startup PRINTING" "hola" js 'println("hola")\n/exit\n' --startup PRINTING

echo "5. El curso desde jshell"
"$repo/mvnw" -q -f "$repo/02-language/pom.xml" compile
out="$(js 'import dev.raul.oskar.learning.java.strings.*\nUnicodeText.stripAccents("Canción de José")\nRegexes.isSku("ELE-0042")\n/exit\n' --class-path "$repo/02-language/target/classes")"
[[ "$out" == *'"Cancion de Jose"'* && "$out" == *'$3 ==> true'* ]] && ok "clases de strings en jshell" || fail "curso" '"Cancion de Jose"' "$out"
expect "course.jsh como arranque" "strings cargada: true" js '/exit\n' --class-path "$repo/02-language/target/classes" course.jsh
expect "-R-Xmx64m llega a la JVM remota" '$1 ==> 64' js 'Runtime.getRuntime().maxMemory() / (1024*1024)\n/exit\n' -R-Xmx64m
out="$(js 'Runtime.getRuntime().maxMemory() / (1024*1024)\n/exit\n' -J-Xmx64m)"
[[ "$out" != *'$1 ==> 64'* ]] && ok "-J-Xmx64m no cambia la JVM remota" || fail "-J" "otro valor" "$out"

echo "6. Scripts .jsh"
expect "sum-file.jsh" "total = 19.75" jshell -q sum-file.jsh
expect "sum-file.jsh con -R-D" "total = 19.75" jshell -q -R-Damounts=montos.txt sum-file.jsh
expect "trampa: sum-stdin.jsh no ve la entrada" "total = 0" bash -c "jshell -q sum-stdin.jsh < montos.txt"

echo "7. La API de JShell"
out="$(java EvalDemo.java 2>&1)"
for want in "x + 22 -> valor 42" "s.length() -> excepción java.lang.NullPointerException" "y + 1 -> estado REJECTED"; do
  [[ "$out" == *"$want"* ]] && ok "EvalDemo: $want" || fail "EvalDemo" "$want" "$out"
done

echo "8. Source launcher"
expect "java Sum.java con la entrada" "total = 19.75" bash -c "java Sum.java < montos.txt"
out="$(./sku ELE-0042 ele-42 2>&1)"
[[ "$out" == *"ELE-0042 válido"* && "$out" == *"ele-42 inválido"* ]] && ok "shebang ./sku" || fail "shebang" "ELE-0042 válido" "$out"
[[ ! -e Sku.class && ! -e sku.class ]] && ok "no deja .class en el disco" || fail ".class" "ninguno" "$(ls)"
expect_fail "sin --source, java sku busca una clase" "Could not find or load main class sku" java sku
cp sku Shebang.java
expect_fail "#! en un .java es un error" "illegal character: '#'" java Shebang.java
mkdir multi && printf 'public class App { public static void main(String[] a) { System.out.println(Helper.greet("Ana")); } }\n' > multi/App.java \
  && printf 'class Helper { static String greet(String n) { return "Hola, " + n; } }\n' > multi/Helper.java
expect_fail "21: varios archivos no" "cannot find symbol" bash -c "cd multi && java App.java"
printf 'void main() { System.out.println("hola 25"); }\n' > Compact.java
expect_fail "21: instance main es preview" "unnamed classes are a preview feature" java Compact.java
j25="$HOME/.sdkman/candidates/java/25.0.4-tem/bin/java"
if [[ -x "$j25" ]]; then
  expect "25: varios archivos sí (JEP 458)" "Hola, Ana" bash -c "cd multi && '$j25' App.java"
  expect "25: compact source file (JEP 512)" "hola 25" "$j25" Compact.java
else
  echo "  - JDK 25 no instalada (sdk install java 25.0.4-tem): se salta"
fi

echo "✓ $pass comprobaciones en verde"
