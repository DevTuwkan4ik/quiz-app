package dev.tuwkan.quiz;

import java.util.List;

public final class QuizData {
    private QuizData() {
    }

    public static List<Question> defaultQuestions() {
        return List.of(
                new Question("q1", "What does HTTP stand for?",
                        List.of("HyperText Transfer Protocol", "High Transfer Text Protocol",
                                "HyperText Transmission Process", "Host Transfer Text Protocol"),
                        0),
                new Question("q2", "Which data structure uses LIFO order?",
                        List.of("Queue", "Stack", "Linked list", "Heap"),
                        1),
                new Question("q3", "What is the time complexity of binary search on a sorted array?",
                        List.of("O(n)", "O(n log n)", "O(log n)", "O(1)"),
                        2),
                new Question("q4", "Which HTTP status code means \"Not Found\"?",
                        List.of("200", "301", "404", "500"),
                        2),
                new Question("q5", "In Git, which command creates a new branch?",
                        List.of("git branch <name>", "git commit -b <name>", "git new <name>", "git checkout --new <name>"),
                        0));
    }
}
