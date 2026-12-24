#!/usr/bin/env bash
# El mismo fallo contado por cada JVM: el mensaje de un NullPointerException y el thread dump de un deadlock.
#
#   22-cli-labs/scripts/debug/compare.sh       (~10 s)
source "$(dirname "$0")/../jdks.sh"
compile8 -g "$here/Trouble.java"

for home in "${homes[@]}"; do
  echo "== JDK $(major "$home")"
  echo "   NPE: $("$home/bin/java" -cp "$work/classes" Trouble npe 2>&1 | head -1 | sed 's/Exception in thread "main" //')"

  "$home/bin/java" -cp "$work/classes" Trouble deadlock & pid=$!
  dump=""
  for _ in $(seq 1 50); do # hasta 10 s: arrancar tarda distinto en cada una
    dump="$("$home/bin/jstack" "$pid" 2>/dev/null || true)"
    [[ "$dump" == *"Java-level deadlock"* ]] && break
    sleep 0.2
  done
  kill "$pid" 2>/dev/null || true; wait "$pid" 2>/dev/null || true
  echo "   deadlock: $(grep -E '^Found .*deadlock' <<<"$dump" | tail -1)"
  echo "   un hilo:  $(grep -m1 '^"main"' <<<"$dump" | cut -c1-110)"
done
