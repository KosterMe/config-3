package uvm.isa;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.StringJoiner;

/**
 * Перевод команд из промежуточного представления в машинный код.
 *
 * <p>Команда собирается в число: поле A занимает биты 0—6, поле B —
 * следующие биты. Число записывается в {@link Opcode#size()} байт, начиная
 * с младшего (little-endian), как в тестах спецификации УВМ.
 */
public final class Encoder {

    private static final int BYTE_MASK = 0xFF;

    private Encoder() {
    }

    /**
     * Кодирует одну команду.
     *
     * @param instruction команда
     * @return байты команды, их число равно размеру команды
     */
    public static byte[] encode(Instruction instruction) {
        Opcode opcode = instruction.opcode();
        long word = ((long) instruction.operand() << Opcode.CODE_BITS) | opcode.code();
        byte[] bytes = new byte[opcode.size()];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) (word >>> (Byte.SIZE * i));
        }
        return bytes;
    }

    /**
     * Кодирует программу: байты команд идут подряд без разделителей.
     *
     * @param program команды программы
     * @return машинный код программы
     */
    public static byte[] encode(List<Instruction> program) {
        ByteArrayOutputStream code = new ByteArrayOutputStream();
        for (Instruction instruction : program) {
            code.writeBytes(encode(instruction));
        }
        return code.toByteArray();
    }

    /**
     * Форматирует байты как в тестах спецификации УВМ.
     *
     * @param bytes байты
     * @return строка вида {@code 0xB4, 0x9C, 0x00}
     */
    public static String toHex(byte[] bytes) {
        StringJoiner joiner = new StringJoiner(", ");
        for (byte value : bytes) {
            joiner.add(String.format("0x%02X", value & BYTE_MASK));
        }
        return joiner.toString();
    }
}
