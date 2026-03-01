package com.paradox.dao.impl;

import com.paradox.dao.IntegrityReportDao;
import com.paradox.model.IntegrityReport;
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

public class IntegrityReportDaoImpl implements IntegrityReportDao {

    @Override
    public IntegrityReport save(IntegrityReport report) {
        String sql = "INSERT INTO integrity_reports (student_id, generated_at, risk_score, risk_level, summary, details) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, report.getStudentId());
            LocalDateTime gen = report.getGeneratedAt();
            ps.setTimestamp(2, Timestamp.valueOf(gen));
            ps.setDouble(3, report.getRiskScore());
            ps.setString(4, report.getRiskLevel());
            ps.setString(5, report.getSummary());
            ps.setString(6, report.getDetails());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    report.setId(rs.getLong(1));
                }
            }
            return report;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save integrity report", e);
        }
    }

    @Override
    public List<IntegrityReport> findByStudentId(Long studentId) {
        String sql = "SELECT * FROM integrity_reports WHERE student_id=? ORDER BY generated_at DESC";
        List<IntegrityReport> list = new ArrayList<>();
        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    IntegrityReport r = new IntegrityReport();
                    r.setId(rs.getLong("id"));
                    r.setStudentId(rs.getLong("student_id"));
                    Timestamp ts = rs.getTimestamp("generated_at");
                    if (ts != null) {
                        r.setGeneratedAt(ts.toLocalDateTime());
                    }
                    r.setRiskScore(rs.getDouble("risk_score"));
                    r.setRiskLevel(rs.getString("risk_level"));
                    r.setSummary(rs.getString("summary"));
                    r.setDetails(rs.getString("details"));
                    list.add(r);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load integrity reports", e);
        }
        return list;
    }
}

