package uvm.isa;

import uvm.Check;

/**
 * Тесты таблицы команд и промежуточного представления.
 */
public final class InstructionTest {

    private InstructionTest() {
    }

    /**
     * Запускает все тесты класса.
     */
    public static void run() {
        specification();
        lookup();
        fields();
        operandRange();
    }

    private static void specification() {
        check(Opcode.LOAD_CONST, 52, 3, 32767L);
        check(Opcode.READ_MEM, 12, 5, 2147483647L);
        check(Opcode.WRITE_MEM, 121, 5, 2147483647L);
        check(Opcode.NOT, 112, 2, 63L);
        for (Opcode opcode : Opcode.values()) {
            int usedBits = Opcode.CODE_BITS + opcode.operandBits();
            Check.isTrue("isa: " + opcode.mnemonic() + " fits in its size",
                    usedBits <= opcode.size() * Byte.SIZE);
        }
    }

    private static void check(Opcode opcode, int code, int size, long maxOperand) {
        String name = "isa: " + opcode.mnemonic();
        Check.equal(name + " code", code, opcode.code());
        Check.equal(name + " size", size, opcode.size());
        Check.equal(name + " max operand", maxOperand, opcode.maxOperand());
    }

    private static void lookup() {
        Check.equal("isa: by mnemonic", Opcode.WRITE_MEM, Opcode.byMnemonic("write_mem").orElse(null));
        Check.isTrue("isa: unknown mnemonic", Opcode.byMnemonic("add").isEmpty());
        Check.isTrue("isa: mnemonic is case sensitive", Opcode.byMnemonic("NOT").isEmpty());
        Check.equal("isa: mnemonics", "load_const, read_mem, write_mem, not", Opcode.mnemonics());
    }

    private static void fields() {
        Instruction instruction = new Instruction(Opcode.LOAD_CONST, 313);
        Check.equal("ir: fields", "A=52, B=313", instruction.fields());
        Check.equal("ir: to string", "load_const(A=52, B=313)", instruction.toString());
        Check.equal("ir: equality", new Instruction(Opcode.NOT, 7), new Instruction(Opcode.NOT, 7));
    }

    private static void operandRange() {
        Check.equal("ir: max address", Integer.MAX_VALUE,
                new Instruction(Opcode.READ_MEM, Integer.MAX_VALUE).operand());
        rejects("ir: negative operand", Opcode.LOAD_CONST, -1);
        rejects("ir: constant too big", Opcode.LOAD_CONST, 32768);
        rejects("ir: offset too big", Opcode.NOT, 64);
    }

    private static void rejects(String name, Opcode opcode, int operand) {
        try {
            new Instruction(opcode, operand);
            Check.isTrue(name, false);
        } catch (IllegalArgumentException e) {
            Check.contains(name, e.getMessage(), "out of range");
        }
    }
}
