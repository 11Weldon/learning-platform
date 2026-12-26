package ru.learn.platform.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.learn.platform.entity.Role;
import ru.learn.platform.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmailIgnoreCase(String email);

    List<User> findByRoleOrderById(Role role);
}
