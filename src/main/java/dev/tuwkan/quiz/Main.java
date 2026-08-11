package dev.tuwkan.quiz;

import java.io.IOException;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        QuizHttpServer server = new QuizHttpServer(new QuizService(QuizData.defaultQuestions()), port);
        server.start();
        System.out.println("quiz-app listening on :" + port);
    }
}
