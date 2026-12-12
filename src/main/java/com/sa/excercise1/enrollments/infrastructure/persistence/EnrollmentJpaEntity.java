package com.sa.excercise1.enrollments.infrastructure.persistence;

import jakarta.persistence.*;

@Entity
@Table(name = "enrollments")
public class EnrollmentJpaEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "student_id", nullable = false)
  private Long studentId;

  @Column(name = "course_id", nullable = false)
  private Long courseId;

  protected EnrollmentJpaEntity() {}

  public EnrollmentJpaEntity(Long id, Long studentId, Long courseId) {
    this.id = id;
    this.studentId = studentId;
    this.courseId = courseId;
  }

  public Long getId() {
    return id;
  }

  public Long getStudentId() {
    return studentId;
  }

  public Long getCourseId() {
    return courseId;
  }
}
