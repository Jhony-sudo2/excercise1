package com.sa.excercise1.enrollments.domain;

import java.time.OffsetDateTime;

public record Enrollment(Long id, Long studentId, Long courseId, OffsetDateTime assignedAt) {}
