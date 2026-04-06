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

public class CustomerFrame extends JFrame {

    private ProductDAO productDAO = new ProductDAO();
    private OrderDAO orderDAO = new OrderDAO();
    private User customer;
    
    public CustomerFrame(User customer) {
        this.customer = customer;
        setTitle("Customer Portal - " + customer.getUsername());
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Browse Products", createProductPanel());
        tabbedPane.addTab("My Orders", createOrderPanel());
        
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
        JButton btnOrder = new JButton("Place Order");
        btnOrder.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int productId = (int) model.getValueAt(row, 0);
                String qtyStr = JOptionPane.showInputDialog("Quantity:");
                if(qtyStr != null) {
                    orderDAO.placeOrder(customer.getId(), productId, Integer.parseInt(qtyStr));
                    JOptionPane.showMessageDialog(this, "Order Placed!");
                }
            }
        });
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> loadData.run());
        
        botPanel.add(btnOrder);
        botPanel.add(btnRefresh);
        panel.add(botPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] columns = {"Order ID", "Product ID", "Quantity", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        
        Runnable loadData = () -> {
            model.setRowCount(0);
            List<Order> orders = orderDAO.getOrdersByCustomer(customer.getId());
            for (Order o : orders) {
                model.addRow(new Object[]{o.getId(), o.getProductId(), o.getQuantity(), o.getStatus()});
            }
        };
        loadData.run();
        
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        
        JPanel botPanel = new JPanel();
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> loadData.run());
        
        botPanel.add(btnRefresh);
        panel.add(botPanel, BorderLayout.SOUTH);
        
        return panel;
    }
}
