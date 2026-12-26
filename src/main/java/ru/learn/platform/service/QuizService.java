package ru.learn.platform.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.learn.platform.dto.QuizDtos.OptionRequest;
import ru.learn.platform.dto.QuizDtos.QuestionRequest;
import ru.learn.platform.dto.QuizDtos.QuestionResponse;
import ru.learn.platform.dto.QuizDtos.QuizRequest;
import ru.learn.platform.dto.QuizDtos.QuizResponse;
import ru.learn.platform.dto.QuizDtos.QuizUpdateRequest;
import ru.learn.platform.entity.AnswerOption;
import ru.learn.platform.entity.CourseModule;
import ru.learn.platform.entity.Question;
import ru.learn.platform.entity.QuestionType;
import ru.learn.platform.entity.Quiz;
import ru.learn.platform.exception.BadRequestException;
import ru.learn.platform.exception.ConflictException;
import ru.learn.platform.exception.NotFoundException;
import ru.learn.platform.repository.CourseModuleRepository;
import ru.learn.platform.repository.QuestionRepository;
import ru.learn.platform.repository.QuizRepository;
import ru.learn.platform.repository.QuizSubmissionRepository;

@Service
@Transactional(readOnly = true)
public class QuizService {

    private static final Logger LOG = LoggerFactory.getLogger(QuizService.class);

    private final QuizRepository quizzes;
    private final QuestionRepository questions;
    private final CourseModuleRepository modules;
    private final QuizSubmissionRepository results;
    private final RoleGuard roles;

    public QuizService(QuizRepository quizzes,
            QuestionRepository questions,
            CourseModuleRepository modules,
            QuizSubmissionRepository results,
            RoleGuard roles) {
        this.quizzes = quizzes;
        this.questions = questions;
        this.modules = modules;
        this.results = results;
        this.roles = roles;
    }

    @Transactional
    public QuizResponse create(Long moduleId, QuizRequest request) {
        CourseModule module = Lookup.require(modules, moduleId, "Модуль");
        if (quizzes.existsByModuleId(moduleId)) {
            throw new ConflictException("У модуля уже есть тест");
        }
        Quiz quiz = new Quiz(module, request.title());
        quiz.setTimeLimitMinutes(request.timeLimitMinutes());
        request.questions().forEach(item -> quiz.addQuestion(buildQuestion(item)));
        module.attachQuiz(quiz);
        quizzes.save(quiz);
        LOG.info("Создан тест id={} для модуля id={}", quiz.getId(), moduleId);
        return QuizResponse.from(quiz, true);
    }

    /** Версия для студента: без пометок о правильности. */
    public QuizResponse get(Long id) {
        return QuizResponse.from(loadWithQuestions(id), false);
    }

    public QuizResponse getWithAnswers(Long id, Long teacherId) {
        Quiz quiz = loadWithQuestions(id);
        roles.requireCourseTeacher(quiz.getModule().getCourse(), teacherId);
        return QuizResponse.from(quiz, true);
    }

    @Transactional
    public QuizResponse update(Long id, QuizUpdateRequest request) {
        Quiz quiz = loadWithQuestions(id);
        quiz.setTitle(request.title());
        quiz.setTimeLimitMinutes(request.timeLimitMinutes());
        return QuizResponse.from(quiz, true);
    }

    @Transactional
    public void delete(Long id) {
        Quiz quiz = Lookup.require(quizzes, id, "Тест");
        ensureNoResults(id);
        quiz.getModule().attachQuiz(null);
        quizzes.delete(quiz);
    }

    @Transactional
    public QuestionResponse addQuestion(Long quizId, QuestionRequest request) {
        Quiz quiz = Lookup.require(quizzes, quizId, "Тест");
        ensureNoResults(quizId);
        Question question = buildQuestion(request);
        question.setQuiz(quiz);
        return QuestionResponse.from(questions.save(question), true);
    }

    @Transactional
    public QuestionResponse updateQuestion(Long questionId, QuestionRequest request) {
        Question question = Lookup.require(questions, questionId, "Вопрос");
        ensureNoResults(question.getQuiz().getId());
        validate(request);
        question.setText(request.text());
        question.setType(request.type());
        question.getOptions().clear();
        request.options().forEach(option -> question.addOption(buildOption(option)));
        questions.flush();
        return QuestionResponse.from(question, true);
    }

    @Transactional
    public void deleteQuestion(Long questionId) {
        Question question = Lookup.require(questions, questionId, "Вопрос");
        ensureNoResults(question.getQuiz().getId());
        questions.delete(question);
    }

    private Quiz loadWithQuestions(Long id) {
        Quiz quiz = quizzes.findByIdWithQuestions(id)
                .orElseThrow(() -> new NotFoundException("Тест с id=" + id + " не найден(а)"));
        questions.findByQuizIdWithOptions(id);
        return quiz;
    }

    private void ensureNoResults(Long quizId) {
        if (results.existsByQuizId(quizId)) {
            throw new ConflictException("Тест уже проходили: изменять вопросы и удалять его нельзя");
        }
    }

    private Question buildQuestion(QuestionRequest request) {
        validate(request);
        Question question = new Question(request.text(), request.type());
        request.options().forEach(option -> question.addOption(buildOption(option)));
        return question;
    }

    private AnswerOption buildOption(OptionRequest request) {
        return new AnswerOption(request.text(), request.correct());
    }

    private void validate(QuestionRequest request) {
        long correct = request.options().stream().filter(OptionRequest::correct).count();
        if (correct == 0) {
            throw new BadRequestException("У вопроса должен быть хотя бы один правильный вариант");
        }
        if (request.type() == QuestionType.SINGLE_CHOICE && correct > 1) {
            throw new BadRequestException("У вопроса с одним выбором должен быть ровно один правильный вариант");
        }
    }
}
