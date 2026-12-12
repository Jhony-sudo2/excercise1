package com.sa.excercise1.students.infrastructure.persistence;

import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class StudentJpaEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "student_card", nullable = false, unique = true, length = 30)
  private String studentCard;

  @Column(nullable = false, length = 120)
  private String name;

  @Column(nullable = false, length = 254)
  private String email;

  protected StudentJpaEntity() {}

  public StudentJpaEntity(Long id, String studentCard, String name, String email) {
    this.id = id;
    this.studentCard = studentCard;
    this.name = name;
    this.email = email;
  }

  public Long getId() {
    return id;
  }

  public String getStudentCard() {
    return studentCard;
  }

  public String getName() {
    return name;
  }

  public String getEmail() {
    return email;
  }
}
