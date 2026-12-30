package com.sa.excercise1;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@ExtendWith(OutputCaptureExtension.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("json")
class ObservabilityIntegrationTests extends SecurityTestProperties {
  @Autowired private MockMvc http;
  @Autowired private JsonMapper jsonMapper;

  @Test
  void healthIsPublicAndOnlyRevealsStatus() throws Exception {
    http.perform(get("/actuator/health"))
        .andExpect(status().isOk())
        .andExpect(content().string("{\"status\":\"UP\"}"));
  }

  @Test
  void otherActuatorEndpointsAreDeniedEvenToAdministrators() throws Exception {
    String login =
        http.perform(
                post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(credentials(TEST_ADMIN_PASSWORD)))
            .andReturn()
            .getResponse()
            .getContentAsString();
    String token = jsonMapper.readTree(login).get("accessToken").asString();

    for (String path :
        new String[] {"/actuator", "/actuator/env", "/actuator/info", "/actuator/health/db"}) {
      http.perform(get(path)).andExpect(status().isUnauthorized());
      http.perform(get(path).header("Authorization", "Bearer " + token))
          .andExpect(status().isForbidden());
    }
    http.perform(get("/api/no-existe").header("Authorization", "Bearer " + token))
        .andExpect(status().isNotFound());
  }

  @Test
  void logsJsonWithCorrelationIdAndWithoutSensitiveData(CapturedOutput output) throws Exception {
    String response =
        http.perform(
                post("/api/auth/login?hint=query-secret")
                    .header("X-Correlation-Id", "test-login-1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(credentials(TEST_ADMIN_PASSWORD)))
            .andExpect(status().isOk())
            .andExpect(header().string("X-Correlation-Id", "test-login-1"))
            .andReturn()
            .getResponse()
            .getContentAsString();

    String line =
        output.getOut().lines().filter(l -> l.contains("test-login-1")).findFirst().orElseThrow();
    JsonNode event = jsonMapper.readTree(line);
    assertThat(event.get("correlationId").asString()).isEqualTo("test-login-1");
    assertThat(event.get("path").asString()).isEqualTo("/api/auth/login");
    assertThat(event.get("status").asInt()).isEqualTo(200);
    assertThat(output.getAll())
        .doesNotContain(TEST_ADMIN_PASSWORD)
        .doesNotContain(TEST_ADMIN_USERNAME)
        .doesNotContain("query-secret")
        .doesNotContain(jsonMapper.readTree(response).get("accessToken").asString());
  }

  @Test
  void replacesInvalidCorrelationId() throws Exception {
    String generated =
        http.perform(get("/actuator/health").header("X-Correlation-Id", "no válido {}"))
            .andReturn()
            .getResponse()
            .getHeader("X-Correlation-Id");
    assertThat(generated).matches("[0-9a-f-]{36}");
  }

  private String credentials(String password) {
    return "{\"username\":\"" + TEST_ADMIN_USERNAME + "\",\"password\":\"" + password + "\"}";
  }
}
