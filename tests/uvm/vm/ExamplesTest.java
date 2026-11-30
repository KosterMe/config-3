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
        notDemo();
        specificationProgram();
    }

    private static void copyArray() {
        Machine machine = Programs.runFile("examples/copy_array.json");
        List<Integer> source = List.of(5, 17, 42, 1000, 32767);
        Check.equal("examples: copy_array source", source, Programs.cells(machine, 10, 5));
        Check.equal("examples: copy_array copy", source, Programs.cells(machine, 20, 5));
        Check.equal("examples: copy_array gap", List.of(0, 0, 0, 0, 0), Programs.cells(machine, 15, 5));
        Check.equal("examples: copy_array stack", List.of(), machine.stack());
    }

    private static void notDemo() {
        Machine machine = Programs.runFile("examples/not_demo.json");
        Check.equal("examples: not_demo memory", List.of(5, 0, 32767, -6, -1, -32768, 5, -1235, 2, -32768),
                Programs.cells(machine, 0, 10));
        Check.equal("examples: not_demo executed", 22, machine.executed());
    }

    private static void specificationProgram() {
        Machine machine = Programs.runFile("examples/spec_test.json");
        Check.equal("examples: spec_test write_mem 857", 0, Programs.cell(machine, 857));
        Check.equal("examples: spec_test not 313 + 7", -1, Programs.cell(machine, 320));
        Check.equal("examples: spec_test stack", List.of(), machine.stack());
    }
}
