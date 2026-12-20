package com.sa.excercise1.enrollments.features.getcoursestudents.web;

import com.sa.excercise1.enrollments.features.getcoursestudents.application.GetCourseStudentsQuery;
import com.sa.excercise1.enrollments.features.getcoursestudents.application.GetCourseStudentsResult;
import com.sa.excercise1.enrollments.features.getcoursestudents.application.GetCourseStudentsUseCase;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@SecurityRequirement(name = "bearerAuth")
public class GetCourseStudentsEndpoint {
  private final GetCourseStudentsUseCase useCase;

  public GetCourseStudentsEndpoint(GetCourseStudentsUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/api/courses/{code}/students")
  @Operation(description = "Requiere el permiso courses:read.")
  public List<GetCourseStudentsResponse> list(
      @PathVariable
          @NotBlank(message = "El código del curso es obligatorio")
          @Size(max = 30, message = "El código admite como máximo 30 caracteres")
          String code,
      @RequestParam
          @NotNull(message = "La fecha inicial es obligatoria")
          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
          OffsetDateTime from,
      @RequestParam
          @NotNull(message = "La fecha final es obligatoria")
          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
          OffsetDateTime to) {
    GetCourseStudentsQuery query = WebMapper.toQuery(code, from, to);
    return WebMapper.toResponse(useCase.handle(query));
  }

  private record GetCourseStudentsResponse(
      Long id, String studentCard, String name, String email, OffsetDateTime assignedAt) {}

  private static final class WebMapper {
    private WebMapper() {}

    static GetCourseStudentsQuery toQuery(String code, OffsetDateTime from, OffsetDateTime to) {
      return new GetCourseStudentsQuery(code, from, to);
    }

    static List<GetCourseStudentsResponse> toResponse(GetCourseStudentsResult result) {
      return result.students().stream()
          .map(
              student ->
                  new GetCourseStudentsResponse(
                      student.id(),
                      student.studentCard(),
                      student.name(),
                      student.email(),
                      student.assignedAt()))
          .toList();
    }
  }
}
