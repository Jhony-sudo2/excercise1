package com.sa.excercise1.courses.features.create.application;

public record CreateCourseResult(
    Long id, String code, String name, int capacity, int availableSeats) {}
