package com.sa.excercise1.courses.features.create.application;

import com.sa.excercise1.courses.application.exception.CourseCodeAlreadyExistsException;
import com.sa.excercise1.courses.application.port.out.ICourseRepository;
import com.sa.excercise1.courses.domain.Course;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateCourseUseCase {
  private final ICourseRepository courses;

  public CreateCourseUseCase(ICourseRepository courses) {
    this.courses = courses;
  }

  @Transactional
  public CreateCourseResult handle(CreateCourseCommand command) {
    if (courses.existsByCode(command.code()))
      throw new CourseCodeAlreadyExistsException(command.code());
    Course saved =
        courses.save(
            new Course(
                null, command.code(), command.name(), command.capacity(), command.capacity()));
    return new CreateCourseResult(
        saved.id(), saved.code(), saved.name(), saved.capacity(), saved.availableSeats());
  }
}
