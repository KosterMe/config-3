package uvm;

import java.nio.file.Path;

/**
 * Тесты запуска инструментов из командной строки.
 */
public final class MainTest {

    private static final int EXIT_ERROR = 1;
    private static final int EXIT_USAGE = 2;

    private MainTest() {
    }

    /**
     * Запускает все тесты класса.
     */
    public static void run() {
        usage();
        assemblerTestMode();
        assemblerFileErrors();
        assemblerProgramError();
    }

    private static void usage() {
        Cli none = Cli.run();
        Check.equal("main: no tool code", EXIT_USAGE, none.code());
        Check.contains("main: no tool message", none.err(), "uvm: missing tool name");
        Check.contains("main: usage shown", none.err(), "usage: uvm asm");
        Cli unknown = Cli.run("compile");
        Check.equal("main: unknown tool code", EXIT_USAGE, unknown.code());
        Check.contains("main: unknown tool", unknown.err(), "uvm: unknown tool 'compile'");
        Cli help = Cli.run("--help");
        Check.equal("main: help code", 0, help.code());
        Check.contains("main: help text", help.out(), "usage: uvm asm");
        Cli badArgs = Cli.run("asm", "a.json");
        Check.equal("main: bad asm args code", EXIT_USAGE, badArgs.code());
        Check.contains("main: bad asm args", badArgs.err(), "uvm: missing output file path");
    }

    private static void assemblerTestMode() {
        Path output = TempFiles.path("spec.bin");
        Cli result = Cli.run("asm", "examples/spec_test.json", output.toString(), "--test");
        Check.equal("main: asm code", 0, result.code());
        Check.equal("main: asm test mode output", "A=52, B=313\nA=12, B=1006\nA=121, B=857\n"
                + "A=112, B=7\nTranslated commands: 4\n", result.out());
        Cli quiet = Cli.run("asm", "examples/spec_test.json", output.toString());
        Check.equal("main: asm normal mode output", "Translated commands: 4\n", quiet.out());
    }

    private static void assemblerFileErrors() {
        String path = Path.of("examples", "missing.json").toString();
        Cli missing = Cli.run("asm", path, "out.bin");
        Check.equal("main: missing source code", EXIT_ERROR, missing.code());
        Check.contains("main: missing source", missing.err(), "uvm: source file not found: " + path);
        Cli directory = Cli.run("asm", "examples", "out.bin");
        Check.contains("main: source is directory", directory.err(), "uvm: source file is a directory");
        Path latin1 = TempFiles.bytes("latin1.json", new byte[] {'[', (byte) 0xE9, ']'});
        Cli encoding = Cli.run("asm", latin1.toString(), "out.bin");
        Check.contains("main: not utf-8", encoding.err(), "source file is not a UTF-8 text file");
    }

    private static void assemblerProgramError() {
        Path source = TempFiles.text("bad.json", "[{\"op\": \"load_const\", \"value\": 40000}]");
        Cli result = Cli.run("asm", source.toString(), TempFiles.path("bad.bin").toString());
        Check.equal("main: program error code", EXIT_ERROR, result.code());
        Check.equal("main: program error message",
                "uvm: command 1 (load_const): operand \"value\" = 40000 is out of range 0..32767\n",
                result.err());
    }
}
