#!/usr/bin/env bash
# La misma carga con cada recolector que trae cada JDK. Las corridas van de una en una: en paralelo se estorbarían.
#
#   22-cli-labs/scripts/gc/compare.sh          (~1 min)
source "$(dirname "$0")/../jdks.sh"
compile8 "$here/GcLoad.java"

printf '%-4s %-20s %10s %8s %12s\n' JDK Recolector "total ms" pausas "en pausa ms"
for home in "${homes[@]}"; do
  v="$(major "$home")"
  chosen="$("$home/bin/java" -XX:+PrintFlagsFinal -version 2>/dev/null \
    | grep -E 'Use(Serial|Parallel|G1|Z)GC ' | grep true | sed -E 's/.*Use([A-Za-z0-9]+)GC .*/\1/' | head -1)"
  for gc in Serial Parallel ConcMarkSweep G1 Z Shenandoah; do
    name="$gc"; [[ "$gc" == "$chosen" ]] && name="$gc (por defecto)"
    if out="$("$home/bin/java" -XX:+UnlockExperimentalVMOptions "-XX:+Use${gc}GC" -Xms128m -Xmx128m \
        -cp "$work/classes" GcLoad 2>/dev/null)"; then
      read -r total count paused <<<"$out"
      printf '%-4s %-20s %10s %8s %12s\n' "$v" "$name" "$total" "$count" "$paused"
    else
      printf '%-4s %-20s %10s\n' "$v" "$name" "no está"
    fi
  done
done
