package ru.learn.platform.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.learn.platform.entity.ScheduleEvent;

public interface ScheduleEventRepository extends JpaRepository<ScheduleEvent, Long> {

    List<ScheduleEvent> findByCourseIdOrderByStartsAt(Long courseId);
}
