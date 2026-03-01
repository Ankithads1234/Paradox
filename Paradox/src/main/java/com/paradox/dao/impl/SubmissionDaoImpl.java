package com.paradox.dao.impl;

import com.paradox.dao.SubmissionDao;
import com.paradox.model.Submission;
import com.paradox.util.DBConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SubmissionDaoImpl implements SubmissionDao {

    @Override
    public Submission save(Submission submission) {
        String sql = "INSERT INTO submissions (assignment_id, student_id, submitted_at, marks_obtained, plagiarism_score, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, submission.getAssignmentId());
            ps.setLong(2, submission.getStudentId());
            LocalDateTime submittedAt = submission.getSubmittedAt();
            if (submittedAt != null) {
                ps.setTimestamp(3, Timestamp.valueOf(submittedAt));
            } else {
                ps.setNull(3, java.sql.Types.TIMESTAMP);
            }
            if (submission.getMarksObtained() != null) {
                ps.setInt(4, submission.getMarksObtained());
            } else {
                ps.setNull(4, java.sql.Types.INTEGER);
            }
            if (submission.getPlagiarismScore() != null) {
                ps.setDouble(5, submission.getPlagiarismScore());
            } else {
                ps.setNull(5, java.sql.Types.DECIMAL);
            }
            ps.setString(6, submission.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    submission.setId(rs.getLong(1));
                }
            }
            return submission;
        } catch (SQLException e) {
        throw new RuntimeException("Failed to save submission", e);
        }
    }

    @Override
    public List<Submission> findByStudentId(Long studentId) {
        String sql = "SELECT * FROM submissions WHERE student_id = ? ORDER BY submitted_at DESC";
        List<Submission> list = new ArrayList<>();
        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Submission s = new Submission();
                    s.setId(rs.getLong("id"));
                    s.setAssignmentId(rs.getLong("assignment_id"));
                    s.setStudentId(rs.getLong("student_id"));
                    Timestamp ts = rs.getTimestamp("submitted_at");
                    if (ts != null) {
                        s.setSubmittedAt(ts.toLocalDateTime());
                    }
                    int marks = rs.getInt("marks_obtained");
                    if (!rs.wasNull()) {
                        s.setMarksObtained(marks);
                    }
                    double plag = rs.getDouble("plagiarism_score");
                    if (!rs.wasNull()) {
                        s.setPlagiarismScore(plag);
                    }
                    s.setStatus(rs.getString("status"));
                    list.add(s);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to list submissions", e);
        }
        return list;
    }
}

