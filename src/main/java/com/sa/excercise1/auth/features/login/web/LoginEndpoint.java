package com.sa.excercise1.auth.features.login.web;

import com.sa.excercise1.auth.features.login.application.LoginCommand;
import com.sa.excercise1.auth.features.login.application.LoginResult;
import com.sa.excercise1.auth.features.login.application.LoginUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.net.URI;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LoginEndpoint {
  private final LoginUseCase useCase;

  public LoginEndpoint(LoginUseCase useCase) {
    this.useCase = useCase;
  }

  @PostMapping(value = "/api/auth/login", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
    LoginResult result = useCase.execute(new LoginCommand(request.username(), request.password()));
    return ResponseEntity.ok(
        new LoginResponse(result.accessToken(), "Bearer", result.expiresAt()));
  }

  private record LoginRequest(
      @NotBlank(message = "El usuario es obligatorio")
          @Size(max = 100, message = "El usuario admite como máximo 100 caracteres")
          String username,
      @NotBlank(message = "La contraseña es obligatoria")
          @Size(max = 200, message = "La contraseña admite como máximo 200 caracteres")
          String password) {}

  private record LoginResponse(String accessToken, String tokenType, java.time.Instant expiresAt) {}
}
