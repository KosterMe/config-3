package uvm.vm;

import java.math.BigInteger;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import uvm.FileIo;
import uvm.UsageException;

/**
 * Аргументы командной строки интерпретатора.
 *
 * @param program путь к двоичному файлу с ассемблированной программой
 * @param dump путь к файлу для дампа памяти
 * @param start первый адрес диапазона дампа
 * @param end последний адрес диапазона дампа (включительно)
 */
public record VmOptions(Path program, Path dump, int start, int end) {

    /** Подсказка по запуску интерпретатора. */
    public static final String USAGE = "uvm vm <program.bin> <dump.json> <start-end>";

    private static final List<String> MISSING =
            List.of("missing program file path", "missing dump file path", "missing address range");
    private static final Pattern RANGE = Pattern.compile("([0-9]+)-([0-9]+)");
    private static final BigInteger LAST_ADDRESS = BigInteger.valueOf(DataMemory.DEFAULT_SIZE - 1);

    /**
     * Разбирает аргументы: путь к программе, путь к дампу и диапазон адресов
     * вида {@code START-END} (оба адреса включительно).
     *
     * @param args аргументы командной строки
     * @return разобранные аргументы
     * @throws UsageException если аргументы заданы неверно
     */
    public static VmOptions parse(String[] args) throws UsageException {
        if (args.length < MISSING.size()) {
            throw new UsageException(MISSING.get(args.length));
        }
        if (args.length > MISSING.size()) {
            throw new UsageException("too many arguments");
        }
        Path program = FileIo.path(args[0]);
        Path dump = FileIo.path(args[1]);
        FileIo.checkDifferent(program, dump, "dump file must differ from program file");
        String range = args[2];
        Matcher matcher = RANGE.matcher(range);
        if (!matcher.matches()) {
            throw new UsageException("invalid address range '" + range + "', expected START-END, e.g. 0-15");
        }
        int start = address(matcher.group(1), range);
        int end = address(matcher.group(2), range);
        if (start > end) {
            throw new UsageException("invalid address range '" + range + "': start is greater than end");
        }
        return new VmOptions(program, dump, start, end);
    }

    private static int address(String digits, String range) throws UsageException {
        BigInteger value = new BigInteger(digits);
        if (value.compareTo(LAST_ADDRESS) > 0) {
            throw new UsageException("address range '" + range + "' is outside data memory 0.."
                    + LAST_ADDRESS);
        }
        return value.intValue();
    }
}
