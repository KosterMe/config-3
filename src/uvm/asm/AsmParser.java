package uvm.asm;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import uvm.isa.Instruction;
import uvm.isa.Opcode;
import uvm.json.JsonException;
import uvm.json.JsonParser;

/**
 * Транслятор языка ассемблера во внутреннее представление — список команд.
 *
 * <p>Программа — массив JSON. Каждая команда — объект с мнемоникой в поле
 * {@code "op"}, операндом (его имя зависит от команды) и необязательным
 * полем {@code "comment"}:
 * <pre>
 * [
 *   {"op": "load_const", "value": 313},
 *   {"op": "write_mem", "address": 857, "comment": "mem[857] = 313"}
 * ]
 * </pre>
 */
public final class AsmParser {

    private static final String OP = "op";
    private static final String COMMENT = "comment";

    private AsmParser() {
    }

    /**
     * Транслирует текст программы во внутреннее представление.
     *
     * @param source текст программы в формате JSON
     * @return команды программы в порядке следования
     * @throws AsmException если текст не является корректной программой
     */
    public static List<Instruction> parse(String source) throws AsmException {
        List<?> commands = commands(source);
        List<Instruction> program = new ArrayList<>();
        for (int i = 0; i < commands.size(); i++) {
            program.add(command(i + 1, commands.get(i)));
        }
        return program;
    }

    private static List<?> commands(String source) throws AsmException {
        Object root;
        try {
            root = JsonParser.parse(source);
        } catch (JsonException e) {
            throw new AsmException("invalid JSON: " + e.getMessage());
        }
        if (root instanceof List<?> list) {
            return list;
        }
        throw new AsmException("program must be a JSON array of commands, got "
                + JsonParser.typeName(root));
    }

    private static Instruction command(int number, Object item) throws AsmException {
        String where = "command " + number;
        if (!(item instanceof Map<?, ?> fields)) {
            throw new AsmException(where + ": expected an object, got " + JsonParser.typeName(item));
        }
        Opcode opcode = opcode(where, fields);
        where += " (" + opcode.mnemonic() + ")";
        checkFields(where, fields, opcode);
        return new Instruction(opcode, operand(where, fields, opcode));
    }

    private static Opcode opcode(String where, Map<?, ?> fields) throws AsmException {
        if (!fields.containsKey(OP)) {
            throw new AsmException(where + ": missing field \"" + OP + "\"");
        }
        Object op = fields.get(OP);
        if (!(op instanceof String mnemonic)) {
            throw new AsmException(where + ": field \"" + OP + "\" must be a string, got "
                    + JsonParser.typeName(op));
        }
        return Opcode.byMnemonic(mnemonic).orElseThrow(() -> new AsmException(where
                + ": unknown command \"" + mnemonic + "\", expected one of: " + Opcode.mnemonics()));
    }

    private static void checkFields(String where, Map<?, ?> fields, Opcode opcode)
            throws AsmException {
        for (Map.Entry<?, ?> field : fields.entrySet()) {
            Object name = field.getKey();
            boolean known = name.equals(OP) || name.equals(COMMENT)
                    || name.equals(opcode.operandName());
            if (!known) {
                throw new AsmException(where + ": unknown field \"" + name + "\", operand of "
                        + opcode.mnemonic() + " is \"" + opcode.operandName() + "\"");
            }
            if (name.equals(COMMENT) && !(field.getValue() instanceof String)) {
                throw new AsmException(where + ": field \"" + COMMENT + "\" must be a string, got "
                        + JsonParser.typeName(field.getValue()));
            }
        }
    }

    private static int operand(String where, Map<?, ?> fields, Opcode opcode)
            throws AsmException {
        String name = opcode.operandName();
        if (!fields.containsKey(name)) {
            throw new AsmException(where + ": missing operand \"" + name + "\"");
        }
        Object value = fields.get(name);
        String prefix = where + ": operand \"" + name + "\"";
        if (!(value instanceof BigDecimal number) || !isInteger(number)) {
            throw new AsmException(prefix + " must be an integer, got " + describe(value));
        }
        if (number.signum() < 0 || number.compareTo(BigDecimal.valueOf(opcode.maxOperand())) > 0) {
            throw new AsmException(prefix + " = " + number + " is out of range 0.."
                    + opcode.maxOperand());
        }
        return number.intValueExact();
    }

    private static boolean isInteger(BigDecimal number) {
        return number.signum() == 0 || number.stripTrailingZeros().scale() <= 0;
    }

    private static String describe(Object value) {
        return value instanceof BigDecimal ? value.toString() : JsonParser.typeName(value);
    }
}
