package ru.learn.platform.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import ru.learn.platform.entity.AnswerOption;
import ru.learn.platform.entity.Question;
import ru.learn.platform.entity.QuestionType;
import ru.learn.platform.entity.Quiz;
import ru.learn.platform.entity.QuizSubmission;

public final class QuizDtos {

    private QuizDtos() {
    }

    public record QuizRequest(
            @NotBlank @Size(max = 200) String title,
            @Positive Integer timeLimitMinutes,
            @NotEmpty List<@Valid @NotNull QuestionRequest> questions) {
    }

    public record QuizUpdateRequest(@NotBlank @Size(max = 200) String title, @Positive Integer timeLimitMinutes) {
    }

    public record QuestionRequest(
            @NotBlank @Size(max = 1000) String text,
            @NotNull QuestionType type,
            @NotEmpty @Size(min = 2, max = 10) List<@Valid @NotNull OptionRequest> options) {
    }

    public record OptionRequest(@NotBlank @Size(max = 1000) String text, boolean correct) {
    }

    /** Ответы: id вопроса -> множество выбранных id вариантов. */
    public record TakeQuizRequest(@NotNull Long studentId, @NotNull Map<Long, Set<Long>> answers) {
    }

    /** correct == null в ответе для студента, чтобы не раскрывать правильные варианты. */
    public record OptionResponse(Long id, String text, Boolean correct) {

        static OptionResponse from(AnswerOption option, boolean withAnswers) {
            return new OptionResponse(option.getId(), option.getText(), withAnswers ? option.isCorrect() : null);
        }
    }

    public record QuestionResponse(Long id, String text, QuestionType type, List<OptionResponse> options) {

        public static QuestionResponse from(Question question, boolean withAnswers) {
            return new QuestionResponse(question.getId(), question.getText(), question.getType(),
                    question.getOptions().stream().map(o -> OptionResponse.from(o, withAnswers)).toList());
        }
    }

    public record QuizResponse(Long id, Long moduleId, String title, Integer timeLimitMinutes,
                               List<QuestionResponse> questions) {

        public static QuizResponse from(Quiz quiz, boolean withAnswers) {
            return new QuizResponse(quiz.getId(), quiz.getModule().getId(), quiz.getTitle(), quiz.getTimeLimitMinutes(),
                    quiz.getQuestions().stream().map(q -> QuestionResponse.from(q, withAnswers)).toList());
        }
    }

    public record QuizResultResponse(Long id, Long quizId, String quizTitle, Long studentId, String studentName,
                                     int score, int totalQuestions, int percent, boolean passed,
                                     LocalDateTime takenAt) {

        public static QuizResultResponse from(QuizSubmission result) {
            return new QuizResultResponse(result.getId(), result.getQuiz().getId(), result.getQuiz().getTitle(),
                    result.getStudent().getId(), result.getStudent().getName(), result.getScore(),
                    result.getTotalQuestions(), result.getPercent(), result.isPassed(), result.getTakenAt());
        }
    }
}
