package ru.learn.platform.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.learn.platform.entity.Course;
import ru.learn.platform.entity.Role;
import ru.learn.platform.entity.User;
import ru.learn.platform.exception.BadRequestException;
import ru.learn.platform.exception.ForbiddenException;
import ru.learn.platform.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class RoleGuard {

    private final UserRepository users;

    public RoleGuard(UserRepository users) {
        this.users = users;
    }

    public User requireTeacher(Long id) {
        User user = Lookup.require(users, id, "Преподаватель");
        if (user.getRole() != Role.TEACHER) {
            throw new BadRequestException("Пользователь id=" + id + " не является преподавателем");
        }
        return user;
    }

    public User requireStudent(Long id) {
        User user = Lookup.require(users, id, "Студент");
        if (user.getRole() != Role.STUDENT) {
            throw new BadRequestException("Пользователь id=" + id + " не является студентом");
        }
        return user;
    }

    public void requireCourseTeacher(Course course, Long teacherId) {
        if (!course.getTeacher().getId().equals(teacherId)) {
            throw new ForbiddenException("Действие доступно только преподавателю этого курса");
        }
    }
}
