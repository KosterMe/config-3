#!/bin/sh
# Этап 5: поэлементное побитовое «не» над вектором длины 6, результат — новый вектор.
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT" || exit 1

# Проверяет по дампу, что dst[i] = ~src[i] = -src[i] - 1 для всех 6 элементов.
verify() {
    awk -v src="$2" -v dst="$3" -F '[": ,]+' '
        /^    "/ { mem[$2] = $3 }
        END {
            ok = 1
            for (i = 0; i < 6; i++) {
                x = mem[src + i]; y = mem[dst + i]
                good = (y == -x - 1)
                if (!good) ok = 0
                printf "  mem[%d] = %d  ->  mem[%d] = %d  %s\n", src + i, x, dst + i, y, good ? "ok" : "WRONG"
            }
            print ok ? "dump matches the task: every element is inverted" : "dump does NOT match the task"
            exit !ok
        }' "$1"
}

task() {
    name=$(basename "$1" .json)
    echo "=== $1: vector $2..$(($2 + 5)) -> new vector $3..$(($3 + 5)) ==="
    ./run.sh asm "$1" "out/$name.bin" || exit 1
    ./run.sh vm "out/$name.bin" "out/${name}_dump.json" "$2-$(($3 + 5))" || exit 1
    cat "out/${name}_dump.json"
    verify "out/${name}_dump.json" "$2" "$3" || exit 1
}

task examples/not_vector.json 100 106
task examples/vectors/small.json 0 6
task examples/vectors/bits.json 1000 1010
task examples/vectors/high.json 32762 32768
