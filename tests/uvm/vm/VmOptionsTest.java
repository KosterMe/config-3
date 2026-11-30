package uvm.vm;

import java.nio.file.Path;
import uvm.Check;
import uvm.UsageException;

/**
 * Тесты разбора аргументов командной строки интерпретатора.
 */
public final class VmOptionsTest {

    private VmOptionsTest() {
    }

    /**
     * Запускает все тесты класса.
     */
    public static void run() {
        valid();
        errors();
    }

    private static void valid() {
        VmOptions options = parse("prog.bin", "out/dump.json", "10-24");
        Check.equal("vm args: program", Path.of("prog.bin"), options.program());
        Check.equal("vm args: dump", Path.of("out/dump.json"), options.dump());
        Check.equal("vm args: start", 10, options.start());
        Check.equal("vm args: end", 24, options.end());
        Check.equal("vm args: single cell", 7, parse("p.bin", "d.json", "7-7").end());
        Check.equal("vm args: whole memory", 65535, parse("p.bin", "d.json", "0-65535").end());
        Check.equal("vm args: leading zeros", 8, parse("p.bin", "d.json", "007-008").end());
    }

    private static void errors() {
        error("vm args: nothing", "missing program file path");
        error("vm args: no dump", "missing dump file path", "p.bin");
        error("vm args: no range", "missing address range", "p.bin", "d.json");
        error("vm args: too many", "too many arguments", "p.bin", "d.json", "0-1", "x");
        error("vm args: same file", "dump file must differ from program file", "p.bin", "p.bin", "0-1");
        String format = "', expected START-END, e.g. 0-15";
        error("vm args: dots", "invalid address range '0..15" + format, "p.bin", "d.json", "0..15");
        error("vm args: one number", "invalid address range '15" + format, "p.bin", "d.json", "15");
        error("vm args: negative", "invalid address range '-1-5" + format, "p.bin", "d.json", "-1-5");
        error("vm args: reversed", "invalid address range '24-10': start is greater than end",
                "p.bin", "d.json", "24-10");
        error("vm args: outside memory", "address range '0-65536' is outside data memory 0..65535",
                "p.bin", "d.json", "0-65536");
        error("vm args: huge number", "address range '0-99999999999999999999' is outside data memory 0..65535",
                "p.bin", "d.json", "0-99999999999999999999");
    }

    private static VmOptions parse(String... args) {
        try {
            return VmOptions.parse(args);
        } catch (UsageException e) {
            Check.isTrue("vm args: unexpected error: " + e.getMessage(), false);
            return new VmOptions(Path.of(""), Path.of(""), -1, -1);
        }
    }

    private static void error(String name, String message, String... args) {
        try {
            VmOptions.parse(args);
            Check.isTrue(name + ": error expected", false);
        } catch (UsageException e) {
            Check.equal(name, message, e.getMessage());
        }
    }
}
