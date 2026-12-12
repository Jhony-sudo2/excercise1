package com.sa.excercise1.courses.application.port.out;

import com.sa.excercise1.courses.domain.Course;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ICourseRepository {
  boolean existsByCode(String code);

  Course save(Course course);

  Optional<Course> findByIdForUpdate(Long id);

  List<Course> findAllByIds(Collection<Long> ids);
}
