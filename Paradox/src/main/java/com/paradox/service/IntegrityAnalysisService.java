package com.paradox.service;

import com.paradox.dao.AcademicRecordDao;
import com.paradox.dao.IntegrityReportDao;
import com.paradox.dao.StudentDao;
import com.paradox.dao.SubmissionDao;
import com.paradox.model.AcademicRecord;
import com.paradox.model.AttendanceRecord;
import com.paradox.model.IntegrityReport;
import com.paradox.model.Student;
import com.paradox.model.Submission;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class IntegrityAnalysisService {

    private final StudentDao studentDao;
    private final AcademicRecordDao academicRecordDao;
    private final com.paradox.dao.AttendanceDao attendanceDao;
    private final SubmissionDao submissionDao;
    private final IntegrityReportDao integrityReportDao;

    public IntegrityAnalysisService(StudentDao studentDao,
                                    AcademicRecordDao academicRecordDao,
                                    com.paradox.dao.AttendanceDao attendanceDao,
                                    SubmissionDao submissionDao,
                                    IntegrityReportDao integrityReportDao) {
        this.studentDao = studentDao;
        this.academicRecordDao = academicRecordDao;
        this.attendanceDao = attendanceDao;
        this.submissionDao = submissionDao;
        this.integrityReportDao = integrityReportDao;
    }

    private Student requireStudentByEnrollment(String enrollmentNo) {
        Optional<Student> s = studentDao.findByEnrollmentNo(enrollmentNo);
        return s.orElseThrow(() -> new IllegalArgumentException("Student not found for enrollment: " + enrollmentNo));
    }

    public IntegrityReport analyzeStudent(String enrollmentNo) {
        Student s = requireStudentByEnrollment(enrollmentNo);

        List<AcademicRecord> records = academicRecordDao.findByStudentId(s.getId());
        List<Submission> submissions = submissionDao.findByStudentId(s.getId());
        // Attendance across all courses
        List<AttendanceRecord> attendance =
                attendanceDao.findByStudentAndCourseBetweenDates(s.getId(), "ALL", LocalDate.now().minusMonths(6), LocalDate.now());

        double avgGpa = records.stream()
                .filter(r -> r.getGpaPoints() != null)
                .mapToDouble(AcademicRecord::getGpaPoints)
                .average()
                .orElse(0.0);

        double avgPlag = submissions.stream()
                .filter(su -> su.getPlagiarismScore() != null)
                .mapToDouble(Submission::getPlagiarismScore)
                .average()
                .orElse(0.0);

        long lateOrMissing = submissions.stream()
                .filter(su -> "LATE".equalsIgnoreCase(su.getStatus()) || "MISSING".equalsIgnoreCase(su.getStatus()))
                .count();

        double attendancePct;
        if (attendance.isEmpty()) {
            attendancePct = 0.0;
        } else {
            long present = attendance.stream()
                    .filter(a -> "PRESENT".equalsIgnoreCase(a.getStatus()))
                    .count();
            attendancePct = (present * 100.0) / attendance.size();
        }

        double riskScore = 0.0;
        StringBuilder details = new StringBuilder();

        if (attendancePct < 60.0 && avgGpa > 8.0) {
            riskScore += 30;
            details.append("High GPA with low attendance. ");
        }
        if (avgPlag > 30.0) {
            riskScore += 30;
            details.append("High average plagiarism score. ");
        }
        if (lateOrMissing > 2) {
            riskScore += 20;
            details.append("Multiple late or missing submissions. ");
        }
        if (riskScore == 0.0) {
            details.append("No major inconsistencies detected.");
        }

        String level;
        if (riskScore >= 60) {
            level = "HIGH";
        } else if (riskScore >= 30) {
            level = "MEDIUM";
        } else {
            level = "LOW";
        }

        IntegrityReport report = new IntegrityReport();
        report.setStudentId(s.getId());
        report.setGeneratedAt(LocalDateTime.now());
        report.setRiskScore(riskScore);
        report.setRiskLevel(level);
        report.setSummary("Risk " + level + " | GPA=" + String.format("%.2f", avgGpa)
                + ", Attendance=" + String.format("%.1f", attendancePct) + "%, Plagiarism=" + String.format("%.1f", avgPlag) + "%");
        report.setDetails(details.toString());

        return integrityReportDao.save(report);
    }
}

