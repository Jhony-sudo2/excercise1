package com.sa.excercise1;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AcademicApiIntegrationTests {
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
            .andReturn()
            .getResponse()
            .getContentAsString();
    long courseId = idFrom(course);
    String assignment = "{\"courseId\":" + courseId + "}";
    http.perform(
            post("/api/students/" + studentId + "/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(assignment))
        .andExpect(status().isCreated());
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
        .andExpect(jsonPath("$[0].id").value(courseId));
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

  private long idFrom(String json) {
    return Long.parseLong(json.replaceAll(".*\\\"id\\\":([0-9]+).*", "$1"));
  }
}
