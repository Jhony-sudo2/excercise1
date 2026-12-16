package com.sa.excercise1.courses.infrastructure.persistence;

import com.sa.excercise1.courses.domain.Course;

final class CoursePersistenceMapper {
  private CoursePersistenceMapper() {}

  static Course toDomain(CourseJpaEntity e) {
    return new Course(e.getId(), e.getCode(), e.getName(), e.getCapacity(), e.getAvailableSeats());
  }

  static CourseJpaEntity toEntity(Course c) {
    return new CourseJpaEntity(c.id(), c.code(), c.name(), c.capacity(), c.availableSeats());
  }
}
