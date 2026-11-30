package uvm.vm;

import uvm.UvmException;

/**
 * Ошибка выполнения программы на УВМ.
 */
public final class VmException extends UvmException {

    private static final long serialVersionUID = 1L;

    /**
     * Создаёт ошибку с сообщением.
     *
     * @param message текст ошибки
     */
    public VmException(String message) {
        super(message);
    }
}
