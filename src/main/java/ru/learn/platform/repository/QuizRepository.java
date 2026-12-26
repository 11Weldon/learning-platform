package ru.learn.platform.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.learn.platform.entity.Quiz;

public interface QuizRepository extends JpaRepository<Quiz, Long> {

    boolean existsByModuleId(Long moduleId);

    @Query("select distinct q from Quiz q left join fetch q.questions where q.id = :id")
    Optional<Quiz> findByIdWithQuestions(@Param("id") Long id);
}
