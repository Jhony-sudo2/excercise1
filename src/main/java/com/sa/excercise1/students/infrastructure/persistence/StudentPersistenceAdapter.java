package com.sa.excercise1.students.infrastructure.persistence;

import com.sa.excercise1.students.application.api.IStudentLookup;
import com.sa.excercise1.students.application.port.out.IStudentRepository;
import com.sa.excercise1.students.domain.Student;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class StudentPersistenceAdapter implements IStudentRepository, IStudentLookup {
  private final StudentJpaRepository repository;

  public StudentPersistenceAdapter(StudentJpaRepository repository) {
    this.repository = repository;
  }

  public boolean existsByStudentCard(String card) {
    return repository.existsByStudentCard(card);
  }

  public Student save(Student student) {
    return StudentPersistenceMapper.toDomain(
        repository.save(StudentPersistenceMapper.toEntity(student)));
  }

  public Optional<Student> findById(Long id) {
    return repository.findById(id).map(StudentPersistenceMapper::toDomain);
  }

  public boolean existsById(Long id) {
    return repository.existsById(id);
  }

  public List<Student> findByIds(Collection<Long> ids) {
    return repository.findAllById(ids).stream().map(StudentPersistenceMapper::toDomain).toList();
  }
}
