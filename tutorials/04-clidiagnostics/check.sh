#!/usr/bin/env bash
# Verifica que los comandos del tutorial clidiagnostics (README.md) hagan lo que el texto dice, sobre las apps víctima
# de 22-cli-labs. Compila las víctimas con el wrapper y trabaja en una carpeta temporal.
#
#   tutorials/04-clidiagnostics/check.sh         (con la JDK 21 en el PATH: `sdk env` en la raíz del repo)
set -euo pipefail

here="$(cd "$(dirname "$0")" && pwd)"
repo="$(cd "$here/../.." && pwd)"
work="$(mktemp -d)"
pids=()
cleanup() { for p in "${pids[@]:-}"; do [[ -n "$p" ]] && kill "$p" 2>/dev/null || true; done; rm -rf "$work"; }
trap cleanup EXIT

pass=0
ok()   { pass=$((pass + 1)); echo "  ✓ $1"; }
fail() { echo "  ✗ $1"; echo "    esperado: $2"; echo "    obtenido: $3"; exit 1; }
has()  { [[ "$3" == *"$2"* ]] && ok "$1" || fail "$1" "$2" "$3"; }

start() {
  local name="$1"; shift
  java "$@" > "$work/$name.out" 2>&1 &
  PID=$!; pids+=("$PID")
  for _ in $(seq 1 50); do grep -q "listo" "$work/$name.out" && return 0; sleep 0.1; done
  fail "$name arranca" "una línea con 'listo'" "$(cat "$work/$name.out")"
}

version="$(java -version 2>&1 | head -1)"
[[ "$version" == *'"21.'* ]] || { echo "Este tutorial está escrito para la JDK 21 (sdk env en la raíz)"; exit 1; }
(cd "$repo" && ./mvnw -q -f 22-cli-labs/pom.xml compile)
CP="$repo/22-cli-labs/target/classes"
V=dev.raul.oskar.learning.java.victims
cd "$work"

echo "1. Encontrar la JVM"
start heapleak -Xmx256m -XX:NativeMemoryTracking=summary -cp "$CP" $V.HeapLeak 200
has "jps -l la lista con su clase principal" "$PID $V.HeapLeak" "$(jps -l)"
has "jcmd sin argumentos, igual" "$PID $V.HeapLeak" "$(jcmd)"
has "jcmd <pid> help lista los comandos" "GC.class_histogram" "$(jcmd "$PID" help)"

echo "2. Banderas"
has "VM.flags muestra el -Xmx" "-XX:MaxHeapSize=268435456" "$(jcmd "$PID" VM.flags)"
has "jinfo lee una bandera" "-XX:-PrintConcurrentLocks" "$(jinfo -flag PrintConcurrentLocks "$PID")"
jinfo -flag +PrintConcurrentLocks "$PID"
has "y cambia una manejable en caliente" "-XX:+PrintConcurrentLocks" "$(jinfo -flag PrintConcurrentLocks "$PID")"
has "una que no es manejable, no" "only 'writeable' flags can be set" "$(jcmd "$PID" VM.set_flag MaxHeapSize 1 2>&1)"

echo "3. Heap y GC"
has "jstat -gcutil: porcentajes por generación" "YGC" "$(jstat -gcutil "$PID")"
has "jstat -class: clases cargadas" "Loaded" "$(jstat -class "$PID")"
has "GC.heap_info: el heap de G1" "garbage-first heap" "$(jcmd "$PID" GC.heap_info)"
first="$(jcmd "$PID" GC.class_histogram | grep 'HeapLeak$Session' | awk '{print $2}')"
sleep 2
second="$(jcmd "$PID" GC.class_histogram | grep 'HeapLeak$Session' | awk '{print $2}')"
(( second > first )) && ok "dos histogramas: Session crece ($first → $second)" || fail "histograma" "crece" "$first → $second"
jcmd "$PID" GC.heap_dump -gz=1 "$work/heap.hprof.gz" >/dev/null
[[ -s "$work/heap.hprof.gz" ]] && ok "GC.heap_dump -gz deja un .hprof comprimido" || fail "heap dump" "archivo" "nada"
jcmd "$PID" VM.log what=gc output="$work/gc.log" >/dev/null
jcmd "$PID" GC.run >/dev/null; sleep 0.5
has "VM.log activa el log de GC en caliente" "Pause Full (Diagnostic Command)" "$(cat "$work/gc.log")"

echo "4. Memoria nativa y metaspace"
has "NMT: el total y la parte del heap" "Java Heap (reserved=262144KB" "$(jcmd "$PID" VM.native_memory summary)"
has "VM.metaspace cuenta loaders y clases" "Total Usage -" "$(jcmd "$PID" VM.metaspace)"

echo "5. JFR"
jcmd "$PID" JFR.start name=diag duration=3s filename="$work/rec.jfr" >/dev/null
sleep 4
has "jfr summary lista los eventos" "jdk.GarbageCollection" "$(jfr summary "$work/rec.jfr")"
has "jfr view gc arma una tabla [21]" "Garbage Collections" "$(jfr view gc "$work/rec.jfr")"
has "jfr print saca los eventos" "jdk.CPULoad" "$(jfr print --events jdk.CPULoad "$work/rec.jfr")"

echo "6. Hilos"
jcmd "$PID" Thread.dump_to_file -format=json "$work/threads.json" >/dev/null
has "Thread.dump_to_file en JSON [21]" '"threadDump"' "$(cat "$work/threads.json")"
start deadlock -cp "$CP" $V.Deadlock
has "jstack encuentra el deadlock" "Found one Java-level deadlock" "$(jstack "$PID")"
has "Thread.print -e: con la CPU de cada hilo" "cpu=" "$(jcmd "$PID" Thread.print -e)"

echo "7. JMX y jhsdb"
has "ManagementAgent.start_local abre JMX en caliente" "Command executed successfully" \
  "$(jcmd "$PID" ManagementAgent.start_local 2>&1)"
has "ManagementAgent.status lo confirma" "Connection Type: local" "$(jcmd "$PID" ManagementAgent.status)"
if [[ "$(uname)" == Darwin ]]; then
  has "jhsdb en macOS necesita permisos de depurador" "task_for_pid" "$(jhsdb jstack --pid "$PID" 2>&1 || true)"
else
  has "jhsdb jstack también ve el deadlock" "Deadlock Detection" "$(jhsdb jstack --pid "$PID" 2>&1 || true)"
fi

echo "Listo: $pass comprobaciones."
