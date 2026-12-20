package com.sa.excercise1;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class AcademicApiIntegrationTests extends SecurityTestProperties {
  @Autowired private MockMvc http;

  @Test
  void createsStudentAndCourseAssignsWithinCapacityAndRejectsDuplicatesAndFullCourse()
      throws Exception {
    String suffix = UUID.randomUUID().toString().substring(0, 8);
    String student =
        http.perform(
                post("/api/students")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        "{\"studentCard\":\""
                            + suffix
                            + "\",\"name\":\"Ana López\",\"email\":\"ana"
                            + suffix
                            + "@example.com\"}"))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
    long studentId = idFrom(student);
    http.perform(
            post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"studentCard\":\""
                        + suffix
                        + "\",\"name\":\"Ana\",\"email\":\"ana@example.com\"}"))
        .andExpect(status().isConflict());

    String course =
        http.perform(
                post("/api/courses")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        "{\"code\":\"C"
                            + suffix
                            + "\",\"name\":\"Programación I\",\"capacity\":1}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.availableSeats").value(1))
            .andReturn()
            .getResponse()
            .getContentAsString();
    long courseId = idFrom(course);
    String assignment = "{\"courseId\":" + courseId + "}";
    http.perform(
            post("/api/students/" + studentId + "/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(assignment))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.assignedAt").exists())
        .andExpect(jsonPath("$.availableSeats").value(0));
    http.perform(
            post("/api/students/" + studentId + "/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(assignment))
        .andExpect(status().isConflict());

    String another =
        http.perform(
                post("/api/students")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        "{\"studentCard\":\"X"
                            + suffix
                            + "\",\"name\":\"Luis\",\"email\":\"luis"
                            + suffix
                            + "@example.com\"}"))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
    http.perform(
            post("/api/students/" + idFrom(another) + "/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(assignment))
        .andExpect(status().isUnprocessableEntity());
    http.perform(get("/api/students/" + studentId + "/courses"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(courseId))
        .andExpect(jsonPath("$[0].availableSeats").value(0));
    OffsetDateTime from = OffsetDateTime.now(ZoneOffset.UTC).minusDays(1);
    OffsetDateTime to = OffsetDateTime.now(ZoneOffset.UTC).plusDays(1);
    http.perform(
            get("/api/courses/C" + suffix + "/students")
                .param("from", from.toString())
                .param("to", to.toString()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].studentCard").value(suffix))
        .andExpect(jsonPath("$[0].assignedAt").exists())
        .andExpect(jsonPath("$.length()").value(1));
    http.perform(
            get("/api/courses/C" + suffix + "/students")
                .param("from", to.toString())
                .param("to", to.plusDays(1).toString()))
        .andExpect(status().isOk())
        .andExpect(content().json("[]"));
  }

  @Test
  void rejectsInvalidInputAndReturnsProblemDetails() throws Exception {
    http.perform(
            post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"studentCard\":\"\",\"name\":\"\",\"email\":\"bad\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.type").exists())
        .andExpect(jsonPath("$.title").exists())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.detail").exists())
        .andExpect(jsonPath("$.instance").exists())
        .andExpect(jsonPath("$.errors").exists());
  }

  @Test
  void handlesMissingResourcesEmptyCourseListAndCourseValidation() throws Exception {
    String suffix = UUID.randomUUID().toString().substring(0, 8);
    String student =
        http.perform(
                post("/api/students")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        "{\"studentCard\":\"E"
                            + suffix
                            + "\",\"name\":\"María\",\"email\":\"m"
                            + suffix
                            + "@example.com\"}"))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
    long studentId = idFrom(student);
    http.perform(get("/api/students/" + studentId + "/courses"))
        .andExpect(status().isOk())
        .andExpect(content().json("[]"));
    http.perform(get("/api/students/99999999/courses")).andExpect(status().isNotFound());
    http.perform(get("/api/students/0/courses")).andExpect(status().isBadRequest());
    http.perform(
            post("/api/students/99999999/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"courseId\":99999999}"))
        .andExpect(status().isNotFound());
    http.perform(
            post("/api/students/0/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"courseId\":99999999}"))
        .andExpect(status().isBadRequest());
    http.perform(
            post("/api/students/" + studentId + "/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"courseId\":99999999}"))
        .andExpect(status().isNotFound());

    String courseJson = "{\"code\":\"D" + suffix + "\",\"name\":\"Diseño\",\"capacity\":3}";
    http.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON).content(courseJson))
        .andExpect(status().isCreated());
    http.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON).content(courseJson))
        .andExpect(status().isConflict());
    http.perform(
            post("/api/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"Z" + suffix + "\",\"name\":\"Cero\",\"capacity\":0}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void rejectsReversedDateRangeAndUnknownCourseCode() throws Exception {
    http.perform(
            get("/api/courses/UNKNOWN/students")
                .param("from", "2026-12-15T00:00:00Z")
                .param("to", "2026-12-16T00:00:00Z"))
        .andExpect(status().isNotFound());
    http.perform(
            get("/api/courses/UNKNOWN/students")
                .param("from", "2026-12-16T00:00:00Z")
                .param("to", "2026-12-15T00:00:00Z"))
        .andExpect(status().isBadRequest());
  }

  private long idFrom(String json) {
    return Long.parseLong(json.replaceAll(".*\\\"id\\\":([0-9]+).*", "$1"));
  }
}
