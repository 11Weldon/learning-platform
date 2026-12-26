package ru.learn.platform.service;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.learn.platform.dto.LearningDtos.AssignmentRequest;
import ru.learn.platform.dto.LearningDtos.AssignmentResponse;
import ru.learn.platform.entity.Assignment;
import ru.learn.platform.entity.Lesson;
import ru.learn.platform.exception.ConflictException;
import ru.learn.platform.exception.NotFoundException;
import ru.learn.platform.repository.AssignmentRepository;
import ru.learn.platform.repository.LessonRepository;
import ru.learn.platform.repository.SubmissionRepository;
import ru.learn.platform.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class AssignmentService {

    private static final Logger LOG = LoggerFactory.getLogger(AssignmentService.class);

    private final AssignmentRepository assignments;
    private final LessonRepository lessons;
    private final SubmissionRepository submissions;
    private final UserRepository users;

    public AssignmentService(AssignmentRepository assignments,
            LessonRepository lessons,
            SubmissionRepository submissions,
            UserRepository users) {
        this.assignments = assignments;
        this.lessons = lessons;
        this.submissions = submissions;
        this.users = users;
    }

    @Transactional
    public AssignmentResponse create(Long lessonId, AssignmentRequest request) {
        Lesson lesson = Lookup.require(lessons, lessonId, "Урок");
        Assignment assignment = new Assignment(lesson, request.title(), request.maxScore());
        assignment.setDescription(request.description());
        assignment.setDueDate(request.dueDate());
        assignments.save(assignment);
        LOG.info("Создано задание id={} к уроку id={}", assignment.getId(), lessonId);
        return AssignmentResponse.from(assignment);
    }

    public AssignmentResponse get(Long id) {
        return AssignmentResponse.from(Lookup.require(assignments, id, "Задание"));
    }

    public List<AssignmentResponse> listByLesson(Long lessonId) {
        Lookup.require(lessons, lessonId, "Урок");
        return assignments.findByLessonIdOrderById(lessonId).stream().map(AssignmentResponse::from).toList();
    }

    /** Задания всех курсов, на которые записан студент. */
    public List<AssignmentResponse> listForStudent(Long studentId) {
        Lookup.require(users, studentId, "Пользователь");
        return assignments.findAvailableForStudent(studentId).stream().map(AssignmentResponse::from).toList();
    }

    @Transactional
    public AssignmentResponse update(Long id, AssignmentRequest request) {
        // JOIN FETCH: задание и его решения одним запросом
        Assignment assignment = assignments.findByIdWithSubmissions(id)
                .orElseThrow(() -> new NotFoundException("Задание с id=" + id + " не найден(а)"));
        boolean hasHigherScore = assignment.getSubmissions().stream()
                .anyMatch(s -> s.getScore() != null && s.getScore() > request.maxScore());
        if (hasHigherScore) {
            throw new ConflictException("Уже есть оценки выше нового максимального балла");
        }
        assignment.setTitle(request.title());
        assignment.setDescription(request.description());
        assignment.setDueDate(request.dueDate());
        assignment.setMaxScore(request.maxScore());
        return AssignmentResponse.from(assignment);
    }

    @Transactional
    public void delete(Long id) {
        Assignment assignment = Lookup.require(assignments, id, "Задание");
        if (submissions.existsByAssignmentId(id)) {
            throw new ConflictException("Нельзя удалить задание, по которому есть решения");
        }
        assignments.delete(assignment);
    }
}
