package ru.learn.platform.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.learn.platform.dto.LearningDtos.GradeRequest;
import ru.learn.platform.dto.LearningDtos.SubmissionResponse;
import ru.learn.platform.dto.LearningDtos.SubmitRequest;
import ru.learn.platform.dto.QuizDtos.QuestionResponse;
import ru.learn.platform.dto.QuizDtos.QuizResponse;
import ru.learn.platform.dto.QuizDtos.QuizResultResponse;
import ru.learn.platform.dto.QuizDtos.TakeQuizRequest;
import ru.learn.platform.entity.Role;
import ru.learn.platform.entity.SubmissionStatus;
import ru.learn.platform.exception.BadRequestException;
import ru.learn.platform.exception.ConflictException;
import ru.learn.platform.exception.ForbiddenException;
import ru.learn.platform.service.CourseService;
import ru.learn.platform.service.EnrollmentService;
import ru.learn.platform.service.ProgressService;
import ru.learn.platform.service.QuizResultService;
import ru.learn.platform.service.QuizService;
import ru.learn.platform.service.SubmissionService;
import ru.learn.platform.service.UserService;

class LearningFlowIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private EnrollmentService enrollments;
    @Autowired
    private SubmissionService submissions;
    @Autowired
    private QuizService quizzes;
    @Autowired
    private QuizResultService results;
    @Autowired
    private CourseService courses;
    @Autowired
    private UserService users;
    @Autowired
    private ProgressService progress;

    @Test
    void enrollmentIsUniqueAndCanBeCancelled() {
        TestData.Course course = data.course();
        Long student = data.user(Role.STUDENT);

        enrollments.enroll(course.id(), student);
        assertThatThrownBy(() -> enrollments.enroll(course.id(), student)).isInstanceOf(ConflictException.class);
        assertThat(enrollments.studentsOfCourse(course.id())).hasSize(1);
        assertThat(enrollments.coursesOfStudent(student)).hasSize(1);

        enrollments.unenroll(course.id(), student);
        assertThat(enrollments.studentsOfCourse(course.id())).isEmpty();
    }

    @Test
    void submissionIsAcceptedOnceAndGradedByCourseTeacher() {
        TestData.Course course = data.course();
        Long student = data.user(Role.STUDENT);
        Long assignment = data.assignment(course.lessonId(), LocalDateTime.now().plusDays(1));
        enrollments.enroll(course.id(), student);

        SubmissionResponse sent = submissions.submit(assignment, new SubmitRequest(student, "Ответ"));
        assertThatThrownBy(() -> submissions.submit(assignment, new SubmitRequest(student, "Ещё раз")))
                .isInstanceOf(ConflictException.class);

        Long stranger = data.user(Role.TEACHER);
        assertThatThrownBy(() -> submissions.grade(sent.id(), new GradeRequest(stranger, 50, null)))
                .isInstanceOf(ForbiddenException.class);
        assertThatThrownBy(() -> submissions.grade(sent.id(), new GradeRequest(course.teacherId(), 101, null)))
                .isInstanceOf(BadRequestException.class);

        SubmissionResponse graded = submissions.grade(sent.id(), new GradeRequest(course.teacherId(), 80, "Хорошо"));
        assertThat(graded.status()).isEqualTo(SubmissionStatus.GRADED);
        assertThat(submissions.listByStudent(student)).singleElement()
                .satisfies(s -> assertThat(s.score()).isEqualTo(80));
        assertThatThrownBy(() -> submissions.delete(sent.id())).isInstanceOf(ConflictException.class);
    }

    @Test
    void submissionRequiresEnrollmentAndOpenDeadline() {
        TestData.Course course = data.course();
        Long student = data.user(Role.STUDENT);
        Long open = data.assignment(course.lessonId(), null);
        Long expired = data.assignment(course.lessonId(), LocalDateTime.now().minusDays(1));

        assertThatThrownBy(() -> submissions.submit(open, new SubmitRequest(student, "Ответ")))
                .isInstanceOf(ForbiddenException.class);

        enrollments.enroll(course.id(), student);
        assertThatThrownBy(() -> submissions.submit(expired, new SubmitRequest(student, "Ответ")))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void quizIsScoredAndStored() {
        TestData.Course course = data.course();
        Long student = data.user(Role.STUDENT);
        QuizResponse quiz = data.quiz(course.moduleId());
        enrollments.enroll(course.id(), student);
        QuestionResponse single = quiz.questions().get(0);
        QuestionResponse multiple = quiz.questions().get(1);
        TakeQuizRequest answers = new TakeQuizRequest(student, Map.of(
                single.id(), Set.of(single.options().get(0).id()),
                multiple.id(), Set.of(multiple.options().get(0).id())));

        QuizResultResponse result = results.take(quiz.id(), answers);

        assertThat(result.score()).isEqualTo(1);
        assertThat(result.percent()).isEqualTo(50);
        assertThat(result.passed()).isFalse();
        assertThat(results.byStudent(student)).hasSize(1);
        assertThat(results.byCourse(course.id())).hasSize(1);
        assertThatThrownBy(() -> results.take(quiz.id(), answers)).isInstanceOf(ConflictException.class);
        assertThatThrownBy(() -> quizzes.delete(quiz.id())).isInstanceOf(ConflictException.class);
    }

    @Test
    void studentViewOfQuizHidesCorrectAnswers() {
        TestData.Course course = data.course();
        Long quizId = data.quiz(course.moduleId()).id();

        QuizResponse view = quizzes.get(quizId);

        assertThat(view.questions()).hasSize(2)
                .allSatisfy(q -> assertThat(q.options()).allSatisfy(o -> assertThat(o.correct()).isNull()));
    }

    @Test
    void courseWithStudentsCannotBeDeleted() {
        TestData.Course course = data.course();
        Long student = data.user(Role.STUDENT);
        enrollments.enroll(course.id(), student);

        assertThatThrownBy(() -> courses.delete(course.id())).isInstanceOf(ConflictException.class);

        enrollments.unenroll(course.id(), student);
        data.quiz(course.moduleId());
        data.assignment(course.lessonId(), null);
        courses.delete(course.id());
        assertThat(courses.list(course.categoryId(), null)).isEmpty();
    }

    @Test
    void deletingStudentRemovesTheirActivity() {
        TestData.Course course = data.course();
        Long student = data.user(Role.STUDENT);
        Long assignment = data.assignment(course.lessonId(), null);
        enrollments.enroll(course.id(), student);
        submissions.submit(assignment, new SubmitRequest(student, "Ответ"));

        users.delete(student);

        assertThat(submissions.listByAssignment(assignment)).isEmpty();
        assertThat(enrollments.studentsOfCourse(course.id())).isEmpty();
    }

    @Test
    void progressShowsSubmittedWorkAndAverage() {
        TestData.Course course = data.course();
        Long student = data.user(Role.STUDENT);
        Long assignment = data.assignment(course.lessonId(), null);
        enrollments.enroll(course.id(), student);
        Long submission = submissions.submit(assignment, new SubmitRequest(student, "Ответ")).id();
        submissions.grade(submission, new GradeRequest(course.teacherId(), 70, null));

        assertThat(progress.of(student)).singleElement().satisfies(p -> {
            assertThat(p.totalAssignments()).isEqualTo(1);
            assertThat(p.submittedAssignments()).isEqualTo(1);
            assertThat(p.averageScorePercent()).isEqualTo(70);
        });
    }
}
