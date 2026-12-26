package ru.learn.platform.service;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.learn.platform.dto.LearningDtos.EnrollmentResponse;
import ru.learn.platform.entity.Course;
import ru.learn.platform.entity.Enrollment;
import ru.learn.platform.entity.EnrollmentStatus;
import ru.learn.platform.entity.User;
import ru.learn.platform.exception.ConflictException;
import ru.learn.platform.exception.NotFoundException;
import ru.learn.platform.repository.CourseRepository;
import ru.learn.platform.repository.EnrollmentRepository;
import ru.learn.platform.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class EnrollmentService {

    private static final Logger LOG = LoggerFactory.getLogger(EnrollmentService.class);

    private final EnrollmentRepository enrollments;
    private final CourseRepository courses;
    private final UserRepository users;
    private final RoleGuard roles;

    public EnrollmentService(EnrollmentRepository enrollments,
            CourseRepository courses,
            UserRepository users,
            RoleGuard roles) {
        this.enrollments = enrollments;
        this.courses = courses;
        this.users = users;
        this.roles = roles;
    }

    @Transactional
    public EnrollmentResponse enroll(Long courseId, Long studentId) {
        Course course = Lookup.require(courses, courseId, "Курс");
        User student = roles.requireStudent(studentId);
        if (enrollments.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new ConflictException("Студент уже записан на этот курс");
        }
        Enrollment enrollment = enrollments.save(new Enrollment(student, course));
        LOG.info("Студент id={} записан на курс id={}", studentId, courseId);
        return EnrollmentResponse.from(enrollment);
    }

    @Transactional
    public void unenroll(Long courseId, Long studentId) {
        Enrollment enrollment = enrollments.findByStudentIdAndCourseId(studentId, courseId)
                .orElseThrow(() -> new NotFoundException("Студент не записан на этот курс"));
        enrollments.delete(enrollment);
        LOG.info("Студент id={} отписан от курса id={}", studentId, courseId);
    }

    @Transactional
    public EnrollmentResponse changeStatus(Long enrollmentId, EnrollmentStatus status) {
        Enrollment enrollment = Lookup.require(enrollments, enrollmentId, "Запись на курс");
        enrollment.setStatus(status);
        return EnrollmentResponse.from(enrollment);
    }

    public List<EnrollmentResponse> studentsOfCourse(Long courseId) {
        Lookup.require(courses, courseId, "Курс");
        return enrollments.findByCourseIdOrderById(courseId).stream().map(EnrollmentResponse::from).toList();
    }

    public List<EnrollmentResponse> coursesOfStudent(Long studentId) {
        Lookup.require(users, studentId, "Пользователь");
        return enrollments.findByStudentIdOrderById(studentId).stream().map(EnrollmentResponse::from).toList();
    }
}
