package com.sa.excercise1.courses.infrastructure.persistence;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CourseJpaRepository extends JpaRepository<CourseJpaEntity, Long> {
  boolean existsByCode(String code);

  Optional<CourseJpaEntity> findByCode(String code);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select c from CourseJpaEntity c where c.id = :id")
  Optional<CourseJpaEntity> findByIdForUpdate(@Param("id") Long id);

  @Modifying
  @Query(
      "update CourseJpaEntity c set c.availableSeats = c.availableSeats - 1"
          + " where c.id = :id and c.availableSeats > 0")
  int decrementAvailableSeats(@Param("id") Long id);

  List<CourseJpaEntity> findAllByIdIn(Collection<Long> ids);
}
