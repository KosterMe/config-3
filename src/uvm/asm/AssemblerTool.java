package uvm.asm;

import java.io.PrintStream;
import java.util.List;
import uvm.FileIo;
import uvm.UvmException;
import uvm.isa.Encoder;
import uvm.isa.Instruction;

/**
 * Консольный ассемблер: транслирует программу на языке ассемблера в
 * машинный код УВМ и записывает его в двоичный файл.
 */
public final class AssemblerTool {

    private AssemblerTool() {
    }

    /**
     * Запускает ассемблер: текст программы переводится в промежуточное
     * представление, затем в машинный код, который записывается в файл.
     * В режиме тестирования для каждой команды выводятся её байты.
     *
     * @param args аргументы: исходный файл, двоичный файл-результат, {@code --test}
     * @param out поток для вывода результата
     * @throws UvmException при ошибке в аргументах, файлах или тексте программы
     */
    public static void run(String[] args, PrintStream out) throws UvmException {
        AsmOptions options = AsmOptions.parse(args);
        String source = FileIo.readText(options.source(), "source file");
        List<Instruction> program = AsmParser.parse(source);
        byte[] code = Encoder.encode(program);
        FileIo.write(options.output(), code, "output file");
        if (options.testMode()) {
            for (Instruction instruction : program) {
                out.println(Encoder.toHex(Encoder.encode(instruction)));
            }
        }
        out.println("Assembled commands: " + program.size() + " (" + code.length + " bytes)");
    }
}
