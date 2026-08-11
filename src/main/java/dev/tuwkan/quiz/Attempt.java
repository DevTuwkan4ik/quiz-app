package dev.tuwkan.quiz;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class Attempt {
    final String id;
    final List<Question> questions;
    int currentIndex = 0;
    int score = 0;
    final Map<String, AnswerRecord> answers = new LinkedHashMap<>();

    Attempt(String id, List<Question> questions) {
        this.id = id;
        this.questions = questions;
    }

    boolean isCompleted() {
        return currentIndex >= questions.size();
    }

    Question currentQuestion() {
        return isCompleted() ? null : questions.get(currentIndex);
    }
}
