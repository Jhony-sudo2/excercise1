package com.sa.excercise1.courses.application.exception;

import com.sa.excercise1.shared.errors.NotFoundException;

public class CourseNotFoundException extends NotFoundException {
  public CourseNotFoundException(Long id) {
    super("No existe el curso con identificador " + id);
  }
}
