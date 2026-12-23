#!/usr/bin/env bash
# Verifica que los comandos del tutorial decompile (README.md) hagan lo que el texto dice.
# Trabaja en una carpeta temporal con una copia de examples/. Baja Vineflower y CFR a ~/.m2 si faltan.
#
#   tutorials/03-decompile/check.sh         (con la JDK 21 en el PATH: `sdk env` en la raíz del repo)
set -euo pipefail

here="$(cd "$(dirname "$0")" && pwd)"
repo="$(cd "$here/../.." && pwd)"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
cp "$here"/examples/*.java "$work"/

pass=0
ok()   { pass=$((pass + 1)); echo "  ✓ $1"; }
fail() { echo "  ✗ $1"; echo "    esperado: $2"; echo "    obtenido: $3"; exit 1; }
has()  { [[ "$3" == *"$2"* ]] && ok "$1" || fail "$1" "$2" "$3"; }

version="$(java -version 2>&1 | head -1)"
echo "$version"
[[ "$version" == *'"21.'* ]] || { echo "Este tutorial está escrito para la JDK 21 (sdk env en la raíz)"; exit 1; }

VF="$HOME/.m2/repository/org/vineflower/vineflower/1.12.0/vineflower-1.12.0.jar"
CFR="$HOME/.m2/repository/org/benf/cfr/0.152/cfr-0.152.jar"
[[ -f "$VF" ]] || (cd "$repo" && ./mvnw -q dependency:get -Dartifact=org.vineflower:vineflower:1.12.0)
[[ -f "$CFR" ]] || (cd "$repo" && ./mvnw -q dependency:get -Dartifact=org.benf:cfr:0.152)
cd "$work"

echo "0. Compilar"
javac -g -d out Constructs.java Size.java
[[ -f 'out/Constructs$1.class' && -f 'out/Constructs$Inner.class' ]] && ok "clases sintéticas \$1 e \$Inner" || fail "compilar" "Constructs\$1.class" "$(ls out)"

echo "1. javap"
has "-l: tabla de variables locales" "0       8     0   sku   Ljava/lang/String;" "$(javap -l -p out/Constructs.class)"
has "-s: descriptores" "descriptor: (Ljava/lang/String;I)Ljava/lang/String;" "$(javap -s -p out/Constructs.class)"
has "una clase del JDK" "public final class java.lang.Integer extends java.lang.Number" "$(javap java.lang.Integer)"

echo "3. Qué genera javac"
code="$(javap -c -p out/Constructs.class)"
has "boxing: valueOf" "Method java/lang/Integer.valueOf:(I)Ljava/lang/Integer;" "$code"
has "unboxing: intValue" "Method java/lang/Integer.intValue:()I" "$code"
has "concatenación con indy" "makeConcatWithConstants:(Ljava/lang/String;I)Ljava/lang/String;" "$code"
has "lambda: método sintético" "lambda\$lambdas\$0" "$code"
has "switch sobre String: hashCode" "Method java/lang/String.hashCode:()I" "$code"
has "switch sobre String: lookupswitch" "lookupswitch" "$code"
has "try-with-resources: addSuppressed" "Method java/lang/Throwable.addSuppressed:(Ljava/lang/Throwable;)V" "$code"
has "patrones: typeSwitch" "InvokeDynamic #3:typeSwitch" "$code"
has "enum: \$SwitchMap\$" 'static final int[] $SwitchMap$Size;' "$(javap -c -p 'out/Constructs$1.class')"
has "record: ObjectMethods" "java/lang/runtime/ObjectMethods.bootstrap" "$(javap -v -p 'out/Constructs$Price.class')"
has "nestmates: NestHost" "NestHost: class Constructs" "$(javap -v 'out/Constructs$Inner.class')"

echo "4. Decompiladores"
java -jar "$VF" -log=WARN out vf >/dev/null 2>&1
vf="$(cat vf/Constructs.java)"
has "Vineflower recupera el switch con patrones" "case Integer i when i > 0 -> \"positivo\";" "$vf"
has "Vineflower recupera la referencia a método" "Function<String, Integer> length = String::length;" "$vf"
cfr="$(java -jar "$CFR" out/Constructs.class 2>/dev/null)"
has "CFR muestra lo que generó javac" "SwitchBootstraps.typeSwitch(\"typeSwitch\"" "$cfr"
has "CFR recupera el switch sobre String" 'case "MX": {' "$cfr"

echo "5. Clases del JDK"
JH="$(dirname "$(dirname "$(readlink -f "$(command -v java)" 2>/dev/null || command -v java)")")"
count="$(jimage list "$JH/lib/modules" | grep -c '\.class')"
(( count > 30000 )) && ok "jimage: $count clases en lib/modules" || fail "jimage" "> 30000" "$count"

echo "Todo en verde: $pass comprobaciones"
