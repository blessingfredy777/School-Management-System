package com.school.service;

import com.school.model.Course;
import com.school.model.Student;
import com.school.repository.CourseRepository;
import com.school.repository.SchoolRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SchoolService {
    @Autowired
    private SchoolRepository repo;

    @Autowired
    private CourseRepository courseRepo;

    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder encoder;

    public void saveUser(Student student) {
        student.setId(0);
        student.storeHash(encoder.encode(student.getPassword()));
        repo.save(student);
    }

    public void addCourse(Course course) {
        courseRepo.save(course);
    }

    public List<Course> findAll() {
        return (List<Course>) courseRepo.findAll();
    }

    public List<Student> findAllStudents() {
        return (List<Student>) repo.findAll();
    }

    public Optional<Student> getStudentById(int id) {
        return repo.findById(id);
    }

    public void updateStudent(Student student) {
        repo.save(student);
    }

    public void deleteStudent(int id) {
        repo.deleteById(id);
    }

    public Optional<Student> findByEmail(String email) {
        return repo.findByEmailIgnoreCase(email);
    }
}
