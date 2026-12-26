package ru.learn.platform.service;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.learn.platform.dto.ContentDtos.LessonRequest;
import ru.learn.platform.dto.ContentDtos.ModuleRequest;
import ru.learn.platform.dto.ContentDtos.ModuleResponse;
import ru.learn.platform.dto.CourseDtos.CourseDetailsResponse;
import ru.learn.platform.dto.CourseDtos.CourseRequest;
import ru.learn.platform.dto.CourseDtos.CourseResponse;
import ru.learn.platform.entity.Category;
import ru.learn.platform.entity.Course;
import ru.learn.platform.entity.CourseModule;
import ru.learn.platform.entity.Lesson;
import ru.learn.platform.entity.Tag;
import ru.learn.platform.entity.User;
import ru.learn.platform.exception.ConflictException;
import ru.learn.platform.exception.NotFoundException;
import ru.learn.platform.repository.CategoryRepository;
import ru.learn.platform.repository.CourseModuleRepository;
import ru.learn.platform.repository.CourseRepository;
import ru.learn.platform.repository.EnrollmentRepository;
import ru.learn.platform.repository.QuizSubmissionRepository;
import ru.learn.platform.repository.SubmissionRepository;
import ru.learn.platform.repository.TagRepository;

@Service
@Transactional(readOnly = true)
public class CourseService {

    private static final Logger LOG = LoggerFactory.getLogger(CourseService.class);

    private final CourseRepository courses;
    private final CourseModuleRepository modules;
    private final CategoryRepository categories;
    private final TagRepository tags;
    private final EnrollmentRepository enrollments;
    private final SubmissionRepository submissions;
    private final QuizSubmissionRepository quizResults;
    private final RoleGuard roles;

    public CourseService(CourseRepository courses,
            CourseModuleRepository modules,
            CategoryRepository categories,
            TagRepository tags,
            EnrollmentRepository enrollments,
            SubmissionRepository submissions,
            QuizSubmissionRepository quizResults,
            RoleGuard roles) {
        this.courses = courses;
        this.modules = modules;
        this.categories = categories;
        this.tags = tags;
        this.enrollments = enrollments;
        this.submissions = submissions;
        this.quizResults = quizResults;
        this.roles = roles;
    }

    /** Создаёт курс и, если переданы, модули с уроками (сохраняются каскадом). */
    @Transactional
    public CourseResponse create(CourseRequest request) {
        User teacher = roles.requireTeacher(request.teacherId());
        Category category = Lookup.require(categories, request.categoryId(), "Категория");
        Course course = new Course(request.title(), category, teacher);
        applyDetails(course, request);
        if (request.modules() != null) {
            request.modules().forEach(module -> course.addModule(buildModule(module)));
        }
        courses.save(course);
        LOG.info("Создан курс id={} «{}»", course.getId(), course.getTitle());
        return CourseResponse.from(course);
    }

    public List<CourseResponse> list(Long categoryId, String tag) {
        List<Course> found;
        if (categoryId != null) {
            found = courses.findByCategoryWithDetails(categoryId);
        } else if (tag != null) {
            found = courses.findByTagWithDetails(tag);
        } else {
            found = courses.findAllWithDetails();
        }
        return found.stream().map(CourseResponse::from).toList();
    }

    /** Полная структура курса: ленивые коллекции загружаются внутри транзакции через join fetch. */
    public CourseDetailsResponse get(Long id) {
        Course course = courses.findByIdWithModules(id)
                .orElseThrow(() -> new NotFoundException("Курс с id=" + id + " не найден(а)"));
        modules.findByCourseIdWithLessons(id);
        List<ModuleResponse> structure = course.getModules().stream().map(ModuleResponse::from).toList();
        return new CourseDetailsResponse(CourseResponse.from(course), structure);
    }

    /** Обновляет свойства курса. Структура (modules) меняется отдельными операциями. */
    @Transactional
    public CourseResponse update(Long id, CourseRequest request) {
        Course course = Lookup.require(courses, id, "Курс");
        course.setTitle(request.title());
        course.setCategory(Lookup.require(categories, request.categoryId(), "Категория"));
        course.setTeacher(roles.requireTeacher(request.teacherId()));
        applyDetails(course, request);
        return CourseResponse.from(course);
    }

    /** Курс со студентами или результатами не удаляется, иначе каскадно удаляется вся структура. */
    @Transactional
    public void delete(Long id) {
        Course course = Lookup.require(courses, id, "Курс");
        boolean inUse = enrollments.existsByCourseId(id)
                || submissions.existsByAssignmentLessonModuleCourseId(id)
                || quizResults.existsByQuizModuleCourseId(id);
        if (inUse) {
            throw new ConflictException("Нельзя удалить курс: есть записанные студенты или результаты");
        }
        courses.delete(course);
        LOG.info("Удалён курс id={}", id);
    }

    @Transactional
    public CourseResponse addTag(Long courseId, Long tagId) {
        Course course = Lookup.require(courses, courseId, "Курс");
        Tag tag = Lookup.require(tags, tagId, "Тег");
        course.getTags().add(tag);
        return CourseResponse.from(course);
    }

    @Transactional
    public void removeTag(Long courseId, Long tagId) {
        Course course = Lookup.require(courses, courseId, "Курс");
        course.getTags().remove(Lookup.require(tags, tagId, "Тег"));
    }

    private void applyDetails(Course course, CourseRequest request) {
        course.setDescription(request.description());
        course.setDurationHours(request.durationHours());
        course.setStartDate(request.startDate());
    }

    private CourseModule buildModule(ModuleRequest request) {
        CourseModule module = new CourseModule(request.title(), request.orderIndex());
        module.setDescription(request.description());
        if (request.lessons() != null) {
            request.lessons().forEach(lesson -> module.addLesson(buildLesson(lesson)));
        }
        return module;
    }

    private Lesson buildLesson(LessonRequest request) {
        Lesson lesson = new Lesson(request.title(), request.orderIndex());
        lesson.setContent(request.content());
        lesson.setVideoUrl(request.videoUrl());
        return lesson;
    }
}
