package ru.learn.platform.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import ru.learn.platform.entity.Assignment;
import ru.learn.platform.entity.CourseReview;
import ru.learn.platform.entity.Enrollment;
import ru.learn.platform.entity.EnrollmentStatus;
import ru.learn.platform.entity.Submission;
import ru.learn.platform.entity.SubmissionStatus;

public final class LearningDtos {

    private LearningDtos() {
    }

    public record EnrollmentResponse(Long id, Long studentId, String studentName, Long courseId, String courseTitle,
                                     LocalDateTime enrolledAt, EnrollmentStatus status) {

        public static EnrollmentResponse from(Enrollment enrollment) {
            return new EnrollmentResponse(enrollment.getId(),
                    enrollment.getStudent().getId(), enrollment.getStudent().getName(),
                    enrollment.getCourse().getId(), enrollment.getCourse().getTitle(),
                    enrollment.getEnrolledAt(), enrollment.getStatus());
        }
    }

    public record EnrollmentStatusRequest(@NotNull EnrollmentStatus status) {
    }

    public record AssignmentRequest(
            @NotBlank @Size(max = 200) String title,
            @Size(max = 4000) String description,
            LocalDateTime dueDate,
            @Positive int maxScore) {
    }

    public record AssignmentResponse(Long id, Long lessonId, String title, String description,
                                     LocalDateTime dueDate, int maxScore) {

        public static AssignmentResponse from(Assignment assignment) {
            return new AssignmentResponse(assignment.getId(), assignment.getLesson().getId(), assignment.getTitle(),
                    assignment.getDescription(), assignment.getDueDate(), assignment.getMaxScore());
        }
    }

    public record SubmitRequest(@NotNull Long studentId, @NotBlank @Size(max = 10000) String content) {
    }

    public record GradeRequest(@NotNull Long teacherId, @NotNull @PositiveOrZero Integer score,
                               @Size(max = 4000) String feedback) {
    }

    public record SubmissionResponse(Long id, Long assignmentId, String assignmentTitle, Long studentId,
                                     String studentName, LocalDateTime submittedAt, String content,
                                     SubmissionStatus status, Integer score, String feedback) {

        public static SubmissionResponse from(Submission submission) {
            return new SubmissionResponse(submission.getId(),
                    submission.getAssignment().getId(), submission.getAssignment().getTitle(),
                    submission.getStudent().getId(), submission.getStudent().getName(),
                    submission.getSubmittedAt(), submission.getContent(), submission.getStatus(),
                    submission.getScore(), submission.getFeedback());
        }
    }

    public record ReviewRequest(@NotNull Long studentId, @NotNull @Min(1) @Max(5) Integer rating,
                                @Size(max = 2000) String comment) {
    }

    public record ReviewResponse(Long id, Long courseId, Long studentId, String studentName, int rating,
                                 String comment, LocalDateTime createdAt) {

        public static ReviewResponse from(CourseReview review) {
            return new ReviewResponse(review.getId(), review.getCourse().getId(),
                    review.getStudent().getId(), review.getStudent().getName(),
                    review.getRating(), review.getComment(), review.getCreatedAt());
        }
    }

    public record CourseProgress(Long courseId, String courseTitle, EnrollmentStatus status,
                                 int totalAssignments, int submittedAssignments, Integer averageScorePercent,
                                 int passedQuizzes) {
    }
}
