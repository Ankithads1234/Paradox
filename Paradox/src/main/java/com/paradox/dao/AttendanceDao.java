package com.paradox.dao;

import com.paradox.model.AttendanceRecord;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceDao {

    AttendanceRecord save(AttendanceRecord record);

    List<AttendanceRecord> findByStudentAndCourse(Long studentId, String courseCode);

    List<AttendanceRecord> findByStudentAndCourseBetweenDates(Long studentId, String courseCode, LocalDate from, LocalDate to);
}

