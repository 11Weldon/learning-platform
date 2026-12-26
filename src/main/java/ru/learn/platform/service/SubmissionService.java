package ru.learn.platform.service;

import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.learn.platform.dto.LearningDtos.GradeRequest;
import ru.learn.platform.dto.LearningDtos.SubmissionResponse;
import ru.learn.platform.dto.LearningDtos.SubmitRequest;
import ru.learn.platform.entity.Assignment;
import ru.learn.platform.entity.Course;
import ru.learn.platform.entity.Submission;
import ru.learn.platform.entity.SubmissionStatus;
import ru.learn.platform.entity.User;
import ru.learn.platform.exception.BadRequestException;
import ru.learn.platform.exception.ConflictException;
import ru.learn.platform.exception.ForbiddenException;
import ru.learn.platform.repository.AssignmentRepository;
import ru.learn.platform.repository.EnrollmentRepository;
import ru.learn.platform.repository.SubmissionRepository;
import ru.learn.platform.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class SubmissionService {

    private static final Logger LOG = LoggerFactory.getLogger(SubmissionService.class);

    private final SubmissionRepository submissions;
    private final AssignmentRepository assignments;
    private final EnrollmentRepository enrollments;
    private final UserRepository users;
    private final RoleGuard roles;

    public SubmissionService(SubmissionRepository submissions,
            AssignmentRepository assignments,
            EnrollmentRepository enrollments,
            UserRepository users,
            RoleGuard roles) {
        this.submissions = submissions;
        this.assignments = assignments;
        this.enrollments = enrollments;
        this.users = users;
        this.roles = roles;
    }

    @Transactional
    public SubmissionResponse submit(Long assignmentId, SubmitRequest request) {
        Assignment assignment = Lookup.require(assignments, assignmentId, "Задание");
        User student = roles.requireStudent(request.studentId());
        Long courseId = courseOf(assignment).getId();
        if (!enrollments.existsByStudentIdAndCourseId(student.getId(), courseId)) {
            throw new ForbiddenException("Студент не записан на курс этого задания");
        }
        ensureBeforeDeadline(assignment);
        if (submissions.existsByStudentIdAndAssignmentId(student.getId(), assignmentId)) {
            throw new ConflictException("Решение по этому заданию уже отправлено");
        }
        Submission submission = submissions.save(new Submission(assignment, student, request.content()));
        LOG.info("Принято решение id={} по заданию id={}", submission.getId(), assignmentId);
        return SubmissionResponse.from(submission);
    }

    /** Изменить текст можно только до проверки и до дедлайна. */
    @Transactional
    public SubmissionResponse updateContent(Long id, SubmitRequest request) {
        Submission submission = Lookup.require(submissions, id, "Решение");
        ensureOwner(submission, request.studentId());
        ensureNotGraded(submission);
        ensureBeforeDeadline(submission.getAssignment());
        submission.setContent(request.content());
        return SubmissionResponse.from(submission);
    }

    @Transactional
    public SubmissionResponse grade(Long id, GradeRequest request) {
        Submission submission = Lookup.require(submissions, id, "Решение");
        Assignment assignment = submission.getAssignment();
        roles.requireCourseTeacher(courseOf(assignment), request.teacherId());
        if (request.score() > assignment.getMaxScore()) {
            throw new BadRequestException("Оценка не может превышать " + assignment.getMaxScore());
        }
        submission.grade(request.score(), request.feedback());
        LOG.info("Оценено решение id={}: {}", id, request.score());
        return SubmissionResponse.from(submission);
    }

    public SubmissionResponse get(Long id) {
        return SubmissionResponse.from(Lookup.require(submissions, id, "Решение"));
    }

    public List<SubmissionResponse> listByAssignment(Long assignmentId) {
        Lookup.require(assignments, assignmentId, "Задание");
        return submissions.findByAssignmentIdOrderById(assignmentId).stream().map(SubmissionResponse::from).toList();
    }

    public List<SubmissionResponse> listByStudent(Long studentId) {
        Lookup.require(users, studentId, "Пользователь");
        return submissions.findByStudentIdOrderById(studentId).stream().map(SubmissionResponse::from).toList();
    }

    @Transactional
    public void delete(Long id) {
        Submission submission = Lookup.require(submissions, id, "Решение");
        ensureNotGraded(submission);
        submissions.delete(submission);
    }

    private Course courseOf(Assignment assignment) {
        return assignment.getLesson().getModule().getCourse();
    }

    private void ensureBeforeDeadline(Assignment assignment) {
        if (assignment.getDueDate() != null && LocalDateTime.now().isAfter(assignment.getDueDate())) {
            throw new BadRequestException("Срок сдачи задания истёк");
        }
    }

    private void ensureOwner(Submission submission, Long studentId) {
        if (!submission.getStudent().getId().equals(studentId)) {
            throw new ForbiddenException("Можно изменять только своё решение");
        }
    }

    private void ensureNotGraded(Submission submission) {
        if (submission.getStatus() == SubmissionStatus.GRADED) {
            throw new ConflictException("Проверенное решение нельзя изменить или удалить");
        }
    }
}
