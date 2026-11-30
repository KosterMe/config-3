package uvm.vm;

import java.util.List;
import uvm.Check;
import uvm.UvmException;
import uvm.asm.AsmParser;
import uvm.isa.Encoder;

/**
 * Тесты команды побитового «не» (АЛУ).
 */
public final class NotCommandTest {

    private NotCommandTest() {
    }

    /**
     * Запускает все тесты класса.
     */
    public static void run() {
        values();
        offsets();
        addressFromMemory();
        popsAddress();
        errors();
    }

    private static void values() {
        Check.equal("not: 5", -6, invert(5));
        Check.equal("not: 0", -1, invert(0));
        Check.equal("not: 1", -2, invert(1));
        Check.equal("not: max constant", -32768, invert(32767));
        Check.equal("not: bit pattern", ~0x5555, invert(0x5555));
    }

    private static int invert(int value) {
        Machine machine = Programs.run("[{\"op\": \"load_const\", \"value\": " + value + "},"
                + "{\"op\": \"write_mem\", \"address\": 10},"
                + "{\"op\": \"load_const\", \"value\": 10}, {\"op\": \"not\", \"offset\": 1}]");
        Check.equal("not: source kept for " + value, value, Programs.cell(machine, 10));
        return Programs.cell(machine, 11);
    }

    private static void offsets() {
        Machine machine = Programs.run("[{\"op\": \"load_const\", \"value\": 9},"
                + "{\"op\": \"write_mem\", \"address\": 100},"
                + "{\"op\": \"load_const\", \"value\": 100}, {\"op\": \"not\", \"offset\": 63},"
                + "{\"op\": \"load_const\", \"value\": 163}, {\"op\": \"not\", \"offset\": 1},"
                + "{\"op\": \"load_const\", \"value\": 100}, {\"op\": \"not\", \"offset\": 0}]");
        Check.equal("not: max offset", -10, Programs.cell(machine, 163));
        Check.equal("not: double inversion", 9, Programs.cell(machine, 164));
        Check.equal("not: offset 0 inverts in place", -10, Programs.cell(machine, 100));
    }

    private static void addressFromMemory() {
        Machine machine = Programs.run("[{\"op\": \"load_const\", \"value\": 77},"
                + "{\"op\": \"write_mem\", \"address\": 5},"
                + "{\"op\": \"load_const\", \"value\": 5}, {\"op\": \"write_mem\", \"address\": 0},"
                + "{\"op\": \"read_mem\", \"address\": 0}, {\"op\": \"not\", \"offset\": 2}]");
        Check.equal("not: address read from memory", -78, Programs.cell(machine, 7));
    }

    private static void popsAddress() {
        Machine machine = Programs.run("[{\"op\": \"load_const\", \"value\": 42},"
                + "{\"op\": \"load_const\", \"value\": 3}, {\"op\": \"not\", \"offset\": 1}]");
        Check.equal("not: only address is popped", List.of(42), machine.stack());
        Check.equal("not: result written", -1, Programs.cell(machine, 4));
    }

    private static void errors() {
        Programs.fails("not: empty stack", "[{\"op\": \"not\", \"offset\": 1}]",
                "command 1 (not) at offset 0: stack is empty");
        Programs.fails("not: negative address", "[{\"op\": \"load_const\", \"value\": 0},"
                + "{\"op\": \"not\", \"offset\": 1}, {\"op\": \"read_mem\", \"address\": 1},"
                + "{\"op\": \"not\", \"offset\": 0}]",
                "command 4 (not) at offset 10: address -1 is outside data memory 0..65535");
        resultOutside();
    }

    private static void resultOutside() {
        try {
            byte[] code = Encoder.encode(AsmParser.parse("[{\"op\": \"load_const\", \"value\": 3},"
                    + "{\"op\": \"not\", \"offset\": 1}]"));
            new Machine(code, new DataMemory(4)).run();
            Check.isTrue("not: result outside memory: error expected", false);
        } catch (UvmException e) {
            Check.contains("not: result outside memory", e.getMessage(),
                    "command 2 (not) at offset 3: address 4 is outside data memory 0..3");
        }
    }
}
