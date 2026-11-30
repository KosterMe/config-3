package uvm;

/**
 * Ошибка в аргументах командной строки: вместе с сообщением выводится подсказка.
 */
public final class UsageException extends UvmException {

    private static final long serialVersionUID = 1L;

    /**
     * Создаёт ошибку с сообщением.
     *
     * @param message текст ошибки
     */
    public UsageException(String message) {
        super(message);
    }
}
