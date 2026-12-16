package com.sa.excercise1.students.application.api;

import com.sa.excercise1.students.domain.Student;
import java.util.Collection;
import java.util.List;

public interface IStudentLookup {
  boolean existsById(Long studentId);

  List<Student> findByIds(Collection<Long> studentIds);
}
