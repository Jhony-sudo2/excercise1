package com.sa.excercise1.enrollments.features.getcoursestudents.application;

import com.sa.excercise1.courses.application.api.ICourseCatalog;
import com.sa.excercise1.enrollments.application.exception.InvalidDateRangeException;
import com.sa.excercise1.enrollments.application.port.out.IEnrollmentRepository;
import com.sa.excercise1.students.application.api.IStudentLookup;
import com.sa.excercise1.students.domain.Student;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetCourseStudentsUseCase {
  private final ICourseCatalog courses;
  private final IEnrollmentRepository enrollments;
  private final IStudentLookup students;

  public GetCourseStudentsUseCase(
      ICourseCatalog courses, IEnrollmentRepository enrollments, IStudentLookup students) {
    this.courses = courses;
    this.enrollments = enrollments;
    this.students = students;
  }

  @Transactional(readOnly = true)
  public GetCourseStudentsResult handle(GetCourseStudentsQuery query) {
    if (query.from().isAfter(query.to())) throw new InvalidDateRangeException();
    var course = courses.getByCode(query.courseCode());
    var matchingEnrollments =
        enrollments.findAllByCourseAndAssignedAtBetween(course.id(), query.from(), query.to());
    if (matchingEnrollments.isEmpty()) return new GetCourseStudentsResult(List.of());

    List<Long> studentIds =
        matchingEnrollments.stream().map(e -> e.studentId()).distinct().toList();
    Map<Long, Student> studentsById =
        students.findByIds(studentIds).stream()
            .collect(Collectors.toMap(Student::id, Function.identity()));
    List<GetCourseStudentsResult.StudentAssignment> result =
        matchingEnrollments.stream()
            .map(
                enrollment -> {
                  Student student = studentsById.get(enrollment.studentId());
                  return new GetCourseStudentsResult.StudentAssignment(
                      student.id(),
                      student.studentCard(),
                      student.name(),
                      student.email(),
                      enrollment.assignedAt());
                })
            .toList();
    return new GetCourseStudentsResult(result);
  }
}
