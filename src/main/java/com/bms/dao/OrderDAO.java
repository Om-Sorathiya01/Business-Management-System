package com.bms.dao;

import com.bms.db.DatabaseConnection;
import com.bms.model.Order;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    public boolean placeOrder(int customerId, int productId, int quantity) {
        String sql = "INSERT INTO orders (customer_id, product_id, quantity, status) VALUES (?, ?, ?, 'PENDING')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, customerId);
            pstmt.setInt(2, productId);
            pstmt.setInt(3, quantity);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders ORDER BY created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("created_at");
                orders.add(new Order(rs.getInt("id"), rs.getInt("customer_id"),
                        rs.getInt("product_id"), rs.getInt("quantity"),
                        rs.getString("status"), ts != null ? ts.toLocalDateTime() : null));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return orders;
    }

    public List<Order> getOrdersByCustomer(int customerId) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE customer_id = ? ORDER BY created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, customerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("created_at");
                orders.add(new Order(rs.getInt("id"), rs.getInt("customer_id"),
                        rs.getInt("product_id"), rs.getInt("quantity"),
                        rs.getString("status"), ts != null ? ts.toLocalDateTime() : null));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return orders;
    }

    public boolean updateOrderStatus(int id, String status) {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public int getTotalOrdersCount() {
        String sql = "SELECT COUNT(*) FROM orders";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public int getPendingOrdersCount() {
        String sql = "SELECT COUNT(*) FROM orders WHERE status = 'PENDING'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // Returns labeled date + count for last 7 days — "Apr 12" format
    public List<String[]> getOrdersPerDayLabeled() {
        List<String[]> data = new ArrayList<>();
        String sql = "SELECT DATE(created_at) as day, COUNT(*) as cnt " +
                "FROM orders WHERE created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY) " +
                "GROUP BY day ORDER BY day ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                java.time.LocalDate d = rs.getDate("day").toLocalDate();
                String label = d.format(DateTimeFormatter.ofPattern("MMM d"));
                data.add(new String[]{label, String.valueOf(rs.getInt("cnt"))});
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return data;
    }

    // Keep old method for backward compat
    public List<int[]> getOrdersPerDay() {
        List<int[]> data = new ArrayList<>();
        for (String[] row : getOrdersPerDayLabeled()) {
            try { data.add(new int[]{0, Integer.parseInt(row[1])}); } catch (Exception ignored) {}
        }
        return data;
    }
}