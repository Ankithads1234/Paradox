package com.paradox.service;

import com.paradox.dao.AssignmentDao;
import com.paradox.dao.StudentDao;
import com.paradox.dao.SubmissionDao;
import com.paradox.model.Assignment;
import com.paradox.model.Student;
import com.paradox.model.Submission;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class SubmissionService {

    private final SubmissionDao submissionDao;
    private final StudentDao studentDao;
    private final AssignmentDao assignmentDao;

    public SubmissionService(SubmissionDao submissionDao, StudentDao studentDao, AssignmentDao assignmentDao) {
        this.submissionDao = submissionDao;
        this.studentDao = studentDao;
        this.assignmentDao = assignmentDao;
    }

    private Student requireStudentByEnrollment(String enrollmentNo) {
        Optional<Student> s = studentDao.findByEnrollmentNo(enrollmentNo);
        return s.orElseThrow(() -> new IllegalArgumentException("Student not found for enrollment: " + enrollmentNo));
    }

    private Assignment requireAssignmentById(Long assignmentId) {
        Optional<Assignment> a = assignmentDao.findById(assignmentId);
        return a.orElseThrow(() -> new IllegalArgumentException("Assignment not found with ID: " + assignmentId));
    }

    public Submission createSubmission(String enrollmentNo,
                                       Long assignmentId,
                                       LocalDateTime submittedAt,
                                       Integer marksObtained,
                                       Double plagiarismScore,
                                       String status) {
        Student s = requireStudentByEnrollment(enrollmentNo);
        requireAssignmentById(assignmentId);

        Submission sub = new Submission();
        sub.setStudentId(s.getId());
        sub.setAssignmentId(assignmentId);
        sub.setSubmittedAt(submittedAt);
        sub.setMarksObtained(marksObtained);
        sub.setPlagiarismScore(plagiarismScore);
        sub.setStatus(status);
        return submissionDao.save(sub);
    }

    public List<Submission> listForStudent(String enrollmentNo) {
        Student s = requireStudentByEnrollment(enrollmentNo);
        return submissionDao.findByStudentId(s.getId());
    }
}

