package com.sa.excercise1.enrollments.features.getstudentcourses.application;

import com.sa.excercise1.courses.application.api.ICourseCatalog;
import com.sa.excercise1.enrollments.application.port.out.IEnrollmentRepository;
import com.sa.excercise1.students.application.api.IStudentLookup;
import com.sa.excercise1.students.application.exception.StudentNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetStudentCoursesUseCase {
  private final IStudentLookup students;
  private final IEnrollmentRepository enrollments;
  private final ICourseCatalog courses;

  public GetStudentCoursesUseCase(
      IStudentLookup students, IEnrollmentRepository enrollments, ICourseCatalog courses) {
    this.students = students;
    this.enrollments = enrollments;
    this.courses = courses;
  }

  @Transactional(readOnly = true)
  public GetStudentCoursesResult handle(GetStudentCoursesQuery query) {
    if (!students.existsById(query.studentId()))
      throw new StudentNotFoundException(query.studentId());
    List<Long> ids =
        enrollments.findAllByStudentId(query.studentId()).stream().map(e -> e.courseId()).toList();
    List<GetStudentCoursesResult.CourseItem> result =
        courses.findByIds(ids).stream()
            .map(
                c ->
                    new GetStudentCoursesResult.CourseItem(
                        c.id(), c.code(), c.name(), c.capacity(), c.availableSeats()))
            .toList();
    return new GetStudentCoursesResult(result);
  }
}
