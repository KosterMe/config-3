package uvm.json;

import uvm.UvmException;

/**
 * Ошибка разбора JSON: сообщение содержит номер строки и столбца.
 */
public final class JsonException extends UvmException {

    private static final long serialVersionUID = 1L;

    /**
     * Создаёт ошибку с сообщением.
     *
     * @param message текст ошибки
     */
    public JsonException(String message) {
        super(message);
    }
}
