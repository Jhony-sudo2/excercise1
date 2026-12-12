package com.sa.excercise1.students.features.create.application;

import com.sa.excercise1.students.application.exception.StudentCardAlreadyExistsException;
import com.sa.excercise1.students.application.port.out.IStudentRepository;
import com.sa.excercise1.students.domain.Student;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateStudentUseCase {
  private final IStudentRepository students;

  public CreateStudentUseCase(IStudentRepository students) {
    this.students = students;
  }

  @Transactional
  public CreateStudentResult handle(CreateStudentCommand command) {
    if (students.existsByStudentCard(command.studentCard()))
      throw new StudentCardAlreadyExistsException(command.studentCard());
    Student saved =
        students.save(new Student(null, command.studentCard(), command.name(), command.email()));
    return new CreateStudentResult(saved.id(), saved.studentCard(), saved.name(), saved.email());
  }
}
