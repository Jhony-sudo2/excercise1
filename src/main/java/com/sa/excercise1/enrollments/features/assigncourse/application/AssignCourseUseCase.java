package com.sa.excercise1.enrollments.features.assigncourse.application;

import com.sa.excercise1.courses.application.api.ICourseCatalog;
import com.sa.excercise1.courses.domain.Course;
import com.sa.excercise1.enrollments.application.exception.CourseFullException;
import com.sa.excercise1.enrollments.application.exception.EnrollmentAlreadyExistsException;
import com.sa.excercise1.enrollments.application.port.out.IEnrollmentRepository;
import com.sa.excercise1.enrollments.domain.Enrollment;
import com.sa.excercise1.students.application.api.IStudentLookup;
import com.sa.excercise1.students.application.exception.StudentNotFoundException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AssignCourseUseCase {
  private final IStudentLookup students;
  private final ICourseCatalog courses;
  private final IEnrollmentRepository enrollments;

  public AssignCourseUseCase(
      IStudentLookup students, ICourseCatalog courses, IEnrollmentRepository enrollments) {
    this.students = students;
    this.courses = courses;
    this.enrollments = enrollments;
  }

  @Transactional
  public AssignCourseResult handle(AssignCourseCommand command) {
    if (!students.existsById(command.studentId()))
      throw new StudentNotFoundException(command.studentId());
    Course course = courses.getForUpdate(command.courseId());
    if (enrollments.existsByStudentIdAndCourseId(command.studentId(), command.courseId()))
      throw new EnrollmentAlreadyExistsException(command.studentId(), command.courseId());
    if (!courses.decrementAvailableSeat(course.id()))
      throw new CourseFullException(command.courseId());
    OffsetDateTime assignedAt = OffsetDateTime.now(ZoneOffset.UTC);
    Enrollment saved =
        enrollments.save(new Enrollment(null, command.studentId(), command.courseId(), assignedAt));
    return new AssignCourseResult(
        saved.id(),
        saved.studentId(),
        saved.courseId(),
        saved.assignedAt(),
        course.availableSeats() - 1);
  }
}
