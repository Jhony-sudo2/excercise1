package com.sa.excercise1.enrollments.application.exception;

import com.sa.excercise1.shared.errors.InvalidInputException;

public class InvalidDateRangeException extends InvalidInputException {
  public InvalidDateRangeException() {
    super("La fecha inicial debe ser anterior o igual a la fecha final");
  }
}
