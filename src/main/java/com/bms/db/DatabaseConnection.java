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

            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
            stmt.executeUpdate("USE " + DB_NAME);

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "username VARCHAR(50) UNIQUE NOT NULL," +
                    "password VARCHAR(50) NOT NULL," +
                    "role VARCHAR(20) NOT NULL" +
                    ")");

            stmt.executeUpdate("INSERT IGNORE INTO users (username, password, role) VALUES ('owner', 'admin', 'OWNER')");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS products (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "name VARCHAR(100) NOT NULL," +
                    "price DOUBLE NOT NULL," +
                    "stock INT NOT NULL" +
                    ")");

            // Orders table now includes created_at timestamp for graph data
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS orders (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "customer_id INT NOT NULL," +
                    "product_id INT NOT NULL," +
                    "quantity INT NOT NULL," +
                    "status VARCHAR(20) NOT NULL," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY (customer_id) REFERENCES users(id)," +
                    "FOREIGN KEY (product_id) REFERENCES products(id)" +
                    ")");


            // Payments table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS payments (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "order_id INT NOT NULL," +
                    "customer_id INT NOT NULL," +
                    "amount DOUBLE NOT NULL," +
                    "status VARCHAR(20) NOT NULL DEFAULT 'PAID'," +
                    "method VARCHAR(20) NOT NULL," +
                    "paid_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY (order_id) REFERENCES orders(id)," +
                    "FOREIGN KEY (customer_id) REFERENCES users(id)" +
                    ")");


            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS notifications (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "title VARCHAR(100) NOT NULL," +
                    "body TEXT NOT NULL," +
                    "created_by INT NOT NULL," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "is_read BOOLEAN DEFAULT FALSE," +
                    "FOREIGN KEY (created_by) REFERENCES users(id)" +
                    ")");


            // Chat messages
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS chat_messages (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "sender_id INT NOT NULL," +
                    "receiver_id INT NOT NULL," +
                    "sender_role VARCHAR(20) NOT NULL," +
                    "message TEXT NOT NULL," +
                    "sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "is_read BOOLEAN DEFAULT FALSE," +
                    "FOREIGN KEY (sender_id) REFERENCES users(id)," +
                    "FOREIGN KEY (receiver_id) REFERENCES users(id)" +
                    ")");
            // Add soft-delete + edit cols to notifications (safe ALTER)
            try { stmt.executeUpdate("ALTER TABLE notifications ADD COLUMN is_deleted BOOLEAN DEFAULT FALSE"); } catch (Exception ignored) {}
            try { stmt.executeUpdate("ALTER TABLE notifications ADD COLUMN edited_at TIMESTAMP NULL"); } catch (Exception ignored) {}

            System.out.println("Database Initialized Successfully.");

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Could not initialize database. Check if MySQL is running.");
        }
    }
}