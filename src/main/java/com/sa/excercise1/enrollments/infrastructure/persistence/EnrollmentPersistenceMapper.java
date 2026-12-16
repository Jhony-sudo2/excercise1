package com.sa.excercise1.enrollments.infrastructure.persistence;

import com.sa.excercise1.enrollments.domain.Enrollment;

final class EnrollmentPersistenceMapper {
  private EnrollmentPersistenceMapper() {}

  static Enrollment toDomain(EnrollmentJpaEntity e) {
    return new Enrollment(e.getId(), e.getStudentId(), e.getCourseId(), e.getAssignedAt());
  }

  static EnrollmentJpaEntity toEntity(Enrollment e) {
    return new EnrollmentJpaEntity(e.id(), e.studentId(), e.courseId(), e.assignedAt());
  }
}
