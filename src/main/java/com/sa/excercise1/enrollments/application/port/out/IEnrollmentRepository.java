package com.sa.excercise1.enrollments.application.port.out;

import com.sa.excercise1.enrollments.domain.Enrollment;
import java.time.OffsetDateTime;
import java.util.List;

public interface IEnrollmentRepository {
  boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

  long countByCourseId(Long courseId);

  Enrollment save(Enrollment enrollment);

  List<Enrollment> findAllByStudentId(Long studentId);

  List<Enrollment> findAllByCourseAndAssignedAtBetween(
      Long courseId, OffsetDateTime from, OffsetDateTime to);
}
