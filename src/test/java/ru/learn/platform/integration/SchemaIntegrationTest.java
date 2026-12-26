package ru.learn.platform.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

class SchemaIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void allTablesAreCreatedFromEntities() {
        List<String> tables = jdbc.queryForList(
                "select lower(table_name) from information_schema.tables where lower(table_schema) = 'public'",
                String.class);

        assertThat(tables).contains("users", "profiles", "categories", "courses", "modules", "lessons",
                "lesson_materials", "schedule_events", "assignments", "submissions", "quizzes", "questions",
                "answer_options", "quiz_submissions", "course_reviews", "tags", "enrollments", "course_tag");
    }

    @Test
    void uniqueConstraintsAreCreated() {
        List<String> constraints = jdbc.queryForList(
                "select lower(constraint_name) from information_schema.table_constraints "
                        + "where constraint_type = 'UNIQUE'", String.class);

        assertThat(constraints).contains("uk_users_email", "uk_enrollments_user_course",
                "uk_submissions_student_assignment");
    }
}
