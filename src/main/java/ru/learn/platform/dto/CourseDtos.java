package ru.learn.platform.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import ru.learn.platform.dto.ContentDtos.ModuleRequest;
import ru.learn.platform.dto.ContentDtos.ModuleResponse;
import ru.learn.platform.entity.Course;
import ru.learn.platform.entity.Tag;

public final class CourseDtos {

    private CourseDtos() {
    }

    public record CourseRequest(
            @NotBlank @Size(max = 200) String title,
            @Size(max = 4000) String description,
            @Positive Integer durationHours,
            LocalDate startDate,
            @NotNull Long categoryId,
            @NotNull Long teacherId,
            List<@Valid @NotNull ModuleRequest> modules) {
    }

    public record CourseResponse(Long id, String title, String description, Integer durationHours, LocalDate startDate,
                                 Long categoryId, String category, Long teacherId, String teacher, List<String> tags) {

        public static CourseResponse from(Course course) {
            return new CourseResponse(course.getId(), course.getTitle(), course.getDescription(),
                    course.getDurationHours(), course.getStartDate(),
                    course.getCategory().getId(), course.getCategory().getName(),
                    course.getTeacher().getId(), course.getTeacher().getName(),
                    course.getTags().stream().map(Tag::getName).sorted().toList());
        }
    }

    public record CourseDetailsResponse(CourseResponse course, List<ModuleResponse> modules) {
    }
}
