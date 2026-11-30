package uvm.vm;

import java.util.List;
import uvm.Check;

/**
 * Тесты программ из каталога {@code examples}.
 */
public final class ExamplesTest {

    private static final int VECTOR_LENGTH = 6;

    private ExamplesTest() {
    }

    /**
     * Запускает все тесты класса.
     */
    public static void run() {
        copyArray();
        notDemo();
        specificationProgram();
        notVector("examples/not_vector.json", 100, 106, List.of(12, 0, 7, 255, 1024, 32767));
        notVector("examples/vectors/small.json", 0, 6, List.of(0, 1, 2, 3, 4, 5));
        notVector("examples/vectors/bits.json", 1000, 1010, List.of(255, 3855, 21845, 16384, 1, 32767));
        notVector("examples/vectors/high.json", 32762, 32768, List.of(32767, 30000, 20000, 12345, 1000, 0));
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

    private static void notVector(String file, int source, int result, List<Integer> data) {
        Machine machine = Programs.runFile(file);
        List<Integer> vector = Programs.cells(machine, source, VECTOR_LENGTH);
        List<Integer> inverted = Programs.cells(machine, result, VECTOR_LENGTH);
        Check.equal(file + ": source vector", data, vector);
        for (int i = 0; i < VECTOR_LENGTH; i++) {
            Check.equal(file + ": element " + i, ~data.get(i), inverted.get(i));
        }
        Check.equal(file + ": cell after result", 0, Programs.cell(machine, result + VECTOR_LENGTH));
        Check.equal(file + ": stack is empty", List.of(), machine.stack());
    }
}
