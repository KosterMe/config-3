package uvm;

import java.io.PrintStream;
import java.util.Arrays;
import uvm.asm.AsmOptions;
import uvm.asm.AssemblerTool;
import uvm.vm.InterpreterTool;
import uvm.vm.VmOptions;

/**
 * Точка входа: запускает инструмент, указанный первым аргументом.
 */
public final class Main {

    /** Подсказка по запуску. */
    public static final String USAGE = "usage: " + AsmOptions.USAGE + System.lineSeparator()
            + "       " + VmOptions.USAGE;

    private static final int EXIT_OK = 0;
    private static final int EXIT_ERROR = 1;
    private static final int EXIT_USAGE = 2;

    private Main() {
    }

    /**
     * Запускает инструмент и завершает процесс с его кодом возврата.
     *
     * @param args имя инструмента ({@code asm} или {@code vm}) и его аргументы
     */
    public static void main(String[] args) {
        int code = run(args, System.out, System.err);
        if (code != EXIT_OK) {
            System.exit(code);
        }
    }

    /**
     * Запускает инструмент и выводит сообщение об ошибке с префиксом {@code uvm:}.
     *
     * @param args имя инструмента и его аргументы
     * @param out поток для результатов
     * @param err поток для сообщений об ошибках
     * @return код возврата: 0 — успех, 1 — ошибка, 2 — неверные аргументы
     */
    public static int run(String[] args, PrintStream out, PrintStream err) {
        try {
            dispatch(args, out);
            return EXIT_OK;
        } catch (UsageException e) {
            err.println("uvm: " + e.getMessage());
            err.println(USAGE);
            return EXIT_USAGE;
        } catch (UvmException e) {
            err.println("uvm: " + e.getMessage());
            return EXIT_ERROR;
        }
    }

    private static void dispatch(String[] args, PrintStream out) throws UvmException {
        if (args.length == 0) {
            throw new UsageException("missing tool name");
        }
        String[] rest = Arrays.copyOfRange(args, 1, args.length);
        switch (args[0]) {
            case "asm" -> AssemblerTool.run(rest, out);
            case "vm" -> InterpreterTool.run(rest, out);
            case "help", "-h", "--help" -> out.println(USAGE);
            default -> throw new UsageException("unknown tool '" + args[0] + "'");
        }
    }
}
