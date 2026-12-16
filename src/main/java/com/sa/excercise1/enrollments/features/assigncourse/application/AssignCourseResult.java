package com.sa.excercise1.enrollments.features.assigncourse.application;

import java.time.OffsetDateTime;

public record AssignCourseResult(
    Long id, Long studentId, Long courseId, OffsetDateTime assignedAt, int availableSeats) {}
