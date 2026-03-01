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
        Optional<Student> byEmail = studentDao.findByEmail(emailOrEnrollment);
        if (byEmail.isPresent()) {
            Student s = byEmail.get();
            if (PasswordUtil.verify(plainPassword, s.getPasswordHash())) {
                migrateFromLegacyHash(s, plainPassword);
                return Optional.of(s);
            }
        }

        Optional<Student> byEnroll = studentDao.findByEnrollmentNo(emailOrEnrollment);
        if (byEnroll.isPresent()) {
            Student s = byEnroll.get();
            if (PasswordUtil.verify(plainPassword, s.getPasswordHash())) {
                migrateFromLegacyHash(s, plainPassword);
                return Optional.of(s);
            }
        }

        return Optional.empty();
    }

    /**
     * If the stored hash is legacy SHA-256, re-hash with PBKDF2 and update the student.
     */
    private void migrateFromLegacyHash(Student student, String plainPassword) {
        if (PasswordUtil.isLegacyHash(student.getPasswordHash())) {
            student.setPasswordHash(PasswordUtil.hashPassword(plainPassword));
            studentDao.update(student);
        }
    }
}

