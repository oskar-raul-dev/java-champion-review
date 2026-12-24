#!/usr/bin/env bash
# Qué herramientas entran y salen del bin/ de cada JDK, y cuánto crecieron las que quedan.
#
#   22-cli-labs/scripts/cli/compare.sh         (~10 s)
source "$(dirname "$0")/../jdks.sh"
compile8 "$here/../debug/Trouble.java"

list() { ls "$1/bin" | grep -vE '^(java-rmi\.cgi|.*\.(dll|exe))$' | sort; }

previous=""
for home in "${homes[@]}"; do
  list "$home" >"$work/now"
  echo "== JDK $(major "$home") · $(wc -l <"$work/now" | tr -d ' ') herramientas"
  if [[ -n "$previous" ]]; then
    echo "   entran: $(comm -13 "$work/before" "$work/now" | tr '\n' ' ')"
    echo "   salen:  $(comm -23 "$work/before" "$work/now" | tr '\n' ' ')"
  fi
  cp "$work/now" "$work/before"; previous="$home"

  if "$home/bin/java" --list-modules >"$work/modules" 2>/dev/null; then
    echo "   módulos: $(grep -c '^java\.' "$work/modules") java.* y $(grep -c '^jdk\.' "$work/modules") jdk.*"
  else
    echo "   módulos: no hay (rt.jar)"
  fi
  # Las órdenes dependen de la JVM que contesta: hace falta una viva
  "$home/bin/java" -cp "$work/classes" Trouble deadlock & pid=$!
  : >"$work/jcmd"
  for _ in $(seq 1 50); do
    "$home/bin/jcmd" "$pid" help 2>/dev/null | grep -E '^[A-Z][A-Za-z]+\.[A-Za-z_]+' | sort >"$work/jcmd" || true
    [[ -s "$work/jcmd" ]] && break
    sleep 0.2
  done
  kill "$pid" 2>/dev/null || true; wait "$pid" 2>/dev/null || true
  echo "   órdenes de jcmd: $(wc -l <"$work/jcmd" | tr -d ' ')"
  if [[ -x "$home/bin/jfr" ]]; then
    echo "   jfr: $("$home/bin/jfr" help 2>/dev/null | grep -oE '^ +jfr [a-z]+' | awk '{print $2}' | sort -u | tr '\n' ' ')"
  fi
done
