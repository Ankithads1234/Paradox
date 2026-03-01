package com.paradox.dao.impl;

import com.paradox.dao.AcademicRecordDao;
import com.paradox.model.AcademicRecord;
import com.paradox.util.DBConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AcademicRecordDaoImpl implements AcademicRecordDao {

    @Override
    public AcademicRecord save(AcademicRecord record) {
        String sql = "INSERT INTO academic_records (student_id, course_code, course_name, semester, grade, gpa_points) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, record.getStudentId());
            ps.setString(2, record.getCourseCode());
            ps.setString(3, record.getCourseName());
            ps.setString(4, record.getSemester());
            ps.setString(5, record.getGrade());
            if (record.getGpaPoints() != null) {
                ps.setDouble(6, record.getGpaPoints());
            } else {
                ps.setNull(6, java.sql.Types.DECIMAL);
            }
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    record.setId(rs.getLong(1));
                }
            }
            return record;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save academic record", e);
        }
    }

    @Override
    public List<AcademicRecord> findByStudentId(Long studentId) {
        String sql = "SELECT * FROM academic_records WHERE student_id = ? ORDER BY created_at DESC";
        List<AcademicRecord> list = new ArrayList<>();
        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AcademicRecord r = new AcademicRecord();
                    r.setId(rs.getLong("id"));
                    r.setStudentId(rs.getLong("student_id"));
                    r.setCourseCode(rs.getString("course_code"));
                    r.setCourseName(rs.getString("course_name"));
                    r.setSemester(rs.getString("semester"));
                    r.setGrade(rs.getString("grade"));
                    double gpa = rs.getDouble("gpa_points");
                    if (!rs.wasNull()) {
                        r.setGpaPoints(gpa);
                    }
                    list.add(r);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load academic records", e);
        }
        return list;
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM academic_records WHERE id = ?";
        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            int deleted = ps.executeUpdate();
            return deleted > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete academic record", e);
        }
    }
}

