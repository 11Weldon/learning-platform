package ru.learn.platform.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.learn.platform.dto.ContentDtos.LessonRequest;
import ru.learn.platform.dto.ContentDtos.LessonResponse;
import ru.learn.platform.dto.ContentDtos.MaterialRequest;
import ru.learn.platform.dto.ContentDtos.MaterialResponse;
import ru.learn.platform.dto.ContentDtos.ModuleRequest;
import ru.learn.platform.dto.ContentDtos.ModuleResponse;
import ru.learn.platform.entity.Course;
import ru.learn.platform.entity.CourseModule;
import ru.learn.platform.entity.Lesson;
import ru.learn.platform.entity.LessonMaterial;
import ru.learn.platform.exception.ConflictException;
import ru.learn.platform.repository.CourseModuleRepository;
import ru.learn.platform.repository.CourseRepository;
import ru.learn.platform.repository.LessonMaterialRepository;
import ru.learn.platform.repository.LessonRepository;
import ru.learn.platform.repository.QuizSubmissionRepository;
import ru.learn.platform.repository.SubmissionRepository;

@Service
@Transactional(readOnly = true)
public class ContentService {

    private final CourseRepository courses;
    private final CourseModuleRepository modules;
    private final LessonRepository lessons;
    private final LessonMaterialRepository materials;
    private final SubmissionRepository submissions;
    private final QuizSubmissionRepository quizResults;

    public ContentService(CourseRepository courses,
            CourseModuleRepository modules,
            LessonRepository lessons,
            LessonMaterialRepository materials,
            SubmissionRepository submissions,
            QuizSubmissionRepository quizResults) {
        this.courses = courses;
        this.modules = modules;
        this.lessons = lessons;
        this.materials = materials;
        this.submissions = submissions;
        this.quizResults = quizResults;
    }

    @Transactional
    public ModuleResponse addModule(Long courseId, ModuleRequest request) {
        Course course = Lookup.require(courses, courseId, "Курс");
        CourseModule module = new CourseModule(request.title(), request.orderIndex());
        module.setCourse(course);
        module.setDescription(request.description());
        if (request.lessons() != null) {
            request.lessons().forEach(item -> module.addLesson(newLesson(item)));
        }
        return ModuleResponse.from(modules.save(module));
    }

    public ModuleResponse getModule(Long id) {
        return ModuleResponse.from(Lookup.require(modules, id, "Модуль"));
    }

    @Transactional
    public ModuleResponse updateModule(Long id, ModuleRequest request) {
        CourseModule module = Lookup.require(modules, id, "Модуль");
        module.setTitle(request.title());
        module.setOrderIndex(request.orderIndex());
        module.setDescription(request.description());
        return ModuleResponse.from(module);
    }

    @Transactional
    public void deleteModule(Long id) {
        CourseModule module = Lookup.require(modules, id, "Модуль");
        if (submissions.existsByAssignmentLessonModuleId(id) || quizResults.existsByQuizModuleId(id)) {
            throw new ConflictException("Нельзя удалить модуль: по нему есть результаты студентов");
        }
        modules.delete(module);
    }

    @Transactional
    public LessonResponse addLesson(Long moduleId, LessonRequest request) {
        CourseModule module = Lookup.require(modules, moduleId, "Модуль");
        Lesson lesson = newLesson(request);
        lesson.setModule(module);
        return LessonResponse.from(lessons.save(lesson));
    }

    public LessonResponse getLesson(Long id) {
        return LessonResponse.from(Lookup.require(lessons, id, "Урок"));
    }

    @Transactional
    public LessonResponse updateLesson(Long id, LessonRequest request) {
        Lesson lesson = Lookup.require(lessons, id, "Урок");
        lesson.setTitle(request.title());
        lesson.setOrderIndex(request.orderIndex());
        lesson.setContent(request.content());
        lesson.setVideoUrl(request.videoUrl());
        return LessonResponse.from(lesson);
    }

    @Transactional
    public void deleteLesson(Long id) {
        Lesson lesson = Lookup.require(lessons, id, "Урок");
        if (submissions.existsByAssignmentLessonId(id)) {
            throw new ConflictException("Нельзя удалить урок: по его заданиям есть решения");
        }
        lessons.delete(lesson);
    }

    @Transactional
    public MaterialResponse addMaterial(Long lessonId, MaterialRequest request) {
        Lesson lesson = Lookup.require(lessons, lessonId, "Урок");
        LessonMaterial material = new LessonMaterial(lesson, request.title(), request.type(), request.url());
        return MaterialResponse.from(materials.save(material));
    }

    public List<MaterialResponse> listMaterials(Long lessonId) {
        Lookup.require(lessons, lessonId, "Урок");
        return materials.findByLessonIdOrderById(lessonId).stream().map(MaterialResponse::from).toList();
    }

    @Transactional
    public MaterialResponse updateMaterial(Long id, MaterialRequest request) {
        LessonMaterial material = Lookup.require(materials, id, "Материал");
        material.setTitle(request.title());
        material.setType(request.type());
        material.setUrl(request.url());
        return MaterialResponse.from(material);
    }

    @Transactional
    public void deleteMaterial(Long id) {
        materials.delete(Lookup.require(materials, id, "Материал"));
    }

    private Lesson newLesson(LessonRequest request) {
        Lesson lesson = new Lesson(request.title(), request.orderIndex());
        lesson.setContent(request.content());
        lesson.setVideoUrl(request.videoUrl());
        return lesson;
    }
}
