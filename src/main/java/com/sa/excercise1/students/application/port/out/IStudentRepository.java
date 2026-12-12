package com.sa.excercise1.students.application.port.out;

import com.sa.excercise1.students.domain.Student;
import java.util.Optional;

public interface IStudentRepository {
  boolean existsByStudentCard(String studentCard);

  Student save(Student student);

  Optional<Student> findById(Long id);
}
