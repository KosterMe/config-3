package uvm;

import uvm.asm.AsmOptionsTest;
import uvm.asm.AsmParserTest;
import uvm.isa.DecoderTest;
import uvm.isa.EncoderTest;
import uvm.isa.InstructionTest;
import uvm.json.JsonParserTest;
import uvm.vm.ExamplesTest;
import uvm.vm.MachineTest;
import uvm.vm.MemoryDumpTest;
import uvm.vm.NotCommandTest;
import uvm.vm.VmOptionsTest;

/**
 * Запуск всех тестов проекта.
 */
public final class TestRunner {

    private TestRunner() {
    }

    /**
     * Выполняет тесты и печатает итог. Запускать из корня репозитория.
     *
     * @param args не используются
     */
    public static void main(String[] args) {
        try {
            JsonParserTest.run();
            InstructionTest.run();
            EncoderTest.run();
            DecoderTest.run();
            AsmParserTest.run();
            AsmOptionsTest.run();
            MachineTest.run();
            NotCommandTest.run();
            VmOptionsTest.run();
            MemoryDumpTest.run();
            ExamplesTest.run();
            MainTest.run();
        } finally {
            TempFiles.clean();
        }
        System.out.println("Tests passed: " + Check.passed() + ", failed: " + Check.failed());
        if (Check.failed() > 0) {
            System.exit(1);
        }
    }
}
