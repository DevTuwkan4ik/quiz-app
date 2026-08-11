package dev.tuwkan.quiz;

import java.util.List;

public record Question(String id, String text, List<String> options, int correctOptionIndex) {
    public Question {
        options = List.copyOf(options);
        if (correctOptionIndex < 0 || correctOptionIndex >= options.size()) {
            throw new IllegalArgumentException("correctOptionIndex out of range");
        }
    }
}
