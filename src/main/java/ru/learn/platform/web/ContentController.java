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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.learn.platform.dto.ContentDtos.LessonRequest;
import ru.learn.platform.dto.ContentDtos.LessonResponse;
import ru.learn.platform.dto.ContentDtos.MaterialRequest;
import ru.learn.platform.dto.ContentDtos.MaterialResponse;
import ru.learn.platform.dto.ContentDtos.ModuleRequest;
import ru.learn.platform.dto.ContentDtos.ModuleResponse;
import ru.learn.platform.dto.ContentDtos.ScheduleRequest;
import ru.learn.platform.dto.ContentDtos.ScheduleResponse;
import ru.learn.platform.service.ContentService;
import ru.learn.platform.service.ScheduleService;

@RestController
@RequestMapping("/api")
@Tag(name = "Модули, уроки, материалы, расписание")
public class ContentController {

    private final ContentService content;
    private final ScheduleService schedule;

    public ContentController(ContentService content,
            ScheduleService schedule) {
        this.content = content;
        this.schedule = schedule;
    }

    @PostMapping("/courses/{id}/modules")
    @ResponseStatus(HttpStatus.CREATED)
    public ModuleResponse addModule(@PathVariable Long id, @Valid @RequestBody ModuleRequest request) {
        return content.addModule(id, request);
    }

    @GetMapping("/modules/{id}")
    public ModuleResponse getModule(@PathVariable Long id) {
        return content.getModule(id);
    }

    @PutMapping("/modules/{id}")
    public ModuleResponse updateModule(@PathVariable Long id, @Valid @RequestBody ModuleRequest request) {
        return content.updateModule(id, request);
    }

    @DeleteMapping("/modules/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteModule(@PathVariable Long id) {
        content.deleteModule(id);
    }

    @PostMapping("/modules/{id}/lessons")
    @ResponseStatus(HttpStatus.CREATED)
    public LessonResponse addLesson(@PathVariable Long id, @Valid @RequestBody LessonRequest request) {
        return content.addLesson(id, request);
    }

    @GetMapping("/lessons/{id}")
    public LessonResponse getLesson(@PathVariable Long id) {
        return content.getLesson(id);
    }

    @PutMapping("/lessons/{id}")
    public LessonResponse updateLesson(@PathVariable Long id, @Valid @RequestBody LessonRequest request) {
        return content.updateLesson(id, request);
    }

    @DeleteMapping("/lessons/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLesson(@PathVariable Long id) {
        content.deleteLesson(id);
    }

    @PostMapping("/lessons/{id}/materials")
    @ResponseStatus(HttpStatus.CREATED)
    public MaterialResponse addMaterial(@PathVariable Long id, @Valid @RequestBody MaterialRequest request) {
        return content.addMaterial(id, request);
    }

    @GetMapping("/lessons/{id}/materials")
    public List<MaterialResponse> listMaterials(@PathVariable Long id) {
        return content.listMaterials(id);
    }

    @PutMapping("/materials/{id}")
    public MaterialResponse updateMaterial(@PathVariable Long id, @Valid @RequestBody MaterialRequest request) {
        return content.updateMaterial(id, request);
    }

    @DeleteMapping("/materials/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMaterial(@PathVariable Long id) {
        content.deleteMaterial(id);
    }

    @PostMapping("/courses/{id}/schedule")
    @ResponseStatus(HttpStatus.CREATED)
    public ScheduleResponse addEvent(@PathVariable Long id, @Valid @RequestBody ScheduleRequest request) {
        return schedule.create(id, request);
    }

    @GetMapping("/courses/{id}/schedule")
    public List<ScheduleResponse> listEvents(@PathVariable Long id) {
        return schedule.list(id);
    }

    @PutMapping("/schedule/{id}")
    public ScheduleResponse updateEvent(@PathVariable Long id, @Valid @RequestBody ScheduleRequest request) {
        return schedule.update(id, request);
    }

    @DeleteMapping("/schedule/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEvent(@PathVariable Long id) {
        schedule.delete(id);
    }
}
