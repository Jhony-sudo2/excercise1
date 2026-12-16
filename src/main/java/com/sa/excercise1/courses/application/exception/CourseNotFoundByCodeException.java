package com.sa.excercise1.courses.application.exception;

import com.sa.excercise1.shared.errors.NotFoundException;

public class CourseNotFoundByCodeException extends NotFoundException {
  public CourseNotFoundByCodeException(String code) {
    super("No existe el curso con código " + code);
  }
}
