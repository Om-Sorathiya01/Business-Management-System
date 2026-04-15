package com.bms.dao;

import com.bms.db.DatabaseConnection;
import com.bms.model.ChatMessage;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ChatDAO {

    public boolean sendMessage(int senderId, int receiverId, String senderRole, String message) {
        String sql = "INSERT INTO chat_messages (sender_id, receiver_id, sender_role, message) " +
                "VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, senderId);
            ps.setInt(2, receiverId);
            ps.setString(3, senderRole);
            ps.setString(4, message);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    /**
     * Gets full conversation between owner and a specific customer.
     * Messages are those where (sender=owner & receiver=customer) OR (sender=customer & receiver=owner).
     */
    public List<ChatMessage> getConversation(int ownerId, int customerId) {
        List<ChatMessage> list = new ArrayList<>();
        String sql = "SELECT * FROM chat_messages WHERE " +
                "(sender_id=? AND receiver_id=?) OR (sender_id=? AND receiver_id=?) " +
                "ORDER BY sent_at ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ownerId);   ps.setInt(2, customerId);
            ps.setInt(3, customerId); ps.setInt(4, ownerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Count unread messages for a given recipient */
    public int getUnreadCount(int receiverId) {
        String sql = "SELECT COUNT(*) FROM chat_messages WHERE receiver_id=? AND is_read=0";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, receiverId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    /** Count unread messages from a specific customer to owner */
    public int getUnreadFromCustomer(int customerId, int ownerId) {
        String sql = "SELECT COUNT(*) FROM chat_messages WHERE sender_id=? AND receiver_id=? AND is_read=0";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId); ps.setInt(2, ownerId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    /** Mark messages from sender to receiver as read */
    public void markRead(int senderId, int receiverId) {
        String sql = "UPDATE chat_messages SET is_read=1 WHERE sender_id=? AND receiver_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, senderId); ps.setInt(2, receiverId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /** Get all customer IDs that have chatted with the owner */
    public List<Integer> getCustomerConversations(int ownerId) {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT DISTINCT CASE WHEN sender_id=? THEN receiver_id ELSE sender_id END AS cust_id " +
                "FROM chat_messages WHERE sender_id=? OR receiver_id=? ORDER BY cust_id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ownerId); ps.setInt(2, ownerId); ps.setInt(3, ownerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("cust_id");
                if (id != ownerId) ids.add(id);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return ids;
    }

    private ChatMessage map(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("sent_at");
        return new ChatMessage(
                rs.getInt("id"), rs.getInt("sender_id"), rs.getInt("receiver_id"),
                rs.getString("sender_role"), rs.getString("message"),
                ts != null ? ts.toLocalDateTime() : null,
                rs.getBoolean("is_read"));
    }
}