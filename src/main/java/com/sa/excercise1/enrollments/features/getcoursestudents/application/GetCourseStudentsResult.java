package com.sa.excercise1.enrollments.features.getcoursestudents.application;

import java.time.OffsetDateTime;
import java.util.List;

public record GetCourseStudentsResult(List<StudentAssignment> students) {
  public record StudentAssignment(
      Long id, String studentCard, String name, String email, OffsetDateTime assignedAt) {}
}
