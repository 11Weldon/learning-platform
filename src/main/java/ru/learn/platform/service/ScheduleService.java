package ru.learn.platform.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.learn.platform.dto.ContentDtos.ScheduleRequest;
import ru.learn.platform.dto.ContentDtos.ScheduleResponse;
import ru.learn.platform.entity.Course;
import ru.learn.platform.entity.ScheduleEvent;
import ru.learn.platform.exception.BadRequestException;
import ru.learn.platform.repository.CourseRepository;
import ru.learn.platform.repository.ScheduleEventRepository;

@Service
@Transactional(readOnly = true)
public class ScheduleService {

    private final ScheduleEventRepository events;
    private final CourseRepository courses;

    public ScheduleService(ScheduleEventRepository events,
            CourseRepository courses) {
        this.events = events;
        this.courses = courses;
    }

    @Transactional
    public ScheduleResponse create(Long courseId, ScheduleRequest request) {
        validate(request);
        Course course = Lookup.require(courses, courseId, "Курс");
        ScheduleEvent event = new ScheduleEvent(course, request.title(), request.startsAt(), request.endsAt(),
                request.location());
        return ScheduleResponse.from(events.save(event));
    }

    public List<ScheduleResponse> list(Long courseId) {
        Lookup.require(courses, courseId, "Курс");
        return events.findByCourseIdOrderByStartsAt(courseId).stream().map(ScheduleResponse::from).toList();
    }

    @Transactional
    public ScheduleResponse update(Long id, ScheduleRequest request) {
        validate(request);
        ScheduleEvent event = Lookup.require(events, id, "Занятие");
        event.setTitle(request.title());
        event.setStartsAt(request.startsAt());
        event.setEndsAt(request.endsAt());
        event.setLocation(request.location());
        return ScheduleResponse.from(event);
    }

    @Transactional
    public void delete(Long id) {
        events.delete(Lookup.require(events, id, "Занятие"));
    }

    private void validate(ScheduleRequest request) {
        if (!request.endsAt().isAfter(request.startsAt())) {
            throw new BadRequestException("Окончание занятия должно быть позже начала");
        }
    }
}
