package uvm.isa;

import uvm.UvmException;

/**
 * Перевод машинного кода в промежуточное представление (обратно к {@link Encoder}).
 */
public final class Decoder {

    private static final int CODE_MASK = (1 << Opcode.CODE_BITS) - 1;
    private static final int BYTE_MASK = 0xFF;

    private Decoder() {
    }

    /**
     * Декодирует команду, которая начинается с байта {@code offset}.
     *
     * <p>Код операции берётся из младших 7 бит первого байта, по нему
     * определяется размер команды и ширина поля B.
     *
     * @param code машинный код программы
     * @param offset смещение первого байта команды
     * @return команда в промежуточном представлении
     * @throws UvmException если код операции неизвестен, команда обрезана
     *         или неиспользуемые старшие биты не равны нулю
     */
    public static Instruction decode(byte[] code, int offset) throws UvmException {
        int value = code[offset] & CODE_MASK;
        Opcode opcode = Opcode.byCode(value).orElseThrow(() ->
                new UvmException("unknown opcode " + value + " at offset " + offset));
        int left = code.length - offset;
        if (left < opcode.size()) {
            throw new UvmException("truncated command " + opcode.mnemonic() + " at offset " + offset
                    + ": needs " + opcode.size() + " bytes, " + left + " left");
        }
        long word = 0;
        for (int i = opcode.size() - 1; i >= 0; i--) {
            word = (word << Byte.SIZE) | (code[offset + i] & BYTE_MASK);
        }
        long operand = word >>> Opcode.CODE_BITS;
        if (operand > opcode.maxOperand()) {
            throw new UvmException("invalid command " + opcode.mnemonic() + " at offset " + offset
                    + ": unused high bits must be zero");
        }
        return new Instruction(opcode, (int) operand);
    }
}
