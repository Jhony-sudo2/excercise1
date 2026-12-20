package com.sa.excercise1.auth.features.login.application.exception;

public class InvalidCredentialsException extends RuntimeException {
  public InvalidCredentialsException() {
    super("Usuario o contraseña inválidos");
  }
}
