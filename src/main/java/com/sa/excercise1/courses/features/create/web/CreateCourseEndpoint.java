package com.sa.excercise1.courses.features.create.web;

import com.sa.excercise1.courses.features.create.application.CreateCourseCommand;
import com.sa.excercise1.courses.features.create.application.CreateCourseResult;
import com.sa.excercise1.courses.features.create.application.CreateCourseUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SecurityRequirement(name = "bearerAuth")
public class CreateCourseEndpoint {
  private final CreateCourseUseCase useCase;

  public CreateCourseEndpoint(CreateCourseUseCase useCase) {
    this.useCase = useCase;
  }

  @PostMapping("/api/courses")
  @Operation(description = "Requiere el permiso courses:write.")
  public ResponseEntity<CreateCourseResponse> create(
      @Valid @RequestBody CreateCourseRequest request) {
    CreateCourseResult result = useCase.handle(WebMapper.toCommand(request));
    return ResponseEntity.created(URI.create("/api/courses/" + result.id()))
        .body(WebMapper.toResponse(result));
  }

  private record CreateCourseRequest(
      @NotBlank(message = "El código es obligatorio")
          @Size(max = 30, message = "El código admite como máximo 30 caracteres")
          String code,
      @NotBlank(message = "El nombre es obligatorio")
          @Size(max = 120, message = "El nombre admite como máximo 120 caracteres")
          String name,
      @Positive(message = "El cupo debe ser mayor que cero") int capacity) {}

  private record CreateCourseResponse(
      Long id, String code, String name, int capacity, int availableSeats) {}

  private static final class WebMapper {
    private WebMapper() {}

    static CreateCourseCommand toCommand(CreateCourseRequest r) {
      return new CreateCourseCommand(r.code(), r.name(), r.capacity());
    }

    static CreateCourseResponse toResponse(CreateCourseResult r) {
      return new CreateCourseResponse(r.id(), r.code(), r.name(), r.capacity(), r.availableSeats());
    }
  }
}
