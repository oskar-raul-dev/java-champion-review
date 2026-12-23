#!/usr/bin/env bash
# Levanta el Jenkins de 24-ci en Docker, comprueba su configuración como código, valida el Jenkinsfile y corre el job
# "champion" sobre este mismo repo (lo que hay commiteado en main). Al terminar borra el contenedor.
#
#   24-ci/check.sh          (Docker corriendo; la primera vez baja la imagen y las dependencias de Maven: unos minutos)
set -euo pipefail

here="$(cd "$(dirname "$0")" && pwd)"
repo="$(cd "$here/.." && pwd)"
image="champion-jenkins:local"
name="champion-jenkins-check-$$"
password="champion-$RANDOM$RANDOM"
jar="$(mktemp)"
trap 'docker rm -f "$name" >/dev/null 2>&1 || true; rm -f "$jar"' EXIT

pass=0
ok()   { pass=$((pass + 1)); echo "  ✓ $1"; }
fail() { echo "  ✗ $1"; echo "    esperado: $2"; echo "    obtenido: $3"; exit 1; }
has()  { [[ "$3" == *"$2"* ]] && ok "$1" || fail "$1" "$2" "$3"; }

echo "1. Imagen y contenedor"
docker build -q -t "$image" "$here/jenkins" >/dev/null && ok "la imagen se construye (plugins fijados y JCasC)"
docker run -d --name "$name" -p 127.0.0.1::8080 -e ADMIN_PASSWORD="$password" \
  -v "$repo:/repo:ro" -v champion-jenkins-m2:/opt/m2 "$image" >/dev/null
port="$(docker port "$name" 8080/tcp | head -1 | sed 's/.*://')"
url="http://127.0.0.1:$port"
for _ in $(seq 1 90); do
  code="$(curl -s -o /dev/null -w '%{http_code}' "$url/login" || true)"
  [[ "$code" == "200" ]] && break
  sleep 2
done
[[ "$code" == "200" ]] && ok "Jenkins responde en $url" || fail "arranque" "200 en /login" "$code"

api() { curl -s -g -u "admin:$password" -b "$jar" -c "$jar" "$@"; }
crumb="$(api "$url/crumbIssuer/api/json" | sed -E 's/.*"crumb":"([^"]+)".*/\1/')"

echo "2. Configuración como código"
has "sin anónimos: acceso prohibido" "403" "$(curl -s -o /dev/null -w '%{http_code}' "$url/api/json")"
has "el mensaje del sistema viene de casc.yaml" "configurado por código" "$(api "$url/api/json?tree=description")"
has "Job DSL creó el job" '"name":"champion"' "$(api "$url/api/json?tree=jobs[name]")"
has "con su parámetro" "SECTIONS" "$(api "$url/job/champion/api/json?tree=property[parameterDefinitions[name]]")"

echo "3. El Jenkinsfile"
has "el linter declarativo lo acepta" "Jenkinsfile successfully validated." \
  "$(api -X POST -H "Jenkins-Crumb: $crumb" -F "jenkinsfile=<$here/Jenkinsfile" "$url/pipeline-model-converter/validate")"
broken_file="$(mktemp)"
printf 'pipeline {\n  agent any\n  stages {\n    stage("vacía") {\n    }\n  }\n}\n' > "$broken_file"
broken="$(api -X POST -H "Jenkins-Crumb: $crumb" -F "jenkinsfile=<$broken_file" "$url/pipeline-model-converter/validate")"
rm -f "$broken_file"
has "y rechaza uno con una etapa vacía" "Errors encountered validating Jenkinsfile" "$broken"

echo "4. El pipeline sobre este repo"
api -X POST -H "Jenkins-Crumb: $crumb" "$url/job/champion/buildWithParameters?SECTIONS=01-unit-testing" -o /dev/null
result=""
for _ in $(seq 1 180); do
  result="$(api "$url/job/champion/1/api/json?tree=result" | sed -nE 's/.*"result":"?([A-Z]+)"?.*/\1/p')"
  [[ -n "$result" && "$result" != "null" ]] && break
  sleep 3
done
log="$(api "$url/job/champion/1/consoleText")"
[[ "$result" == "SUCCESS" ]] && ok "el build #1 termina en SUCCESS" || { echo "$log" | tail -40; fail "build" "SUCCESS" "$result"; }
has "corrió con la JDK 21 del contenedor" 'version "21.' "$log"
has "el matrix corrió sus dos celdas" "Matrix - CHECK = 'ejercicios'" "$log"
tests="$(api "$url/job/champion/1/testReport/api/json?tree=totalCount,failCount")"
has "Jenkins publicó los resultados de JUnit" '"failCount":0' "$tests"
has "con todas las pruebas de la sección" '"totalCount":27' "$tests"

echo "Listo: $pass comprobaciones."
