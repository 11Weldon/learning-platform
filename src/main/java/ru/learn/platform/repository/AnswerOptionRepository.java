package ru.learn.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.learn.platform.entity.AnswerOption;

public interface AnswerOptionRepository extends JpaRepository<AnswerOption, Long> {
}
