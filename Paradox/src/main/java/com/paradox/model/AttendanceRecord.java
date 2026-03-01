package com.paradox.model;

import java.time.LocalDate;

public class AttendanceRecord {

    private Long id;
    private Long studentId;
    private String courseCode;
    private LocalDate attendanceDate;
    private String status; // PRESENT / ABSENT

    public AttendanceRecord() {
    }

    public AttendanceRecord(Long id, Long studentId, String courseCode,
                            LocalDate attendanceDate, String status) {
        this.id = id;
        this.studentId = studentId;
        this.courseCode = courseCode;
        this.attendanceDate = attendanceDate;
        this.status = status;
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

    public LocalDate getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(LocalDate attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "AttendanceRecord{" +
                "id=" + id +
                ", studentId=" + studentId +
                ", courseCode='" + courseCode + '\'' +
                ", attendanceDate=" + attendanceDate +
                ", status='" + status + '\'' +
                '}';
    }
}

