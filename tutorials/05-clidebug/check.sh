#!/usr/bin/env bash
# Verifica que las recetas del tutorial clidebug (README.md) hagan lo que el texto dice, con las apps víctima de
# 22-cli-labs. Compila las víctimas con el wrapper y trabaja en una carpeta temporal.
#
#   tutorials/05-clidebug/check.sh         (con la JDK 21 en el PATH: `sdk env` en la raíz del repo)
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

# Arranca una víctima en segundo plano y espera su línea "listo"; deja el PID en $PID
start() {
  local name="$1"; shift
  java "$@" > "$work/$name.out" 2>&1 &
  PID=$!; pids+=("$PID")
  for _ in $(seq 1 50); do grep -q "listo" "$work/$name.out" && return 0; sleep 0.1; done
  fail "$name arranca" "una línea con 'listo'" "$(cat "$work/$name.out")"
}
stop() { kill "$1" 2>/dev/null || true; wait "$1" 2>/dev/null || true; }
cpu_of() { grep "^\"$2\"" <<<"$1" | sed -E 's/.* cpu=([0-9.]+)ms.*/\1/'; }

version="$(java -version 2>&1 | head -1)"
echo "$version"
[[ "$version" == *'"21.'* ]] || { echo "Este tutorial está escrito para la JDK 21 (sdk env en la raíz)"; exit 1; }

echo "0. Compilar las víctimas"
(cd "$repo" && ./mvnw -q -f 22-cli-labs/pom.xml compile)
CP="$repo/22-cli-labs/target/classes"
V=dev.raul.oskar.learning.java.victims
[[ -f "$CP/dev/raul/oskar/learning/java/victims/Deadlock.class" ]] && ok "22-cli-labs compilado" || fail "compilar" "Deadlock.class" "nada"
cd "$work"

echo "1. Las apps víctima"
has "el índice de víctimas" "BuggyCheckout" "$(java -cp "$CP" $V.Main)"
start deadlock -cp "$CP" $V.Deadlock
has "la víctima anuncia su PID" "deadlock pid=$PID listo" "$(cat deadlock.out)"
has "jcmd la lista" "$PID $V.Deadlock" "$(jcmd)"

echo "2. jdb"
session="$( { echo "stop in $V.BuggyCheckout.discount"; sleep 1; echo run; sleep 3; echo locals; sleep 1;
              echo step; sleep 1; echo "print factor"; sleep 1; echo "clear $V.BuggyCheckout.discount"; sleep 1;
              echo cont; sleep 2; } | jdb -classpath "$CP" $V.BuggyCheckout 2>&1 )"
has "breakpoint diferido" "Deferring breakpoint $V.BuggyCheckout.discount" "$session"
has "se detiene en discount" "Breakpoint hit: \"thread=main\", $V.BuggyCheckout.discount()" "$session"
has "locals muestra el argumento" "percent = 10" "$session"
has "print factor da 0" "factor = 0" "$session"
has "el total equivocado" "Total: 44500 centavos (esperado: 39100)" "$session"

echo "3. JDWP"
start contention -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=127.0.0.1:0 -cp "$CP" $V.Contention
port="$(sed -nE 's/.*Listening for transport dt_socket at address: ([^ ]*:)?([0-9]+).*/\2/p' contention.out)"
[[ -n "$port" ]] && ok "el agente JDWP escucha (puerto $port)" || fail "JDWP" "Listening for transport" "$(cat contention.out)"
attach="$( { sleep 2; echo threads; sleep 1; echo exit; } | jdb -attach "127.0.0.1:$port" 2>&1 )"
has "jdb se adjunta y ve los hilos" "order-worker-" "$attach"

echo "5. Lento, colgado y CPU baja"
dump="$(jcmd "$PID" Thread.print)"
blocked="$(grep -c 'BLOCKED (on object monitor)' <<<"$dump")"
(( blocked > 30 )) && ok "contención: $blocked hilos BLOCKED de 50" || fail "contención" "más de 30 BLOCKED" "$blocked"
[[ "$dump" != *"Found one Java-level deadlock"* ]] && ok "contención sin deadlock" || fail "contención" "sin deadlock" "deadlock"
stop "$PID"
# el deadlock sigue vivo desde el apartado 1
dpid="${pids[0]}"
dump="$(jcmd "$dpid" Thread.print)"
has "el thread dump nombra el deadlock" "Found one Java-level deadlock" "$dump"
has "con el hilo y quién tiene su lock" 'which is held by "transfer-B-to-A"' "$dump"
has "jstack dice lo mismo" "Found one Java-level deadlock" "$(jstack "$dpid")"
stop "$dpid"

echo "6. CPU al 100 %"
start cpuhog -cp "$CP" $V.CpuHog
first="$(jcmd "$PID" Thread.print)"; sleep 2; second="$(jcmd "$PID" Thread.print)"
grown="$(awk -v a="$(cpu_of "$first" price-recalc)" -v b="$(cpu_of "$second" price-recalc)" 'BEGIN { print int(b - a) }')"
idle="$(awk -v a="$(cpu_of "$first" idle-0)" -v b="$(cpu_of "$second" idle-0)" 'BEGIN { print int(b - a) }')"
(( grown > 1000 )) && ok "price-recalc sumó ${grown} ms de CPU en 2 s" || fail "CPU" "más de 1000 ms" "$grown"
(( idle < 50 )) && ok "idle-0 casi nada (${idle} ms)" || fail "idle" "menos de 50 ms" "$idle"
has "la cabecera trae el id del sistema" "\"price-recalc\" #" "$second"
stop "$PID"

echo "7. OOM de heap y fuga lenta"
mkdir -p dumps
set +e; out="$(java -Xmx64m -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=dumps -XX:+ExitOnOutOfMemoryError -cp "$CP" $V.HeapLeak 0 2>&1)"; code=$?; set -e
has "deja el heap dump" "Heap dump file created" "$out"
has "y termina por el OOM" "Terminating due to java.lang.OutOfMemoryError: Java heap space" "$out"
[[ $code -eq 3 ]] && ok "código de salida 3" || fail "código de salida" "3" "$code"
ls dumps/java_pid*.hprof >/dev/null 2>&1 && ok "el .hprof está en dumps/" || fail "hprof" "dumps/java_pid*.hprof" "$(ls dumps)"
start heapleak -cp "$CP" $V.HeapLeak 2000
sleep 1; h1="$(jcmd "$PID" GC.class_histogram | awk '/HeapLeak\$Session/ { print $2 }')"
sleep 2; h2="$(jcmd "$PID" GC.class_histogram | awk '/HeapLeak\$Session/ { print $2 }')"
(( h2 > h1 )) && ok "el histograma crece: $h1 → $h2 sesiones" || fail "histograma" "que crezca" "$h1 → $h2"
stop "$PID"

echo "8. Los otros OOM"
has "metaspace" "Terminating due to java.lang.OutOfMemoryError: Metaspace" \
    "$(java -XX:MaxMetaspaceSize=32m -XX:+ExitOnOutOfMemoryError -cp "$CP" $V.MetaspaceLeak 2>&1 || true)"
has "memoria directa" "direct buffer memory (allocated: 16777216, limit: 16777216)" \
    "$(java -XX:MaxDirectMemorySize=16m -cp "$CP" $V.DirectLeak 2>&1 || true)"

echo "9. Fuga de descriptores"
has "Too many open files" "(Too many open files)" "$( (ulimit -n 128; java -cp "$CP" $V.FdLeak) 2>&1 || true)"
start fdleak -cp "$CP" $V.FdLeak 50
sleep 2
open="$(lsof -p "$PID" 2>/dev/null | grep -c fdleak || true)"
(( open >= 50 )) && ok "lsof cuenta $open descriptores abiertos" || fail "lsof" "50 o más" "$open"
stop "$PID"

echo "10. Pinning"
out="$(java -Djdk.tracePinnedThreads=short -cp "$CP" $V.PinnedVirtualThreads 2>&1)"
has "reason:MONITOR" "reason:MONITOR" "$out"
has "el marco con el monitor" "PinnedVirtualThreads.lambda\$main\$0(PinnedVirtualThreads.java" "$out"
has "<== monitors:1" "<== monitors:1" "$out"

echo "Chuleta"
start contention2 -cp "$CP" $V.Contention
has "jcmd help" "Thread.dump_to_file" "$(jcmd "$PID" help)"
jcmd "$PID" Thread.dump_to_file -format=json "$work/threads.json" >/dev/null
has "dump JSON de hilos" '"threadDump"' "$(head -c 200 "$work/threads.json")"
has "VM.flags" "-XX:" "$(jcmd "$PID" VM.flags)"
stop "$PID"

echo "Todo en verde: $pass comprobaciones"
