package com.sa.excercise1.enrollments.infrastructure.persistence;

import com.sa.excercise1.enrollments.application.port.out.IEnrollmentRepository;
import com.sa.excercise1.enrollments.domain.Enrollment;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class EnrollmentPersistenceAdapter implements IEnrollmentRepository {
  private final EnrollmentJpaRepository repository;

  public EnrollmentPersistenceAdapter(EnrollmentJpaRepository repository) {
    this.repository = repository;
  }

  public boolean existsByStudentIdAndCourseId(Long s, Long c) {
    return repository.existsByStudentIdAndCourseId(s, c);
  }

  public long countByCourseId(Long c) {
    return repository.countByCourseId(c);
  }

  public Enrollment save(Enrollment e) {
    return EnrollmentPersistenceMapper.toDomain(
        repository.save(EnrollmentPersistenceMapper.toEntity(e)));
  }

  public List<Enrollment> findAllByStudentId(Long s) {
    return repository.findAllByStudentId(s).stream()
        .map(EnrollmentPersistenceMapper::toDomain)
        .toList();
  }

  public List<Enrollment> findAllByCourseAndAssignedAtBetween(
      Long courseId, OffsetDateTime from, OffsetDateTime to) {
    return repository
        .findAllByCourseIdAndAssignedAtGreaterThanEqualAndAssignedAtLessThanEqualOrderByAssignedAtAsc(
            courseId, from, to)
        .stream()
        .map(EnrollmentPersistenceMapper::toDomain)
        .toList();
  }
}
