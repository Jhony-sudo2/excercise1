package com.sa.excercise1.enrollments.infrastructure.persistence;

import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrollmentJpaRepository extends JpaRepository<EnrollmentJpaEntity, Long> {
  boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

  long countByCourseId(Long courseId);

  List<EnrollmentJpaEntity> findAllByStudentId(Long studentId);

  List<EnrollmentJpaEntity>
      findAllByCourseIdAndAssignedAtGreaterThanEqualAndAssignedAtLessThanEqualOrderByAssignedAtAsc(
          Long courseId, OffsetDateTime from, OffsetDateTime to);
}
