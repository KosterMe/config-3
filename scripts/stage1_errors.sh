#!/bin/sh
# Этап 1: ошибки в аргументах ассемблера и в тексте программы.
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT" || exit 1

show() {
    echo "=== $1 ==="
    shift
    ./run.sh "$@"
    echo "exit code: $?"
}

show "No arguments"
show "Unknown tool" compile examples/spec_test.json
show "Missing output path" asm examples/spec_test.json
show "Too many arguments" asm examples/spec_test.json out/a.bin out/b.bin
show "Unknown option" asm examples/spec_test.json out/a.bin --verbose
show "Output equals source" asm examples/spec_test.json examples/spec_test.json
show "Source file not found" asm examples/missing.json out/a.bin
show "Source is a directory" asm examples out/a.bin
show "Output is a directory" asm examples/spec_test.json examples

for file in examples/errors/*.json; do
    show "$file" asm "$file" out/error.bin --test
done
