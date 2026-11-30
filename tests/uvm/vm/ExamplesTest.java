package uvm.vm;

import java.util.List;
import uvm.Check;

/**
 * Тесты программ из каталога {@code examples}.
 */
public final class ExamplesTest {

    private ExamplesTest() {
    }

    /**
     * Запускает все тесты класса.
     */
    public static void run() {
        copyArray();
    }

    private static void copyArray() {
        Machine machine = Programs.runFile("examples/copy_array.json");
        List<Integer> source = List.of(5, 17, 42, 1000, 32767);
        Check.equal("examples: copy_array source", source, Programs.cells(machine, 10, 5));
        Check.equal("examples: copy_array copy", source, Programs.cells(machine, 20, 5));
        Check.equal("examples: copy_array gap", List.of(0, 0, 0, 0, 0), Programs.cells(machine, 15, 5));
        Check.equal("examples: copy_array stack", List.of(), machine.stack());
    }
}
