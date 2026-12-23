#!/usr/bin/env bash
# Verifica que los comandos del tutorial climisc (README.md) hagan lo que el texto dice. Trabaja en una carpeta
# temporal; la sección del cementerio compara con la JDK 8 de SDKMAN si está instalada.
#
#   tutorials/06-climisc/check.sh         (con la JDK 21 en el PATH: `sdk env` en la raíz del repo)
set -euo pipefail

work="$(mktemp -d)"
pids=()
cleanup() { for p in "${pids[@]:-}"; do [[ -n "$p" ]] && kill "$p" 2>/dev/null || true; done; rm -rf "$work"; }
trap cleanup EXIT

pass=0
ok()   { pass=$((pass + 1)); echo "  ✓ $1"; }
fail() { echo "  ✗ $1"; echo "    esperado: $2"; echo "    obtenido: $3"; exit 1; }
has()  { [[ "$3" == *"$2"* ]] && ok "$1" || fail "$1" "$2" "$3"; }
free_port() { python3 -c 'import socket; s=socket.socket(); s.bind(("127.0.0.1",0)); print(s.getsockname()[1]); s.close()'; }

version="$(java -version 2>&1 | head -1)"
[[ "$version" == *'"21.'* ]] || { echo "Este tutorial está escrito para la JDK 21 (sdk env en la raíz)"; exit 1; }
cd "$work"

echo "1. keytool"
keytool -genkeypair -alias tienda -keyalg EC -groupname secp256r1 -dname "CN=localhost, O=Tienda, C=MX" -validity 30 \
  -keystore tienda.p12 -storetype PKCS12 -storepass cambiame -ext "SAN=dns:localhost,ip:127.0.0.1" 2>/dev/null
has "un almacén PKCS12 con una llave" "tienda, " "$(keytool -list -keystore tienda.p12 -storepass cambiame)"
has "de tipo PrivateKeyEntry" "PrivateKeyEntry" "$(keytool -list -keystore tienda.p12 -storepass cambiame)"
keytool -exportcert -alias tienda -keystore tienda.p12 -storepass cambiame -rfc -file tienda.pem 2>/dev/null
has "el certificado exportado en PEM" "-----BEGIN CERTIFICATE-----" "$(cat tienda.pem)"
has "con su nombre alternativo (SAN)" "DNSName: localhost" "$(keytool -printcert -file tienda.pem)"
keytool -importcert -alias tienda -file tienda.pem -keystore confianza.p12 -storepass cambiame -noprompt 2>/dev/null
has "un almacén de confianza con el certificado" "trustedCertEntry" "$(keytool -list -keystore confianza.p12 -storepass cambiame)"

echo "2. jarsigner"
mkdir -p src cls/tienda cls2/tienda
printf 'package tienda; public class App { public static void main(String[] a) { System.out.println("hola desde un JAR firmado"); } }' > src/App.java
javac -d cls src/App.java
jar --create --file app.jar --main-class tienda.App -C cls .
jarsigner -keystore tienda.p12 -storepass cambiame app.jar tienda >/dev/null 2>&1
has "la firma agrega .SF y .EC" "META-INF/TIENDA.SF" "$(jar tf app.jar)"
has "jarsigner -verify la acepta" "jar verified." "$(jarsigner -verify app.jar 2>&1)"
has "y el JAR firmado corre" "hola desde un JAR firmado" "$(java -jar app.jar)"
printf 'package tienda; public class App { public static void main(String[] a) { System.out.println("alterado"); } }' > src/App.java
javac -d cls2 src/App.java
cp app.jar alterado.jar && jar uf alterado.jar -C cls2 tienda/App.class
has "un JAR alterado no pasa la verificación" "digest error for tienda/App.class" "$(jarsigner -verify alterado.jar 2>&1 || true)"
has "ni corre" "SecurityException" "$(java -jar alterado.jar 2>&1 || true)"

echo "3. jwebserver"
mkdir -p sitio && echo "<h1>La Tienda</h1>" > sitio/index.html
port="$(free_port)"
jwebserver -d "$work/sitio" -b 127.0.0.1 -p "$port" > web.out 2>&1 &
pids+=("$!")
for _ in $(seq 1 50); do grep -q "Serving" web.out && break; sleep 0.1; done
has "jwebserver anuncia el directorio" "Serving $work/sitio" "$(cat web.out)"
has "y sirve el archivo" "La Tienda" "$(curl -s "http://127.0.0.1:$port/index.html")"
sleep 0.3
has "con un log de cada petición" "GET /index.html" "$(cat web.out)"

echo "4. serialver"
printf 'public class Pedido implements java.io.Serializable { String sku; }' > Pedido.java
javac Pedido.java
has "el serialVersionUID que calcularía la JVM" "private static final long serialVersionUID = " "$(serialver -classpath . Pedido)"

echo "5. Qué trae la JDK"
has "java --list-modules: java.base" "java.base@21" "$(java --list-modules)"
has "y el servidor HTTP del JDK" "jdk.httpserver@21" "$(java --list-modules)"
modules="$(dirname "$(dirname "$(command -v java)")")/lib/modules"
[[ -f "$modules" ]] || modules="$(java -XshowSettings:properties -version 2>&1 | sed -nE 's/ *java.home = //p')/lib/modules"
has "jimage list recorre lib/modules" "Module: java.base" "$(jimage list "$modules" | head -5)"

echo "6. El cementerio"
bin21="$(dirname "$(java -XshowSettings:properties -version 2>&1 | sed -nE 's/ *java.home = (.*)/\1/p')/bin/java")"
for gone in jjs javah native2ascii appletviewer jaotc; do
  [[ ! -e "$bin21/$gone" ]] || fail "$gone ya no está en la JDK 21" "ausente" "presente"
done
ok "jjs, javah, native2ascii, appletviewer y jaotc ya no están en la JDK 21"
jdk8="$HOME/.sdkman/candidates/java/8.0.502.fx-zulu"
if [[ -d "$jdk8" ]]; then
  has "en la JDK 8 todavía estaban" "jjs" "$(ls "$jdk8/bin")"
else
  ok "(sin JDK 8 de SDKMAN: se omite la comparación)"
fi

echo "Listo: $pass comprobaciones."
