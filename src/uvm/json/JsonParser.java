package uvm.json;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Разбор текста в формате JSON (RFC 8259) без сторонних библиотек.
 *
 * <p>Значения представляются так: объект — {@link Map} (порядок ключей
 * сохраняется), массив — {@link List}, строка — {@link String}, число —
 * {@link BigDecimal}, {@code true} и {@code false} — {@link Boolean},
 * {@code null} — {@code null}.
 */
public final class JsonParser {

    /** Наибольшая глубина вложенности объектов и массивов. */
    public static final int MAX_DEPTH = 256;

    private static final Pattern NUMBER =
            Pattern.compile("-?(0|[1-9][0-9]*)(\\.[0-9]+)?([eE][+-]?[0-9]+)?");
    private static final String ESCAPES = "\"\\/bfnrt";
    private static final String ESCAPED = "\"\\/\b\f\n\r\t";
    private static final String HEX_DIGITS = "0123456789abcdef";
    private static final String SPACES = " \t\n\r";
    private static final String BYTE_ORDER_MARK = "﻿";
    private static final char FIRST_PRINTABLE = ' ';
    private static final int UNICODE_LENGTH = 4;

    private final String text;
    private int pos;
    private int depth;

    private JsonParser(String text) {
        this.text = text;
    }

    /**
     * Разбирает текст JSON. Метка порядка байтов (BOM) в начале допускается.
     *
     * @param text текст JSON
     * @return разобранное значение
     * @throws JsonException если текст не является корректным JSON
     */
    public static Object parse(String text) throws JsonException {
        String body = text.startsWith(BYTE_ORDER_MARK) ? text.substring(1) : text;
        JsonParser parser = new JsonParser(body);
        Object value = parser.value();
        parser.skipSpaces();
        if (!parser.atEnd()) {
            throw parser.error("unexpected text after the end of JSON value");
        }
        return value;
    }

    /**
     * Возвращает название типа значения JSON для сообщений об ошибках.
     *
     * @param value значение, полученное из {@link #parse(String)}
     * @return {@code object}, {@code array}, {@code string}, {@code number},
     *         {@code boolean} или {@code null}
     */
    public static String typeName(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Map) {
            return "object";
        }
        if (value instanceof List) {
            return "array";
        }
        if (value instanceof String) {
            return "string";
        }
        return value instanceof Boolean ? "boolean" : "number";
    }

    private Object value() throws JsonException {
        skipSpaces();
        if (atEnd()) {
            throw error("unexpected end of input, expected a value");
        }
        return switch (text.charAt(pos)) {
            case '{' -> object();
            case '[' -> array();
            case '"' -> string();
            case 't' -> literal("true", Boolean.TRUE);
            case 'f' -> literal("false", Boolean.FALSE);
            case 'n' -> literal("null", null);
            default -> number();
        };
    }

    private Map<String, Object> object() throws JsonException {
        enter();
        Map<String, Object> result = new LinkedHashMap<>();
        skipSpaces();
        if (consume('}')) {
            return leave(result);
        }
        do {
            rejectTrailingComma('}');
            int keyStart = pos;
            String key = key();
            if (result.containsKey(key)) {
                throw errorAt(keyStart, "duplicate key \"" + key + "\"");
            }
            skipSpaces();
            if (!consume(':')) {
                throw error("expected ':' after key \"" + key + "\"");
            }
            result.put(key, value());
            skipSpaces();
        } while (consume(','));
        if (!consume('}')) {
            throw error("expected ',' or '}'");
        }
        return leave(result);
    }

    private String key() throws JsonException {
        if (atEnd() || text.charAt(pos) != '"') {
            throw error("expected a string key in double quotes");
        }
        return string();
    }

    private List<Object> array() throws JsonException {
        enter();
        List<Object> result = new ArrayList<>();
        skipSpaces();
        if (consume(']')) {
            return leave(result);
        }
        do {
            rejectTrailingComma(']');
            result.add(value());
            skipSpaces();
        } while (consume(','));
        if (!consume(']')) {
            throw error("expected ',' or ']'");
        }
        return leave(result);
    }

    private void rejectTrailingComma(char close) throws JsonException {
        skipSpaces();
        if (!atEnd() && text.charAt(pos) == close) {
            throw error("trailing comma before '" + close + "'");
        }
    }

    private void enter() throws JsonException {
        depth++;
        if (depth > MAX_DEPTH) {
            throw error("nesting is deeper than " + MAX_DEPTH + " levels");
        }
        pos++;
    }

    private <T> T leave(T result) {
        depth--;
        return result;
    }

    private String string() throws JsonException {
        int start = pos;
        pos++;
        StringBuilder result = new StringBuilder();
        while (!atEnd()) {
            char c = text.charAt(pos);
            pos++;
            if (c == '"') {
                return result.toString();
            }
            if (c == '\\') {
                result.append(escape());
            } else if (c < FIRST_PRINTABLE) {
                throw errorAt(pos - 1, "control character in string, use an escape sequence");
            } else {
                result.append(c);
            }
        }
        throw errorAt(start, "unterminated string");
    }

    private char escape() throws JsonException {
        int start = pos - 1;
        if (atEnd()) {
            throw errorAt(start, "unterminated escape sequence");
        }
        char c = text.charAt(pos);
        pos++;
        if (c == 'u') {
            return unicode(start);
        }
        int index = ESCAPES.indexOf(c);
        if (index < 0) {
            throw errorAt(start, "invalid escape sequence '\\" + c + "'");
        }
        return ESCAPED.charAt(index);
    }

    private char unicode(int start) throws JsonException {
        int code = 0;
        for (int i = 0; i < UNICODE_LENGTH; i++) {
            int digit = atEnd() ? -1 : HEX_DIGITS.indexOf(Character.toLowerCase(text.charAt(pos)));
            if (digit < 0) {
                throw errorAt(start, "invalid unicode escape, expected \\uXXXX");
            }
            code = code * HEX_DIGITS.length() + digit;
            pos++;
        }
        return (char) code;
    }

    private BigDecimal number() throws JsonException {
        Matcher matcher = NUMBER.matcher(text).region(pos, text.length());
        if (!matcher.lookingAt()) {
            throw error("unexpected character '" + text.charAt(pos) + "'");
        }
        try {
            BigDecimal result = new BigDecimal(matcher.group());
            pos = matcher.end();
            return result;
        } catch (NumberFormatException e) {
            throw error("number is out of range: " + matcher.group());
        }
    }

    private Object literal(String word, Object value) throws JsonException {
        if (!text.startsWith(word, pos)) {
            throw error("invalid literal, expected '" + word + "'");
        }
        pos += word.length();
        return value;
    }

    private void skipSpaces() {
        while (!atEnd() && SPACES.indexOf(text.charAt(pos)) >= 0) {
            pos++;
        }
    }

    private boolean consume(char expected) {
        if (!atEnd() && text.charAt(pos) == expected) {
            pos++;
            return true;
        }
        return false;
    }

    private boolean atEnd() {
        return pos >= text.length();
    }

    private JsonException error(String message) {
        return errorAt(pos, message);
    }

    private JsonException errorAt(int index, String message) {
        int line = 1;
        int lineStart = 0;
        for (int i = 0; i < index; i++) {
            if (text.charAt(i) == '\n') {
                line++;
                lineStart = i + 1;
            }
        }
        int column = index - lineStart + 1;
        return new JsonException("line " + line + ", column " + column + ": " + message);
    }
}
