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
import ru.learn.platform.dto.QuizDtos.QuestionRequest;
import ru.learn.platform.dto.QuizDtos.QuestionResponse;
import ru.learn.platform.dto.QuizDtos.QuizRequest;
import ru.learn.platform.dto.QuizDtos.QuizResponse;
import ru.learn.platform.dto.QuizDtos.QuizResultResponse;
import ru.learn.platform.dto.QuizDtos.QuizUpdateRequest;
import ru.learn.platform.dto.QuizDtos.TakeQuizRequest;
import ru.learn.platform.service.QuizResultService;
import ru.learn.platform.service.QuizService;

@RestController
@RequestMapping("/api")
@Tag(name = "Тесты")
public class QuizController {

    private final QuizService quizzes;
    private final QuizResultService results;

    public QuizController(QuizService quizzes,
            QuizResultService results) {
        this.quizzes = quizzes;
        this.results = results;
    }

    @PostMapping("/modules/{id}/quiz")
    @ResponseStatus(HttpStatus.CREATED)
    public QuizResponse create(@PathVariable Long id, @Valid @RequestBody QuizRequest request) {
        return quizzes.create(id, request);
    }

    @GetMapping("/quizzes/{id}")
    public QuizResponse get(@PathVariable Long id) {
        return quizzes.get(id);
    }

    @GetMapping("/quizzes/{id}/answers")
    public QuizResponse getWithAnswers(@PathVariable Long id, @RequestParam Long teacherId) {
        return quizzes.getWithAnswers(id, teacherId);
    }

    @PutMapping("/quizzes/{id}")
    public QuizResponse update(@PathVariable Long id, @Valid @RequestBody QuizUpdateRequest request) {
        return quizzes.update(id, request);
    }

    @DeleteMapping("/quizzes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        quizzes.delete(id);
    }

    @PostMapping("/quizzes/{id}/questions")
    @ResponseStatus(HttpStatus.CREATED)
    public QuestionResponse addQuestion(@PathVariable Long id, @Valid @RequestBody QuestionRequest request) {
        return quizzes.addQuestion(id, request);
    }

    @PutMapping("/questions/{id}")
    public QuestionResponse updateQuestion(@PathVariable Long id, @Valid @RequestBody QuestionRequest request) {
        return quizzes.updateQuestion(id, request);
    }

    @DeleteMapping("/questions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQuestion(@PathVariable Long id) {
        quizzes.deleteQuestion(id);
    }

    @PostMapping("/quizzes/{id}/take")
    @ResponseStatus(HttpStatus.CREATED)
    public QuizResultResponse take(@PathVariable Long id, @Valid @RequestBody TakeQuizRequest request) {
        return results.take(id, request);
    }

    @GetMapping("/quizzes/{id}/results")
    public List<QuizResultResponse> resultsByQuiz(@PathVariable Long id) {
        return results.byQuiz(id);
    }

    @GetMapping("/courses/{id}/quiz-results")
    public List<QuizResultResponse> resultsByCourse(@PathVariable Long id) {
        return results.byCourse(id);
    }
}
