package uvm.vm;

/**
 * Память данных УВМ: массив 32-битных слов со знаком, изначально нулевых.
 *
 * <p>Память данных отделена от памяти команд: программа не может прочитать
 * или изменить свой машинный код.
 */
public final class DataMemory {

    /** Размер памяти данных по умолчанию в словах. */
    public static final int DEFAULT_SIZE = 1 << 16;

    private final int[] cells;

    /**
     * Создаёт память заданного размера.
     *
     * @param size число слов
     */
    public DataMemory(int size) {
        this.cells = new int[size];
    }

    /**
     * Возвращает размер памяти в словах.
     *
     * @return число слов
     */
    public int size() {
        return cells.length;
    }

    /**
     * Читает слово.
     *
     * @param address адрес
     * @return значение по адресу
     * @throws VmException если адрес вне памяти
     */
    public int read(long address) throws VmException {
        return cells[index(address)];
    }

    /**
     * Записывает слово.
     *
     * @param address адрес
     * @param value новое значение
     * @throws VmException если адрес вне памяти
     */
    public void write(long address, int value) throws VmException {
        cells[index(address)] = value;
    }

    private int index(long address) throws VmException {
        if (address < 0 || address >= cells.length) {
            throw new VmException("address " + address + " is outside data memory 0.." + (cells.length - 1));
        }
        return (int) address;
    }
}
