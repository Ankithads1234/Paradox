package com.paradox.service;

import com.paradox.dao.AttendanceDao;
import com.paradox.dao.StudentDao;
import com.paradox.model.AttendanceRecord;
import com.paradox.model.Student;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class AttendanceService {

    private final AttendanceDao attendanceDao;
    private final StudentDao studentDao;

    public AttendanceService(AttendanceDao attendanceDao, StudentDao studentDao) {
        this.attendanceDao = attendanceDao;
        this.studentDao = studentDao;
    }

    private Student requireStudentByEnrollment(String enrollmentNo) {
        Optional<Student> s = studentDao.findByEnrollmentNo(enrollmentNo);
        return s.orElseThrow(() -> new IllegalArgumentException("Student not found for enrollment: " + enrollmentNo));
    }

    public AttendanceRecord markAttendance(String enrollmentNo,
                                           String courseCode,
                                           LocalDate date,
                                           String status) {
        Student s = requireStudentByEnrollment(enrollmentNo);
        AttendanceRecord r = new AttendanceRecord();
        r.setStudentId(s.getId());
        r.setCourseCode(courseCode);
        r.setAttendanceDate(date);
        r.setStatus(status);
        return attendanceDao.save(r);
    }

    public List<AttendanceRecord> listAttendance(String enrollmentNo, String courseCode) {
        Student s = requireStudentByEnrollment(enrollmentNo);
        return attendanceDao.findByStudentAndCourse(s.getId(), courseCode);
    }

    public double calculateAttendancePercentage(String enrollmentNo,
                                                String courseCode,
                                                LocalDate from,
                                                LocalDate to) {
        Student s = requireStudentByEnrollment(enrollmentNo);
        List<AttendanceRecord> records =
                attendanceDao.findByStudentAndCourseBetweenDates(s.getId(), courseCode, from, to);
        if (records.isEmpty()) {
            return 0.0;
        }
        long presentCount = records.stream()
                .filter(r -> "PRESENT".equalsIgnoreCase(r.getStatus()))
                .count();
        return (presentCount * 100.0) / records.size();
    }
}

