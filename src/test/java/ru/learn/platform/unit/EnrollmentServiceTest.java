package ru.learn.platform.unit;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.learn.platform.entity.Course;
import ru.learn.platform.entity.User;
import ru.learn.platform.exception.ConflictException;
import ru.learn.platform.exception.NotFoundException;
import ru.learn.platform.repository.CourseRepository;
import ru.learn.platform.repository.EnrollmentRepository;
import ru.learn.platform.repository.UserRepository;
import ru.learn.platform.service.EnrollmentService;
import ru.learn.platform.service.RoleGuard;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollments;
    @Mock
    private CourseRepository courses;
    @Mock
    private UserRepository users;
    @Mock
    private RoleGuard roles;
    @Mock
    private Course course;
    @Mock
    private User student;
    @InjectMocks
    private EnrollmentService service;

    @Test
    void duplicateEnrollmentIsRejectedWithoutSaving() {
        when(courses.findById(1L)).thenReturn(Optional.of(course));
        when(roles.requireStudent(2L)).thenReturn(student);
        when(enrollments.existsByStudentIdAndCourseId(2L, 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.enroll(1L, 2L)).isInstanceOf(ConflictException.class);
        verify(enrollments, never()).save(any());
    }

    @Test
    void enrollingIntoMissingCourseFails() {
        when(courses.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.enroll(1L, 2L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void unenrollingWithoutEnrollmentFails() {
        when(enrollments.findByStudentIdAndCourseId(2L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.unenroll(1L, 2L)).isInstanceOf(NotFoundException.class);
    }
}
