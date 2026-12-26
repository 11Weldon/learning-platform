package ru.learn.platform.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.learn.platform.dto.LearningDtos.ReviewRequest;
import ru.learn.platform.dto.LearningDtos.ReviewResponse;
import ru.learn.platform.entity.Course;
import ru.learn.platform.entity.CourseReview;
import ru.learn.platform.entity.User;
import ru.learn.platform.exception.ConflictException;
import ru.learn.platform.exception.ForbiddenException;
import ru.learn.platform.repository.CourseRepository;
import ru.learn.platform.repository.CourseReviewRepository;
import ru.learn.platform.repository.EnrollmentRepository;

@Service
@Transactional(readOnly = true)
public class ReviewService {

    private final CourseReviewRepository reviews;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final RoleGuard roles;

    public ReviewService(CourseReviewRepository reviews,
            CourseRepository courses,
            EnrollmentRepository enrollments,
            RoleGuard roles) {
        this.reviews = reviews;
        this.courses = courses;
        this.enrollments = enrollments;
        this.roles = roles;
    }

    @Transactional
    public ReviewResponse create(Long courseId, ReviewRequest request) {
        Course course = Lookup.require(courses, courseId, "Курс");
        User student = roles.requireStudent(request.studentId());
        if (!enrollments.existsByStudentIdAndCourseId(student.getId(), courseId)) {
            throw new ForbiddenException("Отзыв может оставить только записанный на курс студент");
        }
        if (reviews.existsByStudentIdAndCourseId(student.getId(), courseId)) {
            throw new ConflictException("Отзыв на этот курс уже оставлен");
        }
        CourseReview review = new CourseReview(course, student, request.rating(), request.comment());
        return ReviewResponse.from(reviews.save(review));
    }

    public List<ReviewResponse> list(Long courseId) {
        Lookup.require(courses, courseId, "Курс");
        return reviews.findByCourseIdOrderById(courseId).stream().map(ReviewResponse::from).toList();
    }

    @Transactional
    public ReviewResponse update(Long id, ReviewRequest request) {
        CourseReview review = Lookup.require(reviews, id, "Отзыв");
        if (!review.getStudent().getId().equals(request.studentId())) {
            throw new ForbiddenException("Можно изменять только свой отзыв");
        }
        review.setRating(request.rating());
        review.setComment(request.comment());
        return ReviewResponse.from(review);
    }

    @Transactional
    public void delete(Long id) {
        reviews.delete(Lookup.require(reviews, id, "Отзыв"));
    }
}
