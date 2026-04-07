package com.bms.dao;

import com.bms.db.DatabaseConnection;
import com.bms.model.Instruction;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InstructionDAO {

    public boolean addInstruction(String message) {
        String sql = "INSERT INTO instructions (message) VALUES (?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, message);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Instruction> getAllInstructions() {
        List<Instruction> instructions = new ArrayList<>();
        String sql = "SELECT * FROM instructions ORDER BY created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                instructions.add(new Instruction(
                        rs.getInt("id"),
                        rs.getString("message"),
                        rs.getTimestamp("created_at")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return instructions;
    }

    public boolean deleteInstruction(int id) {
        String sql = "DELETE FROM instructions WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
