package ru.learn.platform.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.learn.platform.entity.Tag;

public interface TagRepository extends JpaRepository<Tag, Long> {

    Optional<Tag> findByNameIgnoreCase(String name);
}
