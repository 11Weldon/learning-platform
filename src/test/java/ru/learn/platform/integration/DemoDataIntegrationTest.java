package ru.learn.platform.integration;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import ru.learn.platform.repository.CourseRepository;
import ru.learn.platform.repository.QuizSubmissionRepository;
import ru.learn.platform.repository.UserRepository;

@SpringBootTest(properties = {
        "app.demo-data=true",
        "spring.datasource.url=jdbc:h2:mem:demo;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1"
})
@ActiveProfiles("test")
class DemoDataIntegrationTest {

    @Autowired
    private UserRepository users;
    @Autowired
    private CourseRepository courses;
    @Autowired
    private QuizSubmissionRepository quizResults;

    @Test
    void demoDataIsLoadedOnStartup() {
        assertThat(users.count()).isEqualTo(4);
        assertThat(courses.count()).isEqualTo(2);
        assertThat(quizResults.count()).isEqualTo(1);
    }
}
