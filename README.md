<p align="right">🇷🇺 <b>Русский</b> · <a href="README_EN.md">🇬🇧 English</a></p>

# ❓ quiz-app

Квиз-API на Java — только стандартная библиотека (`com.sun.net.httpserver`,
без Spring и без JSON-библиотек). Главная идея: **клиент физически не
может** ни узнать правильный ответ раньше времени, ни подделать счёт —
всё решает сервер.

![Java](https://img.shields.io/badge/Java-007396?style=flat-square&logo=openjdk&logoColor=white)
![CI](https://github.com/DevTuwkan4ik/quiz-app/actions/workflows/ci.yml/badge.svg)
![License](https://img.shields.io/badge/license-MIT-green?style=flat-square)

## ✨ Как обеспечена честность

- `PublicQuestion` (то, что видит клиент) — отдельный record **без поля
  правильного ответа**. Не «поле скрыто в JSON», а его физически нет в
  типе — утечка невозможна даже случайно, компилятор бы не дал добавить
  его в сериализацию по ошибке.
- Клиент отправляет только `optionIndex` — не может прислать «я ответил
  правильно» или готовый счёт. Счёт считает и хранит только сервер
  (`ConcurrentHashMap<attemptId, Attempt>`).
- Правильные ответы раскрываются **только** в `GET /result`, и только
  после завершения попытки (`409`, если квиз ещё не пройден).

## 🚀 Использование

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
# (только после completed:true) {"score":4,"total":5,"review":[...]}
```

## 🧪 Тесты

```bash
mvn verify
```

23 теста: логика `QuizService` напрямую (счёт, порядок вопросов,
запрет ответа после завершения, `IllegalArgumentException`/`
NoSuchElementException` на некорректных входах), юнит-тесты
самодельного JSON-хелпера, и **интеграционные** тесты — настоящий
`HttpServer` на эфемерном порту плюс настоящий `java.net.http.HttpClient`,
делающий реальные HTTP-запросы (не моки).

## 🧱 Структура

```
quiz-app/
├── src/main/java/dev/tuwkan/quiz/
│   ├── Main.java
│   ├── QuizHttpServer.java     # com.sun.net.httpserver, роутинг
│   ├── QuizService.java          # server-authoritative логика
│   ├── Question.java / QuizData.java
│   ├── Attempt.java / AnswerRecord.java
│   └── Json.java                   # минимальный JSON без зависимостей
└── src/test/java/dev/tuwkan/quiz/
    ├── QuizServiceTest.java
    ├── QuizHttpServerTest.java       # реальные HTTP-запросы
    └── JsonTest.java
```

## 📝 Лицензия

[MIT](LICENSE)
