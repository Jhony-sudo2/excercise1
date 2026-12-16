package com.sa.excercise1.courses.application.api;

import com.sa.excercise1.courses.domain.Course;
import java.util.Collection;
import java.util.List;

public interface ICourseCatalog {
  Course getForUpdate(Long courseId);

  Course getByCode(String code);

  boolean decrementAvailableSeat(Long courseId);

  List<Course> findByIds(Collection<Long> ids);
}
