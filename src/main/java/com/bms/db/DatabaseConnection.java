package com.bms.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "bms_db";
    private static final String USER = "root";
    private static final String PASSWORD = "2042124064";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        return DriverManager.getConnection(URL + DB_NAME, USER, PASSWORD);
    }
    
    public static Connection getBaseConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void initializeDatabase() {
        try (Connection conn = getBaseConnection();
             Statement stmt = conn.createStatement()) {
            
            // Create Database
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
            stmt.executeUpdate("USE " + DB_NAME);
            
            // Create Users Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "username VARCHAR(50) UNIQUE NOT NULL," +
                    "password VARCHAR(50) NOT NULL," +
                    "role VARCHAR(20) NOT NULL" +
                    ")");

            // Insert default owner if not exists
            stmt.executeUpdate("INSERT IGNORE INTO users (username, password, role) VALUES ('owner', 'admin', 'OWNER')");
            
            // Create Products Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS products (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "name VARCHAR(100) NOT NULL," +
                    "price DOUBLE NOT NULL," +
                    "stock INT NOT NULL" +
                    ")");

            // Create Orders Table (Updated with Payment and Date)
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS orders (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "customer_id INT NOT NULL," +
                    "product_id INT NOT NULL," +
                    "quantity INT NOT NULL," +
                    "total_price DOUBLE NOT NULL DEFAULT 0," +
                    "status VARCHAR(20) NOT NULL," +
                    "payment_status VARCHAR(20) NOT NULL DEFAULT 'UNPAID'," +
                    "order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY (customer_id) REFERENCES users(id)," +
                    "FOREIGN KEY (product_id) REFERENCES products(id)" +
                    ")");

            // Migration: Add columns if they don't exist (for existing databases)
            try {
                stmt.executeUpdate("ALTER TABLE orders ADD COLUMN total_price DOUBLE NOT NULL DEFAULT 0");
            } catch (SQLException ignore) {}
            try {
                stmt.executeUpdate("ALTER TABLE orders ADD COLUMN payment_status VARCHAR(20) NOT NULL DEFAULT 'UNPAID'");
            } catch (SQLException ignore) {}
            try {
                stmt.executeUpdate("ALTER TABLE orders ADD COLUMN order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP");
            } catch (SQLException ignore) {}

            // Create Instructions Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS instructions (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "message TEXT NOT NULL," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ")");

            System.out.println("Database Initialized Successfully.");

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Could not initialize database. Please check if MySQL is running and password is correct.");
        }
    }
}
