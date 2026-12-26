package ru.learn.platform.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import ru.learn.platform.entity.AnswerOption;
import ru.learn.platform.entity.Question;
import ru.learn.platform.entity.QuestionType;
import ru.learn.platform.exception.BadRequestException;
import ru.learn.platform.service.QuizScorer;

class QuizScorerTest {

    private final QuizScorer scorer = new QuizScorer();
    private final Question single = question(1L, QuestionType.SINGLE_CHOICE, option(11L, true), option(12L, false));
    private final Question multiple = question(2L, QuestionType.MULTIPLE_CHOICE,
            option(21L, true), option(22L, true), option(23L, false));
    private final List<Question> quiz = List.of(single, multiple);

    @Test
    void allCorrectAnswersGiveFullScore() {
        QuizScorer.Result result = scorer.score(quiz, Map.of(1L, Set.of(11L), 2L, Set.of(21L, 22L)));

        assertThat(result).isEqualTo(new QuizScorer.Result(2, 2, 100, true));
    }

    @Test
    void partialMultipleChoiceScoresZeroForQuestion() {
        QuizScorer.Result result = scorer.score(quiz, Map.of(1L, Set.of(11L), 2L, Set.of(21L)));

        assertThat(result).isEqualTo(new QuizScorer.Result(1, 2, 50, false));
    }

    @Test
    void unansweredQuizScoresZero() {
        assertThat(scorer.score(quiz, Map.of()).score()).isZero();
    }

    @Test
    void unknownQuestionIsRejected() {
        assertThatThrownBy(() -> scorer.score(quiz, Map.of(99L, Set.of(11L))))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void foreignOptionIsRejected() {
        assertThatThrownBy(() -> scorer.score(quiz, Map.of(1L, Set.of(21L))))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void twoOptionsForSingleChoiceAreRejected() {
        assertThatThrownBy(() -> scorer.score(quiz, Map.of(1L, Set.of(11L, 12L))))
                .isInstanceOf(BadRequestException.class);
    }

    private static Question question(Long id, QuestionType type, AnswerOption... options) {
        Question question = new Question("?", type);
        ReflectionTestUtils.setField(question, "id", id);
        for (AnswerOption option : options) {
            question.addOption(option);
        }
        return question;
    }

    private static AnswerOption option(Long id, boolean correct) {
        AnswerOption option = new AnswerOption("вариант", correct);
        ReflectionTestUtils.setField(option, "id", id);
        return option;
    }
}
