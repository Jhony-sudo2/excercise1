package com.sa.excercise1.enrollments.features.getstudentcourses.application;

import java.util.List;

public record GetStudentCoursesResult(List<CourseItem> courses) {
  public record CourseItem(Long id, String code, String name, int capacity, int availableSeats) {}
}
