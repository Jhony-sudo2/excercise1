package com.sa.excercise1;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTests extends SecurityTestProperties {
  @Autowired private MockMvc http;
  @Autowired private JsonMapper jsonMapper;
  @Autowired private JwtEncoder jwtEncoder;

  @Test
  void returns200ForValidBearerAnd401And403InProblemDetailsFormat() throws Exception {
    String administratorToken = login(TEST_ADMIN_USERNAME, TEST_ADMIN_PASSWORD);
    String suffix = UUID.randomUUID().toString().substring(0, 8);
    MvcResult createdStudent =
        http.perform(
                post("/api/students")
                    .header("Authorization", bearer(administratorToken))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        "{\"studentCard\":\"SEC"
                            + suffix
                            + "\",\"name\":\"Security test\",\"email\":\"sec"
                            + suffix
                            + "@example.com\"}"))
            .andExpect(status().isCreated())
            .andReturn();
    Long studentId =
        jsonMapper.readValue(createdStudent.getResponse().getContentAsString(),
            StudentCreatedResponse.class).id();

    http.perform(
            get("/api/students/" + studentId + "/courses")
                .header("Authorization", bearer(administratorToken)))
        .andExpect(status().isOk());

    http.perform(get("/api/students/" + studentId + "/courses"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.type").value("https://excercise1.local/problems/401"))
        .andExpect(jsonPath("$.title").value("No autenticado"))
        .andExpect(jsonPath("$.status").value(401))
        .andExpect(jsonPath("$.detail").exists())
        .andExpect(jsonPath("$.instance").value("/api/students/" + studentId + "/courses"));

    String studentToken = login(TEST_STUDENT_USERNAME, TEST_STUDENT_PASSWORD);
    http.perform(
            post("/api/students")
                .header("Authorization", bearer(studentToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"studentCard\":\"DENIED-"
                        + suffix
                        + "\",\"name\":\"Denied\",\"email\":\"denied"
                        + suffix
                        + "@example.com\"}"))
        .andExpect(status().isForbidden());
    http.perform(
            post("/api/courses")
                .header("Authorization", bearer(studentToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"DENIED-" + suffix + "\",\"name\":\"Denied\",\"capacity\":1}"))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.type").value("https://excercise1.local/problems/403"))
        .andExpect(jsonPath("$.title").value("Acceso denegado"))
        .andExpect(jsonPath("$.status").value(403))
        .andExpect(jsonPath("$.detail").exists())
        .andExpect(jsonPath("$.instance").value("/api/courses"));
  }

  @Test
  void loginRejectsIncorrectPasswordWithProblemDetails() throws Exception {
    http.perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"username\":\""
                        + TEST_ADMIN_USERNAME
                        + "\",\"password\":\"wrong\"}"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.type").exists())
        .andExpect(jsonPath("$.title").value("No autenticado"))
        .andExpect(jsonPath("$.status").value(401))
        .andExpect(jsonPath("$.instance").value("/api/auth/login"));
  }

  @Test
  void rejectsTokensWithIncorrectIssuerOrExpiredClaims() throws Exception {
    String wrongIssuer = token("another-api", Instant.now().plusSeconds(60));
    String expired = token("excercise1-test", Instant.now().minusSeconds(60));

    expectUnauthorized(wrongIssuer);
    expectUnauthorized(expired);
  }

  @Test
  void rejectsTokensWithInvalidSignature() throws Exception {
    String validToken = login(TEST_ADMIN_USERNAME, TEST_ADMIN_PASSWORD);
    String[] parts = validToken.split("\\.");
    String alteredPayload = (parts[1].startsWith("A") ? "B" : "A") + parts[1].substring(1);
    String tamperedToken = parts[0] + "." + alteredPayload + "." + parts[2];

    expectUnauthorized(tamperedToken);
  }

  @Test
  void publishesBearerSecurityForProtectedEndpointsAndKeepsLoginPublic() throws Exception {
    http.perform(get("/v3/api-docs"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
        .andExpect(jsonPath("$.paths['/api/courses'].post.security[0].bearerAuth").isArray());
  }

  private String login(String username, String password) throws Exception {
    MvcResult result =
        http.perform(
                post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        "{\"username\":\""
                            + username
                            + "\",\"password\":\""
                            + password
                            + "\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.tokenType").value("Bearer"))
            .andExpect(jsonPath("$.accessToken").isNotEmpty())
            .andExpect(jsonPath("$.expiresAt").isNotEmpty())
            .andReturn();
    return jsonMapper.readValue(result.getResponse().getContentAsString(), LoginResponse.class)
        .accessToken();
  }

  private String token(String issuer, Instant expiresAt) {
    Instant issuedAt = Instant.now().minusSeconds(120);
    JwtClaimsSet claims =
        JwtClaimsSet.builder()
            .issuer(issuer)
            .subject(TEST_ADMIN_USERNAME)
            .issuedAt(issuedAt)
            .expiresAt(expiresAt)
            .claim("authorities", List.of("ROLE_ADMIN", "courses:write"))
            .build();
    return jwtEncoder
        .encode(
            JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims))
        .getTokenValue();
  }

  private void expectUnauthorized(String token) throws Exception {
    ResultActions result =
        http.perform(
            get("/api/students/1/courses").header("Authorization", bearer(token)));
    result
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.title").value("No autenticado"))
        .andExpect(jsonPath("$.status").value(401));
  }

  private String bearer(String token) {
    return "Bearer " + token;
  }

  private record LoginResponse(String accessToken, String tokenType, Instant expiresAt) {}

  private record StudentCreatedResponse(Long id, String studentCard, String name, String email) {}
}
