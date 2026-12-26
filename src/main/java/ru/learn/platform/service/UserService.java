package ru.learn.platform.service;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.learn.platform.dto.UserDtos.ProfileRequest;
import ru.learn.platform.dto.UserDtos.ProfileResponse;
import ru.learn.platform.dto.UserDtos.UserRequest;
import ru.learn.platform.dto.UserDtos.UserResponse;
import ru.learn.platform.entity.Profile;
import ru.learn.platform.entity.Role;
import ru.learn.platform.entity.User;
import ru.learn.platform.exception.ConflictException;
import ru.learn.platform.exception.NotFoundException;
import ru.learn.platform.repository.CourseRepository;
import ru.learn.platform.repository.ProfileRepository;
import ru.learn.platform.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class UserService {

    private static final Logger LOG = LoggerFactory.getLogger(UserService.class);

    private final UserRepository users;
    private final ProfileRepository profiles;
    private final CourseRepository courses;

    public UserService(UserRepository users,
            ProfileRepository profiles,
            CourseRepository courses) {
        this.users = users;
        this.profiles = profiles;
        this.courses = courses;
    }

    @Transactional
    public UserResponse create(UserRequest request) {
        ensureEmailFree(request.email());
        User user = users.save(new User(request.name(), request.email(), request.role()));
        LOG.info("Создан пользователь id={} роль={}", user.getId(), user.getRole());
        return UserResponse.from(user);
    }

    public UserResponse get(Long id) {
        return UserResponse.from(Lookup.require(users, id, "Пользователь"));
    }

    public List<UserResponse> list(Role role) {
        List<User> found = role == null ? users.findAll() : users.findByRoleOrderById(role);
        return found.stream().map(UserResponse::from).toList();
    }

    @Transactional
    public UserResponse update(Long id, UserRequest request) {
        User user = Lookup.require(users, id, "Пользователь");
        if (!user.getEmail().equalsIgnoreCase(request.email())) {
            ensureEmailFree(request.email());
        }
        if (user.getRole() != request.role()) {
            ensureRoleCanChange(user);
        }
        user.setName(request.name());
        user.setEmail(request.email());
        user.setRole(request.role());
        return UserResponse.from(user);
    }

    /** Удаляет пользователя вместе с профилем, записями, решениями, результатами и отзывами. */
    @Transactional
    public void delete(Long id) {
        User user = Lookup.require(users, id, "Пользователь");
        if (courses.existsByTeacherId(id)) {
            throw new ConflictException("Нельзя удалить преподавателя, у которого есть курсы");
        }
        users.delete(user);
        LOG.info("Удалён пользователь id={}", id);
    }

    @Transactional
    public ProfileResponse saveProfile(Long userId, ProfileRequest request) {
        User user = Lookup.require(users, userId, "Пользователь");
        Profile profile = profiles.findByUserId(userId).orElseGet(() -> {
            Profile created = new Profile(user);
            user.attachProfile(created);
            return created;
        });
        profile.setBio(request.bio());
        profile.setAvatarUrl(request.avatarUrl());
        profile.setPhone(request.phone());
        return ProfileResponse.from(profiles.save(profile));
    }

    public ProfileResponse getProfile(Long userId) {
        return profiles.findByUserId(userId)
                .map(ProfileResponse::from)
                .orElseThrow(() -> new NotFoundException("Профиль пользователя id=" + userId + " не найден"));
    }

    private void ensureRoleCanChange(User user) {
        boolean hasActivity = courses.existsByTeacherId(user.getId())
                || !user.getEnrollments().isEmpty()
                || !user.getSubmissions().isEmpty();
        if (hasActivity) {
            throw new ConflictException("Нельзя сменить роль пользователя, у которого есть курсы или учебная активность");
        }
    }

    private void ensureEmailFree(String email) {
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email уже занят: " + email);
        }
    }
}
