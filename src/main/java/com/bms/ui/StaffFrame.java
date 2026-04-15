package com.bms.ui;

import com.bms.dao.OrderDAO;
import com.bms.dao.ProductDAO;
import com.bms.dao.InstructionDAO;
import com.bms.model.Order;
import com.bms.model.Product;
import com.bms.model.User;
import com.bms.model.Instruction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StaffFrame extends JFrame {
    
    private ProductDAO productDAO = new ProductDAO();
    private OrderDAO orderDAO = new OrderDAO();
    private InstructionDAO instructionDAO = new InstructionDAO();
    
    public StaffFrame(User staff) {
        setTitle("Staff Portal - " + staff.getUsername());
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Manage Inventory", createProductPanel());
        tabbedPane.addTab("Manage Orders", createOrderPanel());
        tabbedPane.addTab("Owner Instructions", createInstructionViewPanel());
        
        add(tabbedPane);
    }
    
    // Product Panel (Same advanced UI as Owner for Staff)
    private JPanel createProductPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // --- Search Bar at Top ---
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField txtSearch = new JTextField(20);
        JButton btnSearch = new JButton("Search");
        searchPanel.add(new JLabel("Search Name: "));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        panel.add(searchPanel, BorderLayout.NORTH);

        // --- Table & Data ---
        String[] columns = {"ID", "Name", "Price (₹)", "Stock"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        
        // Custom Renderer (Red for low stock)
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                int stock = Integer.parseInt(table.getValueAt(row, 3).toString());
                if (stock < 5) {
                    c.setForeground(Color.RED);
                    if (!isSelected) c.setBackground(new Color(255, 230, 230));
                } else {
                    c.setForeground(table.getForeground());
                    if (!isSelected) c.setBackground(table.getBackground());
                }
                return c;
            }
        });

        Runnable loadData = () -> {
            model.setRowCount(0);
            String search = txtSearch.getText().toLowerCase();
            List<Product> products = productDAO.getAllProducts();
            for (Product p : products) {
                if (search.isEmpty() || p.getName().toLowerCase().contains(search)) {
                    model.addRow(new Object[]{p.getId(), p.getName(), p.getPrice(), p.getStock()});
                }
            }
        };
        loadData.run();
        
        btnSearch.addActionListener(e -> loadData.run());
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        
        // --- Buttons at Bottom ---
        JPanel botPanel = new JPanel();
        JButton btnAdd = new JButton("Add Product");
        JButton btnEdit = new JButton("Edit Product");
        JButton btnDelete = new JButton("Delete Product");
        JButton btnRefresh = new JButton("Refresh");

        btnAdd.addActionListener(e -> {
            String name = JOptionPane.showInputDialog("Name:");
            String priceStr = JOptionPane.showInputDialog("Price:");
            String stockStr = JOptionPane.showInputDialog("Stock:");
            if(name != null && !name.isEmpty() && priceStr != null && stockStr != null) {
                productDAO.addProduct(name, Double.parseDouble(priceStr), Integer.parseInt(stockStr));
                loadData.run();
            }
        });

        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int id = (int) model.getValueAt(row, 0);
                String oldName = (String) model.getValueAt(row, 1);
                String oldPrice = model.getValueAt(row, 2).toString();
                String oldStock = model.getValueAt(row, 3).toString();

                String name = JOptionPane.showInputDialog("New Name:", oldName);
                String priceStr = JOptionPane.showInputDialog("New Price:", oldPrice);
                String stockStr = JOptionPane.showInputDialog("New Stock:", oldStock);
                
                if(name != null && priceStr != null && stockStr != null) {
                    productDAO.updateProduct(id, name, Double.parseDouble(priceStr), Integer.parseInt(stockStr));
                    loadData.run();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a product to edit.");
            }
        });

        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int id = (int) model.getValueAt(row, 0);
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this product?");
                if (confirm == JOptionPane.YES_OPTION) {
                    productDAO.deleteProduct(id);
                    loadData.run();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a product to delete.");
            }
        });

        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadData.run();
        });

        botPanel.add(btnAdd);
        botPanel.add(btnEdit);
        botPanel.add(btnDelete);
        botPanel.add(btnRefresh);
        panel.add(botPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] columns = {"ID", "CustID", "ProdID", "Qty", "Status", "Payment", "Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        
        Runnable loadData = () -> {
            model.setRowCount(0);
            List<Order> orders = orderDAO.getAllOrders();
            for (Order o : orders) {
                model.addRow(new Object[]{
                    o.getId(), o.getCustomerId(), o.getProductId(), 
                    o.getQuantity(), o.getStatus(), o.getPaymentStatus(), o.getOrderDate()
                });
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
        
        JButton btnRemind = new JButton("Send Payment Reminder");
        btnRemind.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int id = (int) model.getValueAt(row, 0);
                String payStatus = (String) model.getValueAt(row, 5);
                if ("PAID".equals(payStatus)) {
                    JOptionPane.showMessageDialog(this, "Order already paid.");
                    return;
                }
                orderDAO.sendPaymentReminder(id);
                JOptionPane.showMessageDialog(this, "Reminder Sent!");
                loadData.run();
            }
        });

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> loadData.run());
        
        botPanel.add(btnShip);
        botPanel.add(btnRemind);
        botPanel.add(btnRefresh);
        panel.add(botPanel, BorderLayout.SOUTH);
        
        return panel;
    }

    private JPanel createInstructionViewPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] columns = {"Date", "Instruction from Owner"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        
        Runnable loadData = () -> {
            model.setRowCount(0);
            List<Instruction> instructions = instructionDAO.getAllInstructions();
            for (Instruction i : instructions) {
                model.addRow(new Object[]{i.getCreatedAt(), i.getMessage()});
            }
        };
        loadData.run();
        
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        
        JPanel botPanel = new JPanel();
        JButton btnRefresh = new JButton("Refresh Instructions");
        btnRefresh.addActionListener(e -> loadData.run());
        botPanel.add(btnRefresh);
        panel.add(botPanel, BorderLayout.SOUTH);
        
        return panel;
    }
}
