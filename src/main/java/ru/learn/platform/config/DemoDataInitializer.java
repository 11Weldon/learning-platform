package ru.learn.platform.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.learn.platform.dto.CatalogDtos.CategoryRequest;
import ru.learn.platform.dto.CatalogDtos.TagRequest;
import ru.learn.platform.dto.ContentDtos.LessonRequest;
import ru.learn.platform.dto.ContentDtos.MaterialRequest;
import ru.learn.platform.dto.ContentDtos.ModuleRequest;
import ru.learn.platform.dto.ContentDtos.ModuleResponse;
import ru.learn.platform.dto.ContentDtos.ScheduleRequest;
import ru.learn.platform.dto.CourseDtos.CourseRequest;
import ru.learn.platform.dto.LearningDtos.AssignmentRequest;
import ru.learn.platform.dto.LearningDtos.GradeRequest;
import ru.learn.platform.dto.LearningDtos.ReviewRequest;
import ru.learn.platform.dto.LearningDtos.SubmitRequest;
import ru.learn.platform.dto.QuizDtos.OptionRequest;
import ru.learn.platform.dto.QuizDtos.QuestionRequest;
import ru.learn.platform.dto.QuizDtos.QuestionResponse;
import ru.learn.platform.dto.QuizDtos.QuizRequest;
import ru.learn.platform.dto.QuizDtos.QuizResponse;
import ru.learn.platform.dto.QuizDtos.TakeQuizRequest;
import ru.learn.platform.dto.UserDtos.ProfileRequest;
import ru.learn.platform.dto.UserDtos.UserRequest;
import ru.learn.platform.entity.MaterialType;
import ru.learn.platform.entity.QuestionType;
import ru.learn.platform.entity.Role;
import ru.learn.platform.repository.UserRepository;
import ru.learn.platform.service.AssignmentService;
import ru.learn.platform.service.CatalogService;
import ru.learn.platform.service.ContentService;
import ru.learn.platform.service.CourseService;
import ru.learn.platform.service.EnrollmentService;
import ru.learn.platform.service.QuizResultService;
import ru.learn.platform.service.QuizService;
import ru.learn.platform.service.ReviewService;
import ru.learn.platform.service.ScheduleService;
import ru.learn.platform.service.SubmissionService;
import ru.learn.platform.service.UserService;

/** Демо-данные для проверки «из коробки». Заполняет только пустую базу, всё в одной транзакции. */
@Component
@ConditionalOnProperty(name = "app.demo-data", havingValue = "true")
public class DemoDataInitializer implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DemoDataInitializer.class);

    private final UserRepository userRepository;
    private final UserService users;
    private final CatalogService catalog;
    private final CourseService courses;
    private final ContentService content;
    private final ScheduleService schedule;
    private final EnrollmentService enrollments;
    private final AssignmentService assignments;
    private final SubmissionService submissions;
    private final QuizService quizzes;
    private final QuizResultService quizResults;
    private final ReviewService reviews;

    public DemoDataInitializer(UserRepository userRepository, UserService users, CatalogService catalog,
            CourseService courses, ContentService content, ScheduleService schedule, EnrollmentService enrollments,
            AssignmentService assignments, SubmissionService submissions, QuizService quizzes,
            QuizResultService quizResults, ReviewService reviews) {
        this.userRepository = userRepository;
        this.users = users;
        this.catalog = catalog;
        this.courses = courses;
        this.content = content;
        this.schedule = schedule;
        this.enrollments = enrollments;
        this.assignments = assignments;
        this.submissions = submissions;
        this.quizzes = quizzes;
        this.quizResults = quizResults;
        this.reviews = reviews;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            return;
        }
        Long teacher = user("Иван Преподавателев", "teacher@example.com", Role.TEACHER);
        Long anna = user("Анна Студентова", "anna@example.com", Role.STUDENT);
        Long petr = user("Пётр Учеников", "petr@example.com", Role.STUDENT);
        user("Администратор", "admin@example.com", Role.ADMIN);
        users.saveProfile(teacher, new ProfileRequest("Java-разработчик, 10 лет опыта", null, "+7 900 000-00-00"));

        Long hibernate = createHibernateCourse(teacher);
        createDatabaseCourse(teacher, petr);
        fillHibernateCourse(hibernate, teacher, anna);
        LOG.info("Демо-данные загружены");
    }

    private Long user(String name, String email, Role role) {
        return users.create(new UserRequest(name, email, role)).id();
    }

    private Long createHibernateCourse(Long teacher) {
        Long category = catalog.createCategory(new CategoryRequest("Программирование")).id();
        ModuleRequest basics = new ModuleRequest("Введение в ORM", 1, "Сущности и связи", List.of(
                new LessonRequest("Что такое ORM", "Объектно-реляционное отображение.", null, 1),
                new LessonRequest("Первая сущность", "Аннотации @Entity и @Id.", null, 2)));
        ModuleRequest lazy = new ModuleRequest("Загрузка данных", 2, "Lazy и Eager", List.of(
                new LessonRequest("Ленивая загрузка", "LazyInitializationException и JOIN FETCH.", null, 1)));
        Long course = courses.create(new CourseRequest("Основы Hibernate", "ORM на практике", 40,
                LocalDate.now().plusDays(7), category, teacher, List.of(basics, lazy))).id();
        courses.addTag(course, catalog.createTag(new TagRequest("Java")).id());
        courses.addTag(course, catalog.createTag(new TagRequest("Hibernate")).id());
        return course;
    }

    private void createDatabaseCourse(Long teacher, Long student) {
        Long category = catalog.createCategory(new CategoryRequest("Базы данных")).id();
        Long course = courses.create(new CourseRequest("PostgreSQL для начинающих", "SQL и индексы", 24,
                LocalDate.now().plusDays(14), category, teacher, null)).id();
        enrollments.enroll(course, student);
    }

    private void fillHibernateCourse(Long course, Long teacher, Long student) {
        List<ModuleResponse> modules = courses.get(course).modules();
        Long lesson = modules.get(0).lessons().get(0).id();
        content.addMaterial(lesson, new MaterialRequest("Документация Hibernate", MaterialType.LINK,
                "https://hibernate.org/orm/documentation/"));
        LocalDateTime start = LocalDateTime.now().plusDays(7).truncatedTo(ChronoUnit.HOURS);
        schedule.create(course, new ScheduleRequest("Вводный вебинар", start, start.plusHours(2), "Онлайн"));

        enrollments.enroll(course, student);
        Long assignment = assignments.create(lesson, new AssignmentRequest("Эссе про ORM",
                "Опишите плюсы и минусы ORM", LocalDateTime.now().plusDays(30), 100)).id();
        assignments.create(modules.get(0).lessons().get(1).id(), new AssignmentRequest("Создайте сущность",
                "Напишите класс с @Entity", LocalDateTime.now().plusDays(45), 50));
        Long submission = submissions.submit(assignment,
                new SubmitRequest(student, "ORM избавляет от ручного маппинга.")).id();
        submissions.grade(submission, new GradeRequest(teacher, 90, "Отличная работа"));
        passQuiz(createQuiz(modules.get(0).id()), student);
        reviews.create(course, new ReviewRequest(student, 5, "Понятный курс"));
    }

    private QuizResponse createQuiz(Long module) {
        return quizzes.create(module, new QuizRequest("Тест по модулю 1", 15, List.of(
                new QuestionRequest("Какая аннотация объявляет сущность?", QuestionType.SINGLE_CHOICE, List.of(
                        new OptionRequest("@Entity", true), new OptionRequest("@Bean", false))),
                new QuestionRequest("Какие связи ленивые по умолчанию?", QuestionType.MULTIPLE_CHOICE, List.of(
                        new OptionRequest("@OneToMany", true), new OptionRequest("@ManyToMany", true),
                        new OptionRequest("@ManyToOne", false))))));
    }

    private void passQuiz(QuizResponse quiz, Long student) {
        QuestionResponse first = quiz.questions().get(0);
        QuestionResponse second = quiz.questions().get(1);
        quizResults.take(quiz.id(), new TakeQuizRequest(student, Map.of(
                first.id(), Set.of(first.options().get(0).id()),
                second.id(), Set.of(second.options().get(0).id(), second.options().get(1).id()))));
    }
}
