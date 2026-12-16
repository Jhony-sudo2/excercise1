package com.sa.excercise1.enrollments.features.getcoursestudents.application;

import java.time.OffsetDateTime;

public record GetCourseStudentsQuery(String courseCode, OffsetDateTime from, OffsetDateTime to) {}
