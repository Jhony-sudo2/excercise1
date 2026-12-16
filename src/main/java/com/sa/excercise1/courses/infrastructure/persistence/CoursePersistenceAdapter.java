package com.sa.excercise1.courses.infrastructure.persistence;

import com.sa.excercise1.courses.application.api.ICourseCatalog;
import com.sa.excercise1.courses.application.exception.CourseNotFoundByCodeException;
import com.sa.excercise1.courses.application.exception.CourseNotFoundException;
import com.sa.excercise1.courses.application.port.out.ICourseRepository;
import com.sa.excercise1.courses.domain.Course;
import java.util.Collection;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class CoursePersistenceAdapter implements ICourseRepository, ICourseCatalog {
  private final CourseJpaRepository repository;

  public CoursePersistenceAdapter(CourseJpaRepository repository) {
    this.repository = repository;
  }

  public boolean existsByCode(String code) {
    return repository.existsByCode(code);
  }

  public Course save(Course course) {
    return CoursePersistenceMapper.toDomain(
        repository.save(CoursePersistenceMapper.toEntity(course)));
  }

  public java.util.Optional<Course> findByIdForUpdate(Long id) {
    return repository.findByIdForUpdate(id).map(CoursePersistenceMapper::toDomain);
  }

  public List<Course> findAllByIds(Collection<Long> ids) {
    return repository.findAllByIdIn(ids).stream().map(CoursePersistenceMapper::toDomain).toList();
  }

  public Course getForUpdate(Long id) {
    return findByIdForUpdate(id).orElseThrow(() -> new CourseNotFoundException(id));
  }

  public Course getByCode(String code) {
    return repository
        .findByCode(code)
        .map(CoursePersistenceMapper::toDomain)
        .orElseThrow(() -> new CourseNotFoundByCodeException(code));
  }

  public boolean decrementAvailableSeat(Long courseId) {
    return repository.decrementAvailableSeats(courseId) == 1;
  }

  public List<Course> findByIds(Collection<Long> ids) {
    return ids.isEmpty() ? List.of() : findAllByIds(ids);
  }
}
