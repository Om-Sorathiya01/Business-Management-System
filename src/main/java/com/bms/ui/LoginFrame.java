package com.bms.ui;

import com.bms.dao.UserDAO;
import com.bms.model.User;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    
    private UserDAO userDAO;
    private JPanel cards;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private String currentAction;
    
    public LoginFrame() {
        userDAO = new UserDAO();
        
        setTitle("Business Management System - Select Option");
        setSize(450, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        cards = new JPanel(new CardLayout());
        
        // --- Card 1: Selection Panel ---
        JPanel selectionPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        selectionPanel.setBorder(BorderFactory.createEmptyBorder(40, 20, 40, 20));
        
        JButton btnRegCustomer = new JButton("Register as Customer");
        btnRegCustomer.addActionListener(e -> showForm("REGISTER_CUSTOMER", "Register Customer"));
        
        JButton btnRegStaff = new JButton("Register as Staff");
        btnRegStaff.addActionListener(e -> showForm("REGISTER_STAFF", "Register Staff"));
        
        JButton btnLoginOwner = new JButton("Owner Login");
        btnLoginOwner.addActionListener(e -> showForm("LOGIN", "Owner Login"));
        
        JButton btnLoginUser = new JButton("Customer / Staff Login");
        btnLoginUser.addActionListener(e -> showForm("LOGIN", "Customer Login"));
        
        selectionPanel.add(btnRegCustomer);
        selectionPanel.add(btnRegStaff);
        selectionPanel.add(btnLoginOwner);
        selectionPanel.add(btnLoginUser);
        
        // --- Card 2: Form Panel ---
        JPanel formPanel = new JPanel(new BorderLayout());
        JPanel centerPanel = new JPanel(new GridLayout(2, 2, 10, 20));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 20, 40));
        
        centerPanel.add(new JLabel("Username:"));
        txtUsername = new JTextField();
        centerPanel.add(txtUsername);
        
        centerPanel.add(new JLabel("Password:"));
        txtPassword = new JPasswordField();
        centerPanel.add(txtPassword);
        
        JPanel botPanel = new JPanel(new FlowLayout());
        JButton btnSubmit = new JButton("Submit");
        btnSubmit.addActionListener(e -> submitForm());
        JButton btnBack = new JButton("Back");
        btnBack.addActionListener(e -> showSelection());
        
        botPanel.add(btnSubmit);
        botPanel.add(btnBack);
        
        formPanel.add(centerPanel, BorderLayout.CENTER);
        formPanel.add(botPanel, BorderLayout.SOUTH);
        
        cards.add(selectionPanel, "SELECTION");
        cards.add(formPanel, "FORM");
        
        add(cards);
    }
    
    private void showForm(String action, String title) {
        currentAction = action;
        setTitle("Business Management System - " + title);
        txtUsername.setText("");
        txtPassword.setText("");
        CardLayout cl = (CardLayout) (cards.getLayout());
        cl.show(cards, "FORM");
    }
    
    private void showSelection() {
        setTitle("Business Management System - Select Option");
        CardLayout cl = (CardLayout) (cards.getLayout());
        cl.show(cards, "SELECTION");
    }

    private void submitForm() {
        if ("LOGIN".equals(currentAction)) {
            login();
        } else if ("REGISTER_CUSTOMER".equals(currentAction)) {
            register("CUSTOMER");
        } else if ("REGISTER_STAFF".equals(currentAction)) {
            register("STAFF");
        }
    }

    private void login() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());
        
        User user = userDAO.login(username, password);
        
        if (user != null) {
            JOptionPane.showMessageDialog(this, "Login Successful! Role: " + user.getRole());
            dispose();
            switch (user.getRole().toUpperCase()) {
                case "OWNER":
                    new OwnerFrame(user).setVisible(true);
                    break;
                case "STAFF":
                    new StaffFrame(user).setVisible(true);
                    break;
                case "CUSTOMER":
                    new CustomerFrame(user).setVisible(true);
                    break;
                default:
                    JOptionPane.showMessageDialog(this, "Unknown role!");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials!");
        }
    }

    private void register(String role) {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());
        
        if(username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter username and password to register.");
            return;
        }

        if (userDAO.addUser(username, password, role)) {
            JOptionPane.showMessageDialog(this, "Registration Successful as " + role + "! Please login.");
            showSelection();
        } else {
            JOptionPane.showMessageDialog(this, "Registration failed! Username might already exist.");
        }
    }
}
