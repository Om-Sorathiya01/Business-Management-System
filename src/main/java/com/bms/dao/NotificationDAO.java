package com.bms.dao;

import com.bms.db.DatabaseConnection;
import com.bms.model.Notification;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    public boolean create(String title, String body, int createdBy) {
        String sql = "INSERT INTO notifications (title, body, created_by) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title); ps.setString(2, body); ps.setInt(3, createdBy);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    /** Get all notifications including soft-deleted ones (for full history) */
    public List<Notification> getAll() {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT * FROM notifications ORDER BY created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Get only active (non-deleted) notifications — for staff reading */
    public List<Notification> getActive() {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE is_deleted=0 ORDER BY created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Soft update — stores edit timestamp, keeps history visible */
    public boolean update(int id, String title, String body) {
        String sql = "UPDATE notifications SET title=?, body=?, edited_at=NOW() WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title); ps.setString(2, body); ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    /** Soft delete — marks is_deleted=1 instead of removing from DB */
    public boolean softDelete(int id) {
        String sql = "UPDATE notifications SET is_deleted=1 WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id); return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public int getUnreadCount() {
        String sql = "SELECT COUNT(*) FROM notifications WHERE is_read=0 AND is_deleted=0";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public boolean markAllRead() {
        String sql = "UPDATE notifications SET is_read=1";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql); return true;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private Notification map(ResultSet rs) throws SQLException {
        Timestamp ts  = rs.getTimestamp("created_at");
        Timestamp ets = null;
        try { ets = rs.getTimestamp("edited_at"); } catch (SQLException ignored) {}
        return new Notification(
                rs.getInt("id"), rs.getString("title"), rs.getString("body"),
                rs.getInt("created_by"),
                ts  != null ? ts.toLocalDateTime()  : null,
                rs.getBoolean("is_read"),
                rs.getBoolean("is_deleted"),
                ets != null ? ets.toLocalDateTime() : null);
    }
}