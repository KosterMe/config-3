package uvm.vm;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import uvm.UvmException;
import uvm.isa.Decoder;
import uvm.isa.Instruction;

/**
 * Учебная виртуальная машина: память команд, память данных и стек.
 *
 * <p>Цикл интерпретации: команда читается из памяти команд по счётчику
 * команд, переводится в промежуточное представление и выполняется, затем
 * счётчик переходит к следующей команде. Программа завершается, когда
 * счётчик доходит до конца машинного кода.
 */
public final class Machine {

    private final byte[] code;
    private final DataMemory memory;
    private final Deque<Integer> stack = new ArrayDeque<>();
    private int counter;
    private int executed;

    /**
     * Создаёт машину с памятью данных размера {@link DataMemory#DEFAULT_SIZE}.
     *
     * @param code машинный код программы (копируется в память команд)
     */
    public Machine(byte[] code) {
        this(code, new DataMemory(DataMemory.DEFAULT_SIZE));
    }

    /**
     * Создаёт машину с заданной памятью данных.
     *
     * @param code машинный код программы (копируется в память команд)
     * @param memory память данных
     */
    public Machine(byte[] code, DataMemory memory) {
        this.code = code.clone();
        this.memory = memory;
    }

    /**
     * Выполняет программу до конца.
     *
     * @return число выполненных команд
     * @throws UvmException если команда некорректна или не может быть выполнена
     */
    public int run() throws UvmException {
        while (counter < code.length) {
            step();
        }
        return executed;
    }

    /**
     * Выполняет одну команду: чтение, декодирование и выполнение.
     *
     * @throws UvmException если команда некорректна или не может быть выполнена
     */
    public void step() throws UvmException {
        Instruction instruction = Decoder.decode(code, counter);
        try {
            execute(instruction);
        } catch (VmException e) {
            throw new VmException("command " + (executed + 1) + " (" + instruction.opcode().mnemonic()
                    + ") at offset " + counter + ": " + e.getMessage());
        }
        counter += instruction.opcode().size();
        executed++;
    }

    /**
     * Возвращает память данных.
     *
     * @return память данных
     */
    public DataMemory memory() {
        return memory;
    }

    /**
     * Возвращает содержимое стека, начиная с вершины.
     *
     * @return элементы стека
     */
    public List<Integer> stack() {
        return List.copyOf(stack);
    }

    /**
     * Возвращает число выполненных команд.
     *
     * @return число команд
     */
    public int executed() {
        return executed;
    }

    private void execute(Instruction instruction) throws VmException {
        int operand = instruction.operand();
        switch (instruction.opcode()) {
            case LOAD_CONST -> stack.push(operand);
            case READ_MEM -> stack.push(memory.read(operand));
            case WRITE_MEM -> memory.write(operand, pop());
            case NOT -> bitwiseNot(operand);
        }
    }

    /**
     * Побитовое «не» (АЛУ): со стека снимается адрес, значение по нему
     * инвертируется и записывается по адресу «снятый адрес + смещение».
     * Слово 32-битное со знаком, поэтому {@code ~x = -x - 1}.
     *
     * @param offset смещение адреса результата (поле B)
     * @throws VmException если стек пуст или адрес вне памяти данных
     */
    private void bitwiseNot(int offset) throws VmException {
        int address = pop();
        int value = memory.read(address);
        memory.write((long) address + offset, ~value);
    }

    private int pop() throws VmException {
        if (stack.isEmpty()) {
            throw new VmException("stack is empty");
        }
        return stack.pop();
    }
}
