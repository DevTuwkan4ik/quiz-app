package dev.tuwkan.quiz;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class QuizHttpServer {
    private static final Pattern ANSWER_PATH = Pattern.compile("^/api/quiz/([^/]+)/answer$");
    private static final Pattern RESULT_PATH = Pattern.compile("^/api/quiz/([^/]+)/result$");

    private final QuizService quizService;
    private final HttpServer httpServer;

    public QuizHttpServer(QuizService quizService, int port) throws IOException {
        this.quizService = quizService;
        this.httpServer = HttpServer.create(new InetSocketAddress(port), 0);
        // HttpServer routes to the longest matching registered prefix, so
        // "/api/quiz/start" wins over "/api/quiz/" for that exact path.
        httpServer.createContext("/api/quiz/start", this::handleStart);
        httpServer.createContext("/api/quiz/", this::handleAnswerOrResult);
    }

    public void start() {
        httpServer.start();
    }

    public void stop() {
        httpServer.stop(0);
    }

    public int port() {
        return httpServer.getAddress().getPort();
    }

    private void handleStart(HttpExchange exchange) throws IOException {
        if (!"POST".equals(exchange.getRequestMethod())) {
            sendError(exchange, 405, "method not allowed");
            return;
        }
        var result = quizService.startAttempt();
        String body = "{"
                + "\"attemptId\":" + Json.string(result.attemptId()) + ","
                + "\"question\":" + questionJson(result.question())
                + "}";
        sendJson(exchange, 201, body);
    }

    private void handleAnswerOrResult(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();

        Matcher answerMatcher = ANSWER_PATH.matcher(path);
        if (answerMatcher.matches()) {
            handleAnswer(exchange, answerMatcher.group(1));
            return;
        }
        Matcher resultMatcher = RESULT_PATH.matcher(path);
        if (resultMatcher.matches()) {
            handleResult(exchange, resultMatcher.group(1));
            return;
        }
        sendError(exchange, 404, "not found");
    }

    private void handleAnswer(HttpExchange exchange, String attemptId) throws IOException {
        if (!"POST".equals(exchange.getRequestMethod())) {
            sendError(exchange, 405, "method not allowed");
            return;
        }
        String requestBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        try {
            int optionIndex = Json.extractIntField(requestBody, "optionIndex");
            var result = quizService.submitAnswer(attemptId, optionIndex);
            String body = "{"
                    + "\"correct\":" + result.correct() + ","
                    + "\"score\":" + result.score() + ","
                    + "\"completed\":" + result.completed() + ","
                    + "\"nextQuestion\":" + (result.nextQuestion() == null ? "null" : questionJson(result.nextQuestion()))
                    + "}";
            sendJson(exchange, 200, body);
        } catch (NoSuchElementException e) {
            sendError(exchange, 404, e.getMessage());
        } catch (IllegalStateException | IllegalArgumentException e) {
            sendError(exchange, 400, e.getMessage());
        }
    }

    private void handleResult(HttpExchange exchange, String attemptId) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            sendError(exchange, 405, "method not allowed");
            return;
        }
        try {
            var result = quizService.getResult(attemptId);
            List<QuizService.ReviewItem> items = result.review();
            StringBuilder review = new StringBuilder("[");
            for (int i = 0; i < items.size(); i++) {
                if (i > 0) review.append(',');
                var item = items.get(i);
                review.append('{')
                        .append("\"questionId\":").append(Json.string(item.questionId())).append(',')
                        .append("\"text\":").append(Json.string(item.text())).append(',')
                        .append("\"yourAnswer\":").append(item.yourAnswer()).append(',')
                        .append("\"correctAnswer\":").append(item.correctAnswer()).append(',')
                        .append("\"wasCorrect\":").append(item.wasCorrect())
                        .append('}');
            }
            review.append(']');
            String body = "{"
                    + "\"score\":" + result.score() + ","
                    + "\"total\":" + result.total() + ","
                    + "\"review\":" + review
                    + "}";
            sendJson(exchange, 200, body);
        } catch (NoSuchElementException e) {
            sendError(exchange, 404, e.getMessage());
        } catch (IllegalStateException e) {
            sendError(exchange, 409, e.getMessage());
        }
    }

    private static String questionJson(QuizService.PublicQuestion q) {
        return "{"
                + "\"id\":" + Json.string(q.id()) + ","
                + "\"text\":" + Json.string(q.text()) + ","
                + "\"options\":" + Json.stringArray(q.options())
                + "}";
    }

    private static void sendJson(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void sendError(HttpExchange exchange, int status, String message) throws IOException {
        sendJson(exchange, status, "{\"error\":" + Json.string(message == null ? "error" : message) + "}");
    }
}
