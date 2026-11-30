package uvm.isa;

import java.util.Objects;

/**
 * Промежуточное представление команды УВМ: код операции (поле A) и операнд (поле B).
 *
 * @param opcode команда
 * @param operand значение поля B
 */
public record Instruction(Opcode opcode, int operand) {

    /**
     * Создаёт команду и проверяет, что операнд помещается в поле B.
     *
     * @param opcode команда
     * @param operand значение поля B
     */
    public Instruction {
        Objects.requireNonNull(opcode, "opcode");
        if (operand < 0 || operand > opcode.maxOperand()) {
            throw new IllegalArgumentException("operand " + operand + " of " + opcode.mnemonic()
                    + " is out of range 0.." + opcode.maxOperand());
        }
    }

    /**
     * Возвращает поля команды в формате теста из спецификации УВМ.
     *
     * @return строка вида {@code A=52, B=313}
     */
    public String fields() {
        return "A=" + opcode.code() + ", B=" + operand;
    }

    @Override
    public String toString() {
        return opcode.mnemonic() + "(" + fields() + ")";
    }
}
