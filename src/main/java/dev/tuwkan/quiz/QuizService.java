package dev.tuwkan.quiz;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-authoritative quiz logic: the client only ever receives
 * {@link PublicQuestion} (no correct-answer field exists on that type at
 * all, so it can't leak by accident), submits an option index per
 * question, and the server alone decides correctness and tallies the
 * score. There is no endpoint that accepts a client-supplied score.
 */
public final class QuizService {
    private final List<Question> questions;
    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

    public QuizService(List<Question> questions) {
        if (questions.isEmpty()) {
            throw new IllegalArgumentException("a quiz needs at least one question");
        }
        this.questions = List.copyOf(questions);
    }

    public record PublicQuestion(String id, String text, List<String> options) {
    }

    public record StartResult(String attemptId, PublicQuestion question) {
    }

    public record AnswerResult(boolean correct, int score, boolean completed, PublicQuestion nextQuestion) {
    }

    public record ReviewItem(String questionId, String text, int yourAnswer, int correctAnswer, boolean wasCorrect) {
    }

    public record Result(int score, int total, List<ReviewItem> review) {
    }

    public StartResult startAttempt() {
        String id = UUID.randomUUID().toString();
        Attempt attempt = new Attempt(id, questions);
        attempts.put(id, attempt);
        return new StartResult(id, toPublic(attempt.currentQuestion()));
    }

    public AnswerResult submitAnswer(String attemptId, int optionIndex) {
        Attempt attempt = requireAttempt(attemptId);
        if (attempt.isCompleted()) {
            throw new IllegalStateException("attempt is already completed");
        }
        Question question = attempt.currentQuestion();
        if (optionIndex < 0 || optionIndex >= question.options().size()) {
            throw new IllegalArgumentException("optionIndex out of range");
        }

        boolean correct = optionIndex == question.correctOptionIndex();
        attempt.answers.put(question.id(), new AnswerRecord(optionIndex, correct));
        if (correct) {
            attempt.score++;
        }
        attempt.currentIndex++;

        return new AnswerResult(correct, attempt.score, attempt.isCompleted(), toPublic(attempt.currentQuestion()));
    }

    public Result getResult(String attemptId) {
        Attempt attempt = requireAttempt(attemptId);
        if (!attempt.isCompleted()) {
            throw new IllegalStateException("attempt is not completed yet");
        }
        List<ReviewItem> review = new ArrayList<>();
        for (Question q : questions) {
            AnswerRecord record = attempt.answers.get(q.id());
            review.add(new ReviewItem(q.id(), q.text(), record.selectedOptionIndex(), q.correctOptionIndex(), record.correct()));
        }
        return new Result(attempt.score, questions.size(), List.copyOf(review));
    }

    private static PublicQuestion toPublic(Question q) {
        return q == null ? null : new PublicQuestion(q.id(), q.text(), q.options());
    }

    private Attempt requireAttempt(String attemptId) {
        Attempt attempt = attempts.get(attemptId);
        if (attempt == null) {
            throw new NoSuchElementException("no such attempt: " + attemptId);
        }
        return attempt;
    }
}
