package com.sa.excercise1.shared.errors;

import com.sa.excercise1.auth.features.login.application.exception.InvalidCredentialsException;
import com.sa.excercise1.enrollments.application.exception.CourseFullException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.net.URI;
import java.util.Map;
import java.util.TreeMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {
  private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(InvalidCredentialsException.class)
  ProblemDetail invalidCredentials(InvalidCredentialsException ex, HttpServletRequest req) {
    return problem(HttpStatus.UNAUTHORIZED, "No autenticado", ex.getMessage(), req);
  }

  @ExceptionHandler(NotFoundException.class)
  ProblemDetail notFound(NotFoundException ex, HttpServletRequest req) {
    return problem(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage(), req);
  }

  @ExceptionHandler(ConflictException.class)
  ProblemDetail conflict(ConflictException ex, HttpServletRequest req) {
    return problem(HttpStatus.CONFLICT, "Conflicto", ex.getMessage(), req);
  }

  @ExceptionHandler(InvalidInputException.class)
  ProblemDetail invalidInput(InvalidInputException ex, HttpServletRequest req) {
    return problem(HttpStatus.BAD_REQUEST, "Solicitud inválida", ex.getMessage(), req);
  }

  @ExceptionHandler(CourseFullException.class)
  ProblemDetail full(CourseFullException ex, HttpServletRequest req) {
    return problem(HttpStatus.UNPROCESSABLE_ENTITY, "Curso sin cupos", ex.getMessage(), req);
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  ProblemDetail integrity(DataIntegrityViolationException ex, HttpServletRequest req) {
    return problem(
        HttpStatus.CONFLICT,
        "Conflicto de integridad",
        "El registro entra en conflicto con datos existentes",
        req);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ProblemDetail invalid(MethodArgumentNotValidException ex, HttpServletRequest req) {
    ProblemDetail p =
        problem(
            HttpStatus.BAD_REQUEST, "Solicitud inválida", "Uno o más campos no son válidos", req);
    Map<String, String> errors = new TreeMap<>();
    ex.getBindingResult()
        .getFieldErrors()
        .forEach(e -> errors.putIfAbsent(e.getField(), e.getDefaultMessage()));
    p.setProperty("errors", errors);
    return p;
  }

  @ExceptionHandler(HandlerMethodValidationException.class)
  ProblemDetail pathInvalid(HandlerMethodValidationException ex, HttpServletRequest req) {
    return problem(
        HttpStatus.BAD_REQUEST,
        "Solicitud inválida",
        "Los parámetros de la ruta no son válidos",
        req);
  }

  @ExceptionHandler(ConstraintViolationException.class)
  ProblemDetail constraintInvalid(ConstraintViolationException ex, HttpServletRequest req) {
    return problem(
        HttpStatus.BAD_REQUEST,
        "Solicitud inválida",
        "Los parámetros de entrada no son válidos",
        req);
  }

  @ExceptionHandler({
    HttpMessageNotReadableException.class,
    MethodArgumentTypeMismatchException.class
  })
  ProblemDetail malformedInput(Exception ex, HttpServletRequest req) {
    return problem(
        HttpStatus.BAD_REQUEST,
        "Solicitud inválida",
        "El cuerpo o los parámetros tienen un formato inválido",
        req);
  }

  @ExceptionHandler(Exception.class)
  ProblemDetail unexpected(Exception ex, HttpServletRequest req) {
    // Errores HTTP propios de Spring (ruta inexistente, método no permitido...): no son fallos internos
    if (ex instanceof ErrorResponse error && error.getStatusCode().is4xxClientError()) {
      HttpStatus status = HttpStatus.valueOf(error.getStatusCode().value());
      return problem(status, "Solicitud no atendida", status.getReasonPhrase(), req);
    }
    LOG.error("Error no controlado", ex);
    return problem(
        HttpStatus.INTERNAL_SERVER_ERROR, "Error interno", "Ocurrió un error inesperado", req);
  }

  private ProblemDetail problem(
      HttpStatus status, String title, String detail, HttpServletRequest req) {
    ProblemDetail p = ProblemDetail.forStatusAndDetail(status, detail);
    p.setTitle(title);
    p.setType(URI.create("https://excercise1.local/problems/" + status.value()));
    p.setInstance(URI.create(req.getRequestURI()));
    return p;
  }
}
