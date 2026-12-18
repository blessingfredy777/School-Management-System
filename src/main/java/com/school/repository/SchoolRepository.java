package com.school.repository;

import com.school.model.Student;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SchoolRepository extends CrudRepository<Student, Integer> {

    Optional<Student> findByEmailIgnoreCase(String email);

    java.util.List<Student> findByPasswordHashedFalse();

}
