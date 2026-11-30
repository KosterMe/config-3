package uvm.asm;

import java.io.PrintStream;
import java.util.List;
import uvm.FileIo;
import uvm.UvmException;
import uvm.isa.Instruction;

/**
 * Консольный ассемблер: транслирует программу на языке ассемблера во
 * внутреннее представление.
 */
public final class AssemblerTool {

    private AssemblerTool() {
    }

    /**
     * Запускает ассемблер. В режиме тестирования выводит внутреннее
     * представление программы: поля и значения каждой команды.
     *
     * @param args аргументы: исходный файл, двоичный файл-результат, {@code --test}
     * @param out поток для вывода результата
     * @throws UvmException при ошибке в аргументах, файлах или тексте программы
     */
    public static void run(String[] args, PrintStream out) throws UvmException {
        AsmOptions options = AsmOptions.parse(args);
        String source = FileIo.readText(options.source(), "source file");
        List<Instruction> program = AsmParser.parse(source);
        if (options.testMode()) {
            for (Instruction instruction : program) {
                out.println(instruction.fields());
            }
        }
        out.println("Translated commands: " + program.size());
    }
}
