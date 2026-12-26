package ru.learn.platform.integration;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestComponent;
import ru.learn.platform.dto.CatalogDtos.CategoryRequest;
import ru.learn.platform.dto.ContentDtos.LessonRequest;
import ru.learn.platform.dto.ContentDtos.ModuleRequest;
import ru.learn.platform.dto.ContentDtos.ModuleResponse;
import ru.learn.platform.dto.CourseDtos.CourseRequest;
import ru.learn.platform.dto.LearningDtos.AssignmentRequest;
import ru.learn.platform.dto.QuizDtos.OptionRequest;
import ru.learn.platform.dto.QuizDtos.QuestionRequest;
import ru.learn.platform.dto.QuizDtos.QuizRequest;
import ru.learn.platform.dto.QuizDtos.QuizResponse;
import ru.learn.platform.dto.UserDtos.UserRequest;
import ru.learn.platform.entity.QuestionType;
import ru.learn.platform.entity.Role;
import ru.learn.platform.service.AssignmentService;
import ru.learn.platform.service.CatalogService;
import ru.learn.platform.service.CourseService;
import ru.learn.platform.service.QuizService;
import ru.learn.platform.service.UserService;

/** Создаёт независимый набор данных для каждого теста (уникальные email и названия). */
@TestComponent
public class TestData {

    private static final AtomicLong SEQUENCE = new AtomicLong();

    @Autowired
    private UserService users;
    @Autowired
    private CatalogService catalog;
    @Autowired
    private CourseService courses;
    @Autowired
    private AssignmentService assignments;
    @Autowired
    private QuizService quizzes;

    public static String unique(String prefix) {
        return prefix + "-" + System.nanoTime() + "-" + SEQUENCE.incrementAndGet();
    }

    public Long user(Role role) {
        String key = unique(role.name().toLowerCase());
        return users.create(new UserRequest(key, key + "@test.local", role)).id();
    }

    public Long category() {
        return catalog.createCategory(new CategoryRequest(unique("category"))).id();
    }

    public Course course() {
        Long teacher = user(Role.TEACHER);
        Long category = category();
        ModuleRequest module = new ModuleRequest("Модуль 1", 1, null,
                List.of(new LessonRequest("Урок 1", "Текст", null, 1)));
        Long courseId = courses.create(new CourseRequest("Курс", "Описание", 10, null, category, teacher,
                List.of(module))).id();
        ModuleResponse saved = courses.get(courseId).modules().get(0);
        Long lessonId = saved.lessons().get(0).id();
        return new Course(courseId, teacher, category, saved.id(), lessonId);
    }

    public Long assignment(Long lessonId, LocalDateTime dueDate) {
        return assignments.create(lessonId, new AssignmentRequest("Задание", "Описание", dueDate, 100)).id();
    }

    public QuizResponse quiz(Long moduleId) {
        QuestionRequest single = new QuestionRequest("2 + 2?", QuestionType.SINGLE_CHOICE,
                List.of(new OptionRequest("4", true), new OptionRequest("5", false)));
        QuestionRequest multiple = new QuestionRequest("Чётные числа?", QuestionType.MULTIPLE_CHOICE,
                List.of(new OptionRequest("2", true), new OptionRequest("3", false), new OptionRequest("4", true)));
        return quizzes.create(moduleId, new QuizRequest("Тест", 10, List.of(single, multiple)));
    }

    public record Course(Long id, Long teacherId, Long categoryId, Long moduleId, Long lessonId) {
    }
}
