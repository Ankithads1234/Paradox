package com.paradox.model;

public class AcademicRecord {

    private Long id;
    private Long studentId;
    private String courseCode;
    private String courseName;
    private String semester;
    private String grade;
    private Double gpaPoints;

    public AcademicRecord() {
    }

    public AcademicRecord(Long id, Long studentId, String courseCode, String courseName,
                          String semester, String grade, Double gpaPoints) {
        this.id = id;
        this.studentId = studentId;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.semester = semester;
        this.grade = grade;
        this.gpaPoints = gpaPoints;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public Double getGpaPoints() {
        return gpaPoints;
    }

    public void setGpaPoints(Double gpaPoints) {
        this.gpaPoints = gpaPoints;
    }

    @Override
    public String toString() {
        return "AcademicRecord{" +
                "id=" + id +
                ", studentId=" + studentId +
                ", courseCode='" + courseCode + '\'' +
                ", courseName='" + courseName + '\'' +
                ", semester='" + semester + '\'' +
                ", grade='" + grade + '\'' +
                ", gpaPoints=" + gpaPoints +
                '}';
    }
}

