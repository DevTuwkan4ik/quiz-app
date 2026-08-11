<p align="right"><a href="README.md">🇷🇺 Русский</a> · 🇬🇧 <b>English</b></p>

# ❓ quiz-app

A quiz API in Java — standard library only (`com.sun.net.httpserver`, no
Spring, no JSON library). The core idea: the client **physically cannot**
learn a correct answer early or fake a score — the server decides
everything.

![Java](https://img.shields.io/badge/Java-007396?style=flat-square&logo=openjdk&logoColor=white)
![CI](https://github.com/DevTuwkan4ik/quiz-app/actions/workflows/ci.yml/badge.svg)
![License](https://img.shields.io/badge/license-MIT-green?style=flat-square)

## ✨ How fairness is enforced

- `PublicQuestion` (what the client sees) is a separate record **with no
  correct-answer field at all**. Not "the field is hidden in JSON" — it
  doesn't exist on the type, so it can't leak even by accident; the
  compiler wouldn't let it slip into serialization by mistake.
- The client only ever sends `optionIndex` — it can't claim "I got it
  right" or submit a ready-made score. Only the server computes and
  stores the score (`ConcurrentHashMap<attemptId, Attempt>`).
- Correct answers are revealed **only** by `GET /result`, and only after
  the attempt is completed (`409` if the quiz isn't finished yet).

## 🚀 Usage

```bash
git clone https://github.com/DevTuwkan4ik/quiz-app.git
cd quiz-app
mvn package
java -jar target/quiz-app-1.0.0.jar 8080
```

```bash
curl -X POST http://localhost:8080/api/quiz/start
# {"attemptId":"...","question":{"id":"q1","text":"...","options":[...]}}

curl -X POST http://localhost:8080/api/quiz/<id>/answer -d '{"optionIndex":0}'
# {"correct":true,"score":1,"completed":false,"nextQuestion":{...}}

curl http://localhost:8080/api/quiz/<id>/result
# (only after completed:true) {"score":4,"total":5,"review":[...]}
```

## 🧪 Tests

```bash
mvn verify
```

23 tests: `QuizService` logic directly (scoring, question order,
rejecting answers after completion, `IllegalArgumentException`/
`NoSuchElementException` on bad input), unit tests for the hand-rolled
JSON helper, and **integration** tests — a real `HttpServer` on an
ephemeral port plus a real `java.net.http.HttpClient` making genuine
HTTP requests (no mocks).

## 🧱 Structure

```
quiz-app/
├── src/main/java/dev/tuwkan/quiz/
│   ├── Main.java
│   ├── QuizHttpServer.java     # com.sun.net.httpserver, routing
│   ├── QuizService.java          # server-authoritative logic
│   ├── Question.java / QuizData.java
│   ├── Attempt.java / AnswerRecord.java
│   └── Json.java                   # dependency-free minimal JSON
└── src/test/java/dev/tuwkan/quiz/
    ├── QuizServiceTest.java
    ├── QuizHttpServerTest.java       # real HTTP requests
    └── JsonTest.java
```

## 📝 License

[MIT](LICENSE)
