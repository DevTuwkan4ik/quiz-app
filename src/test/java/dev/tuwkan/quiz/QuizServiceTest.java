package dev.tuwkan.quiz;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuizServiceTest {

    private static List<Question> twoQuestions() {
        return List.of(
                new Question("q1", "1+1?", List.of("1", "2", "3"), 1),
                new Question("q2", "2+2?", List.of("3", "4", "5"), 1));
    }

    @Test
    void startAttemptReturnsFirstQuestionWithoutTheAnswer() {
        QuizService service = new QuizService(twoQuestions());
        var result = service.startAttempt();
        assertEquals("q1", result.question().id());
        assertEquals(3, result.question().options().size());
    }

    @Test
    void correctAnswerIncrementsScore() {
        QuizService service = new QuizService(twoQuestions());
        var start = service.startAttempt();
        var answer = service.submitAnswer(start.attemptId(), 1);
        assertTrue(answer.correct());
        assertEquals(1, answer.score());
    }

    @Test
    void wrongAnswerDoesNotIncrementScore() {
        QuizService service = new QuizService(twoQuestions());
        var start = service.startAttempt();
        var answer = service.submitAnswer(start.attemptId(), 0);
        assertFalse(answer.correct());
        assertEquals(0, answer.score());
    }

    @Test
    void completesAfterTheLastQuestion() {
        QuizService service = new QuizService(twoQuestions());
        var start = service.startAttempt();

        var afterFirst = service.submitAnswer(start.attemptId(), 1);
        assertFalse(afterFirst.completed());
        assertNotNull(afterFirst.nextQuestion());

        var afterSecond = service.submitAnswer(start.attemptId(), 1);
        assertTrue(afterSecond.completed());
        assertNull(afterSecond.nextQuestion());
        assertEquals(2, afterSecond.score());
    }

    @Test
    void cannotAnswerAfterCompletion() {
        QuizService service = new QuizService(twoQuestions());
        var start = service.startAttempt();
        service.submitAnswer(start.attemptId(), 1);
        service.submitAnswer(start.attemptId(), 1);
        assertThrows(IllegalStateException.class, () -> service.submitAnswer(start.attemptId(), 1));
    }

    @Test
    void rejectsAnOutOfRangeOptionIndex() {
        QuizService service = new QuizService(twoQuestions());
        var start = service.startAttempt();
        assertThrows(IllegalArgumentException.class, () -> service.submitAnswer(start.attemptId(), 5));
        assertThrows(IllegalArgumentException.class, () -> service.submitAnswer(start.attemptId(), -1));
    }

    @Test
    void unknownAttemptIdThrows() {
        QuizService service = new QuizService(twoQuestions());
        assertThrows(NoSuchElementException.class, () -> service.submitAnswer("does-not-exist", 0));
    }

    @Test
    void resultThrowsBeforeCompletion() {
        QuizService service = new QuizService(twoQuestions());
        var start = service.startAttempt();
        assertThrows(IllegalStateException.class, () -> service.getResult(start.attemptId()));
    }

    @Test
    void resultRevealsCorrectAnswersOnlyAfterCompletion() {
        QuizService service = new QuizService(twoQuestions());
        var start = service.startAttempt();
        service.submitAnswer(start.attemptId(), 1); // correct
        service.submitAnswer(start.attemptId(), 0); // wrong

        var result = service.getResult(start.attemptId());
        assertEquals(1, result.score());
        assertEquals(2, result.total());
        assertEquals(2, result.review().size());
        assertEquals(1, result.review().get(0).correctAnswer());
        assertTrue(result.review().get(0).wasCorrect());
        assertFalse(result.review().get(1).wasCorrect());
    }

    @Test
    void rejectsAnEmptyQuestionList() {
        assertThrows(IllegalArgumentException.class, () -> new QuizService(List.of()));
    }
}
