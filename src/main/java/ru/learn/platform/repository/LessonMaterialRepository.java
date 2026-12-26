package ru.learn.platform.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.learn.platform.entity.LessonMaterial;

public interface LessonMaterialRepository extends JpaRepository<LessonMaterial, Long> {

    List<LessonMaterial> findByLessonIdOrderById(Long lessonId);
}
