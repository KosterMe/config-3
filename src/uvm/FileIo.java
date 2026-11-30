package uvm;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

/**
 * Работа с файлами и путями из аргументов командной строки.
 */
public final class FileIo {

    private FileIo() {
    }

    /**
     * Преобразует аргумент командной строки в путь.
     *
     * @param arg путь в виде строки
     * @return путь
     * @throws UsageException если строка не является допустимым путём
     */
    public static Path path(String arg) throws UsageException {
        try {
            return Path.of(arg);
        } catch (InvalidPathException e) {
            throw new UsageException("invalid path '" + arg + "'");
        }
    }

    /**
     * Проверяет, что два пути указывают на разные файлы.
     *
     * @param input путь к входному файлу
     * @param output путь к выходному файлу
     * @param message сообщение об ошибке, если пути совпадают
     * @throws UsageException если пути совпадают
     */
    public static void checkDifferent(Path input, Path output, String message)
            throws UsageException {
        if (input.toAbsolutePath().normalize().equals(output.toAbsolutePath().normalize())) {
            throw new UsageException(message);
        }
    }

    /**
     * Читает текстовый файл в кодировке UTF-8.
     *
     * @param path путь к файлу
     * @param what название файла для сообщений об ошибках
     * @return содержимое файла
     * @throws UvmException если файла нет, это каталог или текст не в UTF-8
     */
    public static String readText(Path path, String what) throws UvmException {
        byte[] bytes = readBytes(path, what);
        try {
            return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            throw new UvmException(what + " is not a UTF-8 text file: " + path);
        }
    }

    private static byte[] readBytes(Path path, String what) throws UvmException {
        if (Files.isDirectory(path)) {
            throw new UvmException(what + " is a directory: " + path);
        }
        if (!Files.exists(path)) {
            throw new UvmException(what + " not found: " + path);
        }
        try {
            return Files.readAllBytes(path);
        } catch (IOException e) {
            throw new UvmException("cannot read " + what + " '" + path + "': " + e.getMessage());
        }
    }
}
