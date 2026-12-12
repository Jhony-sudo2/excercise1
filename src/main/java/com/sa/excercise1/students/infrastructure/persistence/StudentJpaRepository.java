package com.sa.excercise1.students.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentJpaRepository extends JpaRepository<StudentJpaEntity, Long> {
  boolean existsByStudentCard(String studentCard);
}
