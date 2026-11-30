#!/bin/sh
# Этап 1: программа с тестами из спецификации УВМ и её промежуточное представление.
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT" || exit 1

echo "=== examples/spec_test.json ==="
cat examples/spec_test.json
echo "--- uvm asm --test ---"
./run.sh asm examples/spec_test.json out/spec_test.bin --test
echo "exit code: $?"
