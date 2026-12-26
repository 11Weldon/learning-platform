package ru.learn.platform.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static ru.learn.platform.integration.TestData.unique;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import ru.learn.platform.entity.Category;
import ru.learn.platform.entity.Course;
import ru.learn.platform.entity.CourseModule;
import ru.learn.platform.entity.Lesson;
import ru.learn.platform.entity.Role;
import ru.learn.platform.entity.User;
import ru.learn.platform.repository.CategoryRepository;
import ru.learn.platform.repository.CourseModuleRepository;
import ru.learn.platform.repository.CourseRepository;
import ru.learn.platform.repository.LessonRepository;
import ru.learn.platform.repository.UserRepository;

class RepositoryCrudIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private UserRepository users;
    @Autowired
    private CategoryRepository categories;
    @Autowired
    private CourseRepository courses;
    @Autowired
    private CourseModuleRepository modules;
    @Autowired
    private LessonRepository lessons;

    @Test
    void cascadePersistSavesModulesAndLessons() {
        Course course = newCourse();

        Course saved = courses.save(course);

        assertThat(courses.findByIdWithModules(saved.getId()).orElseThrow().getModules()).hasSize(1);
        assertThat(modules.findByCourseIdWithLessons(saved.getId()).get(0).getLessons()).hasSize(1);
    }

    @Test
    void updateIsPersisted() {
        Course saved = courses.save(newCourse());

        saved.setDescription("Новое описание");
        courses.save(saved);

        assertThat(courses.findById(saved.getId()).orElseThrow().getDescription()).isEqualTo("Новое описание");
    }

    @Test
    void deletingCourseRemovesModulesAndLessons() {
        Course saved = courses.save(newCourse());
        Long moduleId = modules.findByCourseIdWithLessons(saved.getId()).get(0).getId();
        Long lessonId = lessons.findByModuleIdOrderByOrderIndexAscIdAsc(moduleId).get(0).getId();

        courses.deleteById(saved.getId());

        assertThat(courses.existsById(saved.getId())).isFalse();
        assertThat(modules.existsById(moduleId)).isFalse();
        assertThat(lessons.existsById(lessonId)).isFalse();
    }

    @Test
    void duplicateEmailIsRejectedByDatabase() {
        String email = unique("dup") + "@test.local";
        users.save(new User("A", email, Role.STUDENT));

        assertThatThrownBy(() -> users.save(new User("B", email, Role.STUDENT)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private Course newCourse() {
        User teacher = users.save(new User("T", unique("t") + "@test.local", Role.TEACHER));
        Category category = categories.save(new Category(unique("cat")));
        Course course = new Course("Курс", category, teacher);
        CourseModule module = new CourseModule("Модуль", 1);
        module.addLesson(new Lesson("Урок", 1));
        course.addModule(module);
        return course;
    }
}
