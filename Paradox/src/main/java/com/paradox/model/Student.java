package com.paradox.model;

public class Student {

    private Long id;
    private String enrollmentNo;
    private String fullName;
    private String email;
    private String passwordHash;
    private String program;
    private Integer yearLevel;

    public Student() {
    }

    public Student(Long id, String enrollmentNo, String fullName, String email,
                   String passwordHash, String program, Integer yearLevel) {
        this.id = id;
        this.enrollmentNo = enrollmentNo;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.program = program;
        this.yearLevel = yearLevel;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEnrollmentNo() {
        return enrollmentNo;
    }

    public void setEnrollmentNo(String enrollmentNo) {
        this.enrollmentNo = enrollmentNo;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public Integer getYearLevel() {
        return yearLevel;
    }

    public void setYearLevel(Integer yearLevel) {
        this.yearLevel = yearLevel;
    }

    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", enrollmentNo='" + enrollmentNo + '\'' +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", program='" + program + '\'' +
                ", yearLevel=" + yearLevel +
                '}';
    }
}

