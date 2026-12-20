package com.sa.excercise1.enrollments.features.getstudentcourses.web;

import com.sa.excercise1.enrollments.features.getstudentcourses.application.GetStudentCoursesQuery;
import com.sa.excercise1.enrollments.features.getstudentcourses.application.GetStudentCoursesResult;
import com.sa.excercise1.enrollments.features.getstudentcourses.application.GetStudentCoursesUseCase;
import jakarta.validation.constraints.Positive;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@SecurityRequirement(name = "bearerAuth")
public class GetStudentCoursesEndpoint {
  private final GetStudentCoursesUseCase useCase;

  public GetStudentCoursesEndpoint(GetStudentCoursesUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/api/students/{studentId}/courses")
  @Operation(description = "Requiere el permiso enrollments:read.")
  public List<GetStudentCoursesResponse> get(
      @PathVariable @Positive(message = "El identificador del estudiante debe ser positivo")
          Long studentId) {
    return WebMapper.toResponse(useCase.handle(new GetStudentCoursesQuery(studentId)));
  }

  private record GetStudentCoursesResponse(
      Long id, String code, String name, int capacity, int availableSeats) {}

  private static final class WebMapper {
    private WebMapper() {}

    static List<GetStudentCoursesResponse> toResponse(GetStudentCoursesResult r) {
      return r.courses().stream()
          .map(
              c ->
                  new GetStudentCoursesResponse(
                      c.id(), c.code(), c.name(), c.capacity(), c.availableSeats()))
          .toList();
    }
  }
}
