package dev.tuwkan.quiz;

import java.util.List;

/**
 * Minimal, dependency-free JSON helpers. Not a general-purpose
 * serializer/parser -- just enough string-escaping and a single
 * flat-field extractor to cover this API's simple, fixed request/response
 * shapes without pulling in Jackson/Gson for a small demo.
 */
final class Json {
    private Json() {
    }

    static String string(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.append('"').toString();
    }

    static String stringArray(List<String> items) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(string(items.get(i)));
        }
        return sb.append(']').toString();
    }

    /**
     * Extracts the integer value of a top-level field from a flat JSON
     * object like {"optionIndex": 2}. Enough for this API's request
     * bodies; not a general-purpose parser.
     */
    static int extractIntField(String json, String field) {
        String needle = "\"" + field + "\"";
        int keyIndex = json.indexOf(needle);
        if (keyIndex < 0) {
            throw new IllegalArgumentException("missing field: " + field);
        }
        int colon = json.indexOf(':', keyIndex + needle.length());
        if (colon < 0) {
            throw new IllegalArgumentException("malformed JSON around field: " + field);
        }
        int i = colon + 1;
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) {
            i++;
        }
        int start = i;
        if (i < json.length() && json.charAt(i) == '-') {
            i++;
        }
        while (i < json.length() && Character.isDigit(json.charAt(i))) {
            i++;
        }
        if (i == start || (i == start + 1 && json.charAt(start) == '-')) {
            throw new IllegalArgumentException("field is not a number: " + field);
        }
        return Integer.parseInt(json.substring(start, i));
    }
}
