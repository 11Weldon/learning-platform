package ru.learn.platform.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.learn.platform.entity.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {

    @EntityGraph(attributePaths = {"category", "teacher", "tags"})
    @Query("select c from Course c order by c.id")
    List<Course> findAllWithDetails();

    @EntityGraph(attributePaths = {"category", "teacher", "tags"})
    @Query("select c from Course c where c.category.id = :categoryId order by c.id")
    List<Course> findByCategoryWithDetails(@Param("categoryId") Long categoryId);

    @EntityGraph(attributePaths = {"category", "teacher", "tags"})
    @Query("select c from Course c join c.tags t where lower(t.name) = lower(:tag) order by c.id")
    List<Course> findByTagWithDetails(@Param("tag") String tag);

    @Query("select distinct c from Course c left join fetch c.modules where c.id = :id")
    Optional<Course> findByIdWithModules(@Param("id") Long id);

    boolean existsByCategoryId(Long categoryId);

    boolean existsByTeacherId(Long teacherId);
}
