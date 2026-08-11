package dev.tuwkan.quiz;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JsonTest {

    @Test
    void escapesSpecialCharactersInStrings() {
        assertEquals("\"a\\\"b\\\\c\\nd\"", Json.string("a\"b\\c\nd"));
    }

    @Test
    void serializesAStringArray() {
        assertEquals("[\"a\",\"b\"]", Json.stringArray(List.of("a", "b")));
    }

    @Test
    void extractsAnIntField() {
        assertEquals(2, Json.extractIntField("{\"optionIndex\": 2}", "optionIndex"));
        assertEquals(-1, Json.extractIntField("{\"optionIndex\":-1}", "optionIndex"));
    }

    @Test
    void extractsAFieldAmongMultiple() {
        assertEquals(3, Json.extractIntField("{\"a\":1,\"optionIndex\":3,\"b\":2}", "optionIndex"));
    }

    @Test
    void throwsWhenFieldIsMissing() {
        assertThrows(IllegalArgumentException.class, () -> Json.extractIntField("{}", "optionIndex"));
    }

    @Test
    void throwsWhenFieldIsNotANumber() {
        assertThrows(IllegalArgumentException.class, () -> Json.extractIntField("{\"optionIndex\":\"x\"}", "optionIndex"));
    }
}
