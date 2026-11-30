package uvm;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Запуск {@link Main} в тестах с перехватом вывода.
 *
 * @param code код возврата
 * @param out стандартный вывод
 * @param err вывод ошибок
 */
public record Cli(int code, String out, String err) {

    /**
     * Запускает инструмент с аргументами.
     *
     * @param args аргументы командной строки
     * @return код возврата и вывод
     */
    public static Cli run(String... args) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        int code = Main.run(args, stream(out), stream(err));
        return new Cli(code, text(out), text(err));
    }

    private static PrintStream stream(ByteArrayOutputStream buffer) {
        return new PrintStream(buffer, true, StandardCharsets.UTF_8);
    }

    private static String text(ByteArrayOutputStream buffer) {
        return buffer.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }
}
