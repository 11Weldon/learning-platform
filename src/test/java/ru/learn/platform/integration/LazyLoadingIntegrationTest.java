package ru.learn.platform.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.hibernate.Hibernate;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.support.TransactionTemplate;
import ru.learn.platform.entity.Course;
import ru.learn.platform.repository.CourseRepository;

class LazyLoadingIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private CourseRepository courses;
    @Autowired
    private TransactionTemplate transaction;

    @Test
    void accessingLazyCollectionOutsideSessionFails() {
        Course course = courses.findById(data.course().id()).orElseThrow();

        assertThat(Hibernate.isInitialized(course.getModules())).isFalse();
        assertThatThrownBy(() -> course.getModules().size()).isInstanceOf(LazyInitializationException.class);
    }

    @Test
    void lazyManyToOneFailsOutsideSessionToo() {
        Course course = courses.findById(data.course().id()).orElseThrow();

        assertThatThrownBy(() -> course.getCategory().getName()).isInstanceOf(LazyInitializationException.class);
    }

    @Test
    void joinFetchSolvesTheProblem() {
        Course course = courses.findByIdWithModules(data.course().id()).orElseThrow();

        assertThat(course.getModules()).hasSize(1);
    }

    @Test
    void initializingInsideTransactionSolvesTheProblem() {
        Long id = data.course().id();

        Course course = transaction.execute(status -> {
            Course loaded = courses.findById(id).orElseThrow();
            Hibernate.initialize(loaded.getModules());
            return loaded;
        });

        assertThat(course.getModules()).hasSize(1);
    }
}
