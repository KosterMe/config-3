package uvm;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * Временный каталог для файлов, которые создают тесты.
 */
public final class TempFiles {

    private static Path dir;

    private TempFiles() {
    }

    /**
     * Возвращает путь к файлу во временном каталоге (каталог создаётся при
     * первом обращении).
     *
     * @param name имя файла
     * @return путь к файлу
     */
    public static Path path(String name) {
        try {
            if (dir == null) {
                dir = Files.createTempDirectory("uvm-tests");
            }
            return dir.resolve(name);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Создаёт текстовый файл во временном каталоге.
     *
     * @param name имя файла
     * @param text содержимое в UTF-8
     * @return путь к файлу
     */
    public static Path text(String name, String text) {
        return bytes(name, text.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Создаёт двоичный файл во временном каталоге.
     *
     * @param name имя файла
     * @param content содержимое
     * @return путь к файлу
     */
    public static Path bytes(String name, byte[] content) {
        try {
            return Files.write(path(name), content);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Удаляет временный каталог со всем содержимым.
     */
    public static void clean() {
        if (dir == null) {
            return;
        }
        try (Stream<Path> files = Files.walk(dir)) {
            files.sorted(Comparator.reverseOrder()).forEach(TempFiles::delete);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        dir = null;
    }

    private static void delete(Path file) {
        try {
            Files.delete(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
