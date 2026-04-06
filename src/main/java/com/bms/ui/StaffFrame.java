package com.bms.ui;

import com.bms.dao.OrderDAO;
import com.bms.dao.ProductDAO;
import com.bms.model.Order;
import com.bms.model.Product;
import com.bms.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StaffFrame extends JFrame {
    
    private ProductDAO productDAO = new ProductDAO();
    private OrderDAO orderDAO = new OrderDAO();
    
    public StaffFrame(User staff) {
        setTitle("Staff Portal - " + staff.getUsername());
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Manage Inventory", createProductPanel());
        tabbedPane.addTab("Manage Orders", createOrderPanel());
        
        add(tabbedPane);
    }
    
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
        JButton btnUpdate = new JButton("Update Stock");
        btnUpdate.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int id = (int) model.getValueAt(row, 0);
                String stockStr = JOptionPane.showInputDialog("New Stock Level:");
                if(stockStr != null) {
                    productDAO.updateStock(id, Integer.parseInt(stockStr));
                    loadData.run();
                }
            }
        });
        botPanel.add(btnUpdate);
        panel.add(botPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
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
        JButton btnShip = new JButton("Mark Shipped");
        btnShip.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int id = (int) model.getValueAt(row, 0);
                orderDAO.updateOrderStatus(id, "SHIPPED");
                loadData.run();
            }
        });
        botPanel.add(btnShip);
        panel.add(botPanel, BorderLayout.SOUTH);
        
        return panel;
    }
}
