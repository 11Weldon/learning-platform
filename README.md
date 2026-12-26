# Учебная платформа (Spring Boot + JPA/Hibernate + PostgreSQL)

Система управления учебными курсами: структура курсов и материалы, расписание, запись студентов,
домашние задания с оценками, тесты и отзывы.

**Стек:** Java 17+, Spring Boot 3.5, Spring Data JPA, Hibernate 6, PostgreSQL 16, Maven, springdoc (Swagger UI),
JUnit 5, H2 и Testcontainers, Docker, GitHub Actions.

## Быстрый запуск (нужен только Docker)

```bash
cp .env.example .env        # Windows: copy .env.example .env
docker compose up --build
```

| Что | Адрес |
|---|---|
| Веб-интерфейс | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |

Остановить: `docker compose down`. Остановить и очистить базу: `docker compose down -v`.

## Запуск без Docker

Нужны JDK 17+, Maven 3.9+ и PostgreSQL.

```bash
createdb -U postgres learning_platform
export DB_PASSWORD=ваш_пароль          # PowerShell: $env:DB_PASSWORD="ваш_пароль"
mvn spring-boot:run
```

Схема базы создаётся и обновляется автоматически (`ddl-auto: update`).

## Конфигурация

| Переменная | По умолчанию | Назначение |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/learning_platform` | адрес базы |
| `DB_USERNAME` | `postgres` | пользователь БД |
| `DB_PASSWORD` | нет, обязательна | пароль БД |
| `SERVER_PORT` | `8080` | порт приложения |
| `DDL_AUTO` | `update` | режим Hibernate |
| `DEMO_DATA` | `true` | загрузка демо-данных в пустую базу |
| `LOG_LEVEL` | `INFO` | уровень логов приложения |

Профили: **dev** (по умолчанию, PostgreSQL) и **test** (H2, схема пересоздаётся, файл `src/test/resources/application-test.yml`).

## Демо-данные

При первом запуске на пустой базе создаются:

| id | Пользователь | Роль |
|---|---|---|
| 1 | Иван Преподавателев | TEACHER |
| 2 | Анна Студентова | STUDENT (записана на курс 1, есть оценка и результат теста) |
| 3 | Пётр Учеников | STUDENT (записан на курс 2) |
| 4 | Администратор | ADMIN |

Курс 1 «Основы Hibernate»: 2 модуля, 3 урока, 2 задания, тест, материал, занятие в расписании.
Курс 2 «PostgreSQL для начинающих».

## Сценарий ручной проверки

Выполняется в Swagger UI или через curl (bash) на чистой базе.

```bash
API=http://localhost:8080/api
J='Content-Type: application/json'

curl $API/courses                                  # список курсов
curl $API/courses/1                                # структура: модули и уроки
curl -X POST "$API/courses/1/enroll?user=3"        # запись: 201, повторно 409
curl -X POST $API/assignments/1/submit -H "$J" -d '{"studentId":3,"content":"Моё решение"}'
curl $API/assignments/1/submissions                # id решения Петра: 2
curl -X PUT $API/submissions/2/grade -H "$J" -d '{"teacherId":1,"score":85,"feedback":"Хорошо"}'
curl $API/quizzes/1                                # вопросы без правильных ответов
curl -X POST $API/quizzes/1/take -H "$J" -d '{"studentId":3,"answers":{"1":[1],"2":[3,4]}}'   # 100%
curl $API/users/3/progress                         # успеваемость
curl -X DELETE $API/courses/1                      # 409: есть студенты
```

Автоматическая проверка запущенного приложения (Linux, macOS, Git Bash):

```bash
bash scripts/smoke-test.sh
```

## Тестирование

```bash
mvn verify                             # тесты, покрытие, checkstyle
docker compose run --rm tests          # то же без локальной Java
```

* Отчёт о покрытии: `target/site/jacoco/index.html`.
* Интеграционные тесты работают на H2 и не требуют внешних сервисов.
* `PostgresIntegrationTest` использует Testcontainers и пропускается, если Docker недоступен
  (в том числе внутри сервиса `tests`).

| Класс | Что проверяет |
|---|---|
| `SchemaIntegrationTest` | создание таблиц и ограничений уникальности |
| `RepositoryCrudIntegrationTest` | CRUD, каскадное сохранение и удаление, дубликаты |
| `LazyLoadingIntegrationTest` | `LazyInitializationException` и способы решения |
| `LearningFlowIntegrationTest` | запись, решения, оценки, тесты, правила удаления, успеваемость |
| `RestApiIntegrationTest` | коды ответов 200, 201, 204, 400, 404, 409 |
| `DemoDataIntegrationTest` | предзаполнение данными |
| `PostgresIntegrationTest` | работа на настоящем PostgreSQL |
| `QuizScorerTest`, `EnrollmentServiceTest` | unit-тесты бизнес-логики |

## Документация

* [REST API](docs/API.md)
* [Архитектура, модули, модель данных, ленивая загрузка](docs/ARCHITECTURE.md)
* [Анализ требований и план](docs/PLAN.md)

## Внешние библиотеки

Все зависимости объявлены в `pom.xml` и скачиваются Maven автоматически, ручная установка не нужна.

## Ограничения

* Аутентификации нет (по заданию Spring Security не требуется). Роли и принадлежность проверяются по
  переданным id, поэтому для боевого использования нужно добавить Spring Security.
* `timeLimitMinutes` теста хранится, но не контролируется: для этого нужно фиксировать начало попытки.
* Для боевой базы вместо `ddl-auto` следует использовать миграции (Flyway или Liquibase).
