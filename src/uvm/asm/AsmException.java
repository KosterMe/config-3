package uvm.asm;

import uvm.UvmException;

/**
 * Ошибка в тексте программы на языке ассемблера.
 */
public final class AsmException extends UvmException {

    private static final long serialVersionUID = 1L;

    /**
     * Создаёт ошибку с сообщением.
     *
     * @param message текст ошибки
     */
    public AsmException(String message) {
        super(message);
    }
}
