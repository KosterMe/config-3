package uvm.asm;

import java.util.List;
import uvm.Check;
import uvm.isa.Instruction;
import uvm.isa.Opcode;

/**
 * Тесты трансляции языка ассемблера во внутреннее представление.
 */
public final class AsmParserTest {

    private AsmParserTest() {
    }

    /**
     * Запускает все тесты класса.
     */
    public static void run() {
        specificationTests();
        allCommands();
        commentsAndOrder();
        emptyProgram();
        operandLimits();
        structureErrors();
        operandErrors();
    }

    private static void specificationTests() {
        List<Instruction> program = parse("["
                + "{\"op\": \"load_const\", \"value\": 313},"
                + "{\"op\": \"read_mem\", \"address\": 1006},"
                + "{\"op\": \"write_mem\", \"address\": 857},"
                + "{\"op\": \"not\", \"offset\": 7}]");
        List<String> fields = program.stream().map(Instruction::fields).toList();
        Check.equal("asm: specification fields",
                List.of("A=52, B=313", "A=12, B=1006", "A=121, B=857", "A=112, B=7"), fields);
    }

    private static void allCommands() {
        List<Instruction> program = parse("[{\"op\": \"not\", \"offset\": 0},"
                + "{\"op\": \"load_const\", \"value\": 0}]");
        Check.equal("asm: instructions", List.of(new Instruction(Opcode.NOT, 0),
                new Instruction(Opcode.LOAD_CONST, 0)), program);
    }

    private static void commentsAndOrder() {
        List<Instruction> program = parse("[{\"comment\": \"запись\", \"address\": 5, \"op\": \"write_mem\"}]");
        Check.equal("asm: any field order and comment", List.of(new Instruction(Opcode.WRITE_MEM, 5)),
                program);
        Check.equal("asm: integer forms", List.of(new Instruction(Opcode.LOAD_CONST, 100)),
                parse("[{\"op\": \"load_const\", \"value\": 1e2}]"));
        Check.equal("asm: integer with zero fraction", List.of(new Instruction(Opcode.NOT, 3)),
                parse("[{\"op\": \"not\", \"offset\": 3.0}]"));
    }

    private static void emptyProgram() {
        Check.equal("asm: empty program", List.of(), parse(" [ ] "));
    }

    private static void operandLimits() {
        Check.equal("asm: max constant", 32767, single("{\"op\": \"load_const\", \"value\": 32767}"));
        Check.equal("asm: max address", Integer.MAX_VALUE,
                single("{\"op\": \"read_mem\", \"address\": 2147483647}"));
        Check.equal("asm: max offset", 63, single("{\"op\": \"not\", \"offset\": 63}"));
    }

    private static void structureErrors() {
        error("asm: invalid json", "[{\"op\": \"not\" \"offset\": 1}]",
                "invalid JSON: line 1, column 15: expected ',' or '}'");
        error("asm: root is object", "{\"op\": \"not\"}",
                "program must be a JSON array of commands, got object");
        error("asm: command is number", "[{\"op\": \"not\", \"offset\": 1}, 5]",
                "command 2: expected an object, got number");
        error("asm: missing op", "[{\"value\": 1}]", "command 1: missing field \"op\"");
        error("asm: op not string", "[{\"op\": 52}]", "command 1: field \"op\" must be a string, got number");
        error("asm: unknown op", "[{\"op\": \"add\"}]", "command 1: unknown command \"add\", "
                + "expected one of: load_const, read_mem, write_mem, not");
        error("asm: unknown field", "[{\"op\": \"load_const\", \"address\": 1}]",
                "command 1 (load_const): unknown field \"address\", operand of load_const is \"value\"");
        error("asm: comment not string", "[{\"op\": \"not\", \"offset\": 1, \"comment\": 2}]",
                "command 1 (not): field \"comment\" must be a string, got number");
    }

    private static void operandErrors() {
        error("asm: missing operand", "[{\"op\": \"read_mem\"}]",
                "command 1 (read_mem): missing operand \"address\"");
        error("asm: operand string", "[{\"op\": \"load_const\", \"value\": \"5\"}]",
                "command 1 (load_const): operand \"value\" must be an integer, got string");
        error("asm: operand null", "[{\"op\": \"not\", \"offset\": null}]",
                "operand \"offset\" must be an integer, got null");
        error("asm: operand fraction", "[{\"op\": \"load_const\", \"value\": 1.5}]",
                "operand \"value\" must be an integer, got 1.5");
        error("asm: negative operand", "[{\"op\": \"load_const\", \"value\": -1}]",
                "operand \"value\" = -1 is out of range 0..32767");
        error("asm: constant too big", "[{\"op\": \"load_const\", \"value\": 32768}]",
                "operand \"value\" = 32768 is out of range 0..32767");
        error("asm: address too big", "[{\"op\": \"write_mem\", \"address\": 2147483648}]",
                "operand \"address\" = 2147483648 is out of range 0..2147483647");
        error("asm: offset too big", "[{\"op\": \"not\", \"offset\": 64}]",
                "operand \"offset\" = 64 is out of range 0..63");
        error("asm: huge exponent", "[{\"op\": \"not\", \"offset\": 1e999999999}]",
                "operand \"offset\" = 1E+999999999 is out of range 0..63");
        error("asm: error in later command", "[{\"op\": \"not\", \"offset\": 1},"
                + "{\"op\": \"not\", \"offset\": 1}, {\"op\": \"not\", \"offset\": 99}]", "command 3 (not)");
    }

    private static List<Instruction> parse(String source) {
        try {
            return AsmParser.parse(source);
        } catch (AsmException e) {
            Check.isTrue("asm: unexpected error: " + e.getMessage(), false);
            return List.of();
        }
    }

    private static int single(String command) {
        List<Instruction> program = parse("[" + command + "]");
        return program.isEmpty() ? -1 : program.get(0).operand();
    }

    private static void error(String name, String source, String message) {
        try {
            AsmParser.parse(source);
            Check.isTrue(name + ": error expected", false);
        } catch (AsmException e) {
            Check.contains(name, e.getMessage(), message);
        }
    }
}
