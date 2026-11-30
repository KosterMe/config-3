package uvm.isa;

import java.util.List;
import uvm.Check;
import uvm.UvmException;

/**
 * Тесты перевода машинного кода в промежуточное представление.
 */
public final class DecoderTest {

    private DecoderTest() {
    }

    /**
     * Запускает все тесты класса.
     */
    public static void run() {
        specificationTests();
        roundTrip();
        offsets();
        errors();
    }

    private static void specificationTests() {
        check("decode: load_const", bytes(0xB4, 0x9C, 0x00), new Instruction(Opcode.LOAD_CONST, 313));
        check("decode: read_mem", bytes(0x0C, 0xF7, 0x01, 0x00, 0x00), new Instruction(Opcode.READ_MEM, 1006));
        check("decode: write_mem", bytes(0xF9, 0xAC, 0x01, 0x00, 0x00), new Instruction(Opcode.WRITE_MEM, 857));
        check("decode: not", bytes(0xF0, 0x03), new Instruction(Opcode.NOT, 7));
    }

    private static void roundTrip() {
        for (Opcode opcode : Opcode.values()) {
            for (long operand : List.of(0L, 1L, opcode.maxOperand() / 3, opcode.maxOperand())) {
                Instruction instruction = new Instruction(opcode, (int) operand);
                check("decode: round trip " + instruction, Encoder.encode(instruction), instruction);
            }
        }
    }

    private static void offsets() {
        byte[] code = Encoder.encode(List.of(new Instruction(Opcode.NOT, 5),
                new Instruction(Opcode.LOAD_CONST, 9), new Instruction(Opcode.WRITE_MEM, 3)));
        Check.equal("decode: second command", new Instruction(Opcode.LOAD_CONST, 9), decode(code, 2));
        Check.equal("decode: third command", new Instruction(Opcode.WRITE_MEM, 3), decode(code, 5));
    }

    private static void errors() {
        error("decode: unknown opcode", bytes(0x63), "unknown opcode 99 at offset 0");
        error("decode: opcode uses 7 bits", bytes(0xFF, 0x00), "unknown opcode 127 at offset 0");
        error("decode: truncated", bytes(0x0C, 0xF7), "truncated command read_mem at offset 0: needs 5 bytes, 2 left");
        error("decode: unused bits", bytes(0xB4, 0x9C, 0x80),
                "invalid command load_const at offset 0: unused high bits must be zero");
        error("decode: unused bits of not", bytes(0xF0, 0x20), "invalid command not");
    }

    private static byte[] bytes(int... values) {
        byte[] result = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            result[i] = (byte) values[i];
        }
        return result;
    }

    private static void check(String name, byte[] code, Instruction expected) {
        Check.equal(name, expected, decode(code, 0));
    }

    private static Instruction decode(byte[] code, int offset) {
        try {
            return Decoder.decode(code, offset);
        } catch (UvmException e) {
            Check.isTrue("decode: unexpected error: " + e.getMessage(), false);
            return null;
        }
    }

    private static void error(String name, byte[] code, String message) {
        try {
            Decoder.decode(code, 0);
            Check.isTrue(name + ": error expected", false);
        } catch (UvmException e) {
            Check.contains(name, e.getMessage(), message);
        }
    }
}
