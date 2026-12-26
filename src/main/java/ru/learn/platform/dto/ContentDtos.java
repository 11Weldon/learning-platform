package ru.learn.platform.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;
import ru.learn.platform.entity.CourseModule;
import ru.learn.platform.entity.Lesson;
import ru.learn.platform.entity.LessonMaterial;
import ru.learn.platform.entity.MaterialType;
import ru.learn.platform.entity.ScheduleEvent;

public final class ContentDtos {

    private ContentDtos() {
    }

    public record ModuleRequest(
            @NotBlank @Size(max = 200) String title,
            @PositiveOrZero int orderIndex,
            @Size(max = 2000) String description,
            List<@Valid @NotNull LessonRequest> lessons) {
    }

    public record LessonRequest(
            @NotBlank @Size(max = 200) String title,
            @Size(max = 10000) String content,
            @Size(max = 500) String videoUrl,
            @PositiveOrZero int orderIndex) {
    }

    public record ModuleResponse(Long id, Long courseId, String title, int orderIndex, String description,
                                 Long quizId, List<LessonResponse> lessons) {

        public static ModuleResponse from(CourseModule module) {
            return new ModuleResponse(module.getId(), module.getCourse().getId(), module.getTitle(),
                    module.getOrderIndex(), module.getDescription(),
                    module.getQuiz() == null ? null : module.getQuiz().getId(),
                    module.getLessons().stream().map(LessonResponse::from).toList());
        }
    }

    public record LessonResponse(Long id, Long moduleId, String title, String content, String videoUrl, int orderIndex) {

        public static LessonResponse from(Lesson lesson) {
            return new LessonResponse(lesson.getId(), lesson.getModule().getId(), lesson.getTitle(),
                    lesson.getContent(), lesson.getVideoUrl(), lesson.getOrderIndex());
        }
    }

    public record MaterialRequest(
            @NotBlank @Size(max = 200) String title,
            @NotNull MaterialType type,
            @NotBlank @Size(max = 1000) String url) {
    }

    public record MaterialResponse(Long id, Long lessonId, String title, MaterialType type, String url) {

        public static MaterialResponse from(LessonMaterial material) {
            return new MaterialResponse(material.getId(), material.getLesson().getId(), material.getTitle(),
                    material.getType(), material.getUrl());
        }
    }

    public record ScheduleRequest(
            @NotBlank @Size(max = 200) String title,
            @NotNull LocalDateTime startsAt,
            @NotNull LocalDateTime endsAt,
            @Size(max = 300) String location) {
    }

    public record ScheduleResponse(Long id, Long courseId, String title, LocalDateTime startsAt,
                                   LocalDateTime endsAt, String location) {

        public static ScheduleResponse from(ScheduleEvent event) {
            return new ScheduleResponse(event.getId(), event.getCourse().getId(), event.getTitle(),
                    event.getStartsAt(), event.getEndsAt(), event.getLocation());
        }
    }
}
