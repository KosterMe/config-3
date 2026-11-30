package uvm.vm;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import uvm.Check;
import uvm.UvmException;
import uvm.json.JsonParser;

/**
 * Тесты дампа памяти в формате JSON.
 */
public final class MemoryDumpTest {

    private MemoryDumpTest() {
    }

    /**
     * Запускает все тесты класса.
     */
    public static void run() {
        format();
        validJson();
        outsideMemory();
    }

    private static void format() {
        String newline = System.lineSeparator();
        String expected = String.join(newline, "{", "  \"start\": 2,", "  \"end\": 4,", "  \"memory\": {",
                "    \"2\": 0,", "    \"3\": 313,", "    \"4\": -6", "  }", "}", "");
        Check.equal("dump: format", expected, dump(sample(), 2, 4));
    }

    private static void validJson() {
        try {
            Map<?, ?> json = (Map<?, ?>) JsonParser.parse(dump(sample(), 3, 3));
            Check.equal("dump: keys", List.of("start", "end", "memory"), List.copyOf(json.keySet()));
            Check.equal("dump: single cell", Map.of("3", new BigDecimal(313)), json.get("memory"));
        } catch (UvmException e) {
            Check.isTrue("dump: not valid JSON: " + e.getMessage(), false);
        }
    }

    private static void outsideMemory() {
        try {
            MemoryDump.toJson(new DataMemory(4), 2, 4);
            Check.isTrue("dump: outside memory error expected", false);
        } catch (VmException e) {
            Check.contains("dump: outside memory", e.getMessage(), "address 4 is outside data memory 0..3");
        }
    }

    private static DataMemory sample() {
        DataMemory memory = new DataMemory(8);
        try {
            memory.write(3, 313);
            memory.write(4, -6);
        } catch (VmException e) {
            Check.isTrue("dump: sample memory", false);
        }
        return memory;
    }

    private static String dump(DataMemory memory, int start, int end) {
        try {
            return MemoryDump.toJson(memory, start, end);
        } catch (VmException e) {
            Check.isTrue("dump: unexpected error: " + e.getMessage(), false);
            return "";
        }
    }
}
