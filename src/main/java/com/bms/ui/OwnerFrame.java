package com.bms.ui;

import com.bms.dao.OrderDAO;
import com.bms.dao.ProductDAO;
import com.bms.dao.UserDAO;
import com.bms.model.Order;
import com.bms.model.Product;
import com.bms.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class OwnerFrame extends JFrame {
    
    private UserDAO userDAO = new UserDAO();
    private ProductDAO productDAO = new ProductDAO();
    private OrderDAO orderDAO = new OrderDAO();
    
    public OwnerFrame(User owner) {
        setTitle("Owner Portal - " + owner.getUsername());
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Manage Users", createUserPanel());
        tabbedPane.addTab("Manage Products", createProductPanel());
        tabbedPane.addTab("View Orders", createOrderPanel());
        
        add(tabbedPane);
    }
    
    // User Panel
    private JPanel createUserPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] columns = {"ID", "Username", "Role"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        
        Runnable loadData = () -> {
            model.setRowCount(0);
            List<User> users = userDAO.getAllUsers();
            for (User u : users) {
                model.addRow(new Object[]{u.getId(), u.getUsername(), u.getRole()});
            }
        };
        loadData.run();
        
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        
        JPanel botPanel = new JPanel();
        JButton btnAddStaff = new JButton("Add Staff");
        btnAddStaff.addActionListener(e -> {
            String uname = JOptionPane.showInputDialog("Username:");
            String pwd = JOptionPane.showInputDialog("Password:");
            if(uname != null && pwd != null) {
                userDAO.addUser(uname, pwd, "STAFF");
                loadData.run();
            }
        });
        
        JButton btnDelete = new JButton("Delete User");
        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int id = (int) model.getValueAt(row, 0);
                userDAO.deleteUser(id);
                loadData.run();
            }
        });
        
        botPanel.add(btnAddStaff);
        botPanel.add(btnDelete);
        panel.add(botPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    // Product Panel
    private JPanel createProductPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] columns = {"ID", "Name", "Price", "Stock"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        
        Runnable loadData = () -> {
            model.setRowCount(0);
            List<Product> products = productDAO.getAllProducts();
            for (Product p : products) {
                model.addRow(new Object[]{p.getId(), p.getName(), p.getPrice(), p.getStock()});
            }
        };
        loadData.run();
        
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        
        JPanel botPanel = new JPanel();
        JButton btnAdd = new JButton("Add Product");
        btnAdd.addActionListener(e -> {
            String name = JOptionPane.showInputDialog("Name:");
            String priceStr = JOptionPane.showInputDialog("Price:");
            String stockStr = JOptionPane.showInputDialog("Stock:");
            if(name != null && priceStr != null && stockStr != null) {
                productDAO.addProduct(name, Double.parseDouble(priceStr), Integer.parseInt(stockStr));
                loadData.run();
            }
        });
        botPanel.add(btnAdd);
        panel.add(botPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    // Order Panel
    private JPanel createOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] columns = {"Order ID", "Customer ID", "Product ID", "Quantity", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        
        Runnable loadData = () -> {
            model.setRowCount(0);
            List<Order> orders = orderDAO.getAllOrders();
            for (Order o : orders) {
                model.addRow(new Object[]{o.getId(), o.getCustomerId(), o.getProductId(), o.getQuantity(), o.getStatus()});
            }
        };
        loadData.run();
        
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        
        JPanel botPanel = new JPanel();
        JButton btnApprove = new JButton("Mark Completed");
        btnApprove.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int id = (int) model.getValueAt(row, 0);
                orderDAO.updateOrderStatus(id, "COMPLETED");
                loadData.run();
            }
        });
        botPanel.add(btnApprove);
        panel.add(botPanel, BorderLayout.SOUTH);
        
        return panel;
    }
}
