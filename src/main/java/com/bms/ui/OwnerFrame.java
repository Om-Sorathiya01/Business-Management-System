package com.bms.ui;

import com.bms.dao.OrderDAO;
import com.bms.dao.ProductDAO;
import com.bms.dao.UserDAO;
import com.bms.dao.InstructionDAO;
import com.bms.model.Order;
import com.bms.model.Product;
import com.bms.model.User;
import com.bms.model.Instruction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class OwnerFrame extends JFrame {
    
    private UserDAO userDAO = new UserDAO();
    private ProductDAO productDAO = new ProductDAO();
    private OrderDAO orderDAO = new OrderDAO();
    private InstructionDAO instructionDAO = new InstructionDAO();
    
    public OwnerFrame(User owner) {
        setTitle("Owner Portal - " + owner.getUsername());
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Manage Users", createUserPanel());
        tabbedPane.addTab("Manage Products", createProductPanel());
        tabbedPane.addTab("View Orders", createOrderPanel());
        tabbedPane.addTab("Staff Instructions", createInstructionPanel());
        tabbedPane.addTab("Analytics & Revenue", createAnalyticsPanel());
        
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
        
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> loadData.run());
        
        botPanel.add(btnAddStaff);
        botPanel.add(btnDelete);
        botPanel.add(btnRefresh);
        panel.add(botPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    // Product Panel (Advanced Inventory Management)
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
        
        // Custom Renderer for low stock highlighting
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
    
    // Order Panel
    private JPanel createOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] columns = {"ID", "CustID", "ProdID", "Qty", "Total", "Status", "Payment", "Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        
        JLabel lblRevenue = new JLabel("Total Revenue: ₹0.00");
        lblRevenue.setFont(new Font("Arial", Font.BOLD, 14));
        lblRevenue.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panel.add(lblRevenue, BorderLayout.NORTH);

        Runnable loadData = () -> {
            model.setRowCount(0);
            List<Order> orders = orderDAO.getAllOrders();
            for (Order o : orders) {
                model.addRow(new Object[]{
                    o.getId(), o.getCustomerId(), o.getProductId(), o.getQuantity(), 
                    "₹" + String.format("%.2f", o.getTotalPrice()), 
                    o.getStatus(), o.getPaymentStatus(), o.getOrderDate()
                });
            }
            lblRevenue.setText("Total Revenue (from PAID orders): ₹" + String.format("%.2f", orderDAO.getTotalRevenue()));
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
        
        JButton btnRemind = new JButton("Send Payment Reminder");
        btnRemind.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int id = (int) model.getValueAt(row, 0);
                String payStatus = (String) model.getValueAt(row, 6);
                if ("PAID".equals(payStatus)) {
                    JOptionPane.showMessageDialog(this, "Already paid.");
                    return;
                }
                orderDAO.sendPaymentReminder(id);
                JOptionPane.showMessageDialog(this, "Reminder Sent!");
                loadData.run();
            }
        });

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> loadData.run());

        botPanel.add(btnApprove);
        botPanel.add(btnRemind);
        botPanel.add(btnRefresh);
        panel.add(botPanel, BorderLayout.SOUTH);
        
        return panel;
    }

    // Instruction Panel
    private JPanel createInstructionPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] columns = {"ID", "Instruction Message", "Sent Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        
        Runnable loadData = () -> {
            model.setRowCount(0);
            List<Instruction> instructions = instructionDAO.getAllInstructions();
            for (Instruction i : instructions) {
                model.addRow(new Object[]{i.getId(), i.getMessage(), i.getCreatedAt()});
            }
        };
        loadData.run();
        
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        
        JPanel inputPanel = new JPanel(new BorderLayout());
        JTextArea txtMessage = new JTextArea(3, 20);
        txtMessage.setBorder(BorderFactory.createTitledBorder("Type New Instruction:"));
        inputPanel.add(new JScrollPane(txtMessage), BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel();
        JButton btnSend = new JButton("Send to Staff");
        btnSend.addActionListener(e -> {
            String msg = txtMessage.getText().trim();
            if(!msg.isEmpty()) {
                instructionDAO.addInstruction(msg);
                txtMessage.setText("");
                loadData.run();
                JOptionPane.showMessageDialog(this, "Instruction Sent!");
            }
        });
        
        JButton btnDelete = new JButton("Delete Instruction");
        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int id = (int) model.getValueAt(row, 0);
                instructionDAO.deleteInstruction(id);
                loadData.run();
            }
        });
        
        buttonPanel.add(btnSend);
        buttonPanel.add(btnDelete);
        inputPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        panel.add(inputPanel, BorderLayout.SOUTH);
        
        return panel;
    }

    // Analytics Panel
    private JPanel createAnalyticsPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        
        // --- Metrics Display ---
        Runnable loadAnalytics = () -> {
            statsPanel.removeAll();
            
            // Revenue Card
            statsPanel.add(createStatCard("Total Revenue", "₹" + String.format("%.2f", orderDAO.getTotalRevenue()), new Color(240, 255, 240)));
            // Orders Card
            statsPanel.add(createStatCard("Total Orders", String.valueOf(orderDAO.getTotalOrdersCount()), new Color(240, 248, 255)));
            // Products Card
            statsPanel.add(createStatCard("Total Products", String.valueOf(productDAO.getTotalProductsCount()), new Color(255, 250, 240)));
            // Customers Card
            statsPanel.add(createStatCard("Total Customers", String.valueOf(userDAO.getTotalUsersCount("CUSTOMER")), new Color(255, 240, 245)));
            
            statsPanel.revalidate();
            statsPanel.repaint();
        };

        // --- Top Selling Products ---
        JPanel topProductsPanel = new JPanel(new BorderLayout());
        topProductsPanel.setBorder(BorderFactory.createTitledBorder("Top Selling Products (Top 5)"));
        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> topList = new JList<>(listModel);
        topProductsPanel.add(new JScrollPane(topList), BorderLayout.CENTER);

        Runnable loadTopProducts = () -> {
            listModel.clear();
            List<String> top = orderDAO.getTopSellingProducts();
            for (String s : top) listModel.addElement(s);
        };

        loadAnalytics.run();
        loadTopProducts.run();

        mainPanel.add(statsPanel, BorderLayout.NORTH);
        mainPanel.add(topProductsPanel, BorderLayout.CENTER);

        JButton btnExport = new JButton("Export Sales Report (CSV)");
        btnExport.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Specify a file to save");   
            int userSelection = fileChooser.showSaveDialog(this);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                java.io.File fileToSave = fileChooser.getSelectedFile();
                String path = fileToSave.getAbsolutePath();
                if(!path.toLowerCase().endsWith(".csv")) path += ".csv";
                if(orderDAO.exportOrdersToCSV(path)) {
                    JOptionPane.showMessageDialog(this, "Report exported successfully to " + path);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to export report.");
                }
            }
        });

        JButton btnRefresh = new JButton("Refresh Dashboard");
        btnRefresh.addActionListener(e -> {
            loadAnalytics.run();
            loadTopProducts.run();
        });
        JPanel bot = new JPanel();
        bot.add(btnExport);
        bot.add(btnRefresh);
        mainPanel.add(bot, BorderLayout.SOUTH);

        return mainPanel;
    }

    private JPanel createStatCard(String title, String value, Color bg) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(bg);
        card.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        
        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 14));
        
        JLabel lblValue = new JLabel(value, SwingConstants.CENTER);
        lblValue.setFont(new Font("Arial", Font.BOLD, 24));
        lblValue.setForeground(new Color(0, 102, 204));

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        return card;
    }
}
