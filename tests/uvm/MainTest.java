package uvm;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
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
        interpreterDump();
        interpreterErrors();
    }

    private static void usage() {
        Cli none = Cli.run();
        Check.equal("main: no tool code", EXIT_USAGE, none.code());
        Check.contains("main: no tool message", none.err(), "uvm: missing tool name");
        Check.contains("main: usage shown", none.err(), "usage: uvm asm");
        Check.contains("main: usage of vm", none.err(), "uvm vm <program.bin> <dump.json> <start-end>");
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

    private static void interpreterDump() {
        Path program = TempFiles.path("copy.bin");
        Cli.run("asm", "examples/copy_array.json", program.toString());
        Path dump = TempFiles.path("dumps/copy.json");
        Cli result = Cli.run("vm", program.toString(), dump.toString(), "13-21");
        Check.equal("main: vm code", 0, result.code());
        Check.equal("main: vm output", "Executed commands: 20\nMemory dump 13-21 saved to " + dump + "\n",
                result.out());
        String text = new String(read(dump), StandardCharsets.UTF_8).replace("\r\n", "\n");
        Check.equal("main: vm dump", "{\n  \"start\": 13,\n  \"end\": 21,\n  \"memory\": {\n"
                + "    \"13\": 1000,\n    \"14\": 32767,\n    \"15\": 0,\n    \"16\": 0,\n    \"17\": 0,\n"
                + "    \"18\": 0,\n    \"19\": 0,\n    \"20\": 5,\n    \"21\": 17\n  }\n}\n", text);
    }

    private static void interpreterErrors() {
        Path dump = TempFiles.path("error-dump.json");
        Cli range = Cli.run("vm", "p.bin", dump.toString(), "5-1");
        Check.equal("main: vm bad range code", EXIT_USAGE, range.code());
        Check.contains("main: vm bad range", range.err(), "uvm: invalid address range '5-1'");
        Cli missing = Cli.run("vm", TempFiles.path("missing.bin").toString(), dump.toString(), "0-1");
        Check.equal("main: vm missing program code", EXIT_ERROR, missing.code());
        Check.contains("main: vm missing program", missing.err(), "uvm: program file not found: ");
        Path bad = TempFiles.bytes("bad.bin", new byte[] {(byte) 0xB4, (byte) 0x9C, 0x00, 0x63});
        Cli opcode = Cli.run("vm", bad.toString(), dump.toString(), "0-1");
        Check.equal("main: vm unknown opcode", "uvm: unknown opcode 99 at offset 3\n", opcode.err());
        Path empty = TempFiles.text("stack.json", "[{\"op\": \"write_mem\", \"address\": 0}]");
        Path stack = TempFiles.path("stack.bin");
        Cli.run("asm", empty.toString(), stack.toString());
        Cli runtime = Cli.run("vm", stack.toString(), dump.toString(), "0-1");
        Check.equal("main: vm runtime error code", EXIT_ERROR, runtime.code());
        Check.equal("main: vm runtime error", "uvm: command 1 (write_mem) at offset 0: stack is empty\n",
                runtime.err());
        Check.isTrue("main: no dump after error", !Files.exists(dump));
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
