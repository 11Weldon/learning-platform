# REST API

Базовый путь `/api`, формат JSON. Интерактивная документация: `/swagger-ui.html`.

## Коды ответов

| Код | Когда |
|---|---|
| 200 / 201 / 204 | успех / создано / удалено |
| 400 | ошибка валидации или бизнес-правила (истёк срок, неверная роль, балл выше максимума) |
| 403 | действие не разрешено (не записан на курс, не преподаватель курса, чужое решение) |
| 404 | объект не найден |
| 409 | дубликат или запрет из-за связанных данных |

Ошибки возвращаются в формате ProblemDetail:

```json
{"type":"about:blank","title":"Bad Request","status":400,"detail":"Ошибка валидации",
 "instance":"/api/users","errors":{"email":"must be a well-formed email address"}}
```

## Пользователи

| Метод | Путь | Описание |
|---|---|---|
| POST, GET | `/users` | создать; список (`?role=STUDENT`) |
| GET, PUT, DELETE | `/users/{id}` | получить, изменить, удалить |
| GET, PUT | `/users/{id}/profile` | профиль (1-1) |
| GET | `/users/{id}/courses` | курсы студента |
| GET | `/users/{id}/assignments` | задания по его курсам |
| GET | `/users/{id}/submissions` | его решения и оценки |
| GET | `/users/{id}/quiz-results` | результаты тестов |
| GET | `/users/{id}/progress` | успеваемость по курсам |

`{"name":"Анна","email":"anna@example.com","role":"STUDENT"}`

## Категории, теги, курсы

| Метод | Путь |
|---|---|
| POST, GET | `/categories` |
| GET, PUT, DELETE | `/categories/{id}` |
| POST, GET | `/tags` |
| PUT, DELETE | `/tags/{id}` |
| POST, GET | `/courses` (`?categoryId=` или `?tag=`) |
| GET, PUT, DELETE | `/courses/{id}` |
| PUT, DELETE | `/courses/{id}/tags/{tagId}` |

Курс можно создать сразу со структурой:

```json
{"title":"JPA","categoryId":1,"teacherId":1,"durationHours":20,"startDate":"2027-02-01",
 "modules":[{"title":"Модуль 1","orderIndex":1,"lessons":[{"title":"Урок 1","orderIndex":1}]}]}
```

`PUT /courses/{id}` меняет свойства курса; поле `modules` при обновлении не используется.

## Модули, уроки, материалы, расписание

| Метод | Путь |
|---|---|
| POST | `/courses/{id}/modules` |
| GET, PUT, DELETE | `/modules/{id}` |
| POST | `/modules/{id}/lessons` |
| GET, PUT, DELETE | `/lessons/{id}` |
| POST, GET | `/lessons/{id}/materials` |
| PUT, DELETE | `/materials/{id}` |
| POST, GET | `/courses/{id}/schedule` |
| PUT, DELETE | `/schedule/{id}` |

Материал: `{"title":"Документация","type":"LINK","url":"https://..."}`
(`LINK`, `DOCUMENT`, `VIDEO`, `PRESENTATION`).

Занятие: `{"title":"Вебинар","startsAt":"2027-02-01T18:00:00","endsAt":"2027-02-01T20:00:00","location":"Онлайн"}`

## Запись на курс и отзывы

| Метод | Путь | Описание |
|---|---|---|
| POST, DELETE | `/courses/{id}/enroll?user={userId}` | записаться, отписаться |
| GET | `/courses/{id}/students` | студенты курса |
| PATCH | `/enrollments/{id}` | `{"status":"COMPLETED"}` |
| POST, GET | `/courses/{id}/reviews` | `{"studentId":2,"rating":5,"comment":"..."}` |
| PUT, DELETE | `/reviews/{id}` | изменить, удалить |

## Задания и решения

| Метод | Путь | Описание |
|---|---|---|
| POST, GET | `/lessons/{id}/assignments` | `{"title":"ДЗ","maxScore":100,"dueDate":"2027-03-01T23:59:00"}` |
| GET, PUT, DELETE | `/assignments/{id}` | |
| POST | `/assignments/{id}/submit` | `{"studentId":2,"content":"..."}` |
| GET | `/assignments/{id}/submissions` | все решения по заданию |
| GET, PUT, DELETE | `/submissions/{id}` | изменить и удалить можно только до проверки |
| PUT | `/submissions/{id}/grade` | `{"teacherId":1,"score":90,"feedback":"..."}` |

## Тесты

| Метод | Путь | Описание |
|---|---|---|
| POST | `/modules/{id}/quiz` | создать тест с вопросами |
| GET | `/quizzes/{id}` | без правильных ответов |
| GET | `/quizzes/{id}/answers?teacherId=` | с ответами, только преподавателю курса |
| PUT, DELETE | `/quizzes/{id}` | |
| POST | `/quizzes/{id}/questions` | добавить вопрос |
| PUT, DELETE | `/questions/{id}` | изменить, удалить вопрос |
| POST | `/quizzes/{id}/take` | `{"studentId":2,"answers":{"1":[1],"2":[3,4]}}` |
| GET | `/quizzes/{id}/results` | результаты по тесту |
| GET | `/courses/{id}/quiz-results` | результаты по курсу |

Типы вопросов: `SINGLE_CHOICE`, `MULTIPLE_CHOICE`. Одна попытка на студента. Балл за вопрос даётся,
только если выбраны все правильные варианты и ни одного лишнего. Порог прохождения 60%.
