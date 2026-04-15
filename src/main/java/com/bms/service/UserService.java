package com.bms.service;

import com.bms.dao.UserDAO;
import com.bms.model.User;

import java.util.List;

public class UserService {

    private final UserDAO userDAO = new UserDAO();

    public User login(String username, String password) {
        if (username == null || username.isBlank())
            throw new IllegalArgumentException("Username cannot be empty.");
        if (password == null || password.isBlank())
            throw new IllegalArgumentException("Password cannot be empty.");
        return userDAO.login(username.trim(), password.trim());
    }

    public boolean addUser(String username, String password, String role) {
        if (username == null || username.isBlank())
            throw new IllegalArgumentException("Username cannot be empty.");
        if (username.trim().length() < 3)
            throw new IllegalArgumentException("Username must be at least 3 characters.");
        if (password == null || password.isBlank())
            throw new IllegalArgumentException("Password cannot be empty.");
        if (password.trim().length() < 4)
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        if (role == null || (!role.equals("OWNER") && !role.equals("CUSTOMER") && !role.equals("STAFF")))
            throw new IllegalArgumentException("Role must be OWNER, CUSTOMER, or STAFF.");
        return userDAO.addUser(username.trim(), password.trim(), role);
    }

    public boolean updateUser(int id, String username, String role) {
        if (id <= 0)
            throw new IllegalArgumentException("Invalid user ID.");
        if (username == null || username.isBlank())
            throw new IllegalArgumentException("Username cannot be empty.");
        if (role == null || (!role.equals("OWNER") && !role.equals("CUSTOMER") && !role.equals("STAFF")))
            throw new IllegalArgumentException("Role must be OWNER, CUSTOMER, or STAFF.");
        return userDAO.updateUser(id, username.trim(), role);
    }

    public boolean deleteUser(int id) {
        if (id <= 0)
            throw new IllegalArgumentException("Invalid user ID.");
        return userDAO.deleteUser(id);
    }

    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    public List<User> getCustomers() {
        return userDAO.getCustomers();
    }

    public int getCustomerCount() {
        return userDAO.getCustomerCount();
    }
}