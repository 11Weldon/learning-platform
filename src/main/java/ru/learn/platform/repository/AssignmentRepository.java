package ru.learn.platform.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.learn.platform.entity.Assignment;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    List<Assignment> findByLessonIdOrderById(Long lessonId);

    @Query("select a from Assignment a join a.lesson l join l.module m join m.course c "
            + "join c.enrollments e where e.student.id = :studentId order by a.id")
    List<Assignment> findAvailableForStudent(@Param("studentId") Long studentId);

    @Query("select a from Assignment a left join fetch a.submissions where a.id = :id")
    Optional<Assignment> findByIdWithSubmissions(@Param("id") Long id);
}
