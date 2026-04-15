package com.bms.dao;

import com.bms.db.DatabaseConnection;
import com.bms.model.Payment;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {

    public boolean makePayment(int orderId, int customerId, double amount, String method) {
        String sql = "INSERT INTO payments (order_id, customer_id, amount, status, method) " +
                "VALUES (?, ?, ?, 'PAID', ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            pstmt.setInt(2, customerId);
            pstmt.setDouble(3, amount);
            pstmt.setString(4, method);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean isOrderPaid(int orderId) {
        String sql = "SELECT COUNT(*) FROM payments WHERE order_id = ? AND status = 'PAID'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public List<Payment> getPaymentsByCustomer(int customerId) {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT * FROM payments WHERE customer_id = ? ORDER BY paid_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, customerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("paid_at");
                list.add(new Payment(
                        rs.getInt("id"), rs.getInt("order_id"), rs.getInt("customer_id"),
                        rs.getDouble("amount"), rs.getString("status"), rs.getString("method"),
                        ts != null ? ts.toLocalDateTime() : null));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Payment> getAllPayments() {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT * FROM payments ORDER BY paid_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("paid_at");
                list.add(new Payment(
                        rs.getInt("id"), rs.getInt("order_id"), rs.getInt("customer_id"),
                        rs.getDouble("amount"), rs.getString("status"), rs.getString("method"),
                        ts != null ? ts.toLocalDateTime() : null));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Payment getPaymentByOrder(int orderId) {
        String sql = "SELECT * FROM payments WHERE order_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Timestamp ts = rs.getTimestamp("paid_at");
                return new Payment(
                        rs.getInt("id"), rs.getInt("order_id"), rs.getInt("customer_id"),
                        rs.getDouble("amount"), rs.getString("status"), rs.getString("method"),
                        ts != null ? ts.toLocalDateTime() : null);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public double getTotalRevenue() {
        String sql = "SELECT SUM(amount) FROM payments WHERE status = 'PAID'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public int getPaidCount() {
        String sql = "SELECT COUNT(*) FROM payments WHERE status = 'PAID'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}