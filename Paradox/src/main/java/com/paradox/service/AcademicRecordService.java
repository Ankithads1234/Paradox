package com.paradox.service;

import com.paradox.dao.AcademicRecordDao;
import com.paradox.dao.StudentDao;
import com.paradox.model.AcademicRecord;
import com.paradox.model.Student;

import java.util.List;
import java.util.Optional;

public class AcademicRecordService {

    private final AcademicRecordDao academicRecordDao;
    private final StudentDao studentDao;

    public AcademicRecordService(AcademicRecordDao academicRecordDao, StudentDao studentDao) {
        this.academicRecordDao = academicRecordDao;
        this.studentDao = studentDao;
    }

    public Student requireStudentByEnrollment(String enrollmentNo) {
        Optional<Student> studentOpt = studentDao.findByEnrollmentNo(enrollmentNo);
        return studentOpt.orElseThrow(() -> new IllegalArgumentException("Student not found for enrollment: " + enrollmentNo));
    }

    public AcademicRecord addRecord(String enrollmentNo,
                                    String courseCode,
                                    String courseName,
                                    String semester,
                                    String grade,
                                    Double gpaPoints) {
        Student s = requireStudentByEnrollment(enrollmentNo);
        AcademicRecord r = new AcademicRecord();
        r.setStudentId(s.getId());
        r.setCourseCode(courseCode);
        r.setCourseName(courseName);
        r.setSemester(semester);
        r.setGrade(grade);
        r.setGpaPoints(gpaPoints);
        return academicRecordDao.save(r);
    }

    public List<AcademicRecord> listForStudent(String enrollmentNo) {
        Student s = requireStudentByEnrollment(enrollmentNo);
        return academicRecordDao.findByStudentId(s.getId());
    }

    public boolean deleteRecord(Long recordId) {
        return academicRecordDao.deleteById(recordId);
    }
}

