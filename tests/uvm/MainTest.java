package uvm;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import uvm.isa.Encoder;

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
        assemblerWritesBinary();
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
        Check.equal("main: asm test mode output", "0xB4, 0x9C, 0x00\n0x0C, 0xF7, 0x01, 0x00, 0x00\n"
                + "0xF9, 0xAC, 0x01, 0x00, 0x00\n0xF0, 0x03\nAssembled commands: 4 (15 bytes)\n", result.out());
        Cli quiet = Cli.run("asm", "examples/spec_test.json", output.toString());
        Check.equal("main: asm normal mode output", "Assembled commands: 4 (15 bytes)\n", quiet.out());
    }

    private static void assemblerWritesBinary() {
        Path output = TempFiles.path("new/dir/spec.bin");
        Cli result = Cli.run("asm", "examples/spec_test.json", output.toString());
        Check.equal("main: asm creates directories", 0, result.code());
        Check.equal("main: binary file content", "0xB4, 0x9C, 0x00, 0x0C, 0xF7, 0x01, 0x00, 0x00, "
                + "0xF9, 0xAC, 0x01, 0x00, 0x00, 0xF0, 0x03", Encoder.toHex(read(output)));
        Path empty = TempFiles.text("empty.json", "[]");
        Cli emptyResult = Cli.run("asm", empty.toString(), TempFiles.path("empty.bin").toString());
        Check.equal("main: empty program output", "Assembled commands: 0 (0 bytes)\n", emptyResult.out());
        Check.equal("main: empty binary", 0, read(TempFiles.path("empty.bin")).length);
        Cli directory = Cli.run("asm", "examples/spec_test.json", "examples");
        Check.equal("main: output is directory code", EXIT_ERROR, directory.code());
        Check.contains("main: output is directory", directory.err(), "uvm: output file is a directory: examples");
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

    private static byte[] read(Path file) {
        try {
            return Files.readAllBytes(file);
        } catch (IOException e) {
            Check.isTrue("main: cannot read " + file, false);
            return new byte[0];
        }
    }
}
