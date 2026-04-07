package com.bms.model;

public class Order {
    private int id;
    private int customerId;
    private int productId;
    private int quantity;
    private double totalPrice;
    private String status;
    private String paymentStatus;
    private java.sql.Timestamp orderDate;

    public Order(int id, int customerId, int productId, int quantity, double totalPrice, String status, String paymentStatus, java.sql.Timestamp orderDate) {
        this.id = id;
        this.customerId = customerId;
        this.productId = productId;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.status = status;
        this.paymentStatus = paymentStatus;
        this.orderDate = orderDate;
    }

    public int getId() { return id; }
    public int getCustomerId() { return customerId; }
    public int getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public double getTotalPrice() { return totalPrice; }
    public String getStatus() { return status; }
    public String getPaymentStatus() { return paymentStatus; }
    public java.sql.Timestamp getOrderDate() { return orderDate; }
}
