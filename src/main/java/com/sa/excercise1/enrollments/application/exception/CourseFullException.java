package com.sa.excercise1.enrollments.application.exception;

public class CourseFullException extends RuntimeException {
  public CourseFullException(Long courseId) {
    super("El curso no tiene cupos disponibles");
  }
}
