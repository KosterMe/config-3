#!/bin/sh
# Этап 4: побитовое «не» с сохранением результатов в память.
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT" || exit 1

echo "=== examples/not_demo.json ==="
cat examples/not_demo.json
echo "--- uvm asm ---"
./run.sh asm examples/not_demo.json out/not_demo.bin || exit 1
echo "--- uvm vm, addresses 0-9 ---"
./run.sh vm out/not_demo.bin out/not_demo_dump.json 0-9 || exit 1
echo "--- out/not_demo_dump.json ---"
cat out/not_demo_dump.json
