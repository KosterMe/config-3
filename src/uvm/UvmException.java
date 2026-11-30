package uvm;

/**
 * Ошибка ассемблера или интерпретатора, сообщение которой выводится пользователю.
 */
public class UvmException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Создаёт ошибку с сообщением.
     *
     * @param message текст ошибки
     */
    public UvmException(String message) {
        super(message);
    }
}
