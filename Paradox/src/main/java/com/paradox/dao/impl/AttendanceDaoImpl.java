package com.paradox.dao.impl;

import com.paradox.dao.AttendanceDao;
import com.paradox.model.AttendanceRecord;
import com.paradox.util.DBConnectionManager;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDaoImpl implements AttendanceDao {

    @Override
    public AttendanceRecord save(AttendanceRecord record) {
        String sql = "INSERT INTO attendance_records (student_id, course_code, attendance_date, status) " +
                "VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, record.getStudentId());
            ps.setString(2, record.getCourseCode());
            ps.setDate(3, Date.valueOf(record.getAttendanceDate()));
            ps.setString(4, record.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    record.setId(rs.getLong(1));
                }
            }
            return record;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save attendance record", e);
        }
    }

    @Override
    public List<AttendanceRecord> findByStudentAndCourse(Long studentId, String courseCode) {
        String sql = "SELECT * FROM attendance_records WHERE student_id=? AND course_code=? ORDER BY attendance_date";
        List<AttendanceRecord> list = new ArrayList<>();
        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            ps.setString(2, courseCode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load attendance records", e);
        }
        return list;
    }

    @Override
    public List<AttendanceRecord> findByStudentAndCourseBetweenDates(Long studentId, String courseCode, LocalDate from, LocalDate to) {
        String sql = "SELECT * FROM attendance_records WHERE student_id=? " +
                "AND attendance_date BETWEEN ? AND ? " +
                (courseCode == null || courseCode.isBlank() || "ALL".equalsIgnoreCase(courseCode) ? "" : "AND course_code=? ") +
                "ORDER BY attendance_date";
        List<AttendanceRecord> list = new ArrayList<>();
        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            ps.setDate(2, Date.valueOf(from));
            ps.setDate(3, Date.valueOf(to));
            if (!(courseCode == null || courseCode.isBlank() || "ALL".equalsIgnoreCase(courseCode))) {
                ps.setString(4, courseCode);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load attendance records by date range", e);
        }
        return list;
    }

    private AttendanceRecord mapRow(ResultSet rs) throws SQLException {
        AttendanceRecord r = new AttendanceRecord();
        r.setId(rs.getLong("id"));
        r.setStudentId(rs.getLong("student_id"));
        r.setCourseCode(rs.getString("course_code"));
        Date d = rs.getDate("attendance_date");
        if (d != null) {
            r.setAttendanceDate(d.toLocalDate());
        }
        r.setStatus(rs.getString("status"));
        return r;
    }
}

