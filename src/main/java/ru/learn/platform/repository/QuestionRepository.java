package ru.learn.platform.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.learn.platform.entity.Question;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    @Query("select distinct q from Question q left join fetch q.options where q.quiz.id = :quizId")
    List<Question> findByQuizIdWithOptions(@Param("quizId") Long quizId);
}
