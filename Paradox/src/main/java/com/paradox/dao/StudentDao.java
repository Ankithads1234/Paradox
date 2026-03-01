package com.paradox.dao;

import com.paradox.model.Student;

import java.util.List;
import java.util.Optional;

public interface StudentDao {

    Student save(Student student);

    Optional<Student> findById(Long id);

    Optional<Student> findByEmail(String email);

    Optional<Student> findByEnrollmentNo(String enrollmentNo);

    List<Student> findAll();

    boolean update(Student student);

    boolean deleteById(Long id);
}

