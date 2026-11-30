package uvm.json;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import uvm.Check;

/**
 * Тесты разбора JSON.
 */
public final class JsonParserTest {

    private JsonParserTest() {
    }

    /**
     * Запускает все тесты класса.
     */
    public static void run() {
        scalars();
        objectsAndArrays();
        strings();
        numbers();
        byteOrderMark();
        typeNames();
        syntaxErrors();
        errorPosition();
        duplicateKey();
        deepNesting();
    }

    private static void scalars() {
        Check.equal("json: true", Boolean.TRUE, parse("true"));
        Check.equal("json: false", Boolean.FALSE, parse(" false "));
        Check.equal("json: null", null, parse("null"));
        Check.equal("json: string", "abc", parse("\"abc\""));
    }

    private static void objectsAndArrays() {
        Object value = parse("{\"b\": [1, 2, {}], \"a\": [], \"c\": {\"d\": null}}");
        Map<?, ?> map = (Map<?, ?>) value;
        Check.equal("json: key order", List.of("b", "a", "c"), List.copyOf(map.keySet()));
        Check.equal("json: nested array", List.of(new BigDecimal("1"), new BigDecimal("2"), Map.of()),
                map.get("b"));
        Check.equal("json: empty array", List.of(), map.get("a"));
        Check.isTrue("json: null value kept", ((Map<?, ?>) map.get("c")).containsKey("d"));
        Check.equal("json: spaces and newlines", List.of(), parse("\r\n\t[ \n ]\n"));
    }

    private static void strings() {
        Check.equal("json: escapes", "\"\\/\b\f\n\r\t", parse("\"\\\"\\\\\\/\\b\\f\\n\\r\\t\""));
        Check.equal("json: unicode escape", "Ж-A", parse("\"\\u0416-\\u0041\""));
        Check.equal("json: utf-8 text", "загрузка", parse("\"загрузка\""));
    }

    private static void numbers() {
        Check.equal("json: integer", new BigDecimal("313"), parse("313"));
        Check.equal("json: negative", new BigDecimal("-5"), parse("-5"));
        Check.equal("json: fraction", new BigDecimal("1.5"), parse("1.5"));
        Check.equal("json: exponent", new BigDecimal("2E+3"), parse("2e3"));
        Check.equal("json: big", new BigDecimal("123456789012345678901234567890"),
                parse("123456789012345678901234567890"));
    }

    private static void byteOrderMark() {
        Check.equal("json: BOM skipped", List.of(), parse("\uFEFF[]"));
    }

    private static void typeNames() {
        List<String> names = Arrays.asList("object", "array", "string", "number", "boolean", "null");
        List<Object> values = Arrays.asList(Map.of(), List.of(), "s", BigDecimal.ONE, true, null);
        for (int i = 0; i < names.size(); i++) {
            Check.equal("json: type name " + names.get(i), names.get(i),
                    JsonParser.typeName(values.get(i)));
        }
    }

    private static void syntaxErrors() {
        error("json: empty", "", "unexpected end of input, expected a value");
        error("json: trailing comma", "[1, 2,]", "line 1, column 7: trailing comma before ']'");
        error("json: trailing comma in object", "{\"a\": 1, }", "trailing comma before '}'");
        error("json: missing comma", "[1 2]", "expected ',' or ']'");
        error("json: missing brace", "{\"a\": 1", "expected ',' or '}'");
        error("json: missing colon", "{\"a\" 1}", "expected ':' after key \"a\"");
        error("json: unquoted key", "{a: 1}", "expected a string key in double quotes");
        error("json: single quotes", "['a']", "unexpected character '''");
        error("json: unterminated string", "[\"abc", "unterminated string");
        error("json: bad escape", "\"\\x\"", "invalid escape sequence '\\x'");
        error("json: bad unicode", "\"\\u12G4\"", "invalid unicode escape");
        error("json: raw newline in string", "\"a\nb\"", "control character in string");
        error("json: bad literal", "[tru]", "invalid literal, expected 'true'");
        error("json: leading zero", "[01]", "expected ',' or ']'");
        error("json: plus sign", "+1", "unexpected character '+'");
        error("json: extra text", "[] []", "unexpected text after the end of JSON value");
        error("json: comment", "[] // note", "unexpected text after the end of JSON value");
    }

    private static void errorPosition() {
        error("json: line and column", "[\n  1,\n  2 3\n]", "line 3, column 5: expected ',' or ']'");
        error("json: string start", "[\n \"abc", "line 2, column 2: unterminated string");
    }

    private static void duplicateKey() {
        error("json: duplicate key", "{\"op\": 1, \"op\": 2}", "line 1, column 11: duplicate key \"op\"");
    }

    private static void deepNesting() {
        int depth = JsonParser.MAX_DEPTH;
        String ok = "[".repeat(depth) + "]".repeat(depth);
        Check.isTrue("json: max depth allowed", parse(ok) instanceof List);
        String tooDeep = "[".repeat(depth + 1) + "]".repeat(depth + 1);
        error("json: too deep", tooDeep, "nesting is deeper than " + depth + " levels");
    }

    private static Object parse(String text) {
        try {
            return JsonParser.parse(text);
        } catch (JsonException e) {
            Check.isTrue("json: unexpected error for '" + text + "': " + e.getMessage(), false);
            return null;
        }
    }

    private static void error(String name, String text, String message) {
        try {
            JsonParser.parse(text);
            Check.isTrue(name + ": error expected", false);
        } catch (JsonException e) {
            Check.contains(name, e.getMessage(), message);
        }
    }
}
