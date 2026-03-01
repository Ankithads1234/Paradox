package com.paradox.dao.impl;

import com.paradox.dao.AssignmentDao;
import com.paradox.model.Assignment;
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
import java.util.Optional;

public class AssignmentDaoImpl implements AssignmentDao {

    @Override
    public Assignment save(Assignment assignment) {
        String sql = "INSERT INTO assignments (course_code, title, description, due_date, max_marks) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, assignment.getCourseCode());
            ps.setString(2, assignment.getTitle());
            ps.setString(3, assignment.getDescription());
            LocalDateTime due = assignment.getDueDate();
            ps.setTimestamp(4, Timestamp.valueOf(due));
            ps.setInt(5, assignment.getMaxMarks());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    assignment.setId(rs.getLong(1));
                }
            }
            return assignment;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save assignment", e);
        }
    }

    @Override
    public Optional<Assignment> findById(Long id) {
        String sql = "SELECT * FROM assignments WHERE id = ?";
        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find assignment", e);
        }
    }

    @Override
    public List<Assignment> findAll() {
        String sql = "SELECT * FROM assignments ORDER BY due_date ASC";
        List<Assignment> list = new ArrayList<>();
        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to list assignments", e);
        }
        return list;
    }

    private Assignment mapRow(ResultSet rs) throws SQLException {
        Assignment a = new Assignment();
        a.setId(rs.getLong("id"));
        a.setCourseCode(rs.getString("course_code"));
        a.setTitle(rs.getString("title"));
        a.setDescription(rs.getString("description"));
        Timestamp ts = rs.getTimestamp("due_date");
        if (ts != null) {
            a.setDueDate(ts.toLocalDateTime());
        }
        a.setMaxMarks(rs.getInt("max_marks"));
        return a;
    }
}

