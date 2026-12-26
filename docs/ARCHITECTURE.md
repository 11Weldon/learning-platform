# Архитектура

```
web (REST, JSON) -> service (бизнес-логика, транзакции) -> repository (Spring Data) -> entity -> PostgreSQL
```

## Модули проекта (пакеты `ru.learn.platform`)

| Пакет | Назначение |
|---|---|
| `entity` | JPA-сущности и перечисления |
| `repository` | интерфейсы `JpaRepository`, запросы с `JOIN FETCH` и `@EntityGraph` |
| `service` | правила предметной области; `RoleGuard` проверяет роли, `QuizScorer` считает баллы |
| `web` | тонкие REST-контроллеры |
| `dto` | записи запросов и ответов с валидацией; сущности наружу не отдаются |
| `exception` | исключения и единый `@RestControllerAdvice` |
| `config` | загрузка демо-данных |

## Модель данных: 17 сущностей

| Сущность | Таблица | Основные связи |
|---|---|---|
| User | users | 1-1 Profile; 1-M Course, Enrollment, Submission, QuizSubmission, CourseReview |
| Profile | profiles | 1-1 User |
| Category | categories | 1-M Course |
| Course | courses | M-1 Category, User; 1-M CourseModule, Enrollment, CourseReview, ScheduleEvent; M-M Tag |
| CourseModule | modules | M-1 Course; 1-M Lesson; 1-1 Quiz |
| Lesson | lessons | M-1 CourseModule; 1-M Assignment, LessonMaterial |
| LessonMaterial | lesson_materials | M-1 Lesson |
| ScheduleEvent | schedule_events | M-1 Course |
| Assignment | assignments | M-1 Lesson; 1-M Submission |
| Submission | submissions | M-1 Assignment, User |
| Quiz | quizzes | 1-1 CourseModule; 1-M Question, QuizSubmission |
| Question | questions | M-1 Quiz; 1-M AnswerOption |
| AnswerOption | answer_options | M-1 Question |
| QuizSubmission | quiz_submissions | M-1 Quiz, User |
| CourseReview | course_reviews | M-1 Course, User |
| Tag | tags | M-M Course |
| Enrollment | enrollments | M-1 User, Course |

Связующая таблица `course_tag` реализует `@ManyToMany` без отдельной сущности.

```mermaid
erDiagram
    users ||--o| profiles : has
    users ||--o{ courses : teaches
    users ||--o{ enrollments : makes
    users ||--o{ submissions : sends
    users ||--o{ quiz_submissions : takes
    users ||--o{ course_reviews : writes
    categories ||--o{ courses : contains
    courses ||--o{ modules : has
    courses ||--o{ enrollments : has
    courses ||--o{ course_reviews : has
    courses ||--o{ schedule_events : has
    courses }o--o{ tags : course_tag
    modules ||--o{ lessons : has
    modules ||--o| quizzes : may_have
    lessons ||--o{ assignments : has
    lessons ||--o{ lesson_materials : has
    assignments ||--o{ submissions : receives
    quizzes ||--o{ questions : has
    quizzes ||--o{ quiz_submissions : results
    questions ||--o{ answer_options : has
```

## Ограничения уникальности

`users.email`, `categories.name`, `tags.name`, `profiles.user_id`, `quizzes.module_id`,
`enrollments(user_id, course_id)`, `submissions(student_id, assignment_id)`,
`quiz_submissions(student_id, quiz_id)`, `course_reviews(student_id, course_id)`.

Сервисы проверяют дубликаты заранее, а ограничения БД защищают от одновременных запросов (ответ 409).

## Ленивая загрузка

* Все коллекции и все `@ManyToOne` / `@OneToOne` объявлены как `LAZY`.
* `spring.jpa.open-in-view=false`: вне транзакции сервиса обращение к незагруженной связи даёт
  `LazyInitializationException` (см. `LazyLoadingIntegrationTest`).
* Решения: преобразование в DTO внутри транзакции; `JOIN FETCH` (структура курса);
  `@EntityGraph` (списки); `Hibernate.initialize`.
* Структура курса грузится двумя запросами: одновременный fetch двух `List` вызывает
  `MultipleBagFetchException`.
* Особенность Hibernate: обратная сторона `@OneToOne(mappedBy=...)` (`User.profile`, `CourseModule.quiz`)
  без bytecode enhancement загружается дополнительным запросом сразу, несмотря на `LAZY`.

## Правила удаления

| Что удаляется | Поведение |
|---|---|
| Курс | запрещено (409), если есть записи, решения или результаты тестов; иначе каскадом удаляется структура |
| Модуль, урок | запрещено, если есть решения (для модуля и результаты тестов) |
| Задание, тест | запрещено, если есть решения или результаты |
| Пользователь | преподавателя с курсами удалить нельзя; у студента каскадом удаляется вся его активность |
| Категория | запрещено, если есть курсы |
| Тег | убирается из курсов, курсы остаются |
