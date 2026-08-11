package dev.tuwkan.quiz;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuizHttpServerTest {
    private QuizHttpServer server;
    private HttpClient client;
    private String baseUrl;

    @BeforeEach
    void setUp() throws IOException {
        List<Question> questions = List.of(
                new Question("q1", "1+1?", List.of("1", "2", "3"), 1),
                new Question("q2", "2+2?", List.of("3", "4", "5"), 1));
        server = new QuizHttpServer(new QuizService(questions), 0);
        server.start();
        baseUrl = "http://localhost:" + server.port();
        client = HttpClient.newHttpClient();
    }

    @AfterEach
    void tearDown() {
        server.stop();
    }

    private HttpResponse<String> post(String path, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path)).GET().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void startReturnsAttemptIdAndFirstQuestionWithoutTheAnswer() throws Exception {
        var response = post("/api/quiz/start", "");
        assertEquals(201, response.statusCode());
        assertTrue(response.body().contains("\"attemptId\""));
        assertTrue(response.body().contains("q1"));
        assertFalse(response.body().contains("correctOptionIndex"));
    }

    @Test
    void answeringCorrectlyIncreasesScore() throws Exception {
        String attemptId = extractAttemptId(post("/api/quiz/start", "").body());

        var response = post("/api/quiz/" + attemptId + "/answer", "{\"optionIndex\":1}");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"correct\":true"));
        assertTrue(response.body().contains("\"score\":1"));
    }

    @Test
    void resultIsRejectedBeforeCompletion() throws Exception {
        String attemptId = extractAttemptId(post("/api/quiz/start", "").body());

        var response = get("/api/quiz/" + attemptId + "/result");

        assertEquals(409, response.statusCode());
    }

    @Test
    void fullQuizFlowEndsWithACorrectResult() throws Exception {
        String attemptId = extractAttemptId(post("/api/quiz/start", "").body());
        post("/api/quiz/" + attemptId + "/answer", "{\"optionIndex\":1}"); // correct
        var last = post("/api/quiz/" + attemptId + "/answer", "{\"optionIndex\":0}"); // wrong

        assertTrue(last.body().contains("\"completed\":true"));

        var result = get("/api/quiz/" + attemptId + "/result");
        assertEquals(200, result.statusCode());
        assertTrue(result.body().contains("\"score\":1"));
        assertTrue(result.body().contains("\"total\":2"));
        assertTrue(result.body().contains("\"correctAnswer\":1")); // revealed only now
    }

    @Test
    void unknownAttemptReturns404() throws Exception {
        var response = post("/api/quiz/does-not-exist/answer", "{\"optionIndex\":0}");
        assertEquals(404, response.statusCode());
    }

    @Test
    void wrongHttpMethodReturns405() throws Exception {
        var response = get("/api/quiz/start");
        assertEquals(405, response.statusCode());
    }

    @Test
    void malformedAnswerBodyReturns400() throws Exception {
        String attemptId = extractAttemptId(post("/api/quiz/start", "").body());

        var response = post("/api/quiz/" + attemptId + "/answer", "{}");

        assertEquals(400, response.statusCode());
    }

    private static String extractAttemptId(String json) {
        Matcher m = Pattern.compile("\"attemptId\":\"([^\"]+)\"").matcher(json);
        assertTrue(m.find());
        return m.group(1);
    }
}
