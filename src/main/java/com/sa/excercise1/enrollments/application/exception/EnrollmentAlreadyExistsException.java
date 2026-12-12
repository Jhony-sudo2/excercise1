package com.sa.excercise1.enrollments.application.exception;

import com.sa.excercise1.shared.errors.ConflictException;

public class EnrollmentAlreadyExistsException extends ConflictException {
  public EnrollmentAlreadyExistsException(Long studentId, Long courseId) {
    super("El estudiante ya está asignado a este curso");
  }
}
