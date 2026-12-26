package ru.learn.platform.repository;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.learn.platform.entity.Submission;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    boolean existsByStudentIdAndAssignmentId(Long studentId, Long assignmentId);

    @EntityGraph(attributePaths = {"student", "assignment"})
    List<Submission> findByAssignmentIdOrderById(Long assignmentId);

    @EntityGraph(attributePaths = {"student", "assignment"})
    List<Submission> findByStudentIdOrderById(Long studentId);

    boolean existsByAssignmentId(Long assignmentId);

    boolean existsByAssignmentLessonId(Long lessonId);

    boolean existsByAssignmentLessonModuleId(Long moduleId);

    boolean existsByAssignmentLessonModuleCourseId(Long courseId);
}
