package com.sa.excercise1.students.features.create.web;

import com.sa.excercise1.students.features.create.application.CreateStudentCommand;
import com.sa.excercise1.students.features.create.application.CreateStudentResult;
import com.sa.excercise1.students.features.create.application.CreateStudentUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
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
public class CreateStudentEndpoint {
  private final CreateStudentUseCase useCase;

  public CreateStudentEndpoint(CreateStudentUseCase useCase) {
    this.useCase = useCase;
  }

  @PostMapping("/api/students")
  @Operation(description = "Requiere el rol ADMIN.")
  public ResponseEntity<CreateStudentResponse> create(
      @Valid @RequestBody CreateStudentRequest request) {
    CreateStudentResult result = useCase.handle(WebMapper.toCommand(request));
    return ResponseEntity.created(URI.create("/api/students/" + result.id()))
        .body(WebMapper.toResponse(result));
  }

  private record CreateStudentRequest(
      @NotBlank(message = "El carné es obligatorio")
          @Size(max = 30, message = "El carné admite como máximo 30 caracteres")
          String studentCard,
      @NotBlank(message = "El nombre es obligatorio")
          @Size(max = 120, message = "El nombre admite como máximo 120 caracteres")
          String name,
      @NotBlank(message = "El correo es obligatorio")
          @Email(message = "El correo no tiene un formato válido")
          @Size(max = 254, message = "El correo admite como máximo 254 caracteres")
          String email) {}

  private record CreateStudentResponse(Long id, String studentCard, String name, String email) {}

  private static final class WebMapper {
    private WebMapper() {}

    static CreateStudentCommand toCommand(CreateStudentRequest r) {
      return new CreateStudentCommand(r.studentCard(), r.name(), r.email());
    }

    static CreateStudentResponse toResponse(CreateStudentResult r) {
      return new CreateStudentResponse(r.id(), r.studentCard(), r.name(), r.email());
    }
  }
}
