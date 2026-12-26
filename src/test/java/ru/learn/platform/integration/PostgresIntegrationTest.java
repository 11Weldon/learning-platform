package ru.learn.platform.integration;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.learn.platform.repository.CourseRepository;
import ru.learn.platform.service.CourseService;

/** Тот же стек на настоящем PostgreSQL. Без Docker тест пропускается. */
@SpringBootTest(properties = "app.demo-data=true")
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
class PostgresIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private CourseRepository courses;
    @Autowired
    private CourseService courseService;

    @Test
    void schemaAndDemoDataWorkOnPostgres() {
        assertThat(courses.count()).isEqualTo(2);
        Long first = courseService.list(null, "Hibernate").get(0).id();

        assertThat(courseService.get(first).modules()).hasSize(2);
    }
}
