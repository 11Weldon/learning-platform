package ru.learn.platform.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.learn.platform.entity.Lesson;

public interface LessonRepository extends JpaRepository<Lesson, Long> {

    List<Lesson> findByModuleIdOrderByOrderIndexAscIdAsc(Long moduleId);
}
