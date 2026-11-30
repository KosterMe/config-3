package uvm.vm;

import java.nio.file.Path;
import java.util.List;
import uvm.Check;
import uvm.FileIo;
import uvm.UvmException;
import uvm.asm.AsmParser;
import uvm.isa.Encoder;
import uvm.isa.Instruction;

/**
 * Ассемблирование и выполнение программ в тестах.
 */
public final class Programs {

    private Programs() {
    }

    /**
     * Ассемблирует и выполняет программу на языке ассемблера.
     *
     * @param source текст программы
     * @return машина после выполнения (или до ошибки)
     */
    public static Machine run(String source) {
        Machine machine = new Machine(assemble(source));
        try {
            machine.run();
        } catch (UvmException e) {
            Check.isTrue("program: unexpected error: " + e.getMessage(), false);
        }
        return machine;
    }

    /**
     * Ассемблирует и выполняет программу из файла.
     *
     * @param file путь к файлу программы
     * @return машина после выполнения
     */
    public static Machine runFile(String file) {
        try {
            return run(FileIo.readText(Path.of(file), "source file"));
        } catch (UvmException e) {
            Check.isTrue("program: cannot read " + file + ": " + e.getMessage(), false);
            return new Machine(new byte[0]);
        }
    }

    /**
     * Ассемблирует программу, выполнение которой должно завершиться ошибкой.
     *
     * @param name название проверки
     * @param source текст программы
     * @param message ожидаемая часть сообщения об ошибке
     */
    public static void fails(String name, String source, String message) {
        try {
            new Machine(assemble(source)).run();
            Check.isTrue(name + ": error expected", false);
        } catch (UvmException e) {
            Check.contains(name, e.getMessage(), message);
        }
    }

    /**
     * Читает ячейку памяти данных.
     *
     * @param machine машина
     * @param address адрес
     * @return значение или {@code null}, если адрес вне памяти
     */
    public static Integer cell(Machine machine, long address) {
        try {
            return machine.memory().read(address);
        } catch (VmException e) {
            Check.isTrue("program: " + e.getMessage(), false);
            return null;
        }
    }

    /**
     * Читает подряд идущие ячейки памяти данных.
     *
     * @param machine машина
     * @param start первый адрес
     * @param count число ячеек
     * @return значения ячеек
     */
    public static List<Integer> cells(Machine machine, int start, int count) {
        Integer[] values = new Integer[count];
        for (int i = 0; i < count; i++) {
            values[i] = cell(machine, start + i);
        }
        return List.of(values);
    }

    private static byte[] assemble(String source) {
        try {
            List<Instruction> program = AsmParser.parse(source);
            return Encoder.encode(program);
        } catch (UvmException e) {
            Check.isTrue("program: cannot assemble: " + e.getMessage(), false);
            return new byte[0];
        }
    }
}
