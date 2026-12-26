package ru.learn.platform.service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import ru.learn.platform.entity.AnswerOption;
import ru.learn.platform.entity.Question;
import ru.learn.platform.entity.QuestionType;
import ru.learn.platform.exception.BadRequestException;

/** Подсчёт результата: балл даётся за вопрос, только если выбраны все верные и ни одного лишнего варианта. */
@Component
public class QuizScorer {

    public static final int PASS_PERCENT = 60;

    public Result score(List<Question> questions, Map<Long, Set<Long>> answers) {
        Set<Long> questionIds = questions.stream().map(Question::getId).collect(Collectors.toSet());
        if (!questionIds.containsAll(answers.keySet())) {
            throw new BadRequestException("Ответ содержит вопрос, которого нет в тесте");
        }
        int correct = 0;
        for (Question question : questions) {
            Set<Long> selected = answers.get(question.getId());
            if (selected == null || selected.isEmpty()) {
                continue;
            }
            validate(question, selected);
            if (selected.equals(correctIds(question))) {
                correct++;
            }
        }
        int percent = questions.isEmpty() ? 0 : Math.round(correct * 100f / questions.size());
        return new Result(correct, questions.size(), percent, percent >= PASS_PERCENT);
    }

    private void validate(Question question, Set<Long> selected) {
        Set<Long> optionIds = question.getOptions().stream().map(AnswerOption::getId).collect(Collectors.toSet());
        if (!optionIds.containsAll(selected)) {
            throw new BadRequestException("Выбран вариант, не относящийся к вопросу id=" + question.getId());
        }
        if (question.getType() == QuestionType.SINGLE_CHOICE && selected.size() > 1) {
            throw new BadRequestException("В вопросе id=" + question.getId() + " можно выбрать только один вариант");
        }
    }

    private Set<Long> correctIds(Question question) {
        return question.getOptions().stream()
                .filter(AnswerOption::isCorrect)
                .map(AnswerOption::getId)
                .collect(Collectors.toSet());
    }

    public record Result(int score, int totalQuestions, int percent, boolean passed) {
    }
}
