package ru.learn.platform.web;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.learn.platform.dto.LearningDtos.AssignmentResponse;
import ru.learn.platform.dto.LearningDtos.CourseProgress;
import ru.learn.platform.dto.LearningDtos.EnrollmentResponse;
import ru.learn.platform.dto.LearningDtos.SubmissionResponse;
import ru.learn.platform.dto.QuizDtos.QuizResultResponse;
import ru.learn.platform.dto.UserDtos.ProfileRequest;
import ru.learn.platform.dto.UserDtos.ProfileResponse;
import ru.learn.platform.dto.UserDtos.UserRequest;
import ru.learn.platform.dto.UserDtos.UserResponse;
import ru.learn.platform.entity.Role;
import ru.learn.platform.service.AssignmentService;
import ru.learn.platform.service.EnrollmentService;
import ru.learn.platform.service.ProgressService;
import ru.learn.platform.service.QuizResultService;
import ru.learn.platform.service.SubmissionService;
import ru.learn.platform.service.UserService;

@RestController
@RequestMapping("/api")
@Tag(name = "Пользователи")
public class UserController {

    private final UserService users;
    private final EnrollmentService enrollments;
    private final AssignmentService assignments;
    private final SubmissionService submissions;
    private final QuizResultService quizResults;
    private final ProgressService progress;

    public UserController(UserService users,
            EnrollmentService enrollments,
            AssignmentService assignments,
            SubmissionService submissions,
            QuizResultService quizResults,
            ProgressService progress) {
        this.users = users;
        this.enrollments = enrollments;
        this.assignments = assignments;
        this.submissions = submissions;
        this.quizResults = quizResults;
        this.progress = progress;
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody UserRequest request) {
        return users.create(request);
    }

    @GetMapping("/users")
    public List<UserResponse> list(@RequestParam(required = false) Role role) {
        return users.list(role);
    }

    @GetMapping("/users/{id}")
    public UserResponse get(@PathVariable Long id) {
        return users.get(id);
    }

    @PutMapping("/users/{id}")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UserRequest request) {
        return users.update(id, request);
    }

    @DeleteMapping("/users/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        users.delete(id);
    }

    @GetMapping("/users/{id}/profile")
    public ProfileResponse getProfile(@PathVariable Long id) {
        return users.getProfile(id);
    }

    @PutMapping("/users/{id}/profile")
    public ProfileResponse saveProfile(@PathVariable Long id, @Valid @RequestBody ProfileRequest request) {
        return users.saveProfile(id, request);
    }

    @GetMapping("/users/{id}/courses")
    public List<EnrollmentResponse> courses(@PathVariable Long id) {
        return enrollments.coursesOfStudent(id);
    }

    @GetMapping("/users/{id}/assignments")
    public List<AssignmentResponse> assignments(@PathVariable Long id) {
        return assignments.listForStudent(id);
    }

    @GetMapping("/users/{id}/submissions")
    public List<SubmissionResponse> submissions(@PathVariable Long id) {
        return submissions.listByStudent(id);
    }

    @GetMapping("/users/{id}/quiz-results")
    public List<QuizResultResponse> quizResults(@PathVariable Long id) {
        return quizResults.byStudent(id);
    }

    @GetMapping("/users/{id}/progress")
    public List<CourseProgress> progress(@PathVariable Long id) {
        return progress.of(id);
    }
}
