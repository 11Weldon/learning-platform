package ru.learn.platform.repository;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.learn.platform.entity.QuizSubmission;

public interface QuizSubmissionRepository extends JpaRepository<QuizSubmission, Long> {

    boolean existsByStudentIdAndQuizId(Long studentId, Long quizId);

    boolean existsByQuizId(Long quizId);

    boolean existsByQuizModuleId(Long moduleId);

    boolean existsByQuizModuleCourseId(Long courseId);

    @EntityGraph(attributePaths = {"student", "quiz"})
    List<QuizSubmission> findByQuizIdOrderById(Long quizId);

    @EntityGraph(attributePaths = {"student", "quiz"})
    List<QuizSubmission> findByStudentIdOrderById(Long studentId);

    @EntityGraph(attributePaths = {"student", "quiz"})
    List<QuizSubmission> findByQuizModuleCourseIdOrderById(Long courseId);
}
