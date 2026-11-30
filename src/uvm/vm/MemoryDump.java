package uvm.vm;

/**
 * Дамп диапазона памяти данных в формате JSON.
 *
 * <pre>
 * {
 *   "start": 10,
 *   "end": 12,
 *   "memory": {
 *     "10": 5,
 *     "11": 0,
 *     "12": -6
 *   }
 * }
 * </pre>
 */
public final class MemoryDump {

    private MemoryDump() {
    }

    /**
     * Формирует дамп ячеек памяти с адресами от {@code start} до {@code end} включительно.
     *
     * @param memory память данных
     * @param start первый адрес
     * @param end последний адрес
     * @return текст JSON
     * @throws VmException если диапазон выходит за пределы памяти
     */
    public static String toJson(DataMemory memory, int start, int end) throws VmException {
        String newline = System.lineSeparator();
        StringBuilder json = new StringBuilder();
        json.append('{').append(newline);
        json.append("  \"start\": ").append(start).append(',').append(newline);
        json.append("  \"end\": ").append(end).append(',').append(newline);
        json.append("  \"memory\": {").append(newline);
        for (int address = start; address <= end; address++) {
            json.append("    \"").append(address).append("\": ").append(memory.read(address));
            json.append(address < end ? "," : "").append(newline);
        }
        json.append("  }").append(newline);
        json.append('}').append(newline);
        return json.toString();
    }
}
