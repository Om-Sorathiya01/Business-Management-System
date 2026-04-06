package com.bms;

import com.bms.db.DatabaseConnection;
import com.bms.ui.LoginFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Initialize Database
        DatabaseConnection.initializeDatabase();

        // Start UI
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}
