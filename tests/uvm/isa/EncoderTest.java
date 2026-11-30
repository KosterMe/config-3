package uvm.isa;

import java.util.List;
import uvm.Check;

/**
 * Тесты перевода команд в машинный код.
 */
public final class EncoderTest {

    private EncoderTest() {
    }

    /**
     * Запускает все тесты класса.
     */
    public static void run() {
        specificationTests();
        sizes();
        limits();
        program();
        hexFormat();
    }

    private static void specificationTests() {
        check("encode: load_const 313", Opcode.LOAD_CONST, 313, "0xB4, 0x9C, 0x00");
        check("encode: read_mem 1006", Opcode.READ_MEM, 1006, "0x0C, 0xF7, 0x01, 0x00, 0x00");
        check("encode: write_mem 857", Opcode.WRITE_MEM, 857, "0xF9, 0xAC, 0x01, 0x00, 0x00");
        check("encode: not 7", Opcode.NOT, 7, "0xF0, 0x03");
    }

    private static void sizes() {
        for (Opcode opcode : Opcode.values()) {
            Check.equal("encode: size of " + opcode.mnemonic(), opcode.size(),
                    Encoder.encode(new Instruction(opcode, 0)).length);
        }
    }

    private static void limits() {
        check("encode: zero operand", Opcode.LOAD_CONST, 0, "0x34, 0x00, 0x00");
        check("encode: max constant", Opcode.LOAD_CONST, 32767, "0xB4, 0xFF, 0x3F");
        check("encode: max address", Opcode.WRITE_MEM, Integer.MAX_VALUE, "0xF9, 0xFF, 0xFF, 0xFF, 0x3F");
        check("encode: max offset", Opcode.NOT, 63, "0xF0, 0x1F");
    }

    private static void program() {
        byte[] code = Encoder.encode(List.of(new Instruction(Opcode.LOAD_CONST, 313),
                new Instruction(Opcode.READ_MEM, 1006), new Instruction(Opcode.WRITE_MEM, 857),
                new Instruction(Opcode.NOT, 7)));
        Check.equal("encode: specification program", "0xB4, 0x9C, 0x00, 0x0C, 0xF7, 0x01, 0x00, 0x00, "
                + "0xF9, 0xAC, 0x01, 0x00, 0x00, 0xF0, 0x03", Encoder.toHex(code));
        Check.equal("encode: empty program", 0, Encoder.encode(List.of()).length);
    }

    private static void hexFormat() {
        Check.equal("hex: format", "0x00, 0x0A, 0xFF", Encoder.toHex(new byte[] {0, 10, -1}));
        Check.equal("hex: empty", "", Encoder.toHex(new byte[0]));
    }

    private static void check(String name, Opcode opcode, int operand, String expected) {
        Check.equal(name, expected, Encoder.toHex(Encoder.encode(new Instruction(opcode, operand))));
    }
}
