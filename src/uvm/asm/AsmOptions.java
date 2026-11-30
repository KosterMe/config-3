package uvm.asm;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import uvm.FileIo;
import uvm.UsageException;

/**
 * Аргументы командной строки ассемблера.
 *
 * @param source путь к исходному файлу с текстом программы
 * @param output путь к двоичному файлу-результату
 * @param testMode включён ли режим тестирования
 */
public record AsmOptions(Path source, Path output, boolean testMode) {

    /** Подсказка по запуску ассемблера. */
    public static final String USAGE = "uvm asm <source.json> <output.bin> [--test]";

    private static final Set<String> TEST_FLAGS = Set.of("--test", "-t");
    private static final int PATH_COUNT = 2;

    /**
     * Разбирает аргументы: два пути (исходный файл и файл-результат) и
     * необязательный флаг режима тестирования {@code --test} ({@code -t})
     * в любом месте.
     *
     * @param args аргументы командной строки
     * @return разобранные аргументы
     * @throws UsageException если аргументы заданы неверно
     */
    public static AsmOptions parse(String[] args) throws UsageException {
        List<String> paths = new ArrayList<>();
        boolean testMode = false;
        for (String arg : args) {
            if (TEST_FLAGS.contains(arg)) {
                testMode = true;
            } else if (arg.startsWith("-")) {
                throw new UsageException("unknown option '" + arg + "'");
            } else {
                paths.add(arg);
            }
        }
        if (paths.isEmpty()) {
            throw new UsageException("missing source file path");
        }
        if (paths.size() < PATH_COUNT) {
            throw new UsageException("missing output file path");
        }
        if (paths.size() > PATH_COUNT) {
            throw new UsageException("too many arguments");
        }
        Path source = FileIo.path(paths.get(0));
        Path output = FileIo.path(paths.get(1));
        FileIo.checkDifferent(source, output, "output file must differ from source file");
        return new AsmOptions(source, output, testMode);
    }
}
