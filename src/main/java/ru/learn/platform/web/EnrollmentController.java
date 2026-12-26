package ru.learn.platform.web;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.learn.platform.dto.LearningDtos.EnrollmentResponse;
import ru.learn.platform.dto.LearningDtos.EnrollmentStatusRequest;
import ru.learn.platform.dto.LearningDtos.ReviewRequest;
import ru.learn.platform.dto.LearningDtos.ReviewResponse;
import ru.learn.platform.service.EnrollmentService;
import ru.learn.platform.service.ReviewService;

@RestController
@RequestMapping("/api")
@Tag(name = "Запись на курс и отзывы")
public class EnrollmentController {

    private final EnrollmentService enrollments;
    private final ReviewService reviews;

    public EnrollmentController(EnrollmentService enrollments,
            ReviewService reviews) {
        this.enrollments = enrollments;
        this.reviews = reviews;
    }

    @PostMapping("/courses/{id}/enroll")
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentResponse enroll(@PathVariable Long id, @RequestParam("user") Long userId) {
        return enrollments.enroll(id, userId);
    }

    @DeleteMapping("/courses/{id}/enroll")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unenroll(@PathVariable Long id, @RequestParam("user") Long userId) {
        enrollments.unenroll(id, userId);
    }

    @GetMapping("/courses/{id}/students")
    public List<EnrollmentResponse> students(@PathVariable Long id) {
        return enrollments.studentsOfCourse(id);
    }

    @PatchMapping("/enrollments/{id}")
    public EnrollmentResponse changeStatus(@PathVariable Long id, @Valid @RequestBody EnrollmentStatusRequest request) {
        return enrollments.changeStatus(id, request.status());
    }

    @PostMapping("/courses/{id}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse addReview(@PathVariable Long id, @Valid @RequestBody ReviewRequest request) {
        return reviews.create(id, request);
    }

    @GetMapping("/courses/{id}/reviews")
    public List<ReviewResponse> listReviews(@PathVariable Long id) {
        return reviews.list(id);
    }

    @PutMapping("/reviews/{id}")
    public ReviewResponse updateReview(@PathVariable Long id, @Valid @RequestBody ReviewRequest request) {
        return reviews.update(id, request);
    }

    @DeleteMapping("/reviews/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReview(@PathVariable Long id) {
        reviews.delete(id);
    }
}
