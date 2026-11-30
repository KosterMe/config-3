package uvm.isa;

import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Команды учебной виртуальной машины (УВМ), вариант №1.
 *
 * <p>Поле A (биты 0—6) — код операции. Поле B начинается с бита 7, его
 * ширина и размер команды в байтах зависят от команды.
 */
public enum Opcode {

    /** Загрузка константы: B (биты 7—21) помещается на вершину стека. */
    LOAD_CONST("load_const", 52, 3, 15, "value"),

    /** Чтение значения из памяти: значение по адресу B (биты 7—37) помещается на стек. */
    READ_MEM("read_mem", 12, 5, 31, "address"),

    /** Запись значения в память: элемент с вершины стека записывается по адресу B (биты 7—37). */
    WRITE_MEM("write_mem", 121, 5, 31, "address"),

    /**
     * Побитовое «не»: со стека снимается адрес, значение по нему инвертируется
     * и записывается по адресу «снятый адрес + B» (смещение, биты 7—12).
     */
    NOT("not", 112, 2, 6, "offset");

    /** Ширина поля A (код операции) в битах. */
    public static final int CODE_BITS = 7;

    private final String mnemonic;
    private final int code;
    private final int size;
    private final int operandBits;
    private final String operandName;

    Opcode(String mnemonic, int code, int size, int operandBits, String operandName) {
        this.mnemonic = mnemonic;
        this.code = code;
        this.size = size;
        this.operandBits = operandBits;
        this.operandName = operandName;
    }

    /**
     * Ищет команду по мнемонике языка ассемблера.
     *
     * @param mnemonic мнемоника, например {@code load_const}
     * @return команда или пустое значение, если мнемоника неизвестна
     */
    public static Optional<Opcode> byMnemonic(String mnemonic) {
        return Arrays.stream(values()).filter(op -> op.mnemonic.equals(mnemonic)).findFirst();
    }

    /**
     * Ищет команду по коду операции (значению поля A).
     *
     * @param code код операции
     * @return команда или пустое значение, если код неизвестен
     */
    public static Optional<Opcode> byCode(int code) {
        return Arrays.stream(values()).filter(op -> op.code == code).findFirst();
    }

    /**
     * Перечисляет мнемоники всех команд через запятую.
     *
     * @return список мнемоник
     */
    public static String mnemonics() {
        return Arrays.stream(values()).map(Opcode::mnemonic).collect(Collectors.joining(", "));
    }

    /**
     * Возвращает мнемонику команды в языке ассемблера.
     *
     * @return мнемоника
     */
    public String mnemonic() {
        return mnemonic;
    }

    /**
     * Возвращает код операции (значение поля A).
     *
     * @return код операции
     */
    public int code() {
        return code;
    }

    /**
     * Возвращает размер команды в байтах.
     *
     * @return размер команды
     */
    public int size() {
        return size;
    }

    /**
     * Возвращает ширину поля B в битах.
     *
     * @return число бит операнда
     */
    public int operandBits() {
        return operandBits;
    }

    /**
     * Возвращает имя операнда (поля B) в языке ассемблера.
     *
     * @return {@code value}, {@code address} или {@code offset}
     */
    public String operandName() {
        return operandName;
    }

    /**
     * Возвращает наибольшее значение, которое помещается в поле B.
     *
     * @return наибольшее значение операнда
     */
    public long maxOperand() {
        return (1L << operandBits) - 1;
    }
}
