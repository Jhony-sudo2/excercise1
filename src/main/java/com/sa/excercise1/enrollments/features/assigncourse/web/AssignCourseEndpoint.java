package com.sa.excercise1.enrollments.features.assigncourse.web;

import com.sa.excercise1.enrollments.features.assigncourse.application.AssignCourseCommand;
import com.sa.excercise1.enrollments.features.assigncourse.application.AssignCourseResult;
import com.sa.excercise1.enrollments.features.assigncourse.application.AssignCourseUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SecurityRequirement(name = "bearerAuth")
public class AssignCourseEndpoint {
  private final AssignCourseUseCase useCase;

  public AssignCourseEndpoint(AssignCourseUseCase useCase) {
    this.useCase = useCase;
  }

  @PostMapping("/api/students/{studentId}/courses")
  @Operation(description = "Requiere el permiso enrollments:write.")
  public ResponseEntity<AssignCourseResponse> assign(
      @PathVariable @Positive(message = "El identificador del estudiante debe ser positivo")
          Long studentId,
      @Valid @RequestBody AssignCourseRequest request) {
    AssignCourseResult result = useCase.handle(WebMapper.toCommand(studentId, request));
    return ResponseEntity.status(201).body(WebMapper.toResponse(result));
  }

  private record AssignCourseRequest(
      @NotNull(message = "El identificador del curso es obligatorio")
          @Positive(message = "El identificador del curso debe ser positivo")
          Long courseId) {}

  private record AssignCourseResponse(
      Long id,
      Long studentId,
      Long courseId,
      java.time.OffsetDateTime assignedAt,
      int availableSeats) {}

  private static final class WebMapper {
    private WebMapper() {}

    static AssignCourseCommand toCommand(Long id, AssignCourseRequest r) {
      return new AssignCourseCommand(id, r.courseId());
    }

    static AssignCourseResponse toResponse(AssignCourseResult r) {
      return new AssignCourseResponse(
          r.id(), r.studentId(), r.courseId(), r.assignedAt(), r.availableSeats());
    }
  }
}
