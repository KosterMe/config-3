#!/bin/sh
# Сборка и запуск инструментов УВМ. Аргументы передаются программе.
# Исходники компилируются, только если они изменились с прошлой сборки.
ROOT="$(cd "$(dirname "$0")" && pwd)"
STAMP="$ROOT/out/classes/.built"
if [ ! -f "$STAMP" ] || [ -n "$(find "$ROOT/src" -newer "$STAMP" | head -n 1)" ]; then
    javac -encoding UTF-8 -d "$ROOT/out/classes" -sourcepath "$ROOT/src" \
        "$ROOT/src/uvm/Main.java" || exit 1
    touch "$STAMP"
fi
java -cp "$ROOT/out/classes" uvm.Main "$@"
