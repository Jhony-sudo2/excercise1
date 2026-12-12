package com.sa.excercise1.students.application.exception;

import com.sa.excercise1.shared.errors.ConflictException;

public class StudentCardAlreadyExistsException extends ConflictException {
  public StudentCardAlreadyExistsException(String card) {
    super("Ya existe un estudiante con el carné " + card);
  }
}
