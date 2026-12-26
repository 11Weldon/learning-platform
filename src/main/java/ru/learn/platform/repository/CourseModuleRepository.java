package ru.learn.platform.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.learn.platform.entity.CourseModule;

public interface CourseModuleRepository extends JpaRepository<CourseModule, Long> {

    /**
     * Уроки подгружаются отдельным запросом: одновременный fetch двух List
     * (modules и lessons) вызвал бы MultipleBagFetchException.
     */
    @Query("select distinct m from CourseModule m left join fetch m.lessons where m.course.id = :courseId")
    List<CourseModule> findByCourseIdWithLessons(@Param("courseId") Long courseId);
}
