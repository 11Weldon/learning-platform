package ru.learn.platform.service;

import java.util.List;
import java.util.OptionalDouble;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.learn.platform.dto.LearningDtos.CourseProgress;
import ru.learn.platform.entity.Assignment;
import ru.learn.platform.entity.Enrollment;
import ru.learn.platform.entity.QuizSubmission;
import ru.learn.platform.entity.Submission;
import ru.learn.platform.repository.AssignmentRepository;
import ru.learn.platform.repository.EnrollmentRepository;
import ru.learn.platform.repository.QuizSubmissionRepository;
import ru.learn.platform.repository.SubmissionRepository;
import ru.learn.platform.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class ProgressService {

    private final UserRepository users;
    private final EnrollmentRepository enrollments;
    private final AssignmentRepository assignments;
    private final SubmissionRepository submissions;
    private final QuizSubmissionRepository quizResults;

    public ProgressService(UserRepository users,
            EnrollmentRepository enrollments,
            AssignmentRepository assignments,
            SubmissionRepository submissions,
            QuizSubmissionRepository quizResults) {
        this.users = users;
        this.enrollments = enrollments;
        this.assignments = assignments;
        this.submissions = submissions;
        this.quizResults = quizResults;
    }

    /** Успеваемость студента по каждому курсу, на который он записан. */
    public List<CourseProgress> of(Long studentId) {
        Lookup.require(users, studentId, "Пользователь");
        List<Assignment> available = assignments.findAvailableForStudent(studentId);
        List<Submission> sent = submissions.findByStudentIdOrderById(studentId);
        List<QuizSubmission> quizzes = quizResults.findByStudentIdOrderById(studentId);
        return enrollments.findByStudentIdOrderById(studentId).stream()
                .map(enrollment -> progress(enrollment, available, sent, quizzes))
                .toList();
    }

    private CourseProgress progress(Enrollment enrollment, List<Assignment> available,
                                    List<Submission> sent, List<QuizSubmission> quizzes) {
        Long courseId = enrollment.getCourse().getId();
        int total = (int) available.stream().filter(a -> isInCourse(a, courseId)).count();
        List<Submission> mine = sent.stream().filter(s -> isInCourse(s.getAssignment(), courseId)).toList();
        OptionalDouble average = mine.stream()
                .filter(s -> s.getScore() != null)
                .mapToDouble(s -> s.getScore() * 100.0 / s.getAssignment().getMaxScore())
                .average();
        int passed = (int) quizzes.stream()
                .filter(q -> q.isPassed() && q.getQuiz().getModule().getCourse().getId().equals(courseId))
                .count();
        Integer averagePercent = average.isPresent() ? (int) Math.round(average.getAsDouble()) : null;
        return new CourseProgress(courseId, enrollment.getCourse().getTitle(), enrollment.getStatus(),
                total, mine.size(), averagePercent, passed);
    }

    private boolean isInCourse(Assignment assignment, Long courseId) {
        return assignment.getLesson().getModule().getCourse().getId().equals(courseId);
    }
}
