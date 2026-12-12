package com.sa.excercise1.courses.application.exception;

import com.sa.excercise1.shared.errors.ConflictException;

public class CourseCodeAlreadyExistsException extends ConflictException {
  public CourseCodeAlreadyExistsException(String code) {
    super("Ya existe un curso con el código " + code);
  }
}
