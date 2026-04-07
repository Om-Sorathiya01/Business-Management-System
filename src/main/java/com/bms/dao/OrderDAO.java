package com.bms.dao;

import com.bms.db.DatabaseConnection;
import com.bms.model.Order;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    public boolean placeOrder(int customerId, int productId, int quantity) {
        String productSql = "SELECT price, stock FROM products WHERE id = ?";
        String insertOrderSql = "INSERT INTO orders (customer_id, product_id, quantity, total_price, status, payment_status) VALUES (?, ?, ?, ?, 'PENDING', 'UNPAID')";
        String updateStockSql = "UPDATE products SET stock = stock - ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement prodStmt = conn.prepareStatement(productSql);
                 PreparedStatement orderStmt = conn.prepareStatement(insertOrderSql);
                 PreparedStatement stockStmt = conn.prepareStatement(updateStockSql)) {
                
                // 1. Check stock and get price
                prodStmt.setInt(1, productId);
                ResultSet rs = prodStmt.executeQuery();
                if (rs.next()) {
                    double price = rs.getDouble("price");
                    int currentStock = rs.getInt("stock");
                    if (currentStock < quantity) {
                        return false; // Not enough stock
                    }
                    double total = price * quantity;

                    // 2. Insert Order
                    orderStmt.setInt(1, customerId);
                    orderStmt.setInt(2, productId);
                    orderStmt.setInt(3, quantity);
                    orderStmt.setDouble(4, total);
                    orderStmt.executeUpdate();

                    // 3. Update Stock
                    stockStmt.setInt(1, quantity);
                    stockStmt.setInt(2, productId);
                    stockStmt.executeUpdate();

                    conn.commit();
                    return true;
                }
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders ORDER BY order_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                orders.add(new Order(
                    rs.getInt("id"), rs.getInt("customer_id"), rs.getInt("product_id"),
                    rs.getInt("quantity"), rs.getDouble("total_price"), 
                    rs.getString("status"), rs.getString("payment_status"),
                    rs.getTimestamp("order_date")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    public List<Order> getOrdersByCustomer(int customerId) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE customer_id = ? ORDER BY order_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, customerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                orders.add(new Order(
                    rs.getInt("id"), rs.getInt("customer_id"), rs.getInt("product_id"),
                    rs.getInt("quantity"), rs.getDouble("total_price"), 
                    rs.getString("status"), rs.getString("payment_status"),
                    rs.getTimestamp("order_date")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    public boolean updateOrderStatus(int id, String status) {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updatePaymentStatus(int id, String status) {
        String sql = "UPDATE orders SET payment_status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public double getTotalRevenue() {
        String sql = "SELECT SUM(total_price) as revenue FROM orders WHERE payment_status = 'PAID'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble("revenue");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public boolean sendPaymentReminder(int id) {
        // Change status to remind customer
        return updateOrderStatus(id, "PAYMENT_REMINDER");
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

    public List<String> getTopSellingProducts() {
        List<String> top = new ArrayList<>();
        String sql = "SELECT p.name, SUM(o.quantity) as total_sold " +
                     "FROM orders o JOIN products p ON o.product_id = p.id " +
                     "GROUP BY p.name ORDER BY total_sold DESC LIMIT 5";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                top.add(rs.getString("name") + " (" + rs.getInt("total_sold") + ")");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return top;
    }

    public boolean exportOrdersToCSV(String filePath) {
        String sql = "SELECT * FROM orders ORDER BY order_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql);
             java.io.FileWriter fw = new java.io.FileWriter(filePath)) {
            
            // Write Header
            fw.write("Order_ID,Customer_ID,Product_ID,Quantity,Total_Price,Status,Payment_Status,Date\n");
            
            while (rs.next()) {
                fw.write(rs.getInt("id") + "," +
                         rs.getInt("customer_id") + "," +
                         rs.getInt("product_id") + "," +
                         rs.getInt("quantity") + "," +
                         rs.getDouble("total_price") + "," +
                         rs.getString("status") + "," +
                         rs.getString("payment_status") + "," +
                         rs.getTimestamp("order_date") + "\n");
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
