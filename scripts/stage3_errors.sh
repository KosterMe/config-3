#!/bin/sh
# Этап 3: ошибки в аргументах интерпретатора, в машинном коде и при выполнении.
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT" || exit 1

show() {
    echo "=== $1 ==="
    shift
    ./run.sh "$@"
    echo "exit code: $?"
}

./run.sh asm examples/copy_array.json out/copy_array.bin > /dev/null || exit 1
show "Missing dump path" vm out/copy_array.bin
show "Missing address range" vm out/copy_array.bin out/dump.json
show "Too many arguments" vm out/copy_array.bin out/dump.json 0-1 2-3
show "Dump equals program" vm out/copy_array.bin out/copy_array.bin 0-1
show "Invalid range format" vm out/copy_array.bin out/dump.json 10..24
show "Start greater than end" vm out/copy_array.bin out/dump.json 24-10
show "Range outside memory" vm out/copy_array.bin out/dump.json 0-65536
show "Program file not found" vm out/missing.bin out/dump.json 0-1
show "Dump path is a directory" vm out/copy_array.bin examples 0-1

printf '\264\234\000\143' > out/bad_opcode.bin
show "Unknown opcode: b4 9c 00 63" vm out/bad_opcode.bin out/dump.json 0-1
printf '\014\367' > out/truncated.bin
show "Truncated command: 0c f7" vm out/truncated.bin out/dump.json 0-1
printf '\264\234\200' > out/unused_bits.bin
show "Unused bits are set: b4 9c 80" vm out/unused_bits.bin out/dump.json 0-1

for file in examples/runtime_errors/*.json; do
    ./run.sh asm "$file" out/runtime.bin > /dev/null || exit 1
    show "$file" vm out/runtime.bin out/dump.json 0-1
done
