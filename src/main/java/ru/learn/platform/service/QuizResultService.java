package ru.learn.platform.service;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.learn.platform.dto.QuizDtos.QuizResultResponse;
import ru.learn.platform.dto.QuizDtos.TakeQuizRequest;
import ru.learn.platform.entity.Question;
import ru.learn.platform.entity.Quiz;
import ru.learn.platform.entity.QuizSubmission;
import ru.learn.platform.entity.User;
import ru.learn.platform.exception.ConflictException;
import ru.learn.platform.exception.ForbiddenException;
import ru.learn.platform.repository.CourseRepository;
import ru.learn.platform.repository.EnrollmentRepository;
import ru.learn.platform.repository.QuestionRepository;
import ru.learn.platform.repository.QuizRepository;
import ru.learn.platform.repository.QuizSubmissionRepository;
import ru.learn.platform.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class QuizResultService {

    private static final Logger LOG = LoggerFactory.getLogger(QuizResultService.class);

    private final QuizSubmissionRepository results;
    private final QuizRepository quizzes;
    private final QuestionRepository questions;
    private final EnrollmentRepository enrollments;
    private final UserRepository users;
    private final CourseRepository courses;
    private final RoleGuard roles;
    private final QuizScorer scorer;

    public QuizResultService(QuizSubmissionRepository results,
            QuizRepository quizzes,
            QuestionRepository questions,
            EnrollmentRepository enrollments,
            UserRepository users,
            CourseRepository courses,
            RoleGuard roles,
            QuizScorer scorer) {
        this.results = results;
        this.quizzes = quizzes;
        this.questions = questions;
        this.enrollments = enrollments;
        this.users = users;
        this.courses = courses;
        this.roles = roles;
        this.scorer = scorer;
    }

    /** Одна попытка на студента. Балл считается на сервере. */
    @Transactional
    public QuizResultResponse take(Long quizId, TakeQuizRequest request) {
        Quiz quiz = Lookup.require(quizzes, quizId, "Тест");
        User student = roles.requireStudent(request.studentId());
        Long courseId = quiz.getModule().getCourse().getId();
        if (!enrollments.existsByStudentIdAndCourseId(student.getId(), courseId)) {
            throw new ForbiddenException("Студент не записан на курс этого теста");
        }
        if (results.existsByStudentIdAndQuizId(student.getId(), quizId)) {
            throw new ConflictException("Тест уже пройден этим студентом");
        }
        List<Question> items = questions.findByQuizIdWithOptions(quizId);
        QuizScorer.Result score = scorer.score(items, request.answers());
        QuizSubmission result = results.save(new QuizSubmission(quiz, student, score.score(),
                score.totalQuestions(), score.percent(), score.passed()));
        LOG.info("Студент id={} прошёл тест id={}: {}%", student.getId(), quizId, score.percent());
        return QuizResultResponse.from(result);
    }

    public List<QuizResultResponse> byQuiz(Long quizId) {
        Lookup.require(quizzes, quizId, "Тест");
        return results.findByQuizIdOrderById(quizId).stream().map(QuizResultResponse::from).toList();
    }

    public List<QuizResultResponse> byStudent(Long studentId) {
        Lookup.require(users, studentId, "Пользователь");
        return results.findByStudentIdOrderById(studentId).stream().map(QuizResultResponse::from).toList();
    }

    public List<QuizResultResponse> byCourse(Long courseId) {
        Lookup.require(courses, courseId, "Курс");
        return results.findByQuizModuleCourseIdOrderById(courseId).stream().map(QuizResultResponse::from).toList();
    }
}
