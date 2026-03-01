package com.paradox.service;

import com.paradox.dao.StudentDao;
import com.paradox.model.Student;
import com.paradox.util.PasswordUtil;

import java.util.Optional;

public class StudentService {

    private final StudentDao studentDao;

    public StudentService(StudentDao studentDao) {
        this.studentDao = studentDao;
    }

    public Student registerStudent(String enrollmentNo,
                                   String fullName,
                                   String email,
                                   String plainPassword,
                                   String program,
                                   Integer yearLevel) {

        // Basic uniqueness checks
        if (studentDao.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email already registered.");
        }
        if (studentDao.findByEnrollmentNo(enrollmentNo).isPresent()) {
            throw new IllegalArgumentException("Enrollment number already registered.");
        }

        Student s = new Student();
        s.setEnrollmentNo(enrollmentNo);
        s.setFullName(fullName);
        s.setEmail(email);
        s.setPasswordHash(PasswordUtil.hashPassword(plainPassword));
        s.setProgram(program);
        s.setYearLevel(yearLevel);
        return studentDao.save(s);
    }

    public Optional<Student> authenticate(String emailOrEnrollment, String plainPassword) {
        String hash = PasswordUtil.hashPassword(plainPassword);

        Optional<Student> byEmail = studentDao.findByEmail(emailOrEnrollment);
        if (byEmail.isPresent() && hash.equals(byEmail.get().getPasswordHash())) {
            return byEmail;
        }

        Optional<Student> byEnroll = studentDao.findByEnrollmentNo(emailOrEnrollment);
        if (byEnroll.isPresent() && hash.equals(byEnroll.get().getPasswordHash())) {
            return byEnroll;
        }

        return Optional.empty();
    }
}

