package com.sa.excercise1.students.application.exception;

import com.sa.excercise1.shared.errors.NotFoundException;

public class StudentNotFoundException extends NotFoundException {
  public StudentNotFoundException(Long id) {
    super("No existe el estudiante con identificador " + id);
  }
}
