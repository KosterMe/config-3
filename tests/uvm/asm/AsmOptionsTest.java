package uvm.asm;

import java.nio.file.Path;
import uvm.Check;
import uvm.UsageException;

/**
 * Тесты разбора аргументов командной строки ассемблера.
 */
public final class AsmOptionsTest {

    private AsmOptionsTest() {
    }

    /**
     * Запускает все тесты класса.
     */
    public static void run() {
        paths();
        testFlag();
        errors();
    }

    private static void paths() {
        AsmOptions options = parse("prog.json", "out/prog.bin");
        Check.equal("asm args: source", Path.of("prog.json"), options.source());
        Check.equal("asm args: output", Path.of("out/prog.bin"), options.output());
        Check.isTrue("asm args: test mode off", !options.testMode());
    }

    private static void testFlag() {
        Check.isTrue("asm args: --test last", parse("a.json", "a.bin", "--test").testMode());
        Check.isTrue("asm args: --test first", parse("--test", "a.json", "a.bin").testMode());
        Check.isTrue("asm args: -t", parse("a.json", "-t", "a.bin").testMode());
        Check.equal("asm args: flag is not a path", Path.of("a.bin"),
                parse("a.json", "--test", "a.bin").output());
    }

    private static void errors() {
        error("asm args: no arguments", "missing source file path");
        error("asm args: no output", "missing output file path", "a.json");
        error("asm args: only flag", "missing source file path", "--test");
        error("asm args: too many", "too many arguments", "a.json", "a.bin", "c.bin");
        error("asm args: unknown option", "unknown option '--fast'", "a.json", "a.bin", "--fast");
        error("asm args: same file", "output file must differ from source file", "a.json", "./a.json");
    }

    private static AsmOptions parse(String... args) {
        try {
            return AsmOptions.parse(args);
        } catch (UsageException e) {
            Check.isTrue("asm args: unexpected error: " + e.getMessage(), false);
            return new AsmOptions(Path.of(""), Path.of(""), false);
        }
    }

    private static void error(String name, String message, String... args) {
        try {
            AsmOptions.parse(args);
            Check.isTrue(name + ": error expected", false);
        } catch (UsageException e) {
            Check.equal(name, message, e.getMessage());
        }
    }
}
