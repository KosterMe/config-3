#!/bin/sh
# Этап 2: машинный код программы с тестами из спецификации УВМ.
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT" || exit 1

echo "=== examples/spec_test.json ==="
cat examples/spec_test.json
echo "--- uvm asm --test ---"
./run.sh asm examples/spec_test.json out/spec_test.bin --test
echo "exit code: $?"

echo "--- out/spec_test.bin ---"
actual=$(od -An -tx1 -v out/spec_test.bin | tr -s ' \n' '  ' | sed 's/^ //; s/ $//')
expected="b4 9c 00 0c f7 01 00 00 f9 ac 01 00 00 f0 03"
echo "file:          $actual"
echo "specification: $expected"
if [ "$actual" = "$expected" ]; then
    echo "binary file matches the specification tests"
else
    echo "binary file does NOT match the specification tests"
    exit 1
fi
