#!/bin/sh
# Этап 3: программа копирования массива с адресов 10..14 на адреса 20..24.
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT" || exit 1

echo "=== examples/copy_array.json ==="
cat examples/copy_array.json
echo "--- uvm asm ---"
./run.sh asm examples/copy_array.json out/copy_array.bin || exit 1
echo "--- uvm vm, addresses 10-24 ---"
./run.sh vm out/copy_array.bin out/copy_array_dump.json 10-24 || exit 1
echo "--- out/copy_array_dump.json ---"
cat out/copy_array_dump.json
