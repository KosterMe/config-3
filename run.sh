#!/bin/sh
# Сборка и запуск ассемблера УВМ. Аргументы передаются программе.
ROOT="$(cd "$(dirname "$0")" && pwd)"
javac -encoding UTF-8 -d "$ROOT/out/classes" -sourcepath "$ROOT/src" \
    "$ROOT/src/uvm/Main.java" || exit 1
java -cp "$ROOT/out/classes" uvm.Main "$@"
