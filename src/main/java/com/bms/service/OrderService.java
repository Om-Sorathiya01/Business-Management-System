package com.bms.service;

import com.bms.dao.OrderDAO;
import com.bms.dao.ProductDAO;
import com.bms.model.Order;
import com.bms.model.Product;

import java.util.List;

public class OrderService {

    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductDAO productDAO = new ProductDAO();

    public boolean placeOrder(int customerId, int productId, int quantity) {
        if (customerId <= 0)
            throw new IllegalArgumentException("Invalid customer.");
        if (productId <= 0)
            throw new IllegalArgumentException("Invalid product.");
        if (quantity <= 0)
            throw new IllegalArgumentException("Quantity must be at least 1.");
        if (quantity > 10_000)
            throw new IllegalArgumentException("Quantity is unrealistically high.");

        // Check product exists and has sufficient stock
        List<Product> products = productDAO.getAllProducts();
        Product target = products.stream()
                .filter(p -> p.getId() == productId)
                .findFirst()
                .orElse(null);

        if (target == null)
            throw new IllegalArgumentException("Product not found.");
        if (target.getStock() < quantity)
            throw new IllegalArgumentException("Insufficient stock. Available: " + target.getStock());

        boolean placed = orderDAO.placeOrder(customerId, productId, quantity);

        // Deduct stock after successful order
        if (placed) {
            productDAO.updateStock(productId, target.getStock() - quantity);
        }

        return placed;
    }

    public boolean updateOrderStatus(int orderId, String status) {
        if (orderId <= 0)
            throw new IllegalArgumentException("Invalid order ID.");
        List<String> validStatuses = List.of("PENDING", "PROCESSING", "COMPLETED", "CANCELLED");
        if (!validStatuses.contains(status))
            throw new IllegalArgumentException("Invalid status. Use: PENDING, PROCESSING, COMPLETED, CANCELLED.");
        return orderDAO.updateOrderStatus(orderId, status);
    }

    public List<Order> getAllOrders() {
        return orderDAO.getAllOrders();
    }

    public List<Order> getOrdersByCustomer(int customerId) {
        if (customerId <= 0)
            throw new IllegalArgumentException("Invalid customer ID.");
        return orderDAO.getOrdersByCustomer(customerId);
    }

    public int getTotalOrdersCount() {
        return orderDAO.getTotalOrdersCount();
    }

    public int getPendingOrdersCount() {
        return orderDAO.getPendingOrdersCount();
    }

    public List<String[]> getOrdersPerDayLabeled() { return orderDAO.getOrdersPerDayLabeled(); }
    public List<int[]> getOrdersPerDay() {
        return orderDAO.getOrdersPerDay();
    }
}