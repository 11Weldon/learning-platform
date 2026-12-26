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
import ru.learn.platform.dto.CourseDtos.CourseDetailsResponse;
import ru.learn.platform.dto.CourseDtos.CourseRequest;
import ru.learn.platform.dto.CourseDtos.CourseResponse;
import ru.learn.platform.service.CourseService;

@RestController
@RequestMapping("/api")
@Tag(name = "Курсы")
public class CourseController {

    private final CourseService courses;

    public CourseController(CourseService courses) {
        this.courses = courses;
    }

    @PostMapping("/courses")
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponse create(@Valid @RequestBody CourseRequest request) {
        return courses.create(request);
    }

    @GetMapping("/courses")
    public List<CourseResponse> list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String tag) {
        return courses.list(categoryId, tag);
    }

    @GetMapping("/courses/{id}")
    public CourseDetailsResponse get(@PathVariable Long id) {
        return courses.get(id);
    }

    @PutMapping("/courses/{id}")
    public CourseResponse update(@PathVariable Long id, @Valid @RequestBody CourseRequest request) {
        return courses.update(id, request);
    }

    @DeleteMapping("/courses/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        courses.delete(id);
    }

    @PutMapping("/courses/{id}/tags/{tagId}")
    public CourseResponse addTag(@PathVariable Long id, @PathVariable Long tagId) {
        return courses.addTag(id, tagId);
    }

    @DeleteMapping("/courses/{id}/tags/{tagId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeTag(@PathVariable Long id, @PathVariable Long tagId) {
        courses.removeTag(id, tagId);
    }
}
