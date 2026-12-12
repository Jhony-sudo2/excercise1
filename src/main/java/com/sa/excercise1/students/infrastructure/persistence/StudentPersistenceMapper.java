package com.sa.excercise1.students.infrastructure.persistence;

import com.sa.excercise1.students.domain.Student;

final class StudentPersistenceMapper {
  private StudentPersistenceMapper() {}

  static Student toDomain(StudentJpaEntity e) {
    return new Student(e.getId(), e.getStudentCard(), e.getName(), e.getEmail());
  }

  static StudentJpaEntity toEntity(Student s) {
    return new StudentJpaEntity(s.id(), s.studentCard(), s.name(), s.email());
  }
}
