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
import ru.learn.platform.dto.LearningDtos.AssignmentRequest;
import ru.learn.platform.dto.LearningDtos.AssignmentResponse;
import ru.learn.platform.dto.LearningDtos.GradeRequest;
import ru.learn.platform.dto.LearningDtos.SubmissionResponse;
import ru.learn.platform.dto.LearningDtos.SubmitRequest;
import ru.learn.platform.service.AssignmentService;
import ru.learn.platform.service.SubmissionService;

@RestController
@RequestMapping("/api")
@Tag(name = "Задания и решения")
public class AssignmentController {

    private final AssignmentService assignments;
    private final SubmissionService submissions;

    public AssignmentController(AssignmentService assignments,
            SubmissionService submissions) {
        this.assignments = assignments;
        this.submissions = submissions;
    }

    @PostMapping("/lessons/{id}/assignments")
    @ResponseStatus(HttpStatus.CREATED)
    public AssignmentResponse create(@PathVariable Long id, @Valid @RequestBody AssignmentRequest request) {
        return assignments.create(id, request);
    }

    @GetMapping("/lessons/{id}/assignments")
    public List<AssignmentResponse> listByLesson(@PathVariable Long id) {
        return assignments.listByLesson(id);
    }

    @GetMapping("/assignments/{id}")
    public AssignmentResponse get(@PathVariable Long id) {
        return assignments.get(id);
    }

    @PutMapping("/assignments/{id}")
    public AssignmentResponse update(@PathVariable Long id, @Valid @RequestBody AssignmentRequest request) {
        return assignments.update(id, request);
    }

    @DeleteMapping("/assignments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        assignments.delete(id);
    }

    @PostMapping("/assignments/{id}/submit")
    @ResponseStatus(HttpStatus.CREATED)
    public SubmissionResponse submit(@PathVariable Long id, @Valid @RequestBody SubmitRequest request) {
        return submissions.submit(id, request);
    }

    @GetMapping("/assignments/{id}/submissions")
    public List<SubmissionResponse> listSubmissions(@PathVariable Long id) {
        return submissions.listByAssignment(id);
    }

    @GetMapping("/submissions/{id}")
    public SubmissionResponse getSubmission(@PathVariable Long id) {
        return submissions.get(id);
    }

    @PutMapping("/submissions/{id}")
    public SubmissionResponse updateSubmission(@PathVariable Long id, @Valid @RequestBody SubmitRequest request) {
        return submissions.updateContent(id, request);
    }

    @PutMapping("/submissions/{id}/grade")
    public SubmissionResponse grade(@PathVariable Long id, @Valid @RequestBody GradeRequest request) {
        return submissions.grade(id, request);
    }

    @DeleteMapping("/submissions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSubmission(@PathVariable Long id) {
        submissions.delete(id);
    }
}
