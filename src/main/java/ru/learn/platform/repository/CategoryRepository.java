package ru.learn.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.learn.platform.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    boolean existsByNameIgnoreCase(String name);
}
