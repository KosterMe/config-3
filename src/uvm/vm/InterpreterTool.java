package uvm.vm;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import uvm.FileIo;
import uvm.UvmException;

/**
 * Консольный интерпретатор: выполняет ассемблированную программу и
 * сохраняет дамп диапазона памяти данных в формате JSON.
 */
public final class InterpreterTool {

    private InterpreterTool() {
    }

    /**
     * Запускает интерпретатор.
     *
     * @param args аргументы: двоичный файл программы, файл дампа, диапазон адресов
     * @param out поток для вывода результата
     * @throws UvmException при ошибке в аргументах, файлах или при выполнении программы
     */
    public static void run(String[] args, PrintStream out) throws UvmException {
        VmOptions options = VmOptions.parse(args);
        byte[] code = FileIo.readBytes(options.program(), "program file");
        Machine machine = new Machine(code);
        int executed = machine.run();
        String dump = MemoryDump.toJson(machine.memory(), options.start(), options.end());
        FileIo.write(options.dump(), dump.getBytes(StandardCharsets.UTF_8), "dump file");
        out.println("Executed commands: " + executed);
        out.println("Memory dump " + options.start() + "-" + options.end() + " saved to " + options.dump());
    }
}
