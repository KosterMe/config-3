package uvm.vm;

import java.util.List;
import uvm.Check;

/**
 * Тесты выполнения команд загрузки константы, чтения и записи памяти.
 */
public final class MachineTest {

    private MachineTest() {
    }

    /**
     * Запускает все тесты класса.
     */
    public static void run() {
        loadConst();
        writeMemory();
        readMemory();
        stackOrder();
        emptyProgram();
        memoryIsSeparate();
        dataMemory();
        errors();
    }

    private static void loadConst() {
        Machine machine = Programs.run("[{\"op\": \"load_const\", \"value\": 313},"
                + "{\"op\": \"load_const\", \"value\": 32767}]");
        Check.equal("vm: load_const pushes", List.of(32767, 313), machine.stack());
        Check.equal("vm: executed", 2, machine.executed());
    }

    private static void writeMemory() {
        Machine machine = Programs.run("[{\"op\": \"load_const\", \"value\": 313},"
                + "{\"op\": \"write_mem\", \"address\": 857}]");
        Check.equal("vm: write_mem stores", 313, Programs.cell(machine, 857));
        Check.equal("vm: write_mem pops", List.of(), machine.stack());
        Check.equal("vm: other cells are zero", 0, Programs.cell(machine, 856));
    }

    private static void readMemory() {
        Machine machine = Programs.run("[{\"op\": \"load_const\", \"value\": 42},"
                + "{\"op\": \"write_mem\", \"address\": 1006},"
                + "{\"op\": \"read_mem\", \"address\": 1006},"
                + "{\"op\": \"read_mem\", \"address\": 7}]");
        Check.equal("vm: read_mem pushes", List.of(0, 42), machine.stack());
        Check.equal("vm: read_mem keeps memory", 42, Programs.cell(machine, 1006));
    }

    private static void stackOrder() {
        Machine machine = Programs.run("[{\"op\": \"load_const\", \"value\": 1},"
                + "{\"op\": \"load_const\", \"value\": 2},"
                + "{\"op\": \"write_mem\", \"address\": 0},"
                + "{\"op\": \"write_mem\", \"address\": 1}]");
        Check.equal("vm: top of stack written first", List.of(2, 1), Programs.cells(machine, 0, 2));
    }

    private static void emptyProgram() {
        Machine machine = Programs.run("[]");
        Check.equal("vm: empty program", 0, machine.executed());
        Check.equal("vm: empty program memory", 0, Programs.cell(machine, 0));
    }

    private static void memoryIsSeparate() {
        Machine machine = Programs.run("[{\"op\": \"read_mem\", \"address\": 0},"
                + "{\"op\": \"read_mem\", \"address\": 1}]");
        Check.equal("vm: code is not in data memory", List.of(0, 0), machine.stack());
    }

    private static void dataMemory() {
        DataMemory memory = new DataMemory(DataMemory.DEFAULT_SIZE);
        Check.equal("memory: size", 65536, memory.size());
        try {
            memory.write(65535, -7);
            Check.equal("memory: last cell", -7, memory.read(65535));
        } catch (VmException e) {
            Check.isTrue("memory: unexpected error " + e.getMessage(), false);
        }
        memoryError("memory: negative address", memory, -1);
        memoryError("memory: after the end", memory, 65536);
    }

    private static void memoryError(String name, DataMemory memory, long address) {
        try {
            memory.read(address);
            Check.isTrue(name + ": error expected", false);
        } catch (VmException e) {
            Check.equal(name, "address " + address + " is outside data memory 0..65535", e.getMessage());
        }
    }

    private static void errors() {
        Programs.fails("vm: stack is empty", "[{\"op\": \"load_const\", \"value\": 1},"
                + "{\"op\": \"write_mem\", \"address\": 0}, {\"op\": \"write_mem\", \"address\": 1}]",
                "command 3 (write_mem) at offset 8: stack is empty");
        Programs.fails("vm: read outside memory", "[{\"op\": \"read_mem\", \"address\": 65536}]",
                "command 1 (read_mem) at offset 0: address 65536 is outside data memory 0..65535");
        Programs.fails("vm: write outside memory", "[{\"op\": \"load_const\", \"value\": 1},"
                + "{\"op\": \"write_mem\", \"address\": 2147483647}]",
                "command 2 (write_mem) at offset 3: address 2147483647 is outside data memory");
        Programs.fails("vm: not is not implemented yet", "[{\"op\": \"load_const\", \"value\": 0},"
                + "{\"op\": \"not\", \"offset\": 1}]", "command 2 (not) at offset 3: command is not implemented yet");
    }
}
