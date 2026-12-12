package com.sa.excercise1.courses.infrastructure.persistence;

import jakarta.persistence.*;

@Entity
@Table(name = "courses")
public class CourseJpaEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 30)
  private String code;

  @Column(nullable = false, length = 120)
  private String name;

  @Column(nullable = false)
  private int capacity;

  protected CourseJpaEntity() {}

  public CourseJpaEntity(Long id, String code, String name, int capacity) {
    this.id = id;
    this.code = code;
    this.name = name;
    this.capacity = capacity;
  }

  public Long getId() {
    return id;
  }

  public String getCode() {
    return code;
  }

  public String getName() {
    return name;
  }

  public int getCapacity() {
    return capacity;
  }
}
